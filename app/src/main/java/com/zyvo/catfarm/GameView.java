package com.zyvo.catfarm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Choreographer;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;

/**
 * Игра целиком: мир, кот, управление, задания, магазин.
 * Вся графика — Canvas, все данные — в GameState.
 */
public class GameView extends View {

    // ---------- константы ----------
    static final float WORLD_W = 2200f;
    static final float WORLD_H = 1500f;
    static final float PLAYER_SPEED = 255f;

    static final int PANEL_NONE = 0;
    static final int PANEL_INV = 1;
    static final int PANEL_TASKS = 2;
    static final int PANEL_COOK = 3;
    static final int PANEL_SHOP = 4;
    static final int PANEL_SEEDS = 5;
    static final int PANEL_TUTORIAL = 6;

    static final int INT_NONE = 0;
    static final int INT_NODE = 1;
    static final int INT_PLOT = 2;
    static final int INT_KITCHEN = 3;
    static final int INT_SHOP = 4;

    static final int COL_TEXT = 0xFF4A3524;
    static final int COL_TEXT_SOFT = 0xFF8A735C;
    static final int COL_CREAM = 0xFFFFF8EC;
    static final int COL_CARD = 0xFFFFFBF2;
    static final int COL_ACCENT = 0xFFE8834A;
    static final int COL_ACCENT_DARK = 0xFFC96A35;
    static final int COL_GREEN = 0xFF5FA85C;
    static final int COL_GREEN_DARK = 0xFF3E7E3C;
    static final int COL_BROWN = 0xFF7A4E2D;
    static final int COL_GOLD = 0xFFF2B43C;
    static final int COL_RED = 0xFFD9534F;

    // ---------- системное ----------
    final Context ctx;
    final GameState state;
    final Random rnd = new Random();
    float dens;
    float scaledDens;
    float textScale = 0.8f;
    float sw, sh;
    float safeL, safeR, safeT, safeB;

    // ---------- метрики интерфейса (res/values*sw*dp/dimens.xml) ----------
    float hudH, hudPad, hudGap, hudCoinW, hudDayW, hudInvW, hudTasksW;
    float hintMaxW, hintMinW, hintBottom;
    float toastH, toastMaxW, toastTop;
    float panelMaxW, panelMargin, panelHeaderH, panelCorner;
    float actionRadius, joystickRadius, actionMarginX, actionMarginY, joystickMarginX, controlsBottom;

    final Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint ui = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Мультяшный вектор кота (res/drawable/ic_cat.xml)
    Drawable catDrawable;

    // ---------- камера / игрок ----------
    float worldScale = 1f;
    float camX, camY;
    boolean cameraReady = false;
    float px = 1180f, py = 790f;
    int facing = 1;
    float walkPhase = 0f;
    boolean moving = false;
    float animTime = 0f;

    // ---------- управление ----------
    boolean joyActive = false;
    int joyPointer = -1;
    float joyBaseX, joyBaseY, joyKnobX, joyKnobY;
    float joyDX, joyDY;
    float joyRadiusPx;

    int actionPointer = -1;
    float actCX, actCY, actR;

    // ---------- мир ----------
    static class GNode {
        String type;
        float x, y;
        long respawnAt;
        int seed;
    }

    final ArrayList<GNode> nodes = new ArrayList<>();
    final ArrayList<float[]> trees = new ArrayList<>();
    final ArrayList<float[]> bushes = new ArrayList<>();
    final ArrayList<float[]> flowers = new ArrayList<>();
    final ArrayList<float[]> tufts = new ArrayList<>();

    final RectF farmRect = new RectF(800, 100, 1480, 700);
    final float[][] plotCenters = {
            {940, 320}, {1160, 320}, {1380, 320},
            {940, 540}, {1160, 540}, {1380, 540}
    };
    final float plotW = 175f;
    final float plotH = 125f;

    final RectF kitchenRect = new RectF(800, 960, 1210, 1360);
    final RectF shopRect = new RectF(1520, 960, 2020, 1350);
    final float kitchenDoorX = 1005f, kitchenDoorY = 952f;
    final float shopDoorX = 1770f, shopDoorY = 950f;
    final RectF pondRect = new RectF(130, 1160, 530, 1380);

    // ---------- клиенты ----------
    static class Customer {
        String name;
        String dish;
        long endAt;
        int reward;
        int color;
        int patienceMs;
        float bobSeed;
    }

    final ArrayList<Customer> customers = new ArrayList<>();
    long nextCustomerAt = 0;
    final long customerPatience = 85000L;

    static final String[] CAT_NAMES = {"Барсик", "Мурка", "Рыжик", "Васька", "Снежок",
            "Пушок", "Мурзик", "Ласка", "Тишка", "Плюшка", "Кекс", "Соня"};
    static final int[][] CAT_COLORS = {
            {0xFFE8A15C, 0xFFF7D9B0, 0xFFB8773B},
            {0xFFB7B7C4, 0xFFE8E8EF, 0xFF8B8B99},
            {0xFF8B6A4F, 0xFFD8BCA2, 0xFF634831},
            {0xFFF2F0E9, 0xFFFAF7EE, 0xFFC9C5B8},
            {0xFF3E3A3A, 0xFF6A6464, 0xFF262222},
            {0xFFD98A6A, 0xFFF2CDB6, 0xFFA96043}
    };

    // ---------- панели ----------
    int panel = PANEL_NONE;
    int shopTab = 0;
    int seedPickerPlot = 0;
    final RectF panelCard = new RectF();
    final ArrayList<Hit> hits = new ArrayList<>();

    static class Hit {
        final float l, t, r, b;
        final String action;
        final int data;

        Hit(float l, float t, float r, float b, String action, int data) {
            this.l = l;
            this.t = t;
            this.r = r;
            this.b = b;
            this.action = action;
            this.data = data;
        }

        boolean has(float x, float y) {
            return x >= l && x <= r && y >= t && y <= b;
        }
    }

    // ---------- взаимодействие ----------
    int nearType = INT_NONE;
    int nearIndex = -1;

    // ---------- тексты ----------
    static class Floating {
        String text;
        float x, y;
        long start;
        int color;
        float size;
    }

    final ArrayList<Floating> floats = new ArrayList<>();

    static class Toast {
        String text;
        long start;
    }

    final ArrayList<Toast> toasts = new ArrayList<>();

    final ArrayList<String> recipeIds = new ArrayList<>();
    static final String[] SEED_ORDER = {"carrot", "potato", "tomato"};

    // ---------- таймеры ----------
    float saveTimer = 0f;
    float resetTimer = 0f;
    boolean running = false;
    boolean frameScheduled = false;
    long lastFrameNanos = 0L;
    int tutorialPage = 0;

    // ---------- обучение ----------
    static final String[][] TUTORIAL = {
            {"Мурка: Ферма", "Привет! Я кот Мурка. У меня есть\nлес, ферма, кухня и маленький магазин.\n\nПомоги вести хозяйство: собирай\nпродукты, готовь угощения и продавай\nих котам-гостям!"},
            {"Управление", "Джойстик слева — идти.\nКнопка «Действие» справа — собирать,\nсажать, готовить, открывать магазин.\n\nПодойди к объекту: он подсветится,\nа кнопка подскажет, что делать."},
            {"Лес и ферма", "В лесу собирай грибы, ягоды, травку\nи рыбу. Они вырастают снова через\nнекоторое время.\n\nНа ферме сажай семена и собирай\nурожай, когда он созреет."},
            {"Кухня", "На кухне соединяй продукты по рецептам:\nуха, чай, пирог и другие блюда.\n\nГотовое блюдо само появится в сумке.\nУлучшай кухню, чтобы готовить\nнесколько блюд сразу!"},
            {"Магазин и задания", "В магазине продавай еду котам-гостям,\nпокупай семена и открывай новые рецепты.\n\nКаждый день — 3 новых задания.\nЗа них дают монеты, семена и редкие\nпродукты. Загляни в «Задания»!"}
    };

    public GameView(Context context) {
        super(context);
        this.ctx = context;
        dens = context.getResources().getDisplayMetrics().density;
        if (dens <= 0) dens = 1f;
        loadUiMetrics(context);
        catDrawable = context.getDrawable(R.drawable.ic_cat);
        setFocusable(true);
        setKeepScreenOn(true);

        state = GameState.load(context);
        recipeIds.addAll(GameState.RECIPES.keySet());
        tp.setAntiAlias(true);
        buildWorld();
        processFinishedCooks(true);

        if (!state.tutorialSeen) {
            panel = PANEL_TUTORIAL;
        }
        nextCustomerAt = System.currentTimeMillis() + 12000L;
    }

    /**
     * Читает layout-метрики из ресурсов: values-sw411dp (основной,
     * POCO X6 Pro), values-sw360dp (fallback) и values (малые экраны).
     * Текстовые размеры в коде задаются как dp(x), но рисуются в sp:
     * textPx() переводит их один раз через scaledDensity и textScale.
     */
    void loadUiMetrics(Context context) {
        android.content.res.Resources res = context.getResources();
        scaledDens = res.getDisplayMetrics().scaledDensity;
        if (scaledDens <= 0) scaledDens = dens;
        textScale = res.getInteger(R.integer.game_text_scale_percent) / 100f;
        hudH = res.getDimensionPixelSize(R.dimen.hud_height);
        hudPad = res.getDimensionPixelSize(R.dimen.hud_pad);
        hudGap = res.getDimensionPixelSize(R.dimen.hud_gap);
        hudCoinW = res.getDimensionPixelSize(R.dimen.hud_coin_w);
        hudDayW = res.getDimensionPixelSize(R.dimen.hud_day_w);
        hudInvW = res.getDimensionPixelSize(R.dimen.hud_inv_w);
        hudTasksW = res.getDimensionPixelSize(R.dimen.hud_tasks_w);
        hintMaxW = res.getDimensionPixelSize(R.dimen.hint_max_w);
        hintMinW = res.getDimensionPixelSize(R.dimen.hint_min_w);
        hintBottom = res.getDimensionPixelSize(R.dimen.hint_bottom);
        toastH = res.getDimensionPixelSize(R.dimen.toast_h);
        toastMaxW = res.getDimensionPixelSize(R.dimen.toast_max_w);
        toastTop = res.getDimensionPixelSize(R.dimen.toast_top);
        panelMaxW = res.getDimensionPixelSize(R.dimen.panel_max_w);
        panelMargin = res.getDimensionPixelSize(R.dimen.panel_margin);
        panelHeaderH = res.getDimensionPixelSize(R.dimen.panel_header_h);
        panelCorner = res.getDimensionPixelSize(R.dimen.panel_corner);
        actionRadius = res.getDimensionPixelSize(R.dimen.action_radius);
        joystickRadius = res.getDimensionPixelSize(R.dimen.joystick_radius);
        actionMarginX = res.getDimensionPixelSize(R.dimen.action_margin_x);
        actionMarginY = res.getDimensionPixelSize(R.dimen.action_margin_y);
        joystickMarginX = res.getDimensionPixelSize(R.dimen.joystick_margin_x);
        controlsBottom = res.getDimensionPixelSize(R.dimen.controls_bottom);
    }

    /** dp(x)-пиксели -> пиксели sp (учитывает fontScale и -20%). */
    float textPx(float sizeDpPx) {
        return sizeDpPx / dens * scaledDens * textScale;
    }

    // =====================================================================
    //  ЖИЗНЕННЫЙ ЦИКЛ
    // =====================================================================

    public void resumeGame() {
        if (running) return;
        running = true;
        lastFrameNanos = 0L;
        scheduleFrame();
        long now = System.currentTimeMillis();
        if (nextCustomerAt < now) nextCustomerAt = now + 4000L;
        resetTimer = 100f;
        postInvalidate();
    }

    public void pauseGame() {
        running = false;
        saveTimer = 0f;
        state.save();
    }

    void scheduleFrame() {
        if (!frameScheduled) {
            frameScheduled = true;
            Choreographer.getInstance().postFrameCallback(frameCallback);
        }
    }

    final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            frameScheduled = false;
            if (!running) return;
            float dt;
            if (lastFrameNanos == 0L) dt = 0.016f;
            else dt = (frameTimeNanos - lastFrameNanos) / 1000000000f;
            lastFrameNanos = frameTimeNanos;
            if (dt < 0f) dt = 0f;
            if (dt > 0.06f) dt = 0.06f;
            update(dt);
            invalidate();
            scheduleFrame();
        }
    };

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        sw = w;
        sh = h;
        worldScale = sh / 900f;
        if (worldScale <= 0f) worldScale = 1f;
        joyRadiusPx = joystickRadius;
        actR = actionRadius;
        actCX = sw - safeR - actionMarginX;
        actCY = sh - actionMarginY;
        joyBaseX = safeL + joystickMarginX;
        joyBaseY = sh - controlsBottom;
        joyKnobX = joyBaseX;
        joyKnobY = joyBaseY;
        cameraReady = false;
        updateSafeInsets();
    }

    @Override
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        readInsets(insets);
        return super.onApplyWindowInsets(insets);
    }

    void updateSafeInsets() {
        WindowInsets wi = getRootWindowInsets();
        if (wi != null) readInsets(wi);
    }

    void readInsets(WindowInsets wi) {
        safeL = 0;
        safeR = 0;
        safeT = 0;
        safeB = 0;
        if (wi == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets cut = wi.getInsets(WindowInsets.Type.displayCutout());
            safeL = cut.left;
            safeR = cut.right;
            safeT = cut.top;
            safeB = cut.bottom;
        } else if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cut = wi.getDisplayCutout();
            if (cut != null) {
                safeL = cut.getSafeInsetLeft();
                safeR = cut.getSafeInsetRight();
                safeT = cut.getSafeInsetTop();
                safeB = cut.getSafeInsetBottom();
            }
        }
        if (sw > 0 && sh > 0) {
            actCX = sw - safeR - actionMarginX;
            actCY = sh - actionMarginY;
            if (!joyActive) {
                joyBaseX = safeL + joystickMarginX;
                joyBaseY = sh - controlsBottom;
                joyKnobX = joyBaseX;
                joyKnobY = joyBaseY;
            }
        }
    }

    // =====================================================================
    //  МИР
    // =====================================================================

    void buildWorld() {
        addNode("mushroom", 185, 265);
        addNode("mushroom", 400, 210);
        addNode("mushroom", 615, 330);
        addNode("mushroom", 235, 485);
        addNode("mushroom", 520, 540);
        addNode("mushroom", 120, 700);
        addNode("mushroom", 435, 835);
        addNode("mushroom", 650, 690);

        addNode("berry", 90, 395);
        addNode("berry", 330, 355);
        addNode("berry", 610, 470);
        addNode("berry", 175, 840);
        addNode("berry", 545, 715);
        addNode("berry", 305, 1005);

        addNode("herb", 300, 265);
        addNode("herb", 480, 400);
        addNode("herb", 90, 560);
        addNode("herb", 400, 655);
        addNode("herb", 625, 865);
        addNode("herb", 180, 955);

        addNode("fish", 205, 1125);
        addNode("fish", 335, 1118);
        addNode("fish", 470, 1128);

        float[][] tr = {
                {80, 90, 150}, {250, 110, 175}, {430, 95, 150}, {610, 120, 165}, {720, 260, 150},
                {60, 250, 140}, {300, 560, 150}, {660, 420, 145}, {90, 640, 155}, {690, 840, 150},
                {75, 1040, 160}, {170, 1080, 140}, {65, 1290, 150}, {600, 1040, 150}, {690, 1250, 160},
                {520, 1420, 155}, {60, 1440, 130},
                {760, 1180, 150}, {1440, 1440, 160}, {2110, 760, 160}, {2140, 1160, 150},
                {1140, 60, 130}, {1420, 60, 140}, {2050, 200, 150}, {2120, 480, 140},
                {1450, 800, 135}, {720, 800, 135}, {1310, 1450, 145}
        };
        for (float[] t : tr) trees.add(t);

        float[][] bu = {
                {180, 330, 70}, {560, 270, 60}, {120, 470, 55}, {610, 640, 65},
                {340, 770, 60}, {230, 1060, 65}, {560, 980, 55},
                {760, 650, 60}, {1500, 830, 65}, {1250, 120, 55}, {2090, 900, 60}
        };
        for (float[] b : bu) bushes.add(b);

        Random r = new Random(1234567L);
        for (int i = 0; i < 26; i++) {
            float x = 60 + r.nextFloat() * (WORLD_W - 120);
            float y = 60 + r.nextFloat() * (WORLD_H - 120);
            if (onPathOrBuilding(x, y)) continue;
            flowers.add(new float[]{x, y, 26 + r.nextFloat() * 22});
        }
        for (int i = 0; i < 90; i++) {
            float x = 40 + r.nextFloat() * (WORLD_W - 80);
            float y = 40 + r.nextFloat() * (WORLD_H - 80);
            if (onPathOrBuilding(x, y)) continue;
            tufts.add(new float[]{x, y});
        }
    }

    boolean onPathOrBuilding(float x, float y) {
        if (kitchenRect.contains(x, y) || shopRect.contains(x, y)) return true;
        if (farmRect.contains(x, y)) return true;
        if (pondRect.contains(x, y)) return true;
        if (x > 620 && x < 1600 && y > 730 && y < 940) return true;
        if (x > 700 && x < 1560 && y > 780 && y < 900) return true;
        return false;
    }

    void addNode(String type, float x, float y) {
        GNode n = new GNode();
        n.type = type;
        n.x = x;
        n.y = y;
        n.seed = nodes.size() * 37;
        nodes.add(n);
    }

    // =====================================================================
    //  ОБНОВЛЕНИЕ
    // =====================================================================

    void update(float dt) {
        long now = System.currentTimeMillis();
        animTime += dt;

        resetTimer += dt;
        if (resetTimer > 15f) {
            resetTimer = 0f;
            int before = state.dayNumber;
            state.checkDailyReset();
            if (state.dayNumber != before) {
                toast("Новый день! Задания обновлены");
            }
        }

        if (panel == PANEL_NONE) {
            updatePlayer(dt);
        } else {
            joyDX = 0;
            joyDY = 0;
            moving = false;
        }

        processFinishedCooks(false);
        updateCustomers(now);
        updateFloats(now);
        updateToasts(now);
        updateCamera(dt);
        updateNearest();

        saveTimer += dt;
        if (saveTimer > 10f) {
            saveTimer = 0f;
            state.save();
        }
    }

    void updatePlayer(float dt) {
        float mx = joyDX;
        float my = joyDY;
        float len = (float) Math.sqrt(mx * mx + my * my);
        if (len > 1f) {
            mx /= len;
            my /= len;
            len = 1f;
        }
        if (len > 0.12f) {
            moving = true;
            walkPhase += dt * 11f;
            if (Math.abs(mx) > 0.15f) facing = mx > 0 ? 1 : -1;
            float nx = px + mx * PLAYER_SPEED * dt;
            float ny = py + my * PLAYER_SPEED * dt;
            if (canStand(nx, py)) px = nx;
            if (canStand(px, ny)) py = ny;
        } else {
            moving = false;
        }
    }

    boolean canStand(float x, float y) {
        if (x < 45 || x > WORLD_W - 45 || y < 60 || y > WORLD_H - 30) return false;
        if (inRect(kitchenRect, x, y, 30) || inRect(shopRect, x, y, 30)) return false;

        float ecx = pondRect.centerX();
        float ecy = pondRect.centerY();
        float rx = pondRect.width() / 2f - 12;
        float ry = pondRect.height() / 2f - 8;
        float ex = (x - ecx) / rx;
        float ey = (y - ecy) / ry;
        if (ex * ex + ey * ey < 0.9f) return false;

        for (float[] t : trees) {
            float dx = x - t[0];
            float dy = y - t[1];
            if (dx * dx + dy * dy < 30f * 30f) return false;
        }
        return true;
    }

    boolean inRect(RectF r, float x, float y, float pad) {
        return x > r.left - pad && x < r.right + pad && y > r.top - pad && y < r.bottom + pad;
    }

    void updateCamera(float dt) {
        if (sw <= 0 || sh <= 0) return;
        worldScale = sh / 900f;
        float viewW = sw / worldScale;
        float viewH = sh / worldScale;
        float tx = px - viewW / 2f;
        float ty = py - viewH / 2f;
        tx = clamp(tx, 0, Math.max(0, WORLD_W - viewW));
        ty = clamp(ty, 0, Math.max(0, WORLD_H - viewH));
        if (!cameraReady) {
            camX = tx;
            camY = ty;
            cameraReady = true;
        } else {
            float k = Math.min(1f, dt * 8f);
            camX += (tx - camX) * k;
            camY += (ty - camY) * k;
        }
    }

    void updateNearest() {
        nearType = INT_NONE;
        nearIndex = -1;
        float best = 130f;
        long now = System.currentTimeMillis();

        for (int i = 0; i < nodes.size(); i++) {
            GNode n = nodes.get(i);
            if (now < n.respawnAt) continue;
            float d = dist(px, py, n.x, n.y);
            if (d < best) {
                best = d;
                nearType = INT_NODE;
                nearIndex = i;
            }
        }
        for (int i = 0; i < 6; i++) {
            float d = dist(px, py, plotCenters[i][0], plotCenters[i][1]);
            if (d < best) {
                best = d;
                nearType = INT_PLOT;
                nearIndex = i;
            }
        }
        float dk = dist(px, py, kitchenDoorX, kitchenDoorY);
        if (dk < best + 20f) {
            best = dk;
            nearType = INT_KITCHEN;
            nearIndex = 0;
        }
        float ds = dist(px, py, shopDoorX, shopDoorY);
        if (ds < best + 20f) {
            best = ds;
            nearType = INT_SHOP;
            nearIndex = 0;
        }
    }

    float dist(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    static float clamp(float v, float min, float max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    void updateCustomers(long now) {
        for (int i = customers.size() - 1; i >= 0; i--) {
            Customer c = customers.get(i);
            if (now >= c.endAt) {
                customers.remove(i);
                toast(c.name + " ушёл, не дождавшись...");
                addFloat(shopDoorX + 80, shopDoorY - 30, "Ушёл", 0xFFB0A090);
            }
        }
        if (panel == PANEL_TUTORIAL) return;
        if (customers.size() < 3 && now >= nextCustomerAt) {
            spawnCustomer(now);
            nextCustomerAt = now + 18000L + rnd.nextInt(15000);
        }
    }

    void spawnCustomer(long now) {
        if (state.unlocked.isEmpty()) return;
        ArrayList<String> dishes = new ArrayList<>(state.unlocked);
        String dishId = dishes.get(rnd.nextInt(dishes.size()));
        GameState.Recipe r = GameState.RECIPES.get(dishId);
        if (r == null) return;

        Customer c = new Customer();
        c.name = CAT_NAMES[rnd.nextInt(CAT_NAMES.length)];
        c.dish = dishId;
        c.patienceMs = (int) customerPatience;
        c.endAt = now + customerPatience;
        float mult = 1.25f + rnd.nextFloat() * 0.5f;
        c.reward = Math.round(r.price * mult);
        c.color = rnd.nextInt(CAT_COLORS.length);
        c.bobSeed = rnd.nextFloat() * 10f;
        customers.add(c);
        toast(c.name + " хочет: " + r.name + " " + r.emoji);
    }

    void processFinishedCooks(boolean initial) {
        ArrayList<String> done = state.collectFinishedCooks(System.currentTimeMillis());
        for (String id : done) {
            GameState.Recipe r = GameState.RECIPES.get(id);
            if (r != null) {
                toast("Готово: " + r.name + " " + r.emoji);
                notifyTaskProgress("cook_" + id, 1);
            }
        }
        if (initial && !done.isEmpty()) state.save();
    }

    // =====================================================================
    //  ДЕЙСТВИЯ ИГРОКА
    // =====================================================================

    void doAction() {
        updateNearest();
        long now = System.currentTimeMillis();
        if (nearType == INT_NODE) {
            gatherNode(nearIndex);
        } else if (nearType == INT_PLOT) {
            GameState.Plot p = state.plots.get(nearIndex);
            if (p.isEmpty()) {
                panel = PANEL_SEEDS;
                seedPickerPlot = nearIndex;
                resetJoystick();
            } else if (p.isReady(now)) {
                harvest(nearIndex);
            } else {
                toast("Ещё растёт: " + p.secondsLeft(now) + " сек");
            }
        } else if (nearType == INT_KITCHEN) {
            panel = PANEL_COOK;
            resetJoystick();
        } else if (nearType == INT_SHOP) {
            panel = PANEL_SHOP;
            shopTab = 0;
            resetJoystick();
        } else {
            addFloat(px, py - 130, "Мяу!", 0xFFFFF3D0);
        }
    }

    void gatherNode(int index) {
        if (index < 0 || index >= nodes.size()) return;
        GNode n = nodes.get(index);
        long now = System.currentTimeMillis();
        if (now < n.respawnAt) return;
        GameState.ItemDef def = GameState.ITEMS.get(n.type);
        int amount = 1 + (rnd.nextFloat() < 0.25f ? 1 : 0);
        state.add(n.type, amount);
        state.bump("gather_" + n.type, amount);
        n.respawnAt = now + respawnMs(n.type);
        notifyTaskProgress("gather_" + n.type, amount);
        addFloat(n.x, n.y - 55, "+" + amount + " " + (def == null ? "" : def.emoji), 0xFFFFF3D0);
        vibrate(12);
        state.save();
    }

    long respawnMs(String type) {
        if ("mushroom".equals(type)) return 40000L;
        if ("berry".equals(type)) return 45000L;
        if ("herb".equals(type)) return 35000L;
        return 65000L;
    }

    void harvest(int plotIndex) {
        GameState.Plot p = state.plots.get(plotIndex);
        if (p == null || p.crop == null) return;
        if (!p.isReady(System.currentTimeMillis())) return;
        GameState.CropDef crop = GameState.CROPS.get(p.crop);
        if (crop == null) return;
        int amount = 2 + (rnd.nextBoolean() ? 1 : 0);
        state.add(crop.id, amount);
        state.bump("harvest_" + crop.id, amount);
        notifyTaskProgress("harvest_" + crop.id, amount);
        addFloat(plotCenters[plotIndex][0], plotCenters[plotIndex][1] - 70,
                "+" + amount + " " + crop.emoji, 0xFFFFF3D0);
        p.crop = null;
        p.plantedAt = 0;
        vibrate(18);
        state.save();
    }

    void notifyTaskProgress(String key, int added) {
        int total = state.counter(key);
        for (GameState.DailyTask t : state.tasks) {
            if (!t.claimed && t.counterKey.equals(key) && total >= t.target && total - added < t.target) {
                toast("Задание выполнено: " + t.title + "!");
            }
        }
    }

    void addFloat(float x, float y, String text, int color) {
        Floating f = new Floating();
        f.text = text;
        f.x = x;
        f.y = y;
        f.start = System.currentTimeMillis();
        f.color = color;
        f.size = 26f;
        floats.add(f);
    }

    void updateFloats(long now) {
        for (int i = floats.size() - 1; i >= 0; i--) {
            if (now - floats.get(i).start > 1300L) floats.remove(i);
        }
    }

    void toast(String text) {
        Toast t = new Toast();
        t.text = text;
        t.start = System.currentTimeMillis();
        toasts.add(t);
        if (toasts.size() > 3) toasts.remove(0);
    }

    void updateToasts(long now) {
        for (int i = toasts.size() - 1; i >= 0; i--) {
            if (now - toasts.get(i).start > 3300L) toasts.remove(i);
        }
    }

    void vibrate(int ms) {
        try {
            Vibrator v = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(ms);
            }
        } catch (Exception ignored) {
        }
    }

    // =====================================================================
    //  ВВОД
    // =====================================================================

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            handleDown(e.getPointerId(0), e.getX(), e.getY());
            return true;
        } else if (action == MotionEvent.ACTION_POINTER_DOWN) {
            int idx = e.getActionIndex();
            handleDown(e.getPointerId(idx), e.getX(idx), e.getY(idx));
            return true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                int id = e.getPointerId(i);
                if (id == joyPointer && joyActive) {
                    updateJoystick(e.getX(i), e.getY(i));
                }
            }
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            int idx = e.getActionIndex();
            int id = e.getPointerId(idx);
            if (id == joyPointer) resetJoystick();
            if (id == actionPointer) actionPointer = -1;
            return true;
        } else if (action == MotionEvent.ACTION_CANCEL) {
            resetJoystick();
            actionPointer = -1;
            return true;
        }
        return true;
    }

    void handleDown(int id, float x, float y) {
        if (panel != PANEL_NONE) {
            handlePanelTap(x, y);
            return;
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.has(x, y)) {
                perform(h.action, h.data);
                return;
            }
        }
        float dx = x - actCX;
        float dy = y - actCY;
        if (dx * dx + dy * dy < (actR * 1.25f) * (actR * 1.25f)) {
            actionPointer = id;
            doAction();
            return;
        }
        if (x < sw * 0.55f && y > sh * 0.40f) {
            joyPointer = id;
            joyActive = true;
            joyBaseX = Math.max(dp(70), x);
            joyBaseY = Math.min(sh - dp(30), y);
            updateJoystick(x, y);
        }
    }

    void updateJoystick(float x, float y) {
        float dx = x - joyBaseX;
        float dy = y - joyBaseY;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float max = joyRadiusPx * 0.8f;
        if (max <= 0) max = 1;
        if (len > max) {
            dx = dx / len * max;
            dy = dy / len * max;
        }
        joyKnobX = joyBaseX + dx;
        joyKnobY = joyBaseY + dy;
        joyDX = dx / max;
        joyDY = dy / max;
        if (Math.abs(joyDX) < 0.12f) joyDX = 0;
        if (Math.abs(joyDY) < 0.12f) joyDY = 0;
    }

    void resetJoystick() {
        joyActive = false;
        joyPointer = -1;
        joyDX = 0;
        joyDY = 0;
        joyKnobX = joyBaseX;
        joyKnobY = joyBaseY;
    }

    void handlePanelTap(float x, float y) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.has(x, y)) {
                perform(h.action, h.data);
                return;
            }
        }
        if (panel == PANEL_TUTORIAL) return;
        if (panelCard.width() > 0 && !panelCard.contains(x, y)) {
            closePanel();
        }
    }

    void closePanel() {
        panel = PANEL_NONE;
        resetJoystick();
    }

    void perform(String action, int data) {
        if (action == null) return;
        switch (action) {
            case "tasks":
                panel = PANEL_TASKS;
                resetJoystick();
                vibrate(6);
                break;
            case "inv":
                panel = PANEL_INV;
                resetJoystick();
                vibrate(6);
                break;
            case "close":
                closePanel();
                break;
            case "tab":
                shopTab = data;
                vibrate(4);
                break;
            case "claim":
                claimTask(data);
                break;
            case "cook":
                cookRecipe(data);
                break;
            case "unlock":
                unlockRecipeByIndex(data);
                break;
            case "buyseed":
                buySeedByIndex(data);
                break;
            case "upgrade":
                upgradeKitchen();
                break;
            case "serve":
                serveCustomer(data);
                break;
            case "seed":
                plantSeed(data);
                break;
            case "go_shop_seeds":
                panel = PANEL_SHOP;
                shopTab = 1;
                break;
            case "go_shop_upgrades":
                panel = PANEL_SHOP;
                shopTab = 2;
                break;
            case "tut_next":
                tutorialNext();
                break;
            case "tut_skip":
                finishTutorial();
                break;
            default:
                break;
        }
        invalidate();
    }

    void claimTask(int index) {
        if (index < 0 || index >= state.tasks.size()) return;
        GameState.DailyTask t = state.tasks.get(index);
        if (t.claimed) {
            toast("Награда уже получена");
            return;
        }
        if (!state.canClaim(t)) {
            toast("Задание ещё не выполнено");
            return;
        }
        if (state.claimTask(index)) {
            toast("Награда: " + t.rewardLabel);
            vibrate(20);
        }
    }

    void cookRecipe(int recipeIndex) {
        if (recipeIndex < 0 || recipeIndex >= recipeIds.size()) return;
        String id = recipeIds.get(recipeIndex);
        GameState.Recipe r = GameState.RECIPES.get(id);
        if (r == null) return;
        if (!state.unlocked.contains(id)) {
            toast("Рецепт не открыт — смотри «Улучшения»");
            return;
        }
        if (state.cooks.size() >= state.maxCooks()) {
            toast("Все плиты заняты, подожди немного");
            return;
        }
        if (!state.hasIngredients(r)) {
            toast("Не хватает продуктов для блюда");
            return;
        }
        state.consumeIngredients(r);
        GameState.CookSlot slot = new GameState.CookSlot();
        slot.recipeId = id;
        slot.endAt = System.currentTimeMillis() + r.cookSeconds * 1000L;
        state.cooks.add(slot);
        state.save();
        toast("Готовится: " + r.name + " (" + r.cookSeconds + " сек)");
        vibrate(14);
    }

    void unlockRecipeByIndex(int recipeIndex) {
        if (recipeIndex < 0 || recipeIndex >= recipeIds.size()) return;
        String id = recipeIds.get(recipeIndex);
        GameState.Recipe r = GameState.RECIPES.get(id);
        if (r == null) return;
        if (state.unlocked.contains(id)) {
            toast("Этот рецепт уже открыт");
            return;
        }
        if (state.coins < r.unlockCost) {
            toast("Не хватает монет: нужно " + r.unlockCost);
            return;
        }
        if (state.unlockRecipe(id)) {
            toast("Новый рецепт: " + r.name + "!");
            vibrate(20);
        }
    }

    void buySeedByIndex(int index) {
        if (index < 0 || index >= SEED_ORDER.length) return;
        GameState.CropDef crop = GameState.CROPS.get(SEED_ORDER[index]);
        if (crop == null) return;
        if (state.coins < crop.seedPrice) {
            toast("Не хватает монет: нужно " + crop.seedPrice);
            return;
        }
        if (state.buySeed(crop.seedId)) {
            toast("Куплено: семена (" + crop.name.toLowerCase() + ")");
            vibrate(10);
        }
    }

    void upgradeKitchen() {
        if (state.kitchenLevel >= 3) {
            toast("Кухня уже максимального уровня");
            return;
        }
        int cost = state.kitchenUpgradeCost();
        if (state.coins < cost) {
            toast("Не хватает монет: нужно " + cost);
            return;
        }
        if (state.upgradeKitchen()) {
            toast("Кухня улучшена! Плит: " + state.maxCooks());
            vibrate(25);
        }
    }

    void serveCustomer(int index) {
        if (index < 0 || index >= customers.size()) return;
        Customer c = customers.get(index);
        if (state.count(c.dish) <= 0) {
            toast("Нет такого блюда в сумке — приготовь!");
            return;
        }
        state.take(c.dish, 1);
        state.coins += c.reward;
        state.bump("serve", 1);
        notifyTaskProgress("serve", 1);
        state.save();
        customers.remove(index);
        addFloat(shopDoorX + 40, shopDoorY - 40, "+" + c.reward + " \uD83E\uDE99", 0xFFFFE08A);
        toast(c.name + " доволен! +" + c.reward + " монет");
        vibrate(18);
    }

    void plantSeed(int index) {
        if (index < 0 || index >= SEED_ORDER.length) return;
        GameState.CropDef crop = GameState.CROPS.get(SEED_ORDER[index]);
        if (crop == null) return;
        if (state.count(crop.seedId) <= 0) {
            toast("Нет семян — купи в магазине");
            return;
        }
        if (state.plant(seedPickerPlot, crop.id)) {
            addFloat(plotCenters[seedPickerPlot][0], plotCenters[seedPickerPlot][1] - 45,
                    "Посажено \uD83C\uDF31", 0xFFFFF3D0);
            toast("Посажено: " + crop.name + ". Ждём " + crop.growSeconds + " сек");
            panel = PANEL_NONE;
            vibrate(12);
        }
    }

    void tutorialNext() {
        tutorialPage++;
        if (tutorialPage >= TUTORIAL.length) {
            finishTutorial();
        }
        vibrate(6);
    }

    void finishTutorial() {
        state.tutorialSeen = true;
        state.save();
        panel = PANEL_NONE;
        tutorialPage = 0;
        nextCustomerAt = System.currentTimeMillis() + 5000L;
        toast("Удачной игры!");
    }

    // =====================================================================
    //  ОТРИСОВКА (часть 2)
    // =====================================================================

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (sw <= 0 || sh <= 0) return;
        long now = System.currentTimeMillis();
        hits.clear();

        c.drawColor(0xFFA7D89B);
        c.save();
        c.scale(worldScale, worldScale);
        c.translate(-camX, -camY);
        drawWorld(c, now);
        c.restore();

        drawDayNight(c);

        if (panel == PANEL_TUTORIAL) {
            Panels.drawTutorial(this, c);
        } else {
            drawHUD(c, now);
            if (panel == PANEL_NONE) {
                drawControls(c, now);
            } else if (panel == PANEL_INV) {
                Panels.drawInventory(this, c);
            } else if (panel == PANEL_TASKS) {
                Panels.drawTasks(this, c);
            } else if (panel == PANEL_COOK) {
                Panels.drawCooking(this, c);
            } else if (panel == PANEL_SHOP) {
                Panels.drawShop(this, c);
            } else if (panel == PANEL_SEEDS) {
                Panels.drawSeedPicker(this, c);
            }
        }
        drawToasts(c);
    }

    void drawWorld(Canvas c, long now) {
        Art.fill(wp, 0xFFA7D89B);
        c.drawRect(0, 0, WORLD_W, WORLD_H, wp);

        Art.fill(wp, 0x0DFFFFFF);
        for (float y = 0; y < WORLD_H; y += 170f) {
            c.drawRect(0, y, WORLD_W, y + 80f, wp);
        }

        Art.fill(wp, 0xFF93CE8B);
        c.drawRoundRect(new RectF(20, 20, 765, 1100), 55, 55, wp);
        Art.fill(wp, 0x1A3C6B36);
        c.drawRoundRect(new RectF(30, 24, 755, 70), 22, 22, wp);

        drawPond(c, now);
        drawPaths(c);
        drawFarm(c, now);

        Art.textOutlined(c, tp, "ЛЕС", 380, 150, 52, 0x66FFFFFF, 0x2A5A2A, Paint.Align.CENTER, true);
        Art.textOutlined(c, tp, "ФЕРМА", 1140, 190, 46, 0x66FFFFFF, 0x2A5A2A, Paint.Align.CENTER, true);

        Art.stroke(wp, 0x2E5B8A3D, 3f);
        for (float[] t : tufts) {
            float x = t[0], y = t[1];
            c.drawLine(x, y, x - 5, y - 12, wp);
            c.drawLine(x, y, x + 2, y - 15, wp);
            c.drawLine(x, y, x + 8, y - 10, wp);
        }
        for (float[] f : flowers) {
            Art.flower(c, wp, f[0], f[1], f[2]);
        }

        for (float[] b : bushes) {
            Art.bush(c, wp, b[0], b[1], b[2], (int) b[0]);
        }
        for (float[] t : trees) {
            Art.tree(c, wp, t[0], t[1], t[2], (int) t[0]);
        }

        drawKitchen(c, now);
        drawShop(c, now);
        drawNodes(c, now);

        for (int i = 0; i < customers.size(); i++) {
            drawCustomer(c, customers.get(i), i, now);
        }

        drawCat(c, px, py, 92f, facing, walkPhase, moving);

        if (nearType != INT_NONE && panel == PANEL_NONE) {
            drawHighlight(c, now);
        }

        for (Floating f : floats) {
            float age = (now - f.start) / 1300f;
            if (age < 0) age = 0;
            if (age > 1) age = 1;
            float y = f.y - age * 55f;
            int alpha = (int) (255 * (1f - age));
            int col = (f.color & 0x00FFFFFF) | (alpha << 24);
            Art.textOutlined(c, tp, f.text, f.x, y, f.size, col, 0xAA2A1A10, Paint.Align.CENTER, true);
        }

        drawAmbient(c, now);
    }

    void drawPaths(Canvas c) {
        Art.stroke(wp, 0xFFDCC28C, 118f);
        wp.setStrokeCap(Paint.Cap.ROUND);
        Path p1 = new Path();
        p1.moveTo(680, 770);
        p1.quadTo(980, 700, 1260, 810);
        c.drawPath(p1, wp);

        Path p2 = new Path();
        p2.moveTo(1130, 690);
        p2.lineTo(1160, 830);
        c.drawPath(p2, wp);

        Path p3 = new Path();
        p3.moveTo(1005, 930);
        p3.lineTo(1120, 850);
        c.drawPath(p3, wp);

        Path p4 = new Path();
        p4.moveTo(1370, 850);
        p4.lineTo(1760, 930);
        c.drawPath(p4, wp);

        Art.oval(c, wp, 1310, 860, 330, 110, 0xFFDCC28C);

        Art.stroke(wp, 0xFFEBD7A9, 78f);
        Path q1 = new Path();
        q1.moveTo(700, 770);
        q1.quadTo(990, 710, 1260, 815);
        c.drawPath(q1, wp);
        Art.oval(c, wp, 1310, 858, 290, 84, 0xFFEBD7A9);
    }

    void drawPond(Canvas c, long now) {
        Art.shadow(c, wp, pondRect.centerX(), pondRect.centerY(),
                pondRect.width() / 2f + 12, pondRect.height() / 2f + 8);
        Art.oval(c, wp, pondRect.centerX(), pondRect.centerY(),
                pondRect.width() / 2f, pondRect.height() / 2f, 0xFF76C3DF);
        Art.oval(c, wp, pondRect.centerX(), pondRect.centerY() + 6,
                pondRect.width() / 2f - 18, pondRect.height() / 2f - 14, 0xFF9FD9EC);

        Art.stroke(wp, 0x55FFFFFF, 4f);
        for (int i = 0; i < 3; i++) {
            float phase = (float) Math.sin(now / 900f + i * 2.1f);
            float rx = 55 + i * 26;
            c.drawArc(new RectF(pondRect.centerX() - rx + phase * 10,
                    pondRect.centerY() - 26 + i * 20,
                    pondRect.centerX() + rx + phase * 10,
                    pondRect.centerY() + 6 + i * 20), 20, 110, false, wp);
        }

        Art.oval(c, wp, 225, 1215, 30, 15, 0xFF5FA85C);
        Art.oval(c, wp, 420, 1300, 34, 17, 0xFF4E9A51);
        Art.circle(c, wp, 232, 1212, 4, 0xFFF7C4D8);
        Art.circle(c, wp, 428, 1297, 4, 0xFFF7C4D8);

        Art.stroke(wp, 0xFF4E8A4E, 6f);
        for (int i = 0; i < 5; i++) {
            float x = 150 + i * 22;
            c.drawLine(x, 1190, x + 4, 1130 - (i % 2) * 14, wp);
            c.drawCircle(x + 4, 1126 - (i % 2) * 14, 5, wp);
        }
        Art.stroke(wp, 0xFF6B4A2F, 5f);
        c.drawLine(505, 1170, 513, 1110, wp);
    }

    void drawFarm(Canvas c, long now) {
        Art.fill(wp, 0x1AFFFFFF);
        c.drawRoundRect(new RectF(780, 90, 1500, 720), 40, 40, wp);

        Art.stroke(wp, 0xFF8B5E3C, 9f);
        c.drawLine(820, 130, 1460, 130, wp);
        c.drawLine(820, 680, 1040, 680, wp);
        c.drawLine(1200, 680, 1460, 680, wp);
        c.drawLine(820, 130, 820, 680, wp);
        c.drawLine(1460, 130, 1460, 680, wp);
        for (float x = 820; x <= 1460; x += 64) {
            Art.fill(wp, 0xFF9C6B3F);
            c.drawRoundRect(new RectF(x - 6, 112, x + 6, 148), 4, 4, wp);
        }
        for (float x = 820; x <= 1460; x += 64) {
            if (x > 1020 && x < 1210) continue;
            Art.fill(wp, 0xFF9C6B3F);
            c.drawRoundRect(new RectF(x - 6, 662, x + 6, 698), 4, 4, wp);
        }
        Art.stroke(wp, 0xFFA9794B, 5f);
        c.drawLine(820, 148, 1460, 148, wp);
        c.drawLine(820, 662, 1460, 662, wp);

        for (int i = 0; i < 6; i++) {
            drawPlot(c, i, now);
        }
    }

    void drawPlot(Canvas c, int i, long now) {
        float cx = plotCenters[i][0];
        float cy = plotCenters[i][1];
        GameState.Plot p = state.plots.get(i);

        Art.fill(wp, 0x22000000);
        c.drawRoundRect(new RectF(cx - plotW / 2 + 4, cy - plotH / 2 + 6,
                cx + plotW / 2 + 4, cy + plotH / 2 + 6), 18, 18, wp);
        Art.fill(wp, 0xFF9C6B3F);
        c.drawRoundRect(new RectF(cx - plotW / 2, cy - plotH / 2,
                cx + plotW / 2, cy + plotH / 2), 18, 18, wp);
        Art.fill(wp, 0xFFB07E4D);
        c.drawRoundRect(new RectF(cx - plotW / 2 + 9, cy - plotH / 2 + 9,
                cx + plotW / 2 - 9, cy + plotH / 2 - 9), 12, 12, wp);

        Art.stroke(wp, 0x33804E28, 4f);
        for (int k = -1; k <= 1; k++) {
            c.drawLine(cx - plotW / 2 + 20, cy + k * 24, cx + plotW / 2 - 20, cy + k * 24, wp);
        }

        if (p.isEmpty()) {
            Art.fill(wp, 0x33FFFFFF);
            c.drawCircle(cx, cy, 10, wp);
            return;
        }

        GameState.CropDef crop = GameState.CROPS.get(p.crop);
        if (crop == null) return;
        float prog = p.progress(now);

        if (p.isReady(now)) {
            float bounce = (float) Math.sin(now / 260.0) * 5f;
            Art.circle(c, wp, cx, cy - 10 + bounce, 34, 0x33FFE08A);
            Art.emoji(c, tp, crop.emoji, cx, cy - 14 + bounce, 46);
        } else {
            float height = 18 + prog * 32;
            Art.stroke(wp, 0xFF3E7E3C, 6f);
            c.drawLine(cx, cy + 14, cx, cy + 14 - height, wp);
            Art.fill(wp, 0xFF5FA85C);
            c.drawOval(new RectF(cx - 18, cy + 2 - height, cx - 2, cy + 12 - height), wp);
            c.drawOval(new RectF(cx + 2, cy + 8 - height, cx + 18, cy + 18 - height), wp);
            if (prog > 0.55f) {
                c.drawOval(new RectF(cx - 14, cy - 12 - height, cx, cy - 2 - height), wp);
            }
            float bw = plotW - 36;
            float bx = cx - bw / 2;
            float by = cy + plotH / 2 + 9;
            Art.roundRect(c, wp, bx, by, bx + bw, by + 8, 4, 0x66000000);
            Art.roundRect(c, wp, bx, by, bx + bw * prog, by + 8, 4, 0xFF8FD98B);
            Art.text(c, tp, p.secondsLeft(now) + "с", cx, by - 3, 15,
                    0xCCFFFFFF, Paint.Align.CENTER, true);
        }
    }

    void drawNodes(Canvas c, long now) {
        for (int i = 0; i < nodes.size(); i++) {
            GNode n = nodes.get(i);
            float bob = (float) Math.sin(now / 520.0 + n.seed) * 4f;
            if (now < n.respawnAt) {
                float left = (n.respawnAt - now) / (float) respawnMs(n.type);
                if (left < 0) left = 0;
                Art.fill(wp, 0x1F000000);
                c.drawCircle(n.x, n.y, 16, wp);
                Art.stroke(wp, 0x406B8A4A, 4f);
                c.drawArc(new RectF(n.x - 16, n.y - 16, n.x + 16, n.y + 16),
                        -90, 360 * (1f - left), false, wp);
            } else {
                Art.shadow(c, wp, n.x, n.y + 22, 26, 9);
                Art.circle(c, wp, n.x, n.y + bob, 25, 0xE6FFF8E7);
                GameState.ItemDef def = GameState.ITEMS.get(n.type);
                if (def != null) Art.emoji(c, tp, def.emoji, n.x, n.y + bob - 2, 34);
                if (nearType == INT_NODE && nearIndex == i && panel == PANEL_NONE) {
                    Art.stroke(wp, 0xAAFFE08A, 5f);
                    c.drawCircle(n.x, n.y + bob, 31 + (float) Math.sin(now / 180.0) * 3f, wp);
                }
            }
        }
    }

    void drawKitchen(Canvas c, long now) {
        float l = kitchenRect.left, t = kitchenRect.top;
        float r = kitchenRect.right, b = kitchenRect.bottom;
        Art.shadow(c, wp, (l + r) / 2f, b - 4, (r - l) / 2f + 14, 26);

        Art.fill(wp, 0xFF8A5A38);
        c.drawRoundRect(new RectF(l, t, r, b), 26, 26, wp);
        Art.fill(wp, 0xFFD9A66D);
        c.drawRoundRect(new RectF(l + 12, t + 12, r - 12, b - 40), 20, 20, wp);

        Art.stroke(wp, 0x1F6E4526, 3f);
        for (float y = t + 40; y < b - 70; y += 34) {
            c.drawLine(l + 22, y, r - 22, y, wp);
        }
        for (float x = l + 60; x < r - 30; x += 56) {
            c.drawLine(x, t + 24, x, b - 60, wp);
        }

        Art.fill(wp, 0xFF7A4E2D);
        c.drawRoundRect(new RectF(l + 60, t + 46, l + 112, t + 120), 8, 8, wp);
        Art.fill(wp, 0xFF5F3A20);
        c.drawRoundRect(new RectF(l + 54, t + 38, l + 118, t + 60), 8, 8, wp);
        for (int i = 0; i < 3; i++) {
            float p = ((now / 1400f) + i * 0.33f) % 1f;
            float s = 10 + p * 22;
            int alpha = (int) (90 * (1f - p));
            Art.circle(c, wp, l + 86 + (float) Math.sin(p * 6) * 8, t + 34 - p * 70, s,
                    (alpha << 24) | 0xFFFFFF);
        }

        Art.fill(wp, 0xFFF3E0BE);
        c.drawRoundRect(new RectF(l + 120, t - 18, r - 120, t + 30), 14, 14, wp);
        Art.fill(wp, 0xFF7A4E2D);
        c.drawRoundRect(new RectF(kitchenDoorX - 42, t - 12, kitchenDoorX + 42, t + 26), 10, 10, wp);
        Art.fill(wp, 0xFF3F2A18);
        c.drawRoundRect(new RectF(kitchenDoorX - 30, t - 4, kitchenDoorX + 30, t + 24), 6, 6, wp);
        Art.circle(c, wp, kitchenDoorX + 20, t + 10, 3, 0xFFF2B43C);
        Art.fill(wp, 0xFFE8834A);
        c.drawRoundRect(new RectF(kitchenDoorX - 58, t - 30, kitchenDoorX + 58, t - 8), 8, 8, wp);
        Art.text(c, tp, "ВХОД", kitchenDoorX, t + 2, 13, 0xFFF3E0BE, Paint.Align.CENTER, true);

        Art.fill(wp, 0xFF6B4226);
        c.drawRoundRect(new RectF((l + r) / 2f - 105, t + 80, (l + r) / 2f + 105, t + 138), 14, 14, wp);
        Art.fill(wp, 0x33FFFFFF);
        c.drawRoundRect(new RectF((l + r) / 2f - 98, t + 86, (l + r) / 2f + 98, t + 132), 10, 10, wp);
        Art.text(c, tp, "КУХНЯ", (l + r) / 2f, t + 122, 28, 0xFFFFF3DA, Paint.Align.CENTER, true);

        Art.fill(wp, 0xFF6B4226);
        c.drawRoundRect(new RectF(r - 120, t + 190, r - 40, t + 270), 10, 10, wp);
        boolean night = isNight();
        Art.fill(wp, night ? 0xFFFFD88A : 0xFFAFE2F2);
        c.drawRoundRect(new RectF(r - 112, t + 198, r - 48, t + 262), 7, 7, wp);
        Art.emoji(c, tp, "\uD83C\uDF72", r - 80, t + 232, 34);

        Art.emoji(c, tp, "\uD83E\uDD54", l + 42, b - 56, 34);
        Art.emoji(c, tp, "\uD83C\uDF45", l + 82, b - 52, 28);
    }

    void drawShop(Canvas c, long now) {
        float l = shopRect.left, t = shopRect.top;
        float r = shopRect.right, b = shopRect.bottom;
        Art.shadow(c, wp, (l + r) / 2f, b - 4, (r - l) / 2f + 14, 26);

        Art.fill(wp, 0xFF6E8F86);
        c.drawRoundRect(new RectF(l, t, r, b), 26, 26, wp);
        Art.fill(wp, 0xFFF0DEB4);
        c.drawRoundRect(new RectF(l + 12, t + 12, r - 12, b - 36), 20, 20, wp);

        Art.fill(wp, 0xFF57B8A6);
        c.drawRoundRect(new RectF(l + 20, t + 24, r - 20, b - 120), 16, 16, wp);
        Art.fill(wp, 0x22FFFFFF);
        for (float x = l + 40; x < r - 40; x += 90) {
            c.drawRect(x, t + 30, x + 42, b - 126, wp);
        }

        float awY = t - 16;
        for (int i = 0; i < 10; i++) {
            float awL = l + 90 + i * ((r - l - 180) / 10f);
            float awR = awL + (r - l - 180) / 10f;
            Art.fill(wp, (i % 2 == 0) ? 0xFF57B8A6 : 0xFFFFF3DA);
            c.drawRect(awL, awY, awR, awY + 34, wp);
            Art.circle(c, wp, (awL + awR) / 2f, awY + 34, (awR - awL) / 2f,
                    (i % 2 == 0) ? 0xFF57B8A6 : 0xFFFFF3DA);
        }

        Art.fill(wp, 0xFF3F5C55);
        c.drawRoundRect(new RectF(shopDoorX - 40, t - 8, shopDoorX + 40, t + 34), 10, 10, wp);
        Art.fill(wp, 0xFFF2E6C8);
        c.drawRoundRect(new RectF(shopDoorX - 10, t + 4, shopDoorX + 10, t + 28), 4, 4, wp);
        Art.text(c, tp, "ОТКРЫТО", shopDoorX, t - 26, 13, 0xFF2F5A52, Paint.Align.CENTER, true);

        Art.fill(wp, 0xFF3D6B62);
        c.drawRoundRect(new RectF((l + r) / 2f - 135, t + 86, (l + r) / 2f + 135, t + 148), 16, 16, wp);
        Art.text(c, tp, "МАГАЗИН", (l + r) / 2f, t + 134, 30, 0xFFFFF3DA, Paint.Align.CENTER, true);

        for (int i = 0; i < 2; i++) {
            float wx = l + 90 + i * 240;
            Art.fill(wp, 0xFF3D6B62);
            c.drawRoundRect(new RectF(wx, t + 190, wx + 170, t + 280), 10, 10, wp);
            Art.fill(wp, isNight() ? 0xFFFFD88A : 0xFFAFE2F2);
            c.drawRoundRect(new RectF(wx + 8, t + 198, wx + 162, t + 272), 7, 7, wp);
            Art.emoji(c, tp, i == 0 ? "\uD83C\uDF70" : "\uD83C\uDF75", wx + 85, t + 236, 36);
        }

        Art.fill(wp, 0xFFB07E4D);
        c.drawRoundRect(new RectF(r - 150, b - 86, r - 56, b - 20), 8, 8, wp);
        Art.stroke(wp, 0xFF8A5A38, 4f);
        c.drawLine(r - 150, b - 62, r - 56, b - 62, wp);
        c.drawLine(r - 150, b - 42, r - 56, b - 42, wp);
        Art.emoji(c, tp, "\uD83E\uDD55", r - 104, b - 52, 28);
    }

    void drawCustomer(Canvas c, Customer cu, int index, long now) {
        float x = 1620 + index * 145;
        float y = 880;
        int[] col = CAT_COLORS[cu.color % CAT_COLORS.length];
        float bob = (float) Math.sin(now / 700.0 + cu.bobSeed) * 2f;
        Art.cat(c, wp, tp, x, y + bob, 74f, col[0], col[1], col[2], 0, false, 1, false);

        GameState.Recipe r = GameState.RECIPES.get(cu.dish);
        if (r == null) return;
        float bx = x;
        float by = y - 155f + bob;
        Art.fill(wp, 0x22000000);
        c.drawRoundRect(new RectF(bx - 36, by - 30, bx + 36, by + 34), 16, 16, wp);
        Art.fill(wp, 0xFFFFFBF2);
        c.drawRoundRect(new RectF(bx - 34, by - 32, bx + 34, by + 32), 15, 15, wp);
        Path tip = new Path();
        tip.moveTo(bx - 8, by + 30);
        tip.lineTo(bx + 8, by + 30);
        tip.lineTo(bx, by + 44);
        tip.close();
        c.drawPath(tip, wp);
        Art.emoji(c, tp, r.emoji, bx, by - 8, 30);

        float left = (cu.endAt - now) / (float) cu.patienceMs;
        left = clamp(left, 0f, 1f);
        Art.roundRect(c, wp, bx - 26, by + 20, bx + 26, by + 26, 3,
                left > 0.35f ? 0x555FA85C : 0x66D9534F);
        Art.roundRect(c, wp, bx - 26, by + 20, bx - 26 + 52 * left, by + 26, 3,
                left > 0.35f ? 0xFF5FA85C : 0xFFD9534F);
    }

    void drawHighlight(Canvas c, long now) {
        float hx = 0, hy = 0;
        float labelY;
        String label = "";
        if (nearType == INT_NODE) {
            GNode n = nodes.get(nearIndex);
            hx = n.x;
            hy = n.y;
            labelY = hy - 58f;
            GameState.ItemDef def = GameState.ITEMS.get(n.type);
            label = (def == null ? "" : def.emoji + " " + def.name + " — собрать");
            Art.stroke(wp, 0x99FFE08A, 4f);
            c.drawCircle(hx, hy + 20, 44 + (float) Math.sin(now / 200.0) * 3f, wp);
        } else if (nearType == INT_PLOT) {
            hx = plotCenters[nearIndex][0];
            hy = plotCenters[nearIndex][1];
            GameState.Plot p = state.plots.get(nearIndex);
            if (p.isEmpty()) label = "\uD83C\uDF31 Пустая грядка — посадить";
            else if (p.isReady(now)) {
                GameState.CropDef crop = GameState.CROPS.get(p.crop);
                label = (crop == null ? "" : crop.emoji + " " + crop.name + " — собрать урожай");
            } else {
                label = "\uD83C\uDF31 Растёт... " + p.secondsLeft(now) + " сек";
            }
            labelY = hy - plotH / 2f - 34f;
            Art.stroke(wp, 0xAAFFE08A, 5f);
            c.drawRoundRect(new RectF(hx - plotW / 2 - 5, hy - plotH / 2 - 5,
                    hx + plotW / 2 + 5, hy + plotH / 2 + 5), 20, 20, wp);
        } else if (nearType == INT_KITCHEN) {
            hx = kitchenDoorX;
            hy = kitchenDoorY - 40;
            labelY = hy - 44;
            label = "\uD83D\uDC37 Кухня — открыть";
            Art.stroke(wp, 0x99FFE08A, 4f);
            c.drawCircle(hx, hy, 44 + (float) Math.sin(now / 200.0) * 3f, wp);
        } else if (nearType == INT_SHOP) {
            hx = shopDoorX;
            hy = shopDoorY - 40;
            labelY = hy - 44;
            label = "\uD83C\uDFEA Магазин — открыть";
            Art.stroke(wp, 0x99FFE08A, 4f);
            c.drawCircle(hx, hy, 44 + (float) Math.sin(now / 200.0) * 3f, wp);
        } else {
            return;
        }
        Art.textOutlined(c, tp, label, hx, labelY, 24, 0xFFFFF6D8, 0xAA3A2A18, Paint.Align.CENTER, true);
    }

    void drawAmbient(Canvas c, long now) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean night = hour >= 21 || hour < 5;
        if (night) {
            for (int i = 0; i < 18; i++) {
                float x = 120 + (i * 271) % (int) WORLD_W;
                float y = 200 + (i * 173) % (int) (WORLD_H - 300);
                float ph = now / 700f + i;
                float fx = x + (float) Math.sin(ph) * 22;
                float fy = y + (float) Math.sin(ph * 1.7f) * 16;
                int a = 90 + (int) (60 * (0.5f + 0.5f * Math.sin(ph * 2.3f)));
                Art.circle(c, wp, fx, fy, 4, (a << 24) | 0xFFFFE08A);
            }
        } else {
            for (int i = 0; i < 7; i++) {
                float x = 180 + (i * 317) % (int) WORLD_W;
                float y = 180 + (i * 199) % (int) (WORLD_H - 400);
                float ph = now / 900f + i * 1.7f;
                float fx = x + (float) Math.sin(ph) * 60;
                float fy = y + (float) Math.sin(ph * 1.6f) * 40;
                Art.butterfly(c, wp, fx, fy, 22, ph);
            }
        }
    }

    void drawDayNight(Canvas c) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int minute = Calendar.getInstance().get(Calendar.MINUTE);
        float h = hour + minute / 60f;
        float daylight;
        if (h >= 7f && h <= 17f) daylight = 1f;
        else if (h > 17f && h < 21f) daylight = 1f - (h - 17f) / 4f;
        else if (h >= 21f || h < 5f) daylight = 0f;
        else daylight = (h - 5f) / 2f;

        if (h > 17f && h < 21f) {
            float sunset = (float) Math.sin((h - 17f) / 4f * Math.PI) * 0.16f;
            Art.fill(ui, ((int) (sunset * 255) << 24) | 0xFF9A55);
            c.drawRect(0, 0, sw, sh, ui);
        }
        float night = (1f - daylight) * 0.38f;
        if (night > 0.01f) {
            Art.fill(ui, ((int) (night * 255) << 24) | 0x1B2350);
            c.drawRect(0, 0, sw, sh, ui);
        }
    }

    boolean isNight() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 20 || hour < 6;
    }

    // =====================================================================
    //  HUD, УПРАВЛЕНИЕ, ХЕЛПЕРЫ (часть 3)
    // =====================================================================

    void drawHUD(Canvas c, long now) {
        float top = safeT + hudPad;
        float hh = hudH;
        float pad = hudPad;
        float gap = hudGap;
        float coinCy = top + hh / 2f;

        // Адаптивные ширины: на узком экране/с вырезом группы сжимаются,
        // поэтому левая (монеты, день) и правая (Задания, Сумка) не пересекутся.
        float cw = hudCoinW;
        float dw = hudDayW;
        float invW = hudInvW;
        float taskW = hudTasksW;
        float avail = sw - safeL - safeR;
        float need = pad * 2f + cw + gap + dw + dp(24) + taskW + gap + invW;
        if (need > avail) {
            float k = Math.max(0.55f, (avail - dp(12)) / (need - dp(12)));
            cw *= k;
            dw *= k;
            invW *= k;
            taskW *= k;
            gap = Math.max(dp(4), gap * k);
        }

        uiPill(c, safeL + pad, top, safeL + pad + cw, top + hh);
        float coinCx = safeL + pad + hh * 0.52f;
        float coinR = hh * 0.30f;
        Art.circle(c, ui, coinCx, coinCy, coinR, 0xFFD9A128);
        Art.circle(c, ui, coinCx, coinCy, coinR * 0.78f, 0xFFF7CA55);
        txt(c, "М", coinCx, coinCy + hh * 0.10f, hh * 0.25f, 0xFF8A5A20,
                Paint.Align.CENTER, true);
        txt(c, String.valueOf(state.coins), safeL + pad + hh * 0.98f,
                coinCy + hh * 0.14f, hh * 0.38f, COL_TEXT, Paint.Align.LEFT, true);

        float dx = safeL + pad + cw + gap;
        uiPill(c, dx, top, dx + dw, top + hh);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String icon = (hour >= 19 || hour < 6) ? "\uD83C\uDF19" : "\u2600\uFE0F";
        Art.emoji(c, tp, icon, dx + hh * 0.45f, coinCy, hh * 0.36f);
        txt(c, "День " + state.dayNumber, dx + hh * 0.75f, coinCy + hh * 0.11f,
                hh * 0.31f, COL_TEXT, Paint.Align.LEFT, true);

        float invX2 = sw - safeR - pad;
        float invX1 = invX2 - invW;
        float taskX2 = invX1 - gap;
        float taskX1 = taskX2 - taskW;

        uiPill(c, taskX1, top, taskX2, top + hh);
        Art.emoji(c, tp, "\uD83D\uDCCB", taskX1 + hh * 0.42f, coinCy, hh * 0.38f);
        txt(c, "Задания", taskX1 + hh * 0.74f, coinCy + hh * 0.11f, hh * 0.30f,
                COL_TEXT, Paint.Align.LEFT, true);
        boolean hasClaim = false;
        for (GameState.DailyTask t : state.tasks) {
            if (state.canClaim(t)) hasClaim = true;
        }
        if (hasClaim) {
            Art.circle(c, ui, taskX2 - dp(10), top + dp(9), dp(6), COL_RED);
            Art.circle(c, ui, taskX2 - dp(10), top + dp(9), dp(2.5f), 0xFFFFFFFF);
        }
        addHit(taskX1, top, taskX2, top + hh, "tasks", 0);

        uiPill(c, invX1, top, invX2, top + hh);
        Art.emoji(c, tp, "\uD83C\uDF92", invX1 + hh * 0.42f, coinCy, hh * 0.38f);
        txt(c, "Сумка", invX1 + hh * 0.74f, coinCy + hh * 0.11f, hh * 0.30f,
                COL_TEXT, Paint.Align.LEFT, true);
        addHit(invX1, top, invX2, top + hh, "inv", 0);

        String hint;
        if (nearType == INT_NODE) {
            GameState.ItemDef def = GameState.ITEMS.get(nodes.get(nearIndex).type);
            hint = "Нажми «Собрать»: " + (def == null ? "" : def.name);
        } else if (nearType == INT_PLOT) {
            GameState.Plot p = state.plots.get(nearIndex);
            if (p.isEmpty()) hint = "Пустая грядка: посади семена";
            else if (p.isReady(now)) hint = "Урожай готов — собери!";
            else hint = "Растёт... осталось " + p.secondsLeft(now) + " сек";
        } else if (nearType == INT_KITCHEN) {
            hint = "Кухня: готовь блюда";
        } else if (nearType == INT_SHOP) {
            hint = "Магазин: гости, семена, улучшения";
        } else {
            hint = "Иди по карте, собирай продукты и веди хозяйство";
        }
        float joystickExtent = joystickMarginX + joystickRadius;
        float actionExtent = actionMarginX + actionRadius;
        float maxByControls = sw - safeL - safeR
                - 2f * Math.max(joystickExtent, actionExtent) - dp(28);
        float hintW = Math.min(hintMaxW, maxByControls);
        if (hintW < dp(140)) hintW = dp(140);
        float hy = sh - safeB - hintBottom;
        Art.roundRect(c, ui, sw / 2 - hintW / 2, hy - dp(15),
                sw / 2 + hintW / 2, hy + dp(13), dp(14), 0xAA2A1A10);
        fitText(c, hint, sw / 2, hy + dp(4), hintW - dp(18), dp(11.5f),
                0xFFFFF3DA, Paint.Align.CENTER, false);
    }

    /** Рисует векторного кота: x,y — точка «под лапами» (центр тени). */
    void drawCat(Canvas c, float x, float y, float s, int facing,
                 float walk, boolean moving) {
        if (catDrawable == null) return;
        Art.shadow(c, ui, x, y - s * 0.02f, s * 0.42f, s * 0.12f);
        float bob = moving ? (float) Math.sin(walk) * s * 0.03f : 0f;
        // 1.3*s — старый силуэт занимал ~1.15*s над лапами; вписываем так же.
        float side = s * 1.30f;
        // по viewport контент кончается на y=306/320 → сдвигаем, чтобы лапы
        // векторного кота стояли ровно на точке якоря.
        float pad = side * (14f / 320f);
        c.save();
        c.translate(x, y - bob);
        if (facing < 0) c.scale(-1f, 1f);
        catDrawable.setBounds(Math.round(-side / 2f), Math.round(-side + pad),
                Math.round(side / 2f), Math.round(pad));
        catDrawable.draw(c);
        c.restore();
    }

    void uiPill(Canvas c, float l, float t, float r, float b) {
        Art.roundRect(c, ui, l, t + dp(2), r, b + dp(3), (b - t) / 2f, 0x22000000);
        Art.roundRect(c, ui, l, t, r, b, (b - t) / 2f, 0xEEFFF9EF);
    }

    void drawControls(Canvas c, long now) {
        float bx = joyActive ? joyBaseX : (safeL + joystickMarginX);
        float by = joyActive ? joyBaseY : (sh - safeB - controlsBottom);
        float rad = joyRadiusPx;
        Art.circle(c, ui, bx, by, rad, joyActive ? 0x66FFFFFF : 0x3DFFFFFF);
        Art.stroke(ui, 0x99FFF6E0, dp(3));
        c.drawCircle(bx, by, rad, ui);
        Art.circle(c, ui, bx, by, rad * 0.42f, 0x2EFFF6E0);
        float kx = joyActive ? joyKnobX : bx;
        float ky = joyActive ? joyKnobY : by;
        Art.circle(c, ui, kx, ky + dp(2), rad * 0.36f, 0x44000000);
        Art.circle(c, ui, kx, ky, rad * 0.36f, 0xE6FFF3DA);
        Art.emoji(c, tp, "\uD83D\uDC3E", kx, ky, dp(20));

        String label = "Действие";
        String icon = "\uD83D\uDC3E";
        int bg = 0xE6FFF3DA;
        int fg = COL_ACCENT_DARK;
        if (nearType == INT_NODE) {
            GameState.ItemDef def = GameState.ITEMS.get(nodes.get(nearIndex).type);
            icon = def == null ? "\uD83C\uDF3F" : def.emoji;
            label = "Собрать";
            bg = COL_GREEN;
            fg = 0xFFFFFFFF;
        } else if (nearType == INT_PLOT) {
            GameState.Plot p = state.plots.get(nearIndex);
            if (p.isEmpty()) {
                icon = "\uD83C\uDF31";
                label = "Посадить";
                bg = COL_ACCENT;
                fg = 0xFFFFFFFF;
            } else if (p.isReady(now)) {
                GameState.CropDef crop = GameState.CROPS.get(p.crop);
                icon = crop == null ? "\uD83E\uDD55" : crop.emoji;
                label = "Урожай";
                bg = COL_GREEN;
                fg = 0xFFFFFFFF;
            } else {
                icon = "\u23F3";
                label = "Растёт";
                bg = 0xCCEFE5D2;
                fg = COL_TEXT_SOFT;
            }
        } else if (nearType == INT_KITCHEN) {
            icon = "\uD83C\uDF73";
            label = "Кухня";
            bg = COL_ACCENT;
            fg = 0xFFFFFFFF;
        } else if (nearType == INT_SHOP) {
            icon = "\uD83C\uDFEA";
            label = "Магазин";
            bg = 0xFF57B8A6;
            fg = 0xFFFFFFFF;
        }

        if (nearType != INT_NONE) {
            Art.stroke(ui, 0x55FFE08A, dp(3));
            c.drawCircle(actCX, actCY, actR + dp(5) + (float) Math.sin(now / 220.0) * dp(3), ui);
        }
        Art.circle(c, ui, actCX, actCY + dp(3), actR, 0x44000000);
        Art.circle(c, ui, actCX, actCY, actR, bg);
        Art.stroke(ui, 0xCCFFF6E0, dp(3));
        c.drawCircle(actCX, actCY, actR, ui);
        Art.emoji(c, tp, icon, actCX, actCY - dp(13), dp(26));
        fitText(c, label, actCX, actCY + dp(22), actR * 2 - dp(12), dp(12.5f),
                fg, Paint.Align.CENTER, true);
    }

    void drawToasts(Canvas c) {
        if (toasts.isEmpty()) return;
        long now = System.currentTimeMillis();
        int start = Math.max(0, toasts.size() - 3);
        float y = safeT + toastTop;
        for (int i = start; i < toasts.size(); i++) {
            Toast t = toasts.get(i);
            float age = (now - t.start) / 1000f;
            float alpha = 1f;
            if (age < 0.15f) alpha = age / 0.15f;
            else if (age > 2.6f) alpha = Math.max(0f, 1f - (age - 2.6f) / 0.7f);
            int a = (int) (alpha * 210);
            if (a <= 4) continue;
            float w = Math.min(sw - safeL - safeR - dp(40), toastMaxW);
            float h = toastH;
            Art.roundRect(c, ui, sw / 2 - w / 2, y, sw / 2 + w / 2, y + h,
                    dp(17), (a << 24) | 0x2A1A10);
            fitText(c, t.text, sw / 2, y + h / 2 + dp(4.5f), w - dp(26), dp(12),
                    ((int) (alpha * 255) << 24) | 0xFFF3DA, Paint.Align.CENTER, true);
            y += h + dp(6);
        }
    }

    // ---------- общие хелперы ----------

    float dp(float v) {
        return v * dens;
    }

    void addHit(float l, float t, float r, float b, String action, int data) {
        hits.add(new Hit(l, t, r, b, action, data));
    }

    void txt(Canvas c, String s, float x, float baseline, float sizeDp, int color,
             Paint.Align align, boolean bold) {
        Art.text(c, tp, s, x, baseline, textPx(sizeDp), color, align, bold);
    }

    void fitText(Canvas c, String s, float x, float baseline, float maxW, float sizeDp,
                 int color, Paint.Align align, boolean bold) {
        if (s == null) return;
        float size = textPx(sizeDp);
        tp.setStyle(Paint.Style.FILL);
        tp.setColor(color);
        tp.setTextAlign(align);
        tp.setTypeface(android.graphics.Typeface.create("sans-serif",
                bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL));
        tp.setTextSize(size);
        while (size > textPx(dp(7)) && tp.measureText(s) > maxW) {
            size -= textPx(dp(0.5f));
            tp.setTextSize(size);
        }
        c.drawText(s, x, baseline, tp);
    }

    float wrapText(Canvas c, String text, float x, float baseline, float maxW,
                   float sizeDp, int color, boolean bold, int maxLines) {
        float size = textPx(sizeDp);
        tp.setStyle(Paint.Style.FILL);
        tp.setColor(color);
        tp.setTextAlign(Paint.Align.LEFT);
        tp.setTypeface(android.graphics.Typeface.create("sans-serif",
                bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL));
        tp.setTextSize(size);
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineNo = 0;
        float yy = baseline;
        float lh = size * 1.2f;
        for (String w : words) {
            String cand = line.length() == 0 ? w : line + " " + w;
            if (tp.measureText(cand) > maxW && line.length() > 0) {
                c.drawText(line.toString(), x, yy, tp);
                line.setLength(0);
                line.append(w);
                lineNo++;
                yy += lh;
                if (lineNo >= maxLines) {
                    return (lineNo) * lh;
                }
            } else {
                line.setLength(0);
                line.append(cand);
            }
        }
        if (line.length() > 0 && lineNo < maxLines) {
            String last = line.toString();
            while (tp.measureText(last) > maxW && last.length() > 3) {
                last = last.substring(0, last.length() - 2);
            }
            c.drawText(last, x, yy, tp);
            yy += lh;
        }
        return yy - baseline;
    }

    void btn(Canvas c, String label, float l, float t, float r, float b,
             int bg, int fg, String action, int data) {
        float rad = (b - t) / 2f;
        Art.roundRect(c, ui, l, t + dp(2), r, b + dp(3), rad, 0x33000000);
        Art.roundRect(c, ui, l, t, r, b, rad, bg);
        fitText(c, label, (l + r) / 2f, (t + b) / 2f + dp(4.2f),
                (r - l) - dp(8), dp(12), fg, Paint.Align.CENTER, true);
        addHit(l, t, r, b, action, data);
    }

    void tabBtn(Canvas c, String label, float l, float t, float r, float b,
                boolean active, String action, int data) {
        int bg = active ? COL_BROWN : 0xFFF1E4CF;
        int fg = active ? 0xFFFFF3DA : COL_TEXT_SOFT;
        Art.roundRect(c, ui, l, t + dp(2), r, b + dp(2), (b - t) / 2f, 0x22000000);
        Art.roundRect(c, ui, l, t, r, b, (b - t) / 2f, bg);
        fitText(c, label, (l + r) / 2f, (t + b) / 2f + dp(4f),
                (r - l) - dp(12), dp(12), fg, Paint.Align.CENTER, true);
        addHit(l, t, r, b, action, data);
    }

    void uiBar(Canvas c, float l, float t, float r, float h, float pct,
               int bg, int fg) {
        pct = clamp(pct, 0f, 1f);
        Art.roundRect(c, ui, l, t, r, t + h, h / 2f, bg);
        if (pct > 0.01f) {
            Art.roundRect(c, ui, l, t, l + (r - l) * pct, t + h, h / 2f, fg);
        }
    }

    void beginPanel(Canvas c, String title, String subtitle) {
        Art.fill(ui, 0xC020140C);
        c.drawRect(0, 0, sw, sh, ui);

        float maxW = panelMaxW;
        float l = Math.max(safeL + panelMargin, (sw - maxW) / 2f);
        float r = Math.min(sw - safeR - panelMargin, l + maxW);
        float t = safeT + panelMargin;
        float b = sh - safeB - panelMargin;
        panelCard.set(l, t, r, b);

        Art.roundRect(c, ui, l, t + dp(4), r, b + dp(5), panelCorner, 0x55000000);
        Art.roundRect(c, ui, l, t, r, b, panelCorner, COL_CARD);

        Art.roundRect(c, ui, l, t, r, t + panelHeaderH, panelCorner, COL_BROWN);
        Art.fill(ui, COL_BROWN);
        c.drawRect(l, t + panelHeaderH - dp(14), r, t + panelHeaderH, ui);

        fitText(c, title, l + dp(20), t + panelHeaderH - dp(21),
                (r - l) * 0.5f - dp(24), dp(19), COL_CREAM, Paint.Align.LEFT, true);
        if (subtitle != null && subtitle.length() > 0) {
            fitText(c, subtitle, r - dp(58), t + panelHeaderH - dp(22),
                    (r - l) * 0.42f, dp(11), 0xCCFFF3DA, Paint.Align.RIGHT, false);
        }

        float cx = r - dp(26);
        float cy = t + panelHeaderH / 2f;
        Art.circle(c, ui, cx, cy, dp(14), 0x33FFFFFF);
        Art.stroke(ui, 0xFFFFF3DA, dp(2));
        c.drawLine(cx - dp(5), cy - dp(5), cx + dp(5), cy + dp(5), ui);
        c.drawLine(cx + dp(5), cy - dp(5), cx - dp(5), cy + dp(5), ui);
        addHit(cx - dp(22), cy - dp(22), cx + dp(22), cy + dp(22), "close", 0);
    }

    float contentLeft() {
        return panelCard.left + dp(16);
    }

    float contentRight() {
        return panelCard.right - dp(16);
    }

    float contentTop() {
        return panelCard.top + panelHeaderH + dp(4);
    }

    float contentBottom() {
        return panelCard.bottom - dp(12);
    }
}


