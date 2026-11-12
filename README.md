# Render Distance Toggle — Minecraft 1.21.10

A Fabric client mod that reacts to Iris's shader-toggle key and switches between a low and high render distance.

This is the Minecraft **1.21.10** implementation. The separate [Render Toggle](https://github.com/Julz0711/render-distance-toggle) repository targets **26.3** and uses a different shader-following implementation.

## How it works

1. The client locates Iris's toggle key through reflection and watches for a key press.
2. It waits for the configured number of ticks.
3. It reads the shader state, determines the effective high-distance limit, and switches between low and high distance.
4. It saves the Minecraft option and shows the result above the hotbar.

The mod follows Iris's configured key, commonly **K**; it does not register an independent toggle key in this implementation.

## Requirements

| Component | Requirement |
| --- | --- |
| Minecraft | 1.21.10 |
| Java | 21 or newer |
| Fabric Loader | 0.17.3 or newer |
| Fabric API | Compatible with Minecraft 1.21.10 |
| Iris and Bobby | Required by the mod metadata |
| Mod Menu | Optional configuration entry point |

Install the dependencies required by your Iris/Bobby versions as well. The toggle depends on discovering Iris's keybinding; if discovery fails, the client logs a warning and key-triggered switching will not run.

## Configuration

Edit `.minecraft/config/renderdistancetoggle.json`, or use the Mod Menu integration:

```json
{
  "lowDistance": 12,
  "highDistance": 64,
  "toggleDelay": 5
}
```

| Setting | Default | Meaning |
| --- | --- | --- |
| `lowDistance` | 12 | Lower render distance in chunks. |
| `highDistance` | 64 | Requested higher render distance. |
| `toggleDelay` | 5 | Delay in ticks after pressing Iris's toggle key. |

With shaders enabled, the high distance is capped at **64**. With shaders disabled, the mod reads `max-render-distance` from Bobby's `config/bobby.conf`, falling back to **32** when unavailable. The low distance is capped to the resulting high distance. Use a positive delay; the current countdown performs the toggle when it reaches zero.

## Build and install

```sh
git clone https://github.com/Julz0711/toggleRenderDistance.git
cd toggleRenderDistance
./gradlew build
```

On Windows, use `gradlew.bat build`. Copy the playable JAR from `build/libs/` into your Fabric installation's `mods/` directory alongside the required mods.

## Code map

| File | Responsibility |
| --- | --- |
| [RenderDistanceToggleClient.java](src/main/java/com/example/renderdistancetoggle/client/RenderDistanceToggleClient.java) | Iris key discovery, delayed switching, and distance limits. |
| [ModConfig.java](src/main/java/com/example/renderdistancetoggle/config/ModConfig.java) | JSON configuration and defaults. |
| [fabric.mod.json](src/main/resources/fabric.mod.json) | Runtime requirements and entry points. |
| [gradle.properties](gradle.properties) | Minecraft, loader, API, and mod versions. |
