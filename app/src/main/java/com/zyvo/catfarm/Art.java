package com.zyvo.catfarm;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Простая «мультяшная» графика: кот, деревья, кусты, цветы, эмодзи. */
public class Art {

    public static final int PAW = 0xFF6B4A2F;

    static void fill(Paint p, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
    }

    static void stroke(Paint p, int color, float width) {
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(width);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    static void oval(Canvas c, Paint p, float cx, float cy, float rx, float ry, int color) {
        fill(p, color);
        c.drawOval(new RectF(cx - rx, cy - ry, cx + rx, cy + ry), p);
    }

    static void circle(Canvas c, Paint p, float cx, float cy, float r, int color) {
        fill(p, color);
        c.drawCircle(cx, cy, r, p);
    }

    static void roundRect(Canvas c, Paint p, float l, float t, float r, float b, float rad, int color) {
        fill(p, color);
        c.drawRoundRect(new RectF(l, t, r, b), rad, rad, p);
    }

    static void text(Canvas c, Paint tp, String text, float x, float y, float size,
                     int color, Paint.Align align, boolean bold) {
        tp.setStyle(Paint.Style.FILL);
        tp.setColor(color);
        tp.setTextSize(size);
        tp.setTextAlign(align);
        tp.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        c.drawText(text, x, y, tp);
    }

    static void textOutlined(Canvas c, Paint tp, String text, float x, float y, float size,
                             int color, int outline, Paint.Align align, boolean bold) {
        tp.setTextSize(size);
        tp.setTextAlign(align);
        tp.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        tp.setStyle(Paint.Style.STROKE);
        tp.setStrokeWidth(Math.max(2f, size * 0.09f));
        tp.setColor(outline);
        c.drawText(text, x, y, tp);
        tp.setStyle(Paint.Style.FILL);
        tp.setColor(color);
        c.drawText(text, x, y, tp);
    }

    static void emoji(Canvas c, Paint tp, String emoji, float cx, float cy, float size) {
        tp.setStyle(Paint.Style.FILL);
        tp.setTextSize(size);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTypeface(Typeface.DEFAULT);
        c.drawText(emoji, cx, cy + size * 0.36f, tp);
    }

    static void shadow(Canvas c, Paint p, float x, float y, float rx, float ry) {
        oval(c, p, x, y, rx, ry, 0x2A000000);
    }

    /**
     * Рисует кота. x,y — точка «под лапами» (центр тени).
     */
    static void cat(Canvas c, Paint p, Paint tp, float x, float y, float s,
                    int body, int belly, int dark, float walk, boolean blink,
                    int facing, boolean collar) {
        c.save();
        c.translate(x, y);

        // тень
        shadow(c, p, 0, -s * 0.02f, s * 0.42f, s * 0.12f);

        if (facing < 0) c.scale(-1f, 1f);

        float bob = (float) Math.sin(walk) * s * 0.03f;
        c.translate(0, -bob);
        float swing = (float) Math.sin(walk) * s * 0.06f;

        // хвост
        stroke(p, body, s * 0.095f);
        Path tail = new Path();
        tail.moveTo(-s * 0.22f, -s * 0.48f);
        tail.cubicTo(-s * 0.58f, -s * 0.46f, -s * 0.66f, -s * 0.74f, -s * 0.46f, -s * 0.92f);
        c.drawPath(tail, p);
        stroke(p, dark, s * 0.035f);
        c.drawLine(-s * 0.58f, -s * 0.66f, -s * 0.62f, -s * 0.72f, p);

        // лапы
        fill(p, dark);
        c.drawRoundRect(new RectF(-s * 0.24f + swing, -s * 0.22f, -s * 0.12f + swing, s * 0.01f),
                s * 0.055f, s * 0.055f, p);
        c.drawRoundRect(new RectF(s * 0.08f - swing, -s * 0.22f, s * 0.20f - swing, s * 0.01f),
                s * 0.055f, s * 0.055f, p);
        fill(p, body);
        c.drawRoundRect(new RectF(-s * 0.20f - swing * 0.6f, -s * 0.24f, -s * 0.08f - swing * 0.6f, s * 0.01f),
                s * 0.055f, s * 0.055f, p);
        c.drawRoundRect(new RectF(s * 0.04f + swing * 0.6f, -s * 0.24f, s * 0.16f + swing * 0.6f, s * 0.01f),
                s * 0.055f, s * 0.055f, p);

        // тело
        oval(c, p, 0, -s * 0.44f, s * 0.34f, s * 0.25f, body);
        oval(c, p, s * 0.01f, -s * 0.35f, s * 0.20f, s * 0.15f, belly);
        // полоски на теле
        stroke(p, dark, s * 0.035f);
        c.drawLine(-s * 0.11f, -s * 0.61f, -s * 0.04f, -s * 0.49f, p);
        c.drawLine(s * 0.01f, -s * 0.60f, s * 0.08f, -s * 0.50f, p);

        // уши
        fill(p, body);
        Path earL = new Path();
        earL.moveTo(-s * 0.16f, -s * 0.97f);
        earL.lineTo(-s * 0.26f, -s * 1.15f);
        earL.lineTo(0f, -s * 1.05f);
        earL.close();
        c.drawPath(earL, p);
        Path earR = new Path();
        earR.moveTo(s * 0.18f, -s * 0.99f);
        earR.lineTo(s * 0.34f, -s * 1.13f);
        earR.lineTo(s * 0.16f, -s * 1.04f);
        earR.close();
        c.drawPath(earR, p);
        fill(p, 0xFFF3A6B8);
        Path inL = new Path();
        inL.moveTo(-s * 0.17f, -s * 1.0f);
        inL.lineTo(-s * 0.23f, -s * 1.1f);
        inL.lineTo(-s * 0.07f, -s * 1.04f);
        inL.close();
        c.drawPath(inL, p);
        Path inR = new Path();
        inR.moveTo(s * 0.20f, -s * 1.01f);
        inR.lineTo(s * 0.30f, -s * 1.09f);
        inR.lineTo(s * 0.20f, -s * 1.04f);
        inR.close();
        c.drawPath(inR, p);

        // голова
        float hx = s * 0.03f;
        float hy = -s * 0.82f;
        oval(c, p, hx, hy, s * 0.28f, s * 0.26f, body);

        // мордочка
        oval(c, p, hx + s * 0.01f, hy + s * 0.09f, s * 0.13f, s * 0.09f, belly);

        // глаза
        if (blink) {
            stroke(p, 0xFF3A2A1E, s * 0.022f);
            c.drawLine(hx - s * 0.12f, hy - s * 0.04f, hx - s * 0.04f, hy - s * 0.04f, p);
            c.drawLine(hx + s * 0.08f, hy - s * 0.04f, hx + s * 0.16f, hy - s * 0.04f, p);
        } else {
            oval(c, p, hx - s * 0.08f, hy - s * 0.03f, s * 0.038f, s * 0.05f, 0xFF3A2A1E);
            oval(c, p, hx + s * 0.12f, hy - s * 0.03f, s * 0.038f, s * 0.05f, 0xFF3A2A1E);
            circle(c, p, hx - s * 0.09f, hy - s * 0.05f, s * 0.014f, 0xFFFFFFFF);
            circle(c, p, hx + s * 0.11f, hy - s * 0.05f, s * 0.014f, 0xFFFFFFFF);
        }

        // нос и улыбка
        fill(p, 0xFFEF8CA2);
        Path nose = new Path();
        nose.moveTo(hx - s * 0.035f, hy + s * 0.06f);
        nose.lineTo(hx + s * 0.045f, hy + s * 0.06f);
        nose.lineTo(hx + s * 0.005f, hy + s * 0.1f);
        nose.close();
        c.drawPath(nose, p);
        stroke(p, 0xFF5B4030, s * 0.018f);
        Path mouth = new Path();
        mouth.moveTo(hx + 0.005f * s, hy + s * 0.1f);
        mouth.quadTo(hx - s * 0.04f, hy + s * 0.15f, hx - s * 0.07f, hy + s * 0.11f);
        mouth.moveTo(hx + 0.005f * s, hy + s * 0.1f);
        mouth.quadTo(hx + s * 0.05f, hy + s * 0.15f, hx + s * 0.08f, hy + s * 0.11f);
        c.drawPath(mouth, p);

        // усы
        stroke(p, 0xAA6B4A2F, s * 0.016f);
        c.drawLine(hx - s * 0.1f, hy + s * 0.1f, hx - s * 0.3f, hy + s * 0.06f, p);
        c.drawLine(hx - s * 0.1f, hy + s * 0.14f, hx - s * 0.3f, hy + s * 0.18f, p);
        c.drawLine(hx + s * 0.12f, hy + s * 0.1f, hx + s * 0.32f, hy + s * 0.06f, p);
        c.drawLine(hx + s * 0.12f, hy + s * 0.14f, hx + s * 0.32f, hy + s * 0.18f, p);

        // полоски на голове
        stroke(p, dark, s * 0.028f);
        c.drawLine(hx - s * 0.12f, hy - s * 0.19f, hx - s * 0.07f, hy - s * 0.1f, p);
        c.drawLine(hx - s * 0.02f, hy - s * 0.21f, hx + s * 0.01f, hy - s * 0.12f, p);
        c.drawLine(hx + s * 0.09f, hy - s * 0.19f, hx + s * 0.10f, hy - s * 0.1f, p);

        // ошейник с бубенчиком
        if (collar) {
            stroke(p, 0xFFE1574B, s * 0.05f);
            c.drawArc(new RectF(hx - s * 0.20f, hy + s * 0.15f, hx + s * 0.25f, hy + s * 0.35f),
                    10, 160, false, p);
            circle(c, p, hx + s * 0.02f, hy + s * 0.30f, s * 0.045f, 0xFFF7C948);
            circle(c, p, hx + s * 0.02f, hy + s * 0.30f, s * 0.018f, 0xFFB8860B);
        }

        c.restore();
    }

    /** Дерево. x,y — основание ствола. */
    static void tree(Canvas c, Paint p, float x, float y, float s, int seed) {
        shadow(c, p, x, y, s * 0.55f, s * 0.16f);
        // ствол
        fill(p, 0xFF8B5E3C);
        c.drawRoundRect(new RectF(x - s * 0.09f, y - s * 0.7f, x + s * 0.09f, y), s * 0.05f, s * 0.05f, p);
        fill(p, 0xFF714A2E);
        c.drawRoundRect(new RectF(x - s * 0.09f, y - s * 0.7f, x - s * 0.02f, y), s * 0.04f, s * 0.04f, p);

        int v = (seed % 5);
        float ox = (v - 2) * s * 0.05f;
        float oy = (v % 3) * s * 0.04f;

        // крона
        oval(c, p, x - s * 0.22f + ox, y - s * 0.82f + oy, s * 0.38f, s * 0.34f, 0xFF4E9A51);
        oval(c, p, x + s * 0.24f + ox, y - s * 0.84f + oy, s * 0.36f, s * 0.32f, 0xFF58A85B);
        oval(c, p, x + ox, y - s * 1.12f + oy, s * 0.42f, s * 0.38f, 0xFF63B766);
        oval(c, p, x - s * 0.1f + ox, y - s * 1.25f + oy, s * 0.26f, s * 0.22f, 0xFF77C97A);
        // блики-листики
        oval(c, p, x - s * 0.26f + ox, y - s * 1.08f + oy, s * 0.08f, s * 0.05f, 0xFF9ADB9C);
        oval(c, p, x + s * 0.2f + ox, y - s * 0.98f + oy, s * 0.06f, s * 0.04f, 0xFF9ADB9C);
        // яблочки для настроения
        if (v == 2) {
            circle(c, p, x + s * 0.2f, y - s * 0.9f, s * 0.045f, 0xFFE86A5A);
            circle(c, p, x - s * 0.15f, y - s * 1.14f, s * 0.04f, 0xFFE86A5A);
        }
    }

    static void bush(Canvas c, Paint p, float x, float y, float s, int seed) {
        shadow(c, p, x, y, s * 0.45f, s * 0.1f);
        int v = seed % 3;
        if (v == 0) {
            oval(c, p, x - s * 0.18f, y - s * 0.18f, s * 0.26f, s * 0.2f, 0xFF5FAE62);
            oval(c, p, x + s * 0.16f, y - s * 0.16f, s * 0.24f, s * 0.18f, 0xFF6EBE70);
            oval(c, p, x, y - s * 0.32f, s * 0.27f, s * 0.22f, 0xFF7CCD7E);
        } else {
            circle(c, p, x - s * 0.2f, y - s * 0.2f, s * 0.2f, 0xFF5FAE62);
            circle(c, p, x + s * 0.18f, y - s * 0.18f, s * 0.19f, 0xFF6EBE70);
            circle(c, p, x - s * 0.01f, y - s * 0.34f, s * 0.22f, 0xFF7CCD7E);
        }
        // ягодки на кусте
        if (v == 1) {
            circle(c, p, x - s * 0.1f, y - s * 0.2f, s * 0.035f, 0xFFE86A5A);
            circle(c, p, x + s * 0.12f, y - s * 0.28f, s * 0.03f, 0xFFE86A5A);
        }
    }

    static void flower(Canvas c, Paint p, float x, float y, float s) {
        stroke(p, 0xFF5DA35F, s * 0.04f);
        c.drawLine(x, y, x, y - s * 0.35f, p);
        int[] colors = {0xFFFFD166, 0xFFF78FB3, 0xFFFFFFFF, 0xFFB9A7FF};
        int col = colors[Math.abs((int) x / 40) % colors.length];
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5;
            circle(c, p, x + (float) Math.cos(a) * s * 0.12f,
                    y - s * 0.38f + (float) Math.sin(a) * s * 0.12f, s * 0.09f, col);
        }
        circle(c, p, x, y - s * 0.38f, s * 0.05f, 0xFFFFB703);
    }

    static void butterfly(Canvas c, Paint p, float x, float y, float s, float phase) {
        float flap = 0.5f + 0.5f * (float) Math.sin(phase * 6f);
        int col = 0xFFFFC15E;
        oval(c, p, x - s * 0.16f, y, s * (0.08f + 0.07f * flap), s * 0.14f, col);
        oval(c, p, x + s * 0.16f, y, s * (0.08f + 0.07f * flap), s * 0.14f, col);
        oval(c, p, x - s * 0.2f, y - s * 0.1f, s * 0.07f, s * 0.08f, 0xFFF4A261);
        oval(c, p, x + s * 0.2f, y - s * 0.1f, s * 0.07f, s * 0.08f, 0xFFF4A261);
        fill(p, 0xFF6B4A2F);
        c.drawRoundRect(new RectF(x - s * 0.03f, y - s * 0.1f, x + s * 0.03f, y + s * 0.12f),
                s * 0.03f, s * 0.03f, p);
    }
}
