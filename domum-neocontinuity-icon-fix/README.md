![Domum x NeoContinuity Icon Fix](images/banner-1680.png)

# Domum x NeoContinuity Icon Fix

Fixes invisible **Domum Ornamentum** item icons (doors, trapdoors and more) when **NeoContinuity** is installed.

**Download:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/domum-x-neocontinuity-icon-fix)

![Before and after](images/before-after.png)

## The problem
NeoContinuity wraps every item model in its emissive-texture wrapper (`EmissiveBakedModel`). While emissive textures are enabled, that wrapper reports `isVanillaAdapter() == false`, so the active Fabric renderer (Sodium or Indigo) draws the item through `emitItemQuads()`. That path never calls NeoForge's `getRenderPasses(ItemStack, boolean)`, and Domum Ornamentum builds its item geometry only there. Doors and trapdoors end up with no geometry at all.

## The fix
A single mixin into `EmissiveBakedModel#isVanillaAdapter`. If the model underneath belongs to Domum Ornamentum, it returns the answer the wrapped model would give without the emissive layer, so the normal NeoForge item path is used again. Every other model keeps NeoContinuity's behaviour.

- Client-side only, no config
- Does nothing (and doesn't crash) when NeoContinuity isn't installed
- Block rendering stays unchanged when NeoContinuity's connected textures are active

## Files
| Path | Purpose |
|---|---|
| `src/main/java/.../mixin/EmissiveBakedModelMixin.java` | The fix |
| `src/main/resources/domumcontinuityfix.mixins.json` | Mixin config (optional, no hard requirement) |
| `src/main/resources/META-INF/neoforge.mods.toml` | Mod metadata (`lowcodefml`, no main class needed) |

## Building
The release jar was compiled with `javac --release 21` against these jars, then packed together with `src/main/resources`:
- NeoForge 21.1.268 (client + universal)
- Minecraft 1.21.1 client (Mojang mappings)
- sponge-mixin 0.16.4+mixin.0.8.7
- fabric-renderer-api-v1 3.4.x (bundled inside NeoContinuity and Sodium)

## Tested with
NeoForge 21.1.268 · NeoContinuity 3.0.0+0.0.1 · Domum Ornamentum 1.0.231 · Sodium 0.8.13

## License
MIT. See [LICENSE](../LICENSE).
