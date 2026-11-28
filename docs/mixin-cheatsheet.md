# Mixin cheatsheet

Patterns for small, safe patches into **other mods** on NeoForge 1.21.1.

## Safe patch into another mod
The target mod may be missing, renamed or a different version. The patch must never crash the game in those cases.

```java
@Pseudo
@Mixin(targets = "com.example.othermod.SomeClass", remap = false)
public abstract class SomeClassMixin {
    @Inject(method = "someMethod()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void mymod$someFix(CallbackInfoReturnable<Boolean> cir) {
        // ...
    }
}
```

| Piece | Why |
|---|---|
| `@Pseudo` | Target class may not exist at runtime. No error if it's missing. |
| `targets = "..."` (string) | No compile-time dependency on the target class. |
| `remap = false` | No refmap on Mojang-mapped NeoForge; also stops remap warnings for non-Minecraft targets. |
| `require = 0` | If the injection point isn't found, skip silently instead of failing. |
| `"required": false` in the config | A failing mixin in this config doesn't stop the game. |
| `"defaultRequire": 0` | Same as `require = 0` for every injector in the config. |

## Mixin config
```json
{
  "required": false,
  "minVersion": "0.8",
  "package": "dev.temim.mymod.mixin",
  "compatibilityLevel": "JAVA_21",
  "client": [
    "SomeClassMixin"
  ],
  "injectors": {
    "defaultRequire": 0
  }
}
```
- `client`: only applied on the physical client. Use for rendering patches. `mixins` = both sides, `server` = dedicated server only.
- Register it in `neoforge.mods.toml` under `[[mixins]]`.

## Method descriptors
Write the full descriptor in `method = "name(args)ret"` so the right overload is picked. Get it from the target jar:

```
javap -p -s -cp TargetMod.jar com.example.othermod.SomeClass
```
`-s` prints descriptors, for example `()Z` for `boolean isFoo()`.

## Handler rules
- Prefix handler names with the mod ID: `mymod$doThing`. Avoids clashes with other mixins on the same class.
- `@Inject` handlers return `void`. For non-void targets take `CallbackInfoReturnable<T>`, for void targets `CallbackInfo`.
- `cancellable = true` is needed to call `cir.setReturnValue(...)` or `ci.cancel()`.
- Only cancel for the cases you mean to fix. Let everything else fall through to the original code.

## Accessing `this`
Inside a mixin, `this` is the mixin class to the compiler. Cast through `Object` to reach the target's real type or interfaces:

```java
BakedModel wrapped = ((ForwardingBakedModel) (Object) this).getWrappedModel();
```
Casting to an interface or superclass the target really has is safe. Casting to the target class itself needs it on the compile classpath (or use an `@Shadow`/accessor instead).

## Delegate, don't hardcode
When overriding a return value, prefer asking the wrapped/original object over returning a constant:

```java
// fragile
cir.setReturnValue(true);
// better: answer as the wrapped model would
cir.setReturnValue(!(direct instanceof FabricBakedModel fabric) || fabric.isVanillaAdapter());
```
Constants break when the wrapped object legitimately needs the other answer.

## Narrow the scope
Patch only what's broken. Example: check the class name of the real (unwrapped) object and only act for the affected mod's package:

```java
if (inner != null && inner.getClass().getName().startsWith("com.example.affectedmod.")) { ... }
```
Unwrap nested wrappers with a depth limit to avoid endless loops.

## Annotation retention (when using stubs)
If you compile against hand-written stub annotations instead of the real sponge-mixin jar, their retention must match the real ones, or Mixin won't see them:

| Annotation | Retention |
|---|---|
| `@Mixin`, `@Pseudo` | `CLASS` |
| `@Inject`, `@At` | `RUNTIME` |

Easier: compile against the real sponge-mixin jar (see [build.md](build.md)).
