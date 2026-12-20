# ULTIMATE ARCANE MAGIC

Minecraft Java 1.21.1 · Fabric · Java 21

## First playable milestone (0.1.0)

This starter project contains a server-authoritative mana pool and three working spell focuses:

- **Emberheart Focus** — Firebolt: forward flame projectile effect, impact burst, magic damage.
- **Glacial Codex** — Frost Nova: four expanding snowflake rings, area damage, freeze and knockback.
- **Abyssal Catalyst** — Void Lance: portal-energy lance, impact burst, magic damage and pull effect.

Mana starts at 100, costs are 8 / 24 / 18, and regenerates by 2 every 10 server ticks. Mana is currently session-scoped; persistent player data and a HUD are planned for the next milestone.

## Build

Requirements: JDK 21 and internet access for Gradle dependency resolution.

Open the project folder in IntelliJ IDEA (with the Minecraft Development plugin) and let Gradle import it. Alternatively, install Gradle 8.10.2 or newer and run:

```bash
gradle build
```

To generate a local wrapper first, run `gradle wrapper --gradle-version 8.10.2`, then use `./gradlew build` (Windows: `gradlew.bat build`). The distributable jar will be in `build/libs/`.

## Run in development

```bash
./gradlew runClient
```

## Current limitations

- This is the first playable foundation, not the complete feature list from the design brief.
- The first-pass effects use vanilla particles and sounds. The custom layered rune renderer, animated spell models, shaders, camera impulse, spell wheel, persistent progression, and additional elements are subsequent milestones.
- Item models temporarily reuse the vanilla stick texture until custom art is added.
- Mana currently resets when a player leaves the server or the server restarts.

## Package layout

`com.ultimatearcane.magic`

- `UltimateArcaneMagic` — common entrypoint and server tick hook.
- `UltimateArcaneMagicClient` — client-only initialization point.
- `ManaService` — server-authoritative mana pool and regeneration.
- `magic/SpellType` — spell metadata.
- `magic/SpellCastService` — spell effects and combat resolution.
- `item/SpellFocusItem` — reusable spell-casting item.
- `registry/ModItems` — item registration.


## Build tool compatibility fix

This project uses stable Fabric Loom 1.10.5 (not the old 1.7-SNAPSHOT) and is intended to be built with Gradle 8.12.1 and Java 21. In IntelliJ IDEA, set the Gradle distribution to Gradle Wrapper / Gradle 8.12.1, then reload the Gradle project and run `build`.

If using a system Gradle installation, check `gradle --version` first; it should report Gradle 8.12.1.
