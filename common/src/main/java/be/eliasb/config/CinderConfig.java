package be.eliasb.config;

import be.eliasb.Cinder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class CinderConfig {
  public static final CinderConfig INSTANCE = new CinderConfig();

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final String FILE_NAME = "cinder.json";
  private static final Object IO_LOCK = new Object();
  // thread locking
  private static final Object SNAPSHOT_LOCK = new Object();
  private static long snapshotSeq = 0; // guarded by SNAPSHOT_LOCK
  private static long lastWrittenSeq = 0; // guarded by IO_LOCK

  public boolean enableFrustumCulling = true;
  public boolean enableOcclusionCulling = true;
  public int maxParticleDistance = 32;
  public int maxParticlesPerTick = 1500;

  public boolean enableDensityThrottling = true;
  public int maxDensityDropPercent = 75;
  public boolean optimizePhysics = true;
  public boolean smoothFading = true;
  public boolean cacheLightPerTick = true;

  public int frustumMarginDegrees = 20;
  public int physicsDisableDistance = 16;
  public int occlusionMinDistance = 6;

  public boolean useRelativeDistance = false;
  public int relativeDistancePercent = 100;

  public Map<String, Float> particleTypeOverrides = new LinkedHashMap<>();

  public int maxOcclusionRaycastsPerTick = 200;

  public Set<String> particleTypeNeverCull = new LinkedHashSet<>();

  private CinderConfig() {}

  public static void load() {
    load(configFile());
  }

  static void load(Path file) {
    synchronized (IO_LOCK) {
      if (Files.exists(file)) {
        try {
          var json = Files.readString(file);
          var data = GSON.fromJson(json, CinderConfig.class);
          if (data != null) {
            INSTANCE.copyFrom(data);
          }
        } catch (IOException | RuntimeException e) {
          Cinder.LOGGER.warn("[Cinder] Failed to read config, using defaults", e);
        }
      }
      INSTANCE.sanitize();
    }
    saveNow(file);
  }

  // snapshot is taken on the calling thread
  public static void save() {
    final Path file = configFile();
    final long seq;
    final String json;
    synchronized (SNAPSHOT_LOCK) {
      INSTANCE.sanitize();
      json = GSON.toJson(INSTANCE);
      seq = ++snapshotSeq;
    }
    Thread.startVirtualThread(() -> write(file, json, seq));
  }

  static void saveNow(Path file) {
    final long seq;
    final String json;
    synchronized (SNAPSHOT_LOCK) {
      INSTANCE.sanitize();
      json = GSON.toJson(INSTANCE);
      seq = ++snapshotSeq;
    }
    write(file, json, seq);
  }

  // uses tmp files rather than creating half files on crash
  private static void write(Path file, String json, long seq) {
    synchronized (IO_LOCK) {
      if (seq < lastWrittenSeq) {
        return; // a newer snapshot was already written, don't overwrite it
      }

      Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
      try {
        Files.writeString(tmp, json);
        try {
          Files.move(
              tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
          Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
        lastWrittenSeq = seq;
      } catch (IOException e) {
        Cinder.LOGGER.warn("[Cinder] Failed to save config", e);
        try {
          Files.deleteIfExists(tmp);
        } catch (IOException ignored) {
          // nothing more we can do
        }
      }
    }
  }

  // used by tests
  static void reset() {
    synchronized (IO_LOCK) {
      INSTANCE.copyFrom(new CinderConfig());
      lastWrittenSeq = 0;
    }
  }

  private static Path configFile() {
    return Cinder.platform().configDir().resolve(FILE_NAME);
  }

  public float getSpawnChance(String particleTypeId) {
    Float v = particleTypeOverrides.get(particleTypeId);
    return v == null ? 1.0f : v;
  }

  private void copyFrom(CinderConfig o) {
    enableFrustumCulling = o.enableFrustumCulling;
    enableOcclusionCulling = o.enableOcclusionCulling;
    maxParticleDistance = o.maxParticleDistance;
    maxParticlesPerTick = o.maxParticlesPerTick;
    enableDensityThrottling = o.enableDensityThrottling;
    maxDensityDropPercent = o.maxDensityDropPercent;
    optimizePhysics = o.optimizePhysics;
    smoothFading = o.smoothFading;
    frustumMarginDegrees = o.frustumMarginDegrees;
    physicsDisableDistance = o.physicsDisableDistance;
    occlusionMinDistance = o.occlusionMinDistance;
    cacheLightPerTick = o.cacheLightPerTick;
    useRelativeDistance = o.useRelativeDistance;
    relativeDistancePercent = o.relativeDistancePercent;
    maxOcclusionRaycastsPerTick = o.maxOcclusionRaycastsPerTick;
    if (o.particleTypeOverrides != null) {
      particleTypeOverrides = new LinkedHashMap<>(o.particleTypeOverrides);
    }
    if (o.particleTypeNeverCull != null) {
      particleTypeNeverCull = new LinkedHashSet<>(o.particleTypeNeverCull);
    }
  }

  private void sanitize() {
    maxParticleDistance = clamp(maxParticleDistance, 8, 256);
    maxParticlesPerTick = clamp(maxParticlesPerTick, 50, 20000);
    maxDensityDropPercent = clamp(maxDensityDropPercent, 0, 100);
    frustumMarginDegrees = clamp(frustumMarginDegrees, 0, 90);
    physicsDisableDistance = clamp(physicsDisableDistance, 4, 128);
    occlusionMinDistance = clamp(occlusionMinDistance, 2, 64);
    relativeDistancePercent = clamp(relativeDistancePercent, 10, 400);
    maxOcclusionRaycastsPerTick = clamp(maxOcclusionRaycastsPerTick, 10, 5000);

    if (particleTypeOverrides == null) {
      particleTypeOverrides = new LinkedHashMap<>();
    } else {
      particleTypeOverrides.replaceAll(
          (_, chance) -> {
            float c = (chance == null || chance.isNaN()) ? 1.0f : chance;
            return Math.max(0.0f, Math.min(1.0f, c));
          });
    }

    if (particleTypeNeverCull == null) {
      particleTypeNeverCull = new LinkedHashSet<>();
    }
  }

  private static int clamp(int v, int lo, int hi) {
    return Math.max(lo, Math.min(hi, v));
  }
}
