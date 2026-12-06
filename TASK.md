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

# ART STYLE — Little Kitty / Big City cartoon (2026-12-06)
Direction: soft rounded shapes, thick dark outlines (#3F2B1F), flat pastel fills
(warm yellow #F6C46F, cream #FFF3DA, soft green #7DBE63, soft red #EE8B7C),
subtle shading patches; UI panels rounded, soft shadow, no sharp corners.
Assets are XML-only (vector + shape), no PNG.
- [x] drawable/ic_cat.xml — big head, small body, expressive eyes, whiskers, tail
- [x] drawable/ic_ing_carrot.xml, ic_ing_mushroom.xml, ic_ing_berry.xml (48vp icons)
- [x] drawable/bg_btn_primary.xml — rounded gradient button w/ thick outline
- [ ] Wire cat vector into Art.cat call sites (world + tutorials)
- [ ] Replace ingredient emoji with the 3 icons in nodes/inventory/kitchen
- [ ] Restyle UI panels/pills/HUD with the cartoon palette + outline stroke
- [ ] Push + verify build green; show preview to owner

# NOW
Cartoon phase 1 done: 5 vector/shape assets written, pushed for aapt2 validation. Next: owner reviews XML, then wiring + palette restyle.
