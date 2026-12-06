package com.zyvo.catfarm;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.ArrayList;

/** Все всплывающие экраны игры. */
public class Panels {

    // =====================================================================
    //  ИНВЕНТАРЬ
    // =====================================================================

    static void drawInventory(GameView g, Canvas c) {
        g.beginPanel(c, "Инвентарь", "Монеты: " + g.state.coins + "  ·  День " + g.state.dayNumber);
        float l = g.contentLeft();
        float r = g.contentRight();
        float top = g.contentTop();
        float bottom = g.contentBottom();

        float legendY = top + g.dp(10);
        float lx = l;
        lx = legend(g, c, lx, legendY, 0xFFDFF0D5, "Ингредиенты");
        lx = legend(g, c, lx + g.dp(18), legendY, 0xFFFFE8CE, "Блюда");
        legend(g, c, lx + g.dp(18), legendY, 0xFFF0E2C8, "Семена");

        float gap = g.dp(7);
        int cols = 8;
        float gridTop = top + g.dp(24);
        float tileW = (r - l - gap * (cols - 1)) / cols;
        float tileH = (bottom - gridTop - gap) / 2f;
        if (tileH > g.dp(130)) tileH = g.dp(130);

        ArrayList<String> all = new ArrayList<>();
        all.addAll(GameState.INGREDIENTS);
        all.addAll(GameState.DISHES);
        all.addAll(GameState.SEEDS);

        for (int i = 0; i < all.size() && i < cols * 2; i++) {
            String id = all.get(i);
            GameState.ItemDef def = GameState.ITEMS.get(id);
            if (def == null) continue;
            int col = i % cols;
            int row = i / cols;
            float x = l + col * (tileW + gap);
            float y = gridTop + row * (tileH + gap);
            int count = g.state.count(id);

            int bg;
            if ("ing".equals(def.kind)) bg = 0xFFFFE9F2;
            else if ("dish".equals(def.kind)) bg = 0xFFFFF3E2;
            else bg = 0xFFF2EAD7;
            if ("ing".equals(def.kind)) bg = 0xFFEDF7E6;

            Art.roundRect(c, g.ui, x, y + g.dp(2), x + tileW, y + tileH + g.dp(2),
                    g.dp(14), 0x22000000);
            Art.roundRect(c, g.ui, x, y, x + tileW, y + tileH, g.dp(14), bg);

            int emojiSize = (int) Math.min(g.dp(30), tileH * 0.42f);
            Art.emoji(c, g.tp, def.emoji, x + tileW / 2f, y + tileH * 0.36f, emojiSize);

            float nameY = y + tileH - g.dp(10);
            g.fitText(c, shortName(def), x + tileW / 2f, nameY, tileW - g.dp(8),
                    g.dp(9.5f), count > 0 ? GameView.COL_TEXT : 0xFFB3A795,
                    Paint.Align.CENTER, count > 0);

            if (count > 0) {
                float bx = x + tileW - g.dp(8);
                float by = y + g.dp(10);
                Art.circle(c, g.ui, bx, by, g.dp(10), GameView.COL_BROWN);
                g.txt(c, String.valueOf(count), bx, by + g.dp(3.8f),
                        g.dp(10), 0xFFFFF3DA, Paint.Align.CENTER, true);
            } else {
                Art.circle(c, g.ui, x + tileW - g.dp(8), y + g.dp(10), g.dp(9), 0x22907B64);
            }
        }

        float noteY = Math.min(bottom - g.dp(2), gridTop + 2 * (tileH + gap) + g.dp(16));
        if (noteY < bottom) {
            g.fitText(c, "Собери продукты в лесу и на ферме, готовь на кухне и продавай гостям.",
                    (l + r) / 2f, noteY, r - l, g.dp(10.5f), GameView.COL_TEXT_SOFT,
                    Paint.Align.CENTER, false);
        }
    }

    static String shortName(GameState.ItemDef def) {
        if ("seed_carrot".equals(def.id)) return "Семена морк.";
        if ("seed_potato".equals(def.id)) return "Семена карт.";
        if ("seed_tomato".equals(def.id)) return "Семена томата";
        return def.name;
    }

    static float legend(GameView g, Canvas c, float x, float y, int color, String label) {
        Art.circle(c, g.ui, x + g.dp(4), y - g.dp(4), g.dp(4), color);
        g.txt(c, label, x + g.dp(12), y, g.dp(11), GameView.COL_TEXT_SOFT,
                Paint.Align.LEFT, false);
        g.tp.setTextSize(g.textPx(g.dp(11)));
        return x + g.dp(12) + g.tp.measureText(label) * 1.05f;
    }

    // =====================================================================
    //  ЗАДАНИЯ
    // =====================================================================

    static void drawTasks(GameView g, Canvas c) {
        g.beginPanel(c, "Задания", "До обновления: " + GameState.timeUntilNewTasks());
        float l = g.contentLeft();
        float r = g.contentRight();
        float top = g.contentTop();
        float bottom = g.contentBottom();
        float gap = g.dp(10);
        float footer = g.dp(22);

        float cardW = (r - l - gap * 2) / 3f;
        float cardH = bottom - top - footer - g.dp(4);
        if (cardH > g.dp(230)) cardH = g.dp(230);

        for (int i = 0; i < 3; i++) {
            float x = l + i * (cardW + gap);
            float y = top + g.dp(2);
            drawTaskCard(g, c, i, x, y, x + cardW, y + cardH);
        }

        String note = "Новые задания появятся через " + GameState.timeUntilNewTasks();
        g.fitText(c, note, (l + r) / 2f, bottom - g.dp(4), r - l, g.dp(10.5f),
                GameView.COL_TEXT_SOFT, Paint.Align.CENTER, false);
    }

    static void drawTaskCard(GameView g, Canvas c, int index, float l, float t, float r, float b) {
        Art.roundRect(c, g.ui, l, t + g.dp(2), r, b + g.dp(3), g.dp(16), 0x22000000);
        Art.roundRect(c, g.ui, l, t, r, b, g.dp(16), 0xFFFFFCF4);

        GameState.DailyTask task = index < g.state.tasks.size() ? g.state.tasks.get(index) : null;
        if (task == null) {
            g.fitText(c, "—", (l + r) / 2f, (t + b) / 2f, r - l, g.dp(20),
                    0xFFB8A892, Paint.Align.CENTER, true);
            return;
        }

        String icon = taskIcon(task.counterKey);
        float iconCx = l + g.dp(30);
        float iconCy = t + g.dp(36);
        Art.circle(c, g.ui, iconCx, iconCy, g.dp(18), 0xFFFFE9C9);
        Art.emoji(c, g.tp, icon, iconCx, iconCy, g.dp(21));

        g.wrapText(c, task.title, l + g.dp(54), t + g.dp(24),
                r - l - g.dp(66), g.dp(13), GameView.COL_TEXT, true, 2);

        float prog = g.state.taskProgress(task);
        float pct = task.target <= 0 ? 0 : prog / (float) task.target;

        float btnTop = b - g.dp(44);
        float btnBottom = b - g.dp(10);
        float barTop = btnTop - g.dp(30);
        float barH = g.dp(9);

        g.fitText(c, "Прогресс", l + g.dp(14), barTop - g.dp(7), r - l - g.dp(70),
                g.dp(10), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);
        g.fitText(c, (int) prog + " / " + task.target, r - g.dp(14), barTop - g.dp(7),
                r - l - g.dp(30), g.dp(11), GameView.COL_TEXT, Paint.Align.RIGHT, true);
        g.uiBar(c, l + g.dp(14), barTop, r - g.dp(14), barH, pct,
                0xFFEDE3D2, task.claimed ? GameView.COL_GOLD : GameView.COL_GREEN);

        float rewY = btnTop - g.dp(13);
        g.fitText(c, "Награда: " + task.rewardLabel, l + g.dp(14), rewY,
                r - l - g.dp(28), g.dp(10.5f), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);

        String btnText;
        int bg;
        int fg;
        if (task.claimed) {
            btnText = "Получено";
            bg = 0xFFEFE7D8;
            fg = 0xFFA7967F;
        } else if (g.state.canClaim(task)) {
            btnText = "Забрать!";
            bg = GameView.COL_GREEN;
            fg = 0xFFFFFFFF;
        } else {
            btnText = "В процессе";
            bg = 0xFFEFE7D8;
            fg = 0xFFA7967F;
        }
        g.btn(c, btnText, l + g.dp(12), btnTop, r - g.dp(12), btnBottom,
                bg, fg, "claim", index);

        if (task.claimed) {
            Art.circle(c, g.ui, r - g.dp(16), t + g.dp(16), g.dp(10), GameView.COL_GREEN);
            Art.stroke(g.ui, 0xFFFFFFFF, g.dp(2));
            c.drawLine(r - g.dp(21), t + g.dp(16), r - g.dp(17), t + g.dp(20), g.ui);
            c.drawLine(r - g.dp(17), t + g.dp(20), r - g.dp(11), t + g.dp(11), g.ui);
        }
    }

    static String taskIcon(String key) {
        if (key == null) return "\uD83D\uDCCB";
        if (key.startsWith("gather_mushroom")) return "\uD83C\uDF44";
        if (key.startsWith("gather_berry")) return "\uD83C\uDF53";
        if (key.startsWith("gather_herb")) return "\uD83C\uDF3F";
        if (key.startsWith("gather_fish")) return "\uD83D\uDC1F";
        if (key.startsWith("harvest_carrot")) return "\uD83E\uDD55";
        if (key.startsWith("harvest_potato")) return "\uD83E\uDD54";
        if (key.startsWith("harvest_tomato")) return "\uD83C\uDF45";
        if (key.startsWith("cook_")) return "\uD83C\uDF72";
        if (key.equals("serve")) return "\uD83D\uDC3E";
        return "\uD83D\uDCCB";
    }

    // =====================================================================
    //  КУХНЯ
    // =====================================================================

    static void drawCooking(GameView g, Canvas c) {
        GameState st = g.state;
        g.beginPanel(c, "Кухня", "Уровень " + st.kitchenLevel + " · Плиты: "
                + st.cooks.size() + "/" + st.maxCooks());

        float l = g.contentLeft();
        float r = g.contentRight();
        float top = g.contentTop();
        float bottom = g.contentBottom();
        float gap = g.dp(9);
        long now = System.currentTimeMillis();

        int max = st.maxCooks();
        float slotsH = g.dp(38);
        float slotW = (r - l - gap * (max - 1)) / max;
        for (int i = 0; i < max; i++) {
            float x = l + i * (slotW + gap);
            Art.roundRect(c, g.ui, x, top, x + slotW, top + slotsH, g.dp(10), 0xFFF3E8D6);
            if (i < st.cooks.size()) {
                GameState.CookSlot slot = st.cooks.get(i);
                GameState.Recipe rec = GameState.RECIPES.get(slot.recipeId);
                if (rec == null) continue;
                long rem = Math.max(0, slot.endAt - now);
                float pct = 1f - rem / (rec.cookSeconds * 1000f);
                Art.emoji(c, g.tp, rec.emoji, x + g.dp(16), top + slotsH / 2f - g.dp(1), g.dp(17));
                g.fitText(c, rec.name, x + g.dp(30), top + g.dp(19),
                        slotW - g.dp(72), g.dp(10), GameView.COL_TEXT, Paint.Align.LEFT, true);
                g.fitText(c, ((rem + 999) / 1000) + " с", x + slotW - g.dp(10),
                        top + g.dp(19), g.dp(40), g.dp(10), GameView.COL_ACCENT_DARK,
                        Paint.Align.RIGHT, true);
                g.uiBar(c, x + g.dp(10), top + slotsH - g.dp(9), x + slotW - g.dp(10),
                        g.dp(5), pct, 0xFFE2D4BF, GameView.COL_GREEN);
            } else {
                Art.emoji(c, g.tp, "\uD83C\uDF73", x + g.dp(16), top + slotsH / 2f, g.dp(16));
                g.fitText(c, "Свободная плита", x + g.dp(32), top + slotsH / 2f + g.dp(4),
                        slotW - g.dp(40), g.dp(10.5f), GameView.COL_TEXT_SOFT,
                        Paint.Align.LEFT, false);
            }
        }

        float gridTop = top + slotsH + g.dp(9);
        float cardH = (bottom - gridTop - gap) / 2f;
        float cardW = (r - l - gap * 2) / 3f;

        for (int i = 0; i < g.recipeIds.size() && i < 6; i++) {
            String id = g.recipeIds.get(i);
            GameState.Recipe rec = GameState.RECIPES.get(id);
            if (rec == null) continue;
            int col = i % 3;
            int row = i / 3;
            float x = l + col * (cardW + gap);
            float y = gridTop + row * (cardH + gap);
            boolean unlocked = st.unlocked.contains(id);
            boolean canCook = unlocked && st.hasIngredients(rec) && st.cooks.size() < st.maxCooks();

            int bg = unlocked ? 0xFFFFFCF4 : 0xFFF4EDE0;
            Art.roundRect(c, g.ui, x, y + g.dp(2), x + cardW, y + cardH + g.dp(3),
                    g.dp(13), 0x22000000);
            Art.roundRect(c, g.ui, x, y, x + cardW, y + cardH, g.dp(13), bg);

            Art.emoji(c, g.tp, rec.emoji, x + g.dp(22), y + g.dp(23), g.dp(23));
            g.fitText(c, rec.name, x + g.dp(42), y + g.dp(20), cardW - g.dp(56),
                    g.dp(12), unlocked ? GameView.COL_TEXT : 0xFFB3A795, Paint.Align.LEFT, true);

            if (unlocked) {
                int needColor = st.hasIngredients(rec) ? 0xFF4B8A48 : 0xFFC25B4E;
                g.fitText(c, st.inventoryLine(rec), x + g.dp(12), y + g.dp(40),
                        cardW - g.dp(24), g.dp(9), needColor, Paint.Align.LEFT, false);
                g.fitText(c, "\u23F1 " + rec.cookSeconds + " сек", x + g.dp(12), y + g.dp(55),
                        cardW - g.dp(24), g.dp(9), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);
            } else {
                Art.emoji(c, g.tp, "\uD83D\uDD12", x + cardW - g.dp(16), y + g.dp(18), g.dp(14));
                g.fitText(c, "Откроется в магазине", x + g.dp(12), y + g.dp(42),
                        cardW - g.dp(24), g.dp(9.5f), 0xFFA7967F, Paint.Align.LEFT, false);
            }

            float btnTop = y + cardH - g.dp(38);
            float btnBottom = y + cardH - g.dp(9);
            if (unlocked) {
                g.btn(c, "Готовить", x + g.dp(9), btnTop, x + cardW - g.dp(9), btnBottom,
                        canCook ? GameView.COL_GREEN : 0xFFE9DFCE,
                        canCook ? 0xFFFFFFFF : 0xFFA7967F,
                        "cook", i);
            } else {
                g.btn(c, "В магазин", x + g.dp(9), btnTop, x + cardW - g.dp(9), btnBottom,
                        0xFFE0CFB4, GameView.COL_BROWN, "go_shop_upgrades", 0);
            }
        }

        if (st.kitchenLevel < 3) {
            g.fitText(c, "Улучшай кухню, чтобы готовить больше блюд одновременно.",
                    (l + r) / 2f, bottom - g.dp(1), r - l, g.dp(9.5f),
                    GameView.COL_TEXT_SOFT, Paint.Align.CENTER, false);
        }
    }

    // =====================================================================
    //  МАГАЗИН
    // =====================================================================

    static void drawShop(GameView g, Canvas c) {
        GameState st = g.state;
        g.beginPanel(c, "Магазин", "Монеты: " + st.coins);
        float l = g.contentLeft();
        float r = g.contentRight();
        float top = g.contentTop();
        float bottom = g.contentBottom();
        float gap = g.dp(8);

        float tabH = g.dp(32);
        float tabW = (r - l - gap * 2) / 3f;
        g.tabBtn(c, "Гости (" + g.customers.size() + ")", l, top, l + tabW, top + tabH,
                g.shopTab == 0, "tab", 0);
        g.tabBtn(c, "Семена", l + tabW + gap, top, l + tabW * 2 + gap, top + tabH,
                g.shopTab == 1, "tab", 1);
        g.tabBtn(c, "Улучшения", l + tabW * 2 + gap * 2, top,
                r, top + tabH, g.shopTab == 2, "tab", 2);

        float contentTop = top + tabH + g.dp(12);
        if (g.shopTab == 0) {
            drawGuests(g, c, l, contentTop, r, bottom);
        } else if (g.shopTab == 1) {
            drawSeeds(g, c, l, contentTop, r, bottom);
        } else {
            drawUpgrades(g, c, l, contentTop, r, bottom);
        }
    }

    static void drawGuests(GameView g, Canvas c, float l, float top, float r, float bottom) {
        long now = System.currentTimeMillis();

        if (g.customers.isEmpty()) {
            float cy = (top + bottom) / 2f;
            Art.emoji(c, g.tp, "\uD83D\uDE3A", (l + r) / 2f, cy - g.dp(52), g.dp(52));
            g.fitText(c, "Гости скоро придут...", (l + r) / 2f, cy + g.dp(8),
                    r - l, g.dp(16), GameView.COL_TEXT, Paint.Align.CENTER, true);
            long wait = Math.max(0, (g.nextCustomerAt - now + 999) / 1000);
            g.fitText(c, "Следующий гость через " + wait + " сек", (l + r) / 2f,
                    cy + g.dp(30), r - l, g.dp(11.5f), GameView.COL_TEXT_SOFT,
                    Paint.Align.CENTER, false);
            g.fitText(c, "А пока собери продукты и приготовь угощения!",
                    (l + r) / 2f, cy + g.dp(52), r - l, g.dp(11), GameView.COL_TEXT_SOFT,
                    Paint.Align.CENTER, false);
            return;
        }

        int n = g.customers.size();
        float gap = g.dp(10);
        float cardW = (r - l - gap * (n - 1)) / n;
        float cardH = bottom - top;

        for (int i = 0; i < n; i++) {
            GameView.Customer cu = g.customers.get(i);
            float x = l + i * (cardW + gap);
            float y = top;
            GameState.Recipe rec = GameState.RECIPES.get(cu.dish);
            if (rec == null) continue;

            Art.roundRect(c, g.ui, x, y + g.dp(2), x + cardW, y + cardH + g.dp(3),
                    g.dp(14), 0x22000000);
            Art.roundRect(c, g.ui, x, y, x + cardW, y + cardH, g.dp(14), 0xFFFFFCF4);

            Art.emoji(c, g.tp, "\uD83D\uDC08", x + g.dp(22), y + g.dp(22), g.dp(18));
            g.fitText(c, cu.name, x + g.dp(38), y + g.dp(27), cardW - g.dp(50),
                    g.dp(14), GameView.COL_TEXT, Paint.Align.LEFT, true);

            Art.circle(c, g.ui, x + cardW / 2f, y + g.dp(68), g.dp(28), 0xFFFFEFD8);
            Art.emoji(c, g.tp, rec.emoji, x + cardW / 2f, y + g.dp(68), g.dp(30));
            g.fitText(c, rec.name, x + cardW / 2f, y + g.dp(102), cardW - g.dp(20),
                    g.dp(12.5f), GameView.COL_TEXT, Paint.Align.CENTER, true);

            long rem = Math.max(0, cu.endAt - now);
            float left = rem / (float) cu.patienceMs;
            g.fitText(c, "Ждёт: " + ((rem + 999) / 1000) + " с", x + cardW / 2f,
                    y + g.dp(120), cardW - g.dp(20), g.dp(9.5f),
                    GameView.COL_TEXT_SOFT, Paint.Align.CENTER, false);
            g.uiBar(c, x + g.dp(16), y + g.dp(126), x + cardW - g.dp(16),
                    g.dp(7), left, 0xFFEDE3D2,
                    left > 0.35f ? GameView.COL_GREEN : GameView.COL_RED);

            float rewardY = y + g.dp(152);
            g.fitText(c, "Платит: " + cu.reward + " \uD83E\uDE99", x + cardW / 2f, rewardY,
                    cardW - g.dp(20), g.dp(13), 0xFFA5741F, Paint.Align.CENTER, true);

            int have = g.state.count(cu.dish);
            g.fitText(c, "В сумке: " + have, x + cardW / 2f, rewardY + g.dp(17),
                    cardW - g.dp(20), g.dp(10), have > 0 ? 0xFF4B8A48 : 0xFFC25B4E,
                    Paint.Align.CENTER, false);

            boolean canServe = have > 0;
            g.btn(c, canServe ? "Отдать" : "Нет блюда", x + g.dp(12),
                    y + cardH - g.dp(42), x + cardW - g.dp(12), y + cardH - g.dp(10),
                    canServe ? GameView.COL_GREEN : 0xFFE9DFCE,
                    canServe ? 0xFFFFFFFF : 0xFFA7967F,
                    "serve", i);
        }
    }

    static void drawSeeds(GameView g, Canvas c, float l, float top, float r, float bottom) {
        float gap = g.dp(8);
        float rowH = (bottom - top - gap * 2) / 3f;

        for (int i = 0; i < GameView.SEED_ORDER.length; i++) {
            GameState.CropDef crop = GameState.CROPS.get(GameView.SEED_ORDER[i]);
            if (crop == null) continue;
            float y = top + i * (rowH + gap);
            Art.roundRect(c, g.ui, l, y + g.dp(1), r, y + rowH + g.dp(2),
                    g.dp(12), 0x22000000);
            Art.roundRect(c, g.ui, l, y, r, y + rowH, g.dp(12), 0xFFFFFCF4);

            Art.circle(c, g.ui, l + g.dp(28), y + rowH / 2f, g.dp(20), 0xFFF1E6D2);
            Art.emoji(c, g.tp, crop.emoji, l + g.dp(28), y + rowH / 2f, g.dp(26));

            g.fitText(c, "Семена: " + crop.name.toLowerCase(), l + g.dp(54), y + g.dp(23),
                    r - l - g.dp(210), g.dp(13.5f), GameView.COL_TEXT, Paint.Align.LEFT, true);
            g.fitText(c, "Растёт " + crop.growSeconds + " сек · у тебя "
                            + g.state.count(crop.seedId),
                    l + g.dp(54), y + g.dp(41), r - l - g.dp(160), g.dp(10),
                    GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);

            float btnL = r - g.dp(92);
            float btnR = r - g.dp(12);
            float btnT = y + (rowH - g.dp(32)) / 2f;
            g.btn(c, "Купить", btnL, btnT, btnR, btnT + g.dp(32),
                    GameView.COL_GOLD, 0xFF6B4A12, "buyseed", i);

            g.fitText(c, String.valueOf(crop.seedPrice), btnL - g.dp(24),
                    y + rowH / 2f + g.dp(4), g.dp(44), g.dp(14),
                    GameView.COL_TEXT, Paint.Align.RIGHT, true);
            Art.circle(c, g.ui, btnL - g.dp(15), y + rowH / 2f, g.dp(7), 0xFFD9A128);
        }
    }

    static void drawUpgrades(GameView g, Canvas c, float l, float top, float r, float bottom) {
        float gap = g.dp(8);
        int cols = 4;
        float cellW = (r - l - gap * (cols - 1)) / cols;
        float cellH = (bottom - top - gap) / 2f;

        // кухня
        drawUpgradeCell(g, c, l, top, l + cellW, top + cellH, true, -1);

        int cell = 1;
        for (int i = 0; i < g.recipeIds.size() && cell < 8; i++, cell++) {
            int col = cell % cols;
            int row = cell / cols;
            float x = l + col * (cellW + gap);
            float y = top + row * (cellH + gap);
            drawUpgradeCell(g, c, x, y, x + cellW, y + cellH, false, i);
        }

        if (cell < 8) {
            int col = cell % cols;
            int row = cell / cols;
            float x = l + col * (cellW + gap);
            float y = top + row * (cellH + gap);
            Art.roundRect(c, g.ui, x, y, x + cellW, y + cellH, g.dp(12), 0xFFF7F0E2);
            Art.emoji(c, g.tp, "\uD83D\uDCA1", x + cellW / 2f, y + g.dp(26), g.dp(22));
            g.wrapText(c, "Готовь блюда и продавай их гостям — так больше монет и семян.",
                    x + g.dp(10), y + g.dp(48), cellW - g.dp(20),
                    g.dp(9.5f), GameView.COL_TEXT_SOFT, false, 3);
        }
    }

    static void drawUpgradeCell(GameView g, Canvas c, float l, float t, float r, float b,
                                boolean kitchen, int recipeIndex) {
        Art.roundRect(c, g.ui, l, t + g.dp(2), r, b + g.dp(2), g.dp(12), 0x22000000);
        Art.roundRect(c, g.ui, l, t, r, b, g.dp(12), 0xFFFFFCF4);

        if (kitchen) {
            Art.emoji(c, g.tp, "\uD83C\uDF73", l + g.dp(20), t + g.dp(22), g.dp(20));
            g.fitText(c, "Кухня", l + g.dp(36), t + g.dp(18), r - l - g.dp(44),
                    g.dp(12.5f), GameView.COL_TEXT, Paint.Align.LEFT, true);
            g.fitText(c, "Уровень " + g.state.kitchenLevel, l + g.dp(36), t + g.dp(33),
                    r - l - g.dp(44), g.dp(9.5f), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);
            g.fitText(c, "Плит: " + g.state.maxCooks(), l + g.dp(10), t + g.dp(51),
                    r - l - g.dp(20), g.dp(9.5f), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);

            boolean max = g.state.kitchenLevel >= 3;
            String label = max ? "Максимум" : "Улучшить";
            if (!max) {
                g.fitText(c, g.state.kitchenUpgradeCost() + " \uD83E\uDE99",
                        r - g.dp(10), t + g.dp(51), r - l - g.dp(20), g.dp(9.5f),
                        0xFFA5741F, Paint.Align.RIGHT, true);
            }
            g.btn(c, label, l + g.dp(8), b - g.dp(32), r - g.dp(8), b - g.dp(8),
                    max ? 0xFFE9DFCE : GameView.COL_ACCENT,
                    max ? 0xFFA7967F : 0xFFFFFFFF, "upgrade", 0);
            return;
        }

        if (recipeIndex < 0 || recipeIndex >= g.recipeIds.size()) return;
        String id = g.recipeIds.get(recipeIndex);
        GameState.Recipe rec = GameState.RECIPES.get(id);
        if (rec == null) return;
        boolean unlocked = g.state.unlocked.contains(id);

        Art.emoji(c, g.tp, rec.emoji, l + g.dp(20), t + g.dp(20), g.dp(19));
        g.fitText(c, rec.name, l + g.dp(36), t + g.dp(17), r - l - g.dp(44),
                g.dp(10.5f), GameView.COL_TEXT, Paint.Align.LEFT, true);
        g.fitText(c, "Рецепт", l + g.dp(36), t + g.dp(31), r - l - g.dp(44),
                g.dp(8.5f), GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);

        if (unlocked) {
            g.fitText(c, "Открыто", l + g.dp(10), t + g.dp(49), r - l - g.dp(20),
                    g.dp(9.5f), 0xFF4B8A48, Paint.Align.LEFT, true);
            g.btn(c, "Открыто", l + g.dp(8), b - g.dp(30), r - g.dp(8), b - g.dp(8),
                    0xFFDDEBD3, 0xFF4B8A48, "unlock", recipeIndex);
        } else {
            g.fitText(c, rec.unlockCost + " \uD83E\uDE99", l + g.dp(10), t + g.dp(50),
                    r - l - g.dp(20), g.dp(9.5f), 0xFFA5741F, Paint.Align.LEFT, true);
            g.btn(c, "Открыть", l + g.dp(8), b - g.dp(30), r - g.dp(8), b - g.dp(8),
                    GameView.COL_GOLD, 0xFF6B4A12, "unlock", recipeIndex);
        }
    }

    // =====================================================================
    //  ВЫБОР СЕМЯН
    // =====================================================================

    static void drawSeedPicker(GameView g, Canvas c) {
        Art.fill(g.ui, 0xC020140C);
        c.drawRect(0, 0, g.sw, g.sh, g.ui);

        float maxW = g.dp(460);
        float cardW = Math.min(g.sw - g.safeL - g.safeR - g.dp(24), maxW);
        float cardH = Math.min(g.sh - g.safeT - g.safeB - g.dp(24), g.dp(330));
        float l = (g.sw - cardW) / 2f;
        float t = (g.sh - cardH) / 2f;
        float r = l + cardW;
        float b = t + cardH;
        g.panelCard.set(l, t, r, b);

        Art.roundRect(c, g.ui, l, t + g.dp(4), r, b + g.dp(5), g.dp(20), 0x55000000);
        Art.roundRect(c, g.ui, l, t, r, b, g.dp(20), GameView.COL_CARD);

        g.fitText(c, "Что посадить?", l + g.dp(18), t + g.dp(32), cardW - g.dp(60),
                g.dp(18), GameView.COL_TEXT, Paint.Align.LEFT, true);
        g.fitText(c, "Выбери семена для этой грядки", l + g.dp(18), t + g.dp(50),
                cardW - g.dp(60), g.dp(10.5f), GameView.COL_TEXT_SOFT,
                Paint.Align.LEFT, false);

        float cx = r - g.dp(24);
        float cy = t + g.dp(26);
        Art.circle(c, g.ui, cx, cy, g.dp(13), 0xFFF1E4CF);
        Art.stroke(g.ui, GameView.COL_TEXT_SOFT, g.dp(2));
        c.drawLine(cx - g.dp(5), cy - g.dp(5), cx + g.dp(5), cy + g.dp(5), g.ui);
        c.drawLine(cx + g.dp(5), cy - g.dp(5), cx - g.dp(5), cy + g.dp(5), g.ui);
        g.addHit(cx - g.dp(20), cy - g.dp(20), cx + g.dp(20), cy + g.dp(20), "close", 0);

        float rowsTop = t + g.dp(62);
        float shopH = g.dp(38);
        float gap = g.dp(7);
        float rowH = Math.max(g.dp(42),
                (b - rowsTop - shopH - g.dp(24) - gap * 2) / 3f);

        for (int i = 0; i < GameView.SEED_ORDER.length; i++) {
            GameState.CropDef crop = GameState.CROPS.get(GameView.SEED_ORDER[i]);
            if (crop == null) continue;
            int have = g.state.count(crop.seedId);
            float y = rowsTop + i * (rowH + gap);
            int bg = have > 0 ? 0xFFF1F7E8 : 0xFFF3EDE1;

            Art.roundRect(c, g.ui, l + g.dp(12), y, r - g.dp(12), y + rowH, g.dp(12), bg);
            Art.emoji(c, g.tp, crop.emoji, l + g.dp(34), y + rowH / 2f, g.dp(24));
            g.fitText(c, crop.name, l + g.dp(56), y + rowH / 2f - g.dp(2),
                    r - l - g.dp(160), g.dp(13), GameView.COL_TEXT, Paint.Align.LEFT, true);
            g.fitText(c, "Семян: " + have, l + g.dp(56), y + rowH / 2f + g.dp(14),
                    r - l - g.dp(160), g.dp(10),
                    have > 0 ? 0xFF4B8A48 : 0xFFB05A4E, Paint.Align.LEFT, false);

            float btnL = r - g.dp(104);
            float btnR = r - g.dp(20);
            float btnT = y + (rowH - g.dp(32)) / 2f;
            g.btn(c, have > 0 ? "Посадить" : "Нет семян", btnL, btnT, btnR, btnT + g.dp(32),
                    have > 0 ? GameView.COL_GREEN : 0xFFE4D8C6,
                    have > 0 ? 0xFFFFFFFF : 0xFFA7967F, "seed", i);
        }

        float shopBtnT = b - shopH - g.dp(12);
        g.btn(c, "Купить семена в магазине", l + g.dp(16), shopBtnT, r - g.dp(16),
                shopBtnT + shopH, 0xFFF0E2C9, GameView.COL_BROWN, "go_shop_seeds", 0);
    }

    // =====================================================================
    //  ОБУЧЕНИЕ
    // =====================================================================

    static void drawTutorial(GameView g, Canvas c) {
        Art.fill(g.ui, 0xF220140C);
        c.drawRect(0, 0, g.sw, g.sh, g.ui);

        float cardW = Math.min(g.sw - g.safeL - g.safeR - g.dp(24), g.dp(840));
        float cardH = Math.min(g.sh - g.safeT - g.safeB - g.dp(18), g.dp(430));
        float l = (g.sw - cardW) / 2f;
        float t = (g.sh - cardH) / 2f;
        float r = l + cardW;
        float b = t + cardH;
        g.panelCard.set(l, t, r, b);

        Art.roundRect(c, g.ui, l, t + g.dp(5), r, b + g.dp(6), g.dp(24), 0x66000000);
        Art.roundRect(c, g.ui, l, t, r, b, g.dp(24), 0xFFFFFBF0);

        // левая часть с котом
        float artW = Math.min(g.dp(210), cardW * 0.36f);
        Art.circle(c, g.ui, l + artW / 2f, t + cardH * 0.46f,
                Math.min(g.dp(95), cardH * 0.30f), 0xFFFFE9CC);
        Art.emoji(c, g.tp, "\uD83C\uDF3F", l + g.dp(34), t + cardH * 0.25f, g.dp(20));
        Art.emoji(c, g.tp, "\uD83C\uDF44", l + artW - g.dp(24), t + cardH * 0.28f, g.dp(18));
        Art.emoji(c, g.tp, "\uD83C\uDF53", l + g.dp(28), t + cardH * 0.68f, g.dp(18));
        Art.cat(c, g.ui, g.tp, l + artW / 2f, t + cardH - g.dp(48),
                Math.min(g.dp(150), cardH * 0.44f), 0xFFF0A75E, 0xFFFBE3C4,
                0xFFC97C3E, 0, false, 1, true);

        // текст
        float tx = l + artW + g.dp(22);
        float textW = r - tx - g.dp(24);

        String[] page = GameView.TUTORIAL[Math.min(g.tutorialPage, GameView.TUTORIAL.length - 1)];
        g.fitText(c, page[0], tx, t + g.dp(46), textW, g.dp(23),
                GameView.COL_TEXT, Paint.Align.LEFT, true);

        String[] lines = page[1].split("\n");
        float ly = t + g.dp(78);
        float lh = g.dp(21);
        for (String line : lines) {
            if (ly > b - g.dp(78)) break;
            g.fitText(c, line, tx, ly, textW, g.dp(13.5f),
                    GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);
            ly += lh;
        }

        // точки страниц
        float dotY = b - g.dp(30);
        float dotX = l + g.dp(30);
        for (int i = 0; i < GameView.TUTORIAL.length; i++) {
            boolean active = i == g.tutorialPage;
            Art.circle(c, g.ui, dotX, dotY, active ? g.dp(6) : g.dp(4),
                    active ? GameView.COL_ACCENT : 0xFFD8CBB7);
            dotX += g.dp(18);
        }

        float skipL = tx;
        float skipT = b - g.dp(54);
        g.fitText(c, "Пропустить", skipL, skipT + g.dp(24), g.dp(110), g.dp(12),
                GameView.COL_TEXT_SOFT, Paint.Align.LEFT, false);
        g.addHit(skipL - g.dp(4), skipT, skipL + g.dp(110), skipT + g.dp(36),
                "tut_skip", 0);

        boolean last = g.tutorialPage >= GameView.TUTORIAL.length - 1;
        float btnW = Math.min(g.dp(180), textW * 0.5f);
        g.btn(c, last ? "Начать игру!" : "Далее", r - btnW - g.dp(24),
                b - g.dp(62), r - g.dp(24), b - g.dp(18), GameView.COL_ACCENT,
                0xFFFFFFFF, "tut_next", 0);
    }
}

