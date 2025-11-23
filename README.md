# Render Distance Toggle

A Fabric mod for Minecraft 1.21.10 that toggles render distance using the 'K' key.

## Features

- **Smart Toggling**: Detects if Iris Shaders are enabled.
  - **Shaders Off**: Toggles between **24** and **192** chunks.
  - **Shaders On**: Toggles between **24** and **32** chunks to maintain performance.
- **Bobby Integration**: Designed to work with the Bobby mod for extended render distances.

## Configuration

You can configure the render distance values via Mod Menu.

- **Low Distance**: Default 24
- **High Distance (Shaders)**: Default 32
- **High Distance (No Shaders)**: Default 192
- **Toggle Delay**: Default 5 ticks (Adjustable to fix conflicts with Iris)

## Usage

- Press 'K' to toggle render distance.
- The keybinding can be changed in the standard Minecraft controls menu.
- **Note**: This mod adds a small delay to the toggle to ensure compatibility with Iris Shaders' toggle key (also 'K').

## Dependencies

- **Fabric API**
- **Bobby** (Required for render distances > 32)
- **Iris Shaders** (Optional, enables smart toggle behavior)
- **Sodium** (Required by Iris)
- **Cloth Config** (Required by Bobby)
- **Mod Menu** (Optional, for mod list)

## Installation

1. Install Fabric Loader.
2. Drop `renderdistancetoggle-1.0.0.jar` into your `mods` folder.
3. Install the required dependencies.

## Building

Run `./gradlew build` to build the mod. The jar will be in `build/libs`.
