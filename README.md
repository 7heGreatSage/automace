# AutoMace (Fabric 1.21.11)

Client-side Fabric mod for Minecraft 1.21.11 designed to work alongside **ShieldMace Combo** (`4shieldmace-combo-1.0.0`).

## Features
- **Auto Breach Swap (On Ground):** When attacking while on the ground (`player.isOnGround()`), automatically swaps to the highest-level **Breach** Mace in your hotbar (slots 1-9), if present.
- **Auto Density Swap (Falling > 5 Blocks):** When attacking while airborne with `fallDistance > 5.0` blocks (configurable), automatically swaps to the highest-level **Density** Mace in your hotbar, if present.
- **ShieldMace Compatibility:** By default (`yieldToBlockingTarget = true`), AutoMace yields whenever your target is a player actively blocking with a shield, allowing ShieldMace Combo to execute its axe stun-slam first without fighting over hotbar slots.
- **Optional Slot Restore:** Restores your previously selected hotbar slot after a configurable delay (default `60 ms`, or disabled if set to `false`).

## In-Game Commands
- `/automace toggle` - Enable or disable AutoMace
- `/automace fall <blocks>` - Set minimum fall distance for Density swap (default `5.0`)
- `/automace yield <true|false>` - Yield to ShieldMace on blocking players (default `true`)
- `/automace restore <true|false>` - Restore previous hotbar slot after attack (default `true`)
- `/automace delay <ms>` - Set restore delay in milliseconds (default `60`)
- `/automace status` - Show current settings

## Building the `.jar`
Requires **Java 21+** and Gradle (or a Gradle wrapper):
```bash
gradle build
```
If you don't have Gradle installed globally, generate a wrapper once with `gradle wrapper` or open the project folder in IntelliJ IDEA (with the Minecraft Development / Gradle plugin) and run the `build` task.
The compiled mod will be at `build/libs/automace-1.0.0.jar`. Place it in `.minecraft/mods/` alongside `4shieldmace-combo-1.0.0 - Copy.jar` and Fabric API (`0.141.6+1.21.11` or compatible).
