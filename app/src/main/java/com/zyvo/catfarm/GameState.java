package com.zyvo.catfarm;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;

/**
 * Весь прогресс игры: монеты, инвентарь, грядки, рецепты, задания.
 * Сохраняется в SharedPreferences одним JSON.
 */
public class GameState {

    public static final String PREFS = "murka_farm_save";
    public static final String KEY = "save_v1";

    // ---------- Предметы ----------
    public static class ItemDef {
        public final String id;
        public final String name;
        public final String emoji;
        public final String kind; // ing, dish, seed

        ItemDef(String id, String name, String emoji, String kind) {
            this.id = id;
            this.name = name;
            this.emoji = emoji;
            this.kind = kind;
        }
    }

    public static final LinkedHashMap<String, ItemDef> ITEMS = new LinkedHashMap<>();
    public static final List<String> INGREDIENTS = new ArrayList<>();
    public static final List<String> DISHES = new ArrayList<>();
    public static final List<String> SEEDS = new ArrayList<>();

    // ---------- Культуры ----------
    public static class CropDef {
        public final String id;
        public final String seedId;
        public final String name;
        public final String emoji;
        public final int growSeconds;
        public final int seedPrice;

        CropDef(String id, String seedId, String name, String emoji, int growSeconds, int seedPrice) {
            this.id = id;
            this.seedId = seedId;
            this.name = name;
            this.emoji = emoji;
            this.growSeconds = growSeconds;
            this.seedPrice = seedPrice;
        }
    }

    public static final LinkedHashMap<String, CropDef> CROPS = new LinkedHashMap<>();

    // ---------- Рецепты ----------
    public static class Recipe {
        public final String id;
        public final String name;
        public final String emoji;
        public final int cookSeconds;
        public final int price;
        public final int unlockCost;
        public final LinkedHashMap<String, Integer> needs = new LinkedHashMap<>();

        Recipe(String id, String name, String emoji, int cookSeconds, int price, int unlockCost) {
            this.id = id;
            this.name = name;
            this.emoji = emoji;
            this.cookSeconds = cookSeconds;
            this.price = price;
            this.unlockCost = unlockCost;
        }

        Recipe need(String item, int amount) {
            needs.put(item, amount);
            return this;
        }
    }

    public static final LinkedHashMap<String, Recipe> RECIPES = new LinkedHashMap<>();

    static {
        addItem("mushroom", "Гриб", "\uD83C\uDF44", "ing");
        addItem("berry", "Ягода", "\uD83C\uDF53", "ing");
        addItem("herb", "Травка", "\uD83C\uDF3F", "ing");
        addItem("fish", "Рыба", "\uD83D\uDC1F", "ing");
        addItem("carrot", "Морковь", "\uD83E\uDD55", "ing");
        addItem("potato", "Картофель", "\uD83E\uDD54", "ing");
        addItem("tomato", "Помидор", "\uD83C\uDF45", "ing");

        addItem("soup_fish", "Уха", "\uD83C\uDF72", "dish");
        addItem("tea_herb", "Травяной чай", "\uD83C\uDF75", "dish");
        addItem("pie_berry", "Ягодный пирог", "\uD83C\uDF70", "dish");
        addItem("soup_mushroom", "Грибной суп", "\uD83C\uDF5C", "dish");
        addItem("stew_veg", "Овощное рагу", "\uD83E\uDD57", "dish");
        addItem("pie_fish", "Рыбные котлеты", "\uD83C\uDF58", "dish");

        addItem("seed_carrot", "Семена моркови", "\uD83C\uDF31", "seed");
        addItem("seed_potato", "Семена картофеля", "\uD83C\uDF31", "seed");
        addItem("seed_tomato", "Семена помидора", "\uD83C\uDF31", "seed");

        CROPS.put("carrot", new CropDef("carrot", "seed_carrot", "Морковь", "\uD83E\uDD55", 45, 10));
        CROPS.put("potato", new CropDef("potato", "seed_potato", "Картофель", "\uD83E\uDD54", 60, 14));
        CROPS.put("tomato", new CropDef("tomato", "seed_tomato", "Помидор", "\uD83C\uDF45", 80, 18));

        RECIPES.put("soup_fish", new Recipe("soup_fish", "Уха", "\uD83C\uDF72", 8, 16, 0)
                .need("fish", 2).need("herb", 1));
        RECIPES.put("tea_herb", new Recipe("tea_herb", "Травяной чай", "\uD83C\uDF75", 5, 9, 0)
                .need("herb", 2).need("mushroom", 1));
        RECIPES.put("pie_berry", new Recipe("pie_berry", "Ягодный пирог", "\uD83C\uDF70", 10, 24, 80)
                .need("berry", 3).need("carrot", 1));
        RECIPES.put("soup_mushroom", new Recipe("soup_mushroom", "Грибной суп", "\uD83C\uDF5C", 9, 18, 120)
                .need("mushroom", 3).need("potato", 1));
        RECIPES.put("stew_veg", new Recipe("stew_veg", "Овощное рагу", "\uD83E\uDD57", 12, 28, 180)
                .need("carrot", 1).need("potato", 1).need("tomato", 1));
        RECIPES.put("pie_fish", new Recipe("pie_fish", "Рыбные котлеты", "\uD83C\uDF58", 14, 34, 260)
                .need("fish", 2).need("potato", 2));
    }

    private static void addItem(String id, String name, String emoji, String kind) {
        ITEMS.put(id, new ItemDef(id, name, emoji, kind));
        if ("ing".equals(kind)) INGREDIENTS.add(id);
        else if ("dish".equals(kind)) DISHES.add(id);
        else SEEDS.add(id);
    }

    // ---------- Данные ----------
    public static class Plot {
        public String crop; // null = пусто
        public long plantedAt;

        public boolean isEmpty() { return crop == null; }

        public boolean isReady(long now) {
            if (crop == null) return false;
            CropDef c = CROPS.get(crop);
            if (c == null) return false;
            return now >= plantedAt + c.growSeconds * 1000L;
        }

        public float progress(long now) {
            if (crop == null) return 0f;
            CropDef c = CROPS.get(crop);
            if (c == null) return 0f;
            float p = (now - plantedAt) / (c.growSeconds * 1000f);
            if (p < 0f) p = 0f;
            if (p > 1f) p = 1f;
            return p;
        }

        public int secondsLeft(long now) {
            if (crop == null) return 0;
            CropDef c = CROPS.get(crop);
            if (c == null) return 0;
            long left = plantedAt + c.growSeconds * 1000L - now;
            if (left < 0) left = 0;
            return (int) ((left + 999) / 1000);
        }
    }

    public static class CookSlot {
        public String recipeId;
        public long endAt;
    }

    public static class DailyTask {
        public String counterKey;
        public String title;
        public int target;
        public String rewardType; // "coins" или id предмета
        public int rewardAmount;
        public String rewardLabel;
        public boolean claimed;
    }

    public int coins = 80;
    public int dayNumber = 1;
    public long dayIndex;
    public boolean tutorialSeen = false;
    public int kitchenLevel = 1;

    public final HashMap<String, Integer> inventory = new HashMap<>();
    public final ArrayList<Plot> plots = new ArrayList<>();
    public final HashSet<String> unlocked = new HashSet<>();
    public final HashMap<String, Integer> counters = new HashMap<>();
    public final ArrayList<DailyTask> tasks = new ArrayList<>();
    public final ArrayList<CookSlot> cooks = new ArrayList<>();

    public final Context context;

    public GameState(Context context) {
        this.context = context.getApplicationContext();
        for (int i = 0; i < 6; i++) plots.add(new Plot());
        unlocked.add("soup_fish");
        unlocked.add("tea_herb");
        inventory.put("seed_carrot", 2);
        inventory.put("seed_potato", 1);
        inventory.put("seed_tomato", 1);
        dayIndex = currentDayIndex();
        generateTasks();
    }

    // ---------- Загрузка / сохранение ----------
    public static GameState load(Context context) {
        GameState s = new GameState(context);
        SharedPreferences sp = s.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY, null);
        if (raw != null) {
            try {
                s.fromJson(new JSONObject(raw));
            } catch (Exception ignored) {
                // битое сохранение — начинаем заново
            }
        }
        s.checkDailyReset();
        return s;
    }

    public void save() {
        try {
            SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            sp.edit().putString(KEY, toJson().toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("coins", coins);
            o.put("day", dayNumber);
            o.put("dayIndex", dayIndex);
            o.put("tutorial", tutorialSeen);
            o.put("kitchen", kitchenLevel);

            JSONObject inv = new JSONObject();
            for (String k : inventory.keySet()) {
                int v = inventory.get(k) == null ? 0 : inventory.get(k);
                inv.put(k, v);
            }
            o.put("inv", inv);

            JSONArray plotsArr = new JSONArray();
            for (Plot p : plots) {
                JSONObject po = new JSONObject();
                if (p.crop == null) po.put("crop", JSONObject.NULL);
                else po.put("crop", p.crop);
                po.put("at", p.plantedAt);
                plotsArr.put(po);
            }
            o.put("plots", plotsArr);

            JSONArray unl = new JSONArray();
            for (String r : unlocked) unl.put(r);
            o.put("unlocked", unl);

            JSONObject cnt = new JSONObject();
            for (String k : counters.keySet()) {
                int v = counters.get(k) == null ? 0 : counters.get(k);
                cnt.put(k, v);
            }
            o.put("counters", cnt);

            JSONArray taskArr = new JSONArray();
            for (DailyTask t : tasks) {
                JSONObject to = new JSONObject();
                to.put("key", t.counterKey);
                to.put("title", t.title);
                to.put("target", t.target);
                to.put("rt", t.rewardType);
                to.put("ra", t.rewardAmount);
                to.put("rl", t.rewardLabel);
                to.put("claimed", t.claimed);
                taskArr.put(to);
            }
            o.put("tasks", taskArr);

            JSONArray cookArr = new JSONArray();
            for (CookSlot c : cooks) {
                JSONObject co = new JSONObject();
                co.put("r", c.recipeId);
                co.put("end", c.endAt);
                cookArr.put(co);
            }
            o.put("cooks", cookArr);
        } catch (Exception ignored) {
        }
        return o;
    }

    private void fromJson(JSONObject o) {
        coins = o.optInt("coins", 80);
        dayNumber = Math.max(1, o.optInt("day", 1));
        dayIndex = o.optLong("dayIndex", currentDayIndex());
        tutorialSeen = o.optBoolean("tutorial", false);
        kitchenLevel = Math.max(1, Math.min(3, o.optInt("kitchen", 1)));

        inventory.clear();
        JSONObject inv = o.optJSONObject("inv");
        if (inv != null) {
            for (java.util.Iterator<String> it = inv.keys(); it.hasNext(); ) {
                String k = it.next();
                inventory.put(k, inv.optInt(k, 0));
            }
        }

        JSONArray plotsArr = o.optJSONArray("plots");
        if (plotsArr != null && plotsArr.length() > 0) {
            plots.clear();
            for (int i = 0; i < 6; i++) plots.add(new Plot());
            for (int i = 0; i < plotsArr.length() && i < 6; i++) {
                JSONObject po = plotsArr.optJSONObject(i);
                if (po == null) continue;
                Plot p = plots.get(i);
                p.crop = po.isNull("crop") ? null : po.optString("crop", null);
                p.plantedAt = po.optLong("at", 0);
                if (p.crop != null && !CROPS.containsKey(p.crop)) p.crop = null;
            }
        }

        unlocked.clear();
        JSONArray unl = o.optJSONArray("unlocked");
        if (unl != null) {
            for (int i = 0; i < unl.length(); i++) {
                String r = unl.optString(i, null);
                if (r != null && RECIPES.containsKey(r)) unlocked.add(r);
            }
        }
        unlocked.add("soup_fish");
        unlocked.add("tea_herb");

        counters.clear();
        JSONObject cnt = o.optJSONObject("counters");
        if (cnt != null) {
            for (java.util.Iterator<String> it = cnt.keys(); it.hasNext(); ) {
                String k = it.next();
                counters.put(k, cnt.optInt(k, 0));
            }
        }

        tasks.clear();
        JSONArray taskArr = o.optJSONArray("tasks");
        if (taskArr != null) {
            for (int i = 0; i < taskArr.length(); i++) {
                JSONObject to = taskArr.optJSONObject(i);
                if (to == null) continue;
                DailyTask t = new DailyTask();
                t.counterKey = to.optString("key", "serve");
                t.title = to.optString("title", "Задание");
                t.target = Math.max(1, to.optInt("target", 1));
                t.rewardType = to.optString("rt", "coins");
                t.rewardAmount = Math.max(1, to.optInt("ra", 40));
                t.rewardLabel = to.optString("rl", "40");
                t.claimed = to.optBoolean("claimed", false);
                tasks.add(t);
            }
        }

        cooks.clear();
        JSONArray cookArr = o.optJSONArray("cooks");
        if (cookArr != null) {
            for (int i = 0; i < cookArr.length(); i++) {
                JSONObject co = cookArr.optJSONObject(i);
                if (co == null) continue;
                CookSlot c = new CookSlot();
                c.recipeId = co.optString("r", null);
                c.endAt = co.optLong("end", 0);
                if (c.recipeId != null && RECIPES.containsKey(c.recipeId)) cooks.add(c);
            }
        }
    }

    // ---------- Ежедневные задания ----------
    public static long currentDayIndex() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) * 1000L + c.get(Calendar.DAY_OF_YEAR);
    }

    public static long nextMidnight() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis() + 24L * 60L * 60L * 1000L;
    }

    public static String timeUntilNewTasks() {
        long diff = nextMidnight() - System.currentTimeMillis();
        if (diff < 0) diff = 0;
        long totalMinutes = diff / 60000L;
        long h = totalMinutes / 60;
        long m = totalMinutes % 60;
        if (h <= 0 && m <= 0) return "меньше минуты";
        if (h <= 0) return m + " мин";
        return h + " ч " + m + " мин";
    }

    public void checkDailyReset() {
        long today = currentDayIndex();
        if (dayIndex == 0) {
            dayIndex = today;
            generateTasks();
            return;
        }
        if (today != dayIndex) {
            dayNumber++;
            dayIndex = today;
            counters.clear();
            generateTasks();
            save();
        }
    }

    private DailyTask makeTask(Random rnd, String key, String title, int min, int max, int rewardRoll) {
        DailyTask t = new DailyTask();
        t.counterKey = key;
        t.title = title;
        t.target = min + rnd.nextInt(Math.max(1, max - min + 1));
        if (rewardRoll < 5) {
            t.rewardType = "coins";
            t.rewardAmount = 50 + rnd.nextInt(41);
            t.rewardLabel = "\uD83E\uDE99 " + t.rewardAmount;
        } else if (rewardRoll < 8) {
            String[] cropIds = {"carrot", "potato", "tomato"};
            CropDef c = CROPS.get(cropIds[rnd.nextInt(cropIds.length)]);
            t.rewardType = c.seedId;
            t.rewardAmount = 2;
            t.rewardLabel = "\uD83C\uDF31 " + c.name + " \u00D72";
        } else {
            if (rnd.nextBoolean()) {
                t.rewardType = "fish";
                t.rewardAmount = 2;
                t.rewardLabel = "\uD83D\uDC1F Рыба \u00D72";
            } else {
                t.rewardType = "mushroom";
                t.rewardAmount = 3;
                t.rewardLabel = "\uD83C\uDF44 Грибы \u00D73";
            }
        }
        return t;
    }

    public void generateTasks() {
        tasks.clear();
        Random rnd = new Random(dayIndex * 7919L + 1234L);

        // 1 — сбор в лесу
        ArrayList<DailyTask> gather = new ArrayList<>();
        gather.add(makeTask(rnd, "gather_mushroom", "Набери грибов", 6, 10, rnd.nextInt(10)));
        gather.add(makeTask(rnd, "gather_berry", "Набери ягод", 6, 10, rnd.nextInt(10)));
        gather.add(makeTask(rnd, "gather_herb", "Собери травку", 5, 8, rnd.nextInt(10)));
        gather.add(makeTask(rnd, "gather_fish", "Налови рыбы", 3, 5, rnd.nextInt(10)));

        // 2 — ферма
        ArrayList<DailyTask> farm = new ArrayList<>();
        farm.add(makeTask(rnd, "harvest_carrot", "Собери морковь", 3, 5, rnd.nextInt(10)));
        farm.add(makeTask(rnd, "harvest_potato", "Собери картофель", 3, 5, rnd.nextInt(10)));
        farm.add(makeTask(rnd, "harvest_tomato", "Собери помидоры", 2, 4, rnd.nextInt(10)));

        // 3 — кухня / магазин
        ArrayList<DailyTask> kitchen = new ArrayList<>();
        ArrayList<String> unlockedList = new ArrayList<>(unlocked);
        for (String rid : unlockedList) {
            Recipe r = RECIPES.get(rid);
            if (r != null) {
                kitchen.add(makeTask(rnd, "cook_" + rid, "Приготовь: " + r.name, 2, 3, rnd.nextInt(10)));
            }
        }
        kitchen.add(makeTask(rnd, "serve", "Обслужи гостей", 2, 3, rnd.nextInt(10)));

        tasks.add(gather.get(rnd.nextInt(gather.size())));
        tasks.add(farm.get(rnd.nextInt(farm.size())));
        tasks.add(kitchen.get(rnd.nextInt(kitchen.size())));
    }

    public int taskProgress(DailyTask t) {
        int c = counter(t.counterKey);
        return Math.min(c, t.target);
    }

    public boolean canClaim(DailyTask t) {
        return !t.claimed && counter(t.counterKey) >= t.target;
    }

    public boolean claimTask(int index) {
        if (index < 0 || index >= tasks.size()) return false;
        DailyTask t = tasks.get(index);
        if (!canClaim(t)) return false;
        t.claimed = true;
        if ("coins".equals(t.rewardType)) {
            coins += t.rewardAmount;
        } else {
            add(t.rewardType, t.rewardAmount);
        }
        save();
        return true;
    }

    // ---------- Инвентарь ----------
    public int count(String id) {
        Integer n = inventory.get(id);
        return n == null ? 0 : n;
    }

    public void add(String id, int amount) {
        int v = count(id) + amount;
        if (v < 0) v = 0;
        inventory.put(id, v);
    }

    public boolean take(String id, int amount) {
        if (count(id) < amount) return false;
        add(id, -amount);
        return true;
    }

    public void bump(String key, int amount) {
        counters.put(key, counter(key) + amount);
    }

    public int counter(String key) {
        Integer v = counters.get(key);
        return v == null ? 0 : v;
    }

    public boolean hasIngredients(Recipe r) {
        for (String k : r.needs.keySet()) {
            int need = r.needs.get(k) == null ? 0 : r.needs.get(k);
            if (count(k) < need) return false;
        }
        return true;
    }

    public void consumeIngredients(Recipe r) {
        for (String k : r.needs.keySet()) {
            int need = r.needs.get(k) == null ? 0 : r.needs.get(k);
            take(k, need);
        }
    }

    public boolean unlockRecipe(String id) {
        Recipe r = RECIPES.get(id);
        if (r == null || unlocked.contains(id)) return false;
        if (coins < r.unlockCost) return false;
        coins -= r.unlockCost;
        unlocked.add(id);
        save();
        return true;
    }

    public int maxCooks() {
        return kitchenLevel;
    }

    public int kitchenUpgradeCost() {
        if (kitchenLevel == 1) return 150;
        if (kitchenLevel == 2) return 350;
        return 0;
    }

    public boolean upgradeKitchen() {
        int cost = kitchenUpgradeCost();
        if (cost <= 0 || coins < cost) return false;
        coins -= cost;
        kitchenLevel++;
        save();
        return true;
    }

    public boolean buySeed(String seedId) {
        CropDef crop = null;
        for (CropDef c : CROPS.values()) {
            if (c.seedId.equals(seedId)) crop = c;
        }
        if (crop == null) return false;
        if (coins < crop.seedPrice) return false;
        coins -= crop.seedPrice;
        add(seedId, 1);
        save();
        return true;
    }

    public boolean plant(int plotIndex, String cropId) {
        if (plotIndex < 0 || plotIndex >= plots.size()) return false;
        CropDef crop = CROPS.get(cropId);
        if (crop == null) return false;
        Plot p = plots.get(plotIndex);
        if (!p.isEmpty()) return false;
        if (!take(crop.seedId, 1)) return false;
        p.crop = cropId;
        p.plantedAt = System.currentTimeMillis();
        save();
        return true;
    }

    /**
     * Собирает готовые блюда с плиты. Возвращает id приготовленных рецептов.
     */
    public ArrayList<String> collectFinishedCooks(long now) {
        ArrayList<String> done = new ArrayList<>();
        for (int i = cooks.size() - 1; i >= 0; i--) {
            CookSlot c = cooks.get(i);
            if (now >= c.endAt) {
                Recipe r = RECIPES.get(c.recipeId);
                cooks.remove(i);
                if (r != null) {
                    add(r.id, 1);
                    bump("cook_" + r.id, 1);
                    done.add(r.id);
                }
            }
        }
        if (!done.isEmpty()) save();
        return done;
    }

    public String inventoryLine(Recipe r) {
        StringBuilder sb = new StringBuilder();
        for (String k : r.needs.keySet()) {
            if (sb.length() > 0) sb.append("  ");
            int need = r.needs.get(k) == null ? 0 : r.needs.get(k);
            ItemDef def = ITEMS.get(k);
            String emoji = def == null ? "?" : def.emoji;
            sb.append(emoji).append(" ").append(count(k)).append("/").append(need);
        }
        return sb.toString();
    }
}
