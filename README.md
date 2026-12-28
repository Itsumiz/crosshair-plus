# Crosshair+

A lightweight, client-side Fabric mod for Minecraft that lets you customize your crosshair by **combat state** — change colors, blending, opacity, and optional indicator shapes depending on whether your target is hittable, not hittable, or while your attack is recharging.

## Features

- **State-Based Crosshair Styles**
  - **Not Hittable (Idle)**: Default crosshair look when not aiming at a hittable target.
  - **Hittable**: Custom color, blending (`Solid Color` or `Vanilla Invert`), opacity, and optional overlay shape when aiming at a valid target in reach.
  - **Recharging (Optional)**: Optional 3rd state while your attack cooldown is recharging (either while aiming at a target or anytime you're recharging).
- **Optional Overlay Shapes**: `None`, `Corner Brackets`, `Hitmarker X`, `Outer Box`, or `Center Dot` — matching the crosshair color or using a custom color.
- **Flexible Targeting Rules**: Choose `Players & Mobs`, `Players & Hostiles`, `Players Only`, or `All Entities`, with toggles for alive check, weapon reach check, and full charge requirement.
- **Display & Attack Bar Controls**: Hide crosshair in containers/menus, show in third person (F5) or spectator mode, override F3 3D debug crosshair, and customize the vanilla attack cooldown bar.
- **Easy In-Game Config Screen**: Live 2x/1x preview across multiple backgrounds, quick color swatches + hex + RGB sliders, and one-click presets.
- **100% Client-Side & Open Source**: No network requests, no telemetry, only client HUD rendering and local config (`config/crosshairplus.json`).

## Download

Download the latest `.jar` for your Minecraft version from the [GitHub Releases](https://github.com/Itsumiz/crosshair-plus/releases) page and place it in your `mods/` folder alongside **Fabric API**.

## How to Open Settings

- Press **`K`** in-game (rebindable under Controls → **Crosshair+**)
- Run **`/crosshair`** in chat
- Open via **Mod Menu** (optional)

## Supported Versions

Built with [Stonecutter](https://stonecutter.kikugie.dev/) for Fabric:

| Minecraft | Fabric Loader | Java |
| --- | --- | --- |
| `1.21.11` | `>= 0.18.4` | Java 21+ |
| `26.1.2` | `>= 0.19.2` | Java 25+ |
| `26.3` | `>= 0.20.0` | Java 25+ |

Requires **Fabric API**.

## Building from Source

Requires JDK 25 (used as the Gradle toolchain to target Java 21 for 1.21.11 and Java 25 for 26.x).

```bash
./gradlew :1.21.11:build :26.1.2:build :26.3:build
```

Compiled jars are output to:
- `versions/1.21.11/build/libs/`
- `versions/26.1.2/build/libs/`
- `versions/26.3/build/libs/`

## License

Licensed under the [MIT License](LICENSE).
