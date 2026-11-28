# Testing

Three layers, cheapest first. The last word is always the in-game test.

## 1. Bytecode checks (`javap`)
After building, confirm the class file is what Mixin expects.

```
javap -v -p -cp build\classes dev.temim.mymod.mixin.SomeClassMixin
```
Check:
- `major version: 65` (Java 21).
- `RuntimeInvisibleAnnotations` holds `@Mixin` (with the right `targets`) and `@Pseudo`.
- `RuntimeVisibleAnnotations` on the handler holds `@Inject` with the expected `method`, `at`, `cancellable`, `require`.
- Handler is `private void`, takes `CallbackInfoReturnable` / `CallbackInfo`, name has the `modid$` prefix.

Then check the **target** really has that method with that descriptor:
```
javap -p -s -cp TargetMod.jar com.example.othermod.SomeClass
```
The descriptor in `method = "..."` must match exactly.

## 2. Mixin is applied
Add JVM arguments to the game (CurseForge app: Settings → Minecraft → Java Settings → additional arguments):

```
-Dmixin.debug.verbose=true -Dmixin.debug.export=true
```
- `verbose`: the log shows each mixin being applied to its target. Search `latest.log`/`debug.log` for the mixin class name.
- `export`: transformed classes are written to `.mixin.out/class/` in the game folder. Run `javap -c -p` on the exported target class and check your handler call is at the injection point.

Remove these arguments after testing (export slows startup).

Also test the **missing target** case: start the game without the target mod. It must reach the main menu with no crash and no Mixin error that stops loading.

## 3. In-game checklist
- [ ] Game starts, mod is listed in the Mods screen.
- [ ] The bug is gone (screenshot before/after).
- [ ] Things the patch should *not* change still look/behave the same.
- [ ] Without the target mod: game starts, no errors.
- [ ] No new warnings/errors from this mod in `latest.log`.

## Debugging order
1. Reproduce. Note what changed right before the problem started (new or updated mods first).
2. Toggle the suspect mod off/on to confirm.
3. Read the log: which renderer/loader/mod versions are really active.
4. Read the source or `javap -c` of the involved classes until the cause is proven.
5. Only then write the patch.
