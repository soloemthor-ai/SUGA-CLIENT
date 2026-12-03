# SUGA CLIENT 2.0.0 — Fabric, Minecraft 1.21.11 (Yarn mappings)

## 1. Setup
1. Open https://fabricmc.net/develop , choose 1.21.11, and copy the exact versions
   (loom, loader, fabric api, yarn) into `gradle.properties`.
2. Add the Gradle wrapper: run `gradle wrapper` once (or copy `gradlew`, `gradlew.bat`,
   `gradle/wrapper/` from the Fabric example mod).
3. `./gradlew runClient` to test, `./gradlew build` for the jar (build/libs).

## 2. Assets (src/main/resources/assets/suga_client/textures/gui/)
| File | Spec |
|---|---|
| background.png | 1920x1080, SCENERY ONLY (no logo, buttons or text) |
| background.png.mcmeta | `{"texture":{"blur":true}}` for smooth scaling |
| logo.png | transparent PNG, S emblem + "SUGA CLIENT" text. Edit LOGO_W/LOGO_H in SugaUi.java to match |
| icons/*.png | 64x64, WHITE on transparent: singleplayer, multiplayer, cosmetics, gallery, mods, store, shirt, gear, window, close, telegram |

Missing images are skipped gracefully (no pink/black squares).
Do NOT reuse the mockup screenshot as background: it has buttons baked in.

## 3. Config (config/suga-client.json, created on first launch)
```json
{ "useSugaUi": true, "telegramUrl": "" }
```
Telegram button appears only when telegramUrl is filled. There is no Discord button.

## 4. Real skin head (optional)
The account chip draws a letter avatar so it compiles on every 1.21.x build.
To draw the real head, replace the avatar block in `drawAccountChip` with
PlayerSkinDrawer.draw(c, <SkinTextures of the session profile>, ax, ay, av)
(get the SkinTextures from client.getSkinProvider() for your exact 1.21.11 build).

## 5. If something does not compile
GUI APIs changed a lot in 1.21.6–1.21.11. The most likely spots, in order:
- `Click` (mouseClicked signature) in SugaTitleScreen / SugaPlaceholderScreen
- `DrawContext.drawTexture(...)` overload with color in SugaUi
- `ConfirmLinkScreen.open(Screen, String)`
- `client.getSession().getAccountType()`
Check them against https://maven.fabricmc.net/docs/yarn-1.21.11+build.4/


## SUGA CLIENT 2.0.0 asset integration status

- `textures/gui/background.png`: supplied Moonlit Angkor Wat scene, cropped to 1920x1080.
- `textures/gui/logo.png`: supplied original logo source copied without redraw.
- `textures/gui/icons/*.png`: UI icon assets, including the S emblem app icon.
- `config/suga-client.json`: persists SUGA UI preference and optional Telegram URL.

Note: the supplied logo WebP has the checkerboard pattern baked into the pixels (RGB image, no alpha channel). The original is preserved; a truly transparent wordmark still needs a clean transparent source or manual pixel-level matte work before final release.
