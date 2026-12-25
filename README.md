# More Structure Control

More Structure Control is a lightweight mod focused on expanding Minecraft's structure generation system, providing mod and modpack developers with additional tools for customizing structures through datapacks.

## Supported Versions

| Minecraft | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.21.1 | Supported | -| Supported |
| 1.20.1 | Supported | Supported | Supported|

## Features

### Structure Types

More Structure Control introduces additional jigsaw structure types that provide greater control over structure orientation and generation.

All custom jigsaw structure types support an expansion depth of up to 30 and a maximum generation distance of up to 512 blocks.

#### Non-Rotated Jigsaw

`morestructurecontrol:non_rotated_jigsaw`

Prevents the starting piece of a jigsaw structure from being rotated during generation.

This structure type does not require any additional configuration and can be used as a replacement for the vanilla `minecraft:jigsaw` structure type.

#### Specified Rotation Jigsaw

`morestructurecontrol:specified_rotation_jigsaw`

Allows developers to specify how the starting piece of a jigsaw structure is rotated during generation.

The rotation can be configured using the `rotation_mode` field.

| Rotation Mode | Description |
|---|---|
| `none` | Disables rotation |
| `random` | Uses vanilla random rotation |
| `random_90` | Randomly rotates by 90° or -90° |
| `random_180` | Randomly rotates by 0° or 180° |
| `cc_90` | Rotates counterclockwise by 90° |
| `c_90` | Rotates clockwise by 90° |
| `c_180` | Rotates by 180° |

#### Weighted Rotation Jigsaw

`morestructurecontrol:weighted_rotation_jigsaw`

Allows developers to assign individual weights to possible starting rotations, controlling how frequently structures generate in specific orientations.

Unlike Specified Rotation Jigsaw, this structure type provides more flexible control over rotation probabilities.

> Rotation settings affect the starting piece of a jigsaw structure. Subsequent pieces follow vanilla jigsaw rotation behavior.

### Structure Processors

More Structure Control introduces additional structure processors that expand upon vanilla's block-processing capabilities.

#### Advanced Rule Processor

`morestructurecontrol:advanced_rule`

An expanded alternative to vanilla's rule processor that introduces composable conditions and actions.

**Available conditions:**

- **Rule Test** - Uses existing vanilla rule predicates.
- **Neighbor** - Checks neighboring blocks.
- **Chance** - Evaluates a configurable probability.
- **Not** - Inverts another condition.
- **Any** - Checks whether at least one of the specified conditions passes.

**Available actions:**

- **Replace** - Replaces a block with another block.
- **Properties** - Modifies block state properties.
- **Discard** - Prevents a block from being placed.

Multiple conditions can be combined within a single rule, allowing developers to create more complex block-processing behavior.

#### Palette Processor

`morestructurecontrol:palette`

Allows structures to generate with different material palettes without requiring separate structure templates for each variation.

- Supports multiple weighted palettes.
- Supports multiple block replacements within each palette.
- Preserves compatible block state properties.
- Supports per-block and per-piece palette selection.
- Supports configurable randomization salt.

This processor can be used to create material variations of buildings, ruins, dungeons and other structures.

#### Reference Processor

`morestructurecontrol:reference`

Allows existing structure processor lists to be referenced from within other processor lists.

This makes it possible to reuse and combine processor lists across multiple structures without duplicating their definitions.

## Developer API

More Structure Control provides an extensible API for developers who want to further customize structure generation and processing.

- Custom rotation providers.
- Custom processor conditions.
- Custom processor actions.
- Shared processor context.
- Configurable randomization utilities.
- Block replacement utilities with block state property preservation.

## Links

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/more-structure-control)
- [Modrinth](https://modrinth.com/project/more-structure-control)
- [GitHub](https://github.com/Vortianski/More-Structure-Control)

## Contact

- [Discord Server](https://discord.com/invite/ZesGqhGnAN)
- [Telegram](https://t.me/vortianskii)
- Discord: @vortyyy
