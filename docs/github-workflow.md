# Repository workflow

## Layout
```
temim-mods/
├─ README.md          project table (name, game, what it does, download)
├─ LICENSE            MIT, covers every project unless stated otherwise
├─ docs/              shared technical notes (this folder)
└─ <project-name>/    one folder per project
   ├─ README.md
   ├─ images/
   └─ src/...
```
Only code and shareable technical notes go here. Built jars are published on CurseForge, not committed.

## Adding a new project
1. Create `<project-name>/` (lowercase, hyphens).
2. Add sources and resources (see [build.md](build.md) for the layout).
3. `README.md`: banner, one-line summary, before/after image, *The problem*, *The fix*, files table, building, tested-with versions, license.
4. Images in `<project-name>/images/` (`banner-1680.png`, `logo.png`, `before-after.png`).
5. Add a row to the root README table. Download column: "CurseForge (coming soon)" until the page is approved, then the link.

## Uploading through the GitHub website
- Web uploads are signed by GitHub and show as **Verified**.
- Dragging a whole selection can skip sub-folders. Drag folders separately and check the result.
- After uploading, clone the repo and compare files with the local copy:

```powershell
Get-ChildItem -Recurse -File <local-folder> | Get-FileHash -Algorithm MD5
Get-ChildItem -Recurse -File <cloned-folder> | Get-FileHash -Algorithm MD5
```

## Commits from the command line
Use the GitHub noreply address so commits link to the account without exposing a personal email (GitHub → Settings → Emails):

```
git config --global user.email "<id>+<username>@users.noreply.github.com"
```
