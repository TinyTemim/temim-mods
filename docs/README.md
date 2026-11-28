# Technical notes

Shared notes for the projects in this repository. Focus: Minecraft 1.21.1, NeoForge, Java 21.

| Note | What's inside |
|---|---|
| [neoforge-basics.md](neoforge-basics.md) | Mod metadata (`neoforge.mods.toml`), `lowcodefml`, dependencies, mappings, jar layout |
| [mixin-cheatsheet.md](mixin-cheatsheet.md) | Mixin patterns for safe compatibility patches into other mods |
| [rendering-notes.md](rendering-notes.md) | Item/block model rendering, Fabric Renderer API on NeoForge, wrapper models |
| [build.md](build.md) | Building a small mod with plain `javac` + `jar`, no Gradle |
| [testing.md](testing.md) | Bytecode checks with `javap`, Mixin debug output, in-game test checklist |
| [curseforge.md](curseforge.md) | Publishing on CurseForge: page, files, relations |
| [github-workflow.md](github-workflow.md) | Repository layout and adding a new project |

## Principles
1. **Prove the cause first.** Logs, the target jar's bytecode (`javap`) and source code. No patch based on a guess.
2. **Smallest fix.** One mixin beats a big change. Don't touch mods that aren't part of the problem.
3. **Never crash when the target is missing.** A patch for another mod must be a no-op when that mod isn't installed.
