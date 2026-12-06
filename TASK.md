# GOAL
Build a complete 2D Android cat-farm game (APK) with Russian UI: movement joystick + action button, Forest gathering, Farm growing, Kitchen cooking, Shop with NPC customers, daily tasks, local save, day/night, tutorial.

# BUILD PATH
Native Android Java (Canvas game view) → GitHub Actions → signed debug APK link.
No Unity (does not run on phone). Zero Gradle load on device.

# STEPS
- [x] Scaffold project + gradle + manifest + icon
- [x] GameState: inventory, coins, plots, recipes, tasks, save/load JSON
- [x] Art helpers: cartoon cat, trees, buildings, emoji items
- [x] GameView core: camera, world map, joystick, action button, movement
- [x] Forest nodes + gathering + respawn
- [x] Farm plots + seed picker + growth timers + harvest
- [x] Kitchen panel + recipes + cook slots + kitchen upgrades
- [x] Shop panel + NPC customers + selling + seed/recipe purchases
- [x] Daily tasks: 3 tasks, progress bars, rewards, midnight reset
- [x] Task/inventory panels, tutorial, HUD, toasts, floats, day/night
- [x] Verify Java carefully (manual review done: cross-refs, imports, layouts)
- [x] Fix workflow: install Gradle 8.7 via setup-gradle, contents:write for release
- [x] Push to GitHub (Kabanich113/murka-farm) + Actions green on run #1
- [x] Deliver release APK link + Russian instructions

# KEY DECISIONS
- Landscape orientation, native Canvas custom game loop (Choreographer).
- Single Activity + GameView; all UI drawn on Canvas with hit-region registry.
- SharedPreferences JSON save (coins, inventory, plots, tasks, cooks, unlock state).
- Locale: all game text Russian; app name "Мурка: Ферма".
- Package: com.zyvo.catfarm
- 6 recipes, 3 crops, 4 forest ingredients, 6 farm plots, max 3 customers.
- Daily reset at local midnight, tasks reward coins/seeds/rare ingredients.
- minSdk 24 (Android 7+), targetSdk 34, compileSdk 34.
- Build workflow: actions/setup-java 17 + gradle/actions/setup-gradle@v4 (gradle 8.7) + assembleDebug + artifact + release tag apk-<run>.
- UTF-8 enforced for Java compile (Russian strings).

# ECONOMY
Start 80 coins. Seeds: carrot 10, potato 14, tomato 18. Dishes 9–32 base.
Customers pay 1.25–1.75x base. Kitchen upgrades 150/350. Recipe unlocks 80/120/180/260.

# SCREEN ADAPT — POCO X6 Pro (2026-12-06)
Device: 1220x2712 px, 446 dpi, 6.67", Android 14 (landscape game).
- [x] res/values/dimens.xml (base) + values-sw360dp + values-sw411dp (main)
- [x] All UI text drawn via sp math (scaledDensity + fontScale), -20% via integer game_text_scale_percent=80
- [x] Fixed double-density text bug in fitText/wrapText/txt (panel text was dens²)
- [x] HUD/controls/panels/toasts read metrics from dimens; HUD overlap guard + hint width clamped by controls
- [x] configChanges covers orientation/screenSize/screenLayout/smallestScreenSize; supports-screens + compatible-screens (xxhdpi 480)
- [x] styles.xml (+ values-v28 cutout shortEdges) replaces themes.xml
- [ ] CI build green + HUD fit verified on 1220x2712 math

# NOW
Screen adaptation for POCO X6 Pro DONE: run #2 (234126f) green, release apk-2 (70,248 bytes). Next: user installs apk-2, checks HUD/text on 1220x2712 and reports. No graphics changed.
