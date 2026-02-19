# More Structure Control

---

Simple mod that adds more structure types and structure processors to improve control over them

---

| Loader       | Version | State              |
|--------------|---------|--------------------|
| NeoForge     | 1.21.1  | Planned            |
| NeoForge     | 1.21    | Planned            |
| Forge        | 1.20.1  | Actively supported |
| Forge        | 1.19.2  | TBD                |
| Fabric/Quilt | X.X.X   | TBD                |

> Actively supported - this version/loader will receive active updates frequently

> Planned - planning to port my mod to this version/loader

> TBD (To Be Determined) - currently thinking about porting my mod to this version/loader
---
## Features

### Structure types
This mod currently adds 2 structure types 
Non-rotated jigsaw [morestructurecontrol:non_rotated_jigsaw]

> This type does not require any additional entries. Just use it instead of minecraft:jigsaw if you want fixed rotation

Specified rotation jigsaw [morestructurecontrol:specified_rotation_jigsaw]

> This type requires entries to change rotation.

> Available entries:
> - "none" - disables rotation
> - "random" - uses vanilla rotation
> - "random_90" - rotates structure either by 90 or -90 degrees
> - "random_180" - rotates structure either by 180 or 0 degrees
> - "cc_90" - rotates structure by -90 degrees
> - "c_90" - rotates structure by 90 degrees
> - "c_180" - rotates structure by 180 degrees

Example json usage for this type
```json
{
  "type": "morestructurecontrol:specified_rotation_jigsaw",
  "biomes": [
    "minecraft:plains"
  ],
  "step": "surface_structures",
  "terrain_adaptation": "bury",
  "start_pool": "modid:start_pool",
  "size": 1,
  "start_height": {
    "absolute": 0
  },
  "project_start_to_heightmap": "WORLD_SURFACE_WG",
  "max_distance_from_center": 90,
  "use_expansion_hack": false,
  "spawn_overrides": {},
  "liquid_settings": "ignore_waterlogging",
  "rotation_mode": "none"
}
```

---

## Links
CurseForge page: [View project](https://www.curseforge.com/minecraft/mc-mods/more-structure-control)

Modrinth page: [View project](https://modrinth.com/project/more-structure-control)

---

## Contact
Telegram: [@vortianskii](https://t.me/vortianskii)

Discord channel: [Join](https://discord.com/invite/ZesGqhGnAN)

Discord: @vortyyy