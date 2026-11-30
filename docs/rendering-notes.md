# Rendering notes

Client rendering on NeoForge 1.21.1 when Fabric-style rendering mods (Sodium, Continuity, ...) are installed.

## Which renderer is active?
Several mods ship the **Fabric Renderer API** (FRAPI). Only one renderer implementation is active at a time. Don't assume, check the log (`logs/latest.log` or `logs/debug.log`):

```
Different rendering plugin detected; not applying Indigo
```
means another renderer (usually Sodium) took over and Indigo (the reference renderer) is off.

## Two item render paths
A `BakedModel` that also implements `FabricBakedModel` answers `isVanillaAdapter()`:

| `isVanillaAdapter()` | Path used for items |
|---|---|
| `true` | Normal NeoForge path: `getRenderPasses(ItemStack, boolean)` → quads of each pass |
| `false` | FRAPI path: `emitItemQuads(...)` |

The FRAPI path never calls NeoForge's `getRenderPasses`. A mod that builds its item geometry **only** in `getRenderPasses` renders nothing (invisible icon) when its model gets wrapped by something that returns `false`.

## Wrapper models
Mods like Continuity wrap other mods' models instead of replacing them:

- `ForwardingBakedModel#getWrappedModel()`: the model one level down.
- `WrapperBakedModel`: interface for wrappers; unwrap in a loop to reach the real model.
- Wrappers can be nested several levels deep. Unwrap with a depth limit.

When a wrapper changes behaviour (render path, quads, flags), the wrapped model may break even though neither mod is buggy on its own.

## Debug tips
- Invisible item but block renders fine → suspect the item path (see table above).
- Test by removing the most recently added rendering mod first, then add mods back one by one.
- Read the wrapper's source or `javap -c` its methods to see what it returns and when.

## Case study: Domum Ornamentum + Continuity
See [domum-continuity-icon-fix](../domum-continuity-icon-fix). Continuity's emissive wrapper (NeoContinuity, or the original Continuity through Sinytra Connector) reports `isVanillaAdapter() == false`, so Domum Ornamentum item models go through `emitItemQuads()` and their `getRenderPasses` geometry is skipped. The fix restores the wrapped model's own answer for Domum models only.

Continuity only wraps models when a resource pack with emissive textures (`optifine/emissive.properties` + `*_e.png`) is active. To reproduce a bug like this, add such a pack first. The same Fabric renderer item path exists on Forge 1.20.1 with Forgified Fabric API, so the fix also applies there.
