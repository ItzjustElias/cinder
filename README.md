# 🔥 Cinder

<div align="center">
  <img width="600" height="200" src="https://i.imgur.com/FY9ARDt.png" alt="Cinder logo">
</div>
<br>
<div align="center">
  <a href="https://modrinth.com/mod/cinder">
    <img src="https://img.shields.io/modrinth/dt/veRuWh3p?logo=modrinth&color=coolgreen" alt="Modrinth Downloads">
  </a>
  <img src="https://img.shields.io/badge/environment-client-1976d2" alt="Client Environment">
  <img src="https://img.shields.io/badge/modloaders-Fabric%20%7C%20NeoForge-1976d2?color=beige" alt="Fabric and NeoForge Modloaders">
</div>
<br>

**A lightweight client-side mod that cuts particle lag without sacrificing visual quality.**

Vanilla Minecraft spawns and simulates particles even when you can't see them—causing FPS drops near nether portals, campfires, or potion-heavy fights. Cinder culls unseen particles and optimizes particle physics so your frame rate stays smooth.

## 🚀 Features

* 📏 **Distance & Relative Scaling:** Blocks particles past a set distance, or scales automatically as a percentage of your render distance.
* 👀 **Frustum Culling:** Skips particles behind you or outside your field of view (automatically disables in third-person view).
* 🧱 **Occlusion Culling:** Prevents particles hidden behind walls or underground from spawning.
* 🌫️ **Smooth Distance Fade:** Gradually thins out distant particles so there's no harsh cutoff line, and fades particles out over their final ticks instead of popping out.
* 🚦 **Per-Tick Spawn Cap:** Caps how many particles can spawn in a single tick to prevent lag spikes from explosions or crowded farms.
* 🎛️ **Per-Particle Controls:** Scale down or disable specific laggy particle types individually (e.g., set portals to `0.3` or disable crit particles completely).
* ⚡ **Physics & Lighting Optimizations:** Skips unnecessary collision checks for distant or mid-air particles, and caches particle lighting once per tick instead of recalculating it every frame.

## 🤝 Compatibility

Cinder pairs cleanly with other performance mods because each handles a different part of the pipeline:

* 🎨 **Sodium:** Speeds up rendering.
* 🧠 **Lithium:** Optimizes general game logic.
* 🔥 **Cinder:** Prevents unnecessary particles from spawning or simulating in the first place.

> **Note:** Freecam or zoom mods may cause minor culling quirks since Cinder relies on your active camera view.

## ⚙️ Configuration

Cinder works out of the box and generates `config/cinder.json` on first launch.

* **`particleTypeOverrides`:** Map specific particle IDs to a spawn multiplier from `0.0` (disabled) to `1.0` (vanilla).
* **`useRelativeDistance`:** Scales max particle distance with your current render distance instead of using a fixed block count.

If you have **YACL** (and **Mod Menu** on Fabric) installed, you can tweak settings in-game—excluding `particleTypeOverrides`, which is edited directly in the JSON file.

## ❤️ Credits & License

Inspired by earlier particle optimization mods like **Particle Core**.  
Licensed under **MIT**.
