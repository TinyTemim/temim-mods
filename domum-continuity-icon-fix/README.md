![Domum x Continuity Icon Fix](images/banner-1680.png)

# Domum x Continuity Icon Fix

Fixes invisible **Domum Ornamentum** item icons (doors, trapdoors and more) with **Continuity & NeoContinuity** (the original Continuity runs through Sinytra Connector).

**Download:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/domum-x-continuity-icon-fix)

![Before and after](images/before-after.png)

## Compatibility
| Mod | Loader | Needs this fix? |
|---|---|---|
| NeoContinuity | NeoForge 1.21.1 | Yes, fixed |
| Continuity (original, through Sinytra Connector + Forgified Fabric API) | NeoForge 1.21.1 | Yes, fixed |
| Continuity (original, through Sinytra Connector + Forgified Fabric API) | Forge 1.20.1 | Yes, fixed (Forge build) |
| Continuity: NeoForged | NeoForge 1.21.1 | No, the bug doesn't happen there |
| Fusion, Athena | NeoForge 1.21.1 | No, they don't cause this bug |

Domum Ornamentum has no Fabric version, so there is no Fabric build.

## The problem
Continuity wraps item models in its emissive-texture wrapper (`EmissiveBakedModel`) whenever a resource pack with emissive textures is active. While emissive textures are enabled, that wrapper reports `isVanillaAdapter() == false`, so the active Fabric renderer (Sodium or Indigo) draws the item through `emitItemQuads()`. That path never calls `getRenderPasses(ItemStack, boolean)`, and Domum Ornamentum builds its item geometry only there. Doors and trapdoors end up with no geometry at all.

NeoContinuity and the original Continuity share this class, so the same fix covers both.

## The fix
A single mixin into `EmissiveBakedModel#isVanillaAdapter`. If the model underneath belongs to Domum Ornamentum, it returns the answer the wrapped model would give without the emissive layer, so the normal item path is used again. Every other model keeps Continuity's behaviour.

- Client-side only, no config
- Does nothing (and doesn't crash) when Continuity isn't installed
- Block rendering stays unchanged when Continuity's connected textures are active

## Files
| Path | Purpose |
|---|---|
| `src/main/java/.../mixin/EmissiveBakedModelMixin.java` | The fix (shared by both builds) |
| `src/main/resources/` | NeoForge 1.21.1 resources (`neoforge.mods.toml`, mixin config) |
| `forge-1.20.1/src/main/resources/` | Forge 1.20.1 resources (`mods.toml`, mixin config) |
| `forge-1.20.1/MANIFEST.MF` | Forge 1.20.1 jar manifest (`MixinConfigs`) |

Both builds use `lowcodefml`, so no main class is needed.

## Building
NeoForge 1.21.1: `javac --release 21` against NeoForge 21.1.268 (client + universal), the Minecraft 1.21.1 client (Mojang mappings), sponge-mixin 0.16.4+mixin.0.8.7 and fabric-renderer-api-v1 3.4.x (bundled inside NeoContinuity and Sodium). Pack together with `src/main/resources`.

Forge 1.20.1: the same source with `javac --release 17` against mixin 0.8.5 and Forgified Fabric API's fabric-renderer-api-v1 for 1.20.1. Pack together with `forge-1.20.1/src/main/resources` and `forge-1.20.1/MANIFEST.MF`.

## Tested with
- NeoForge 21.1.268 · NeoContinuity 3.0.0+0.0.1 · Domum Ornamentum 1.0.231 · Sodium 0.8.13
- NeoForge 21.1.268 · Continuity 3.0.0+1.21.neoforge · Sinytra Connector 2.0.0-beta.17 · Forgified Fabric API 0.116.15 · Domum Ornamentum 1.0.231
- Forge 47.4.20 (1.20.1) · Continuity 3.0.0+1.20.1.forge · Sinytra Connector 1.0.0-beta.49 · Forgified Fabric API 0.92.6 · Domum Ornamentum 1.0.296

## License
MIT. See [LICENSE](../LICENSE).
