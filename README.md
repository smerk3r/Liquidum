# Liquidum

Client-side Fabric mod for Minecraft **1.21.11**. Sodium is a required dependency.

## Current implementation

- Local per-dimension chunk surface snapshots are written asynchronously to `.minecraft/config/liquidum/cache/`.
- Press **O** to open the Liquidum settings screen.
- Cache capture, instant-capture preference, smart-flight preference, and a 5–100 chunk range setting are persisted in `.minecraft/config/liquidum.json`.
- Sodium 0.8.15 for 1.21.11 is declared as a required runtime dependency.

## Important status

This first project scaffold stores the 256-column surface profile for chunks that the client has actually loaded. It does **not yet render cached snapshots as distant phantom chunks**. The render backend and safe cache replay are the next implementation milestone; the range setting is prepared in the UI but does not expand the server's real chunk delivery distance.

## Build

Requires JDK 21 and Gradle 8.14.3:

```bash
gradle build
```

The remapped mod JAR is generated in `build/libs/`.

## Controls

- **O** — open settings.
- Click the range button to cycle from 5 to 100 chunks in steps of 5.
