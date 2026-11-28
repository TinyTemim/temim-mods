# NeoForge basics (1.21.1)

## Versions
| Thing | Value |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Java | 21 |
| FancyModLoader | 4.x (`loaderVersion = "[4,)"`) |
| Resource pack format | 34 (`pack.mcmeta`) |

## Mappings
NeoForge 1.21.1 runs on **Mojang mappings** at runtime. Class, method and field names in Minecraft are the official Mojang names.

- No refmap is needed for mixins.
- The Minecraft client jar under the launcher's `libraries` folder is named `...-srg.jar`, but its names are already Mojang names. Compile against it directly.

## Jar layout
```
mymod.jar
├─ META-INF/neoforge.mods.toml   mod metadata (required)
├─ pack.mcmeta                   resource pack metadata
├─ mymod.mixins.json             mixin config (if any)
├─ assets/... data/...           resources (if any)
└─ dev/temim/mymod/...           compiled classes
```
The file is `META-INF/neoforge.mods.toml` (the old name `mods.toml` is not read on 1.21.1).

## `lowcodefml`: mods without a main class
A mod that only ships mixins and/or resources doesn't need a `@Mod` class. Use:

```toml
modLoader = "lowcodefml"
loaderVersion = "[4,)"
license = "MIT"
```

Mixin configs listed under `[[mixins]]` still load with `lowcodefml`: the mod file parser reads them independently of the language loader.

## Minimal `neoforge.mods.toml`
```toml
modLoader = "lowcodefml"
loaderVersion = "[4,)"
license = "MIT"

[[mods]]
    modId = "mymod"
    version = "1.0.0"
    displayName = "My Mod"
    authors = "Temim"
    description = """One line about what it does."""

[[mixins]]
    config = "mymod.mixins.json"

[[dependencies.mymod]]
    modId = "neoforge"
    type = "required"
    versionRange = "[21.1.0,)"
    ordering = "NONE"
    side = "BOTH"

[[dependencies.mymod]]
    modId = "minecraft"
    type = "required"
    versionRange = "[1.21.1,1.22)"
    ordering = "NONE"
    side = "BOTH"
```

- `modId`: lowercase letters, digits, underscores. Must match everything that uses it (mixin handler prefixes, asset namespace).
- Dependency `type`: `required`, `optional`, `incompatible`, `discouraged`.
- `side`: `BOTH`, `CLIENT`, `SERVER`.

## Compatibility patches and dependencies
For a patch into another mod, **don't** declare the target mod as `required`. The patch should load fine without it and simply do nothing (see [mixin-cheatsheet.md](mixin-cheatsheet.md)). On CurseForge, list the target mods as *Optional* relations instead.

## Checking another mod's dependencies
Before recommending or patching a mod, open its jar (it's a zip) and read `META-INF/neoforge.mods.toml`. Every `[[dependencies.<modid>]]` block with `type = "required"` must be installed, or the game won't start. Fabric-ported mods often need extra layers (for example a connector and a Fabric API port), which only shows up here.

Nested libraries bundled inside a jar (jar-in-jar) are under `META-INF/jarjar/`.
