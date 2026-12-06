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
- [ ] Push to GitHub + watch Actions green
- [ ] Deliver release APK link + Russian instructions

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

# NOW
Local code complete and reviewed. Next: git init/commit, then push needs GitHub username + token (none saved on device yet), then watch the Actions build.
