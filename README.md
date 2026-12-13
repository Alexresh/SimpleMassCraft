# SimpleMassCraft

<img src="src/main/resources/assets/simplemasscraft/icon.png" width="120" align="right" alt="SimpleMassCraft Icon">

**Automate repetitive crafting with a single Alt+Click**  
A lightweight Fabric mod that enables mass crafting directly from Minecraft's recipe book and stonecutter interfaces.

[![Fabric](https://img.shields.io/badge/Fabric-1.21.4-blue?logo=fabric)](https://fabricmc.net/)
[![Fabric](https://img.shields.io/badge/Fabric-26.3-blue?logo=fabric)](https://fabricmc.net/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE.txt)

---

## ✨ Features

- **One-click mass crafting**: Hold `Alt` + click any recipe in the recipe book to start automatic crafting
- **Stonecutter support**: Same Alt+click workflow works in stonecutter GUI
- **Configurable delay**: Adjust crafting speed via in-game ModMenu or config file
- **Client-side only**: No server installation required – works in singleplayer and on any server **(ask the admin)**
- **Lightweight**: Minimal performance impact, no FPS drops


---

## ⚙️ Configuration

Adjust crafting settings via either method:

### Via ModMenu (in-game)
1. Open Minecraft Settings → **Mods** → **SimpleMassCraft** → **Config**
2. Adjust the crafting options.
   - `Mass craft delay` sets the delay in ticks between crafts (0 = fastest).
   - `Keep crafting after releasing Alt` is on by default. Start with Alt+click, then press Alt again to stop.
   - `Stop crafting when the menu closes` is on by default and stops mass crafting when you close the menu.

### Via config file
Edit `.minecraft/config/simplemasscraft.json5`:
```json
{
    "massCraftDelay": 0,
    "craftToggle": true,
    "stopOnCloseMenu": true
}
```
