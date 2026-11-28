# Building without Gradle

Small mods (a few mixins, no main class) can be built with plain `javac` and `jar` against the real jars the launcher already downloaded. No Gradle or ModDevGradle setup needed.

## What you need
- JDK 21 (`javac`, `jar`, `javap` on `PATH`)
- A launcher instance that has run NeoForge 21.1.x once, so its `libraries` folder is filled. For the CurseForge app that is `<CurseForge folder>\minecraft\Install\libraries`.

## Compile classpath
| Jar | Where | Why |
|---|---|---|
| `neoforge-21.1.x-universal.jar` | `libraries/net/neoforged/neoforge/<ver>/` | NeoForge API |
| `neoforge-21.1.x-client.jar` | same folder | Client-side patched classes |
| Minecraft client `...-srg.jar` | `libraries/net/minecraft/client/<ver>/` | Minecraft classes (already Mojang names) |
| `sponge-mixin-0.16.x+mixin.0.8.x.jar` | `libraries/net/fabricmc/sponge-mixin/<ver>/` | Mixin annotations and callback types |
| Target mod jar / its APIs | `mods` folder, or nested under `META-INF/jarjar/` of a mod | Types you cast to or call |

Example: `fabric-renderer-api-v1` is not a separate download; it is nested inside Sodium (and NeoContinuity). Copy it out of the mod jar's `META-INF/jarjar/` folder.

Only put on the classpath what the code actually references.

## Build (PowerShell)
```powershell
$lib = "<CurseForge folder>\minecraft\Install\libraries"
function Find-Jar($pattern) { (Get-ChildItem $lib -Recurse -Filter $pattern | Select-Object -First 1).FullName }

$cp = @(
  Find-Jar "neoforge-21.1.*-universal.jar"
  Find-Jar "neoforge-21.1.*-client.jar"
  Find-Jar "client-1.21.1-*-srg.jar"
  Find-Jar "sponge-mixin-*.jar"
  "dev-libs\fabric-renderer-api-v1-3.4.1.jar"
) -join ";"

Remove-Item build -Recurse -ErrorAction Ignore
javac --release 21 -proc:none -cp $cp -d build\classes (Get-ChildItem src\main\java -Recurse -Filter *.java).FullName

jar --create --file build\mymod-1.0.0.jar -C build\classes . -C src\main\resources .
```
- `--release 21`: class files for Java 21 (major version 65).
- `-proc:none`: no annotation processors (no refmap needed).
- Check that `Find-Jar` picked the version you expect; if several versions exist, give the path directly.

## Check the jar
```powershell
jar --list --file build\mymod-1.0.0.jar
```
Expect `META-INF/neoforge.mods.toml`, `pack.mcmeta`, the mixin config and the `.class` files under the right package. Then run the checks in [testing.md](testing.md).

## Project layout
```
<project>/
├─ src/main/java/dev/temim/<modid>/mixin/...
├─ src/main/resources/META-INF/neoforge.mods.toml
├─ src/main/resources/<modid>.mixins.json
├─ src/main/resources/pack.mcmeta
├─ images/            (README / CurseForge images)
└─ README.md
```
Build output (`build/`, `out/`, `*.class`) stays out of git (see `.gitignore`).
