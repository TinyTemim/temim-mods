# Publishing on CurseForge

## Before upload
- [ ] Built jar passes [testing.md](testing.md), tested in game.
- [ ] `version` in `neoforge.mods.toml` matches the file name and the release.
- [ ] Project README and images are ready.

## Project page
- **Summary:** one plain sentence: what it fixes, with which mods.
- **Description:** short, plain language. Problem → fix → compatibility. Technical details can link to the GitHub README.
- **Images in the description:** keep width under 850 px, or they get cut/scaled badly. Use a smaller copy of the banner there.
- **Gallery (Images tab):** banner, before/after screenshot, extra in-game shots.
- **Source:** link to this repository.
- **License:** MIT (same as the repository).
- **Allow 3rd party distribution:** on, so modpacks can include the mod.

## File upload
- Game version: 1.21.1. Loader: NeoForge. Environment: client for client-only rendering fixes.
- Release type: Release (Beta/Alpha only for unfinished work).
- Changelog: short list of changes.

## Relations
For a compatibility patch, add each target mod as **Optional Dependency**, not Required. The patch works (does nothing) without them, and CurseForge shows users which mods it is for.

## After upload
New projects and files go through review (status *Under Review*) before they're public. After approval, put the CurseForge link in the root README table.
