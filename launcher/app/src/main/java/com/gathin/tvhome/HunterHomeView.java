package com.gathin.tvhome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Lightweight, offline Solo Leveling home overlay. The existing MainActivity still owns Home, Wi-Fi and TV actions. */
final class HunterHomeView extends View {
    interface Actions {
        void openInputs();
        void openSettings();
        void openWifi();
    }

    private static final int DESIGN_W = 1920, DESIGN_H = 1080;
    private static final int CYAN = Color.rgb(101, 223, 255);
    private static final int VIOLET = Color.rgb(171, 99, 255);
    private static final int[] BUTTONS = {0, 1, 2};
    private final Activity activity;
    private final Actions actions;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Rect iconBounds = new Rect();
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final List<App> pinnedApps = new ArrayList<>();
    private final List<App> allApps = new ArrayList<>();
    private final Locale spanish = new Locale("es", "EC");
    private int selection;
    private int zone; // 0: carousel, 1: Wi-Fi, 2: lower actions
    private int buttonSelection = 1;
    private boolean appLibrary;
    private boolean libraryLoaded;
    private int librarySelection;
    private int libraryFirstRow;
    private final int tileOpacity;
    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            invalidate();
            postDelayed(this, 60_000L);
        }
    };

    private static final class App {
        final String label;
        final String packageName;
        final ComponentName component;
        final Drawable icon;
        final Intent launchIntent;

        App(String label, String packageName, ComponentName component, Drawable icon, Intent launchIntent) {
            this.label = label;
            this.packageName = packageName;
            this.component = component;
            this.icon = icon;
            this.launchIntent = launchIntent;
        }
    }

    HunterHomeView(Activity activity, List<String> dockPackages, int tileOpacity, Actions actions) {
        super(activity);
        this.activity = activity;
        this.actions = actions;
        this.tileOpacity = Math.max(30, Math.min(100, tileOpacity));
        setFocusable(true);
        setFocusableInTouchMode(true);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        setContentDescription("Inicio Solo Leveling. Sistema Jugador. Cinco aplicaciones favoritas.");
        setWillNotDraw(false);
        loadPinned(dockPackages);
    }

    void onHome() {
        appLibrary = false;
        zone = 0;
        selection = 0;
        requestFocus();
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        removeCallbacks(clockTick);
        post(clockTick);
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(clockTick);
        super.onDetachedFromWindow();
    }

    private void loadPinned(List<String> packages) {
        PackageManager pm = activity.getPackageManager();
        for (String pkg : packages) {
            try {
                Intent launch = pm.getLeanbackLaunchIntentForPackage(pkg);
                if (launch == null) launch = pm.getLaunchIntentForPackage(pkg);
                if (launch == null) continue;
                CharSequence label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
                Drawable icon = pm.getApplicationIcon(pkg);
                pinnedApps.add(new App(label == null ? pkg : label.toString(), pkg, null, icon, launch));
            } catch (PackageManager.NameNotFoundException ignored) {
                // A favourite that is not installed is skipped, as in the launcher's normal tile list.
            }
        }
    }

    private void loadLibraryApps() {
        PackageManager pm = activity.getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
        for (ResolveInfo ri : found) {
            if (ri.activityInfo == null || activity.getPackageName().equals(ri.activityInfo.packageName)) continue;
            ComponentName component = new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name);
            boolean duplicate = false;
            for (App existing : allApps) if (component.equals(existing.component)) { duplicate = true; break; }
            if (duplicate) continue;
            Intent launch = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                    .setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            CharSequence label = ri.loadLabel(pm);
            allApps.add(new App(label == null ? ri.activityInfo.packageName : label.toString(),
                    ri.activityInfo.packageName, component, ri.loadIcon(pm), launch));
        }
        Collections.sort(allApps, Comparator.comparing(a -> a.label.toLowerCase(spanish)));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float scale = Math.min(getWidth() / (float) DESIGN_W, getHeight() / (float) DESIGN_H);
        float left = (getWidth() - DESIGN_W * scale) / 2f;
        float top = (getHeight() - DESIGN_H * scale) / 2f;
        int save = canvas.save();
        canvas.translate(left, top);
        canvas.scale(scale, scale);
        drawSceneTint(canvas);
        if (appLibrary) drawLibrary(canvas); else drawHome(canvas);
        canvas.restoreToCount(save);
    }

    private void drawSceneTint(Canvas canvas) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int tint = hour >= 5 && hour < 12 ? 0x123E9FFF : hour >= 12 && hour < 19 ? 0x1C8B49D6 : 0x26060B2A;
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(tint);
        canvas.drawRect(0, 0, DESIGN_W, DESIGN_H, paint);
        paint.setShader(new LinearGradient(0, 0, 0, DESIGN_H,
                new int[]{0x16020A18, 0x05030A18, 0x14020A20, 0xA5030712}, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, DESIGN_W, DESIGN_H, paint);
        paint.setShader(null);
    }

    private void drawHome(Canvas canvas) {
        drawCorners(canvas);
        drawHeader(canvas);
        if (pinnedApps.isEmpty()) {
            drawText(canvas, "No hay apps fijadas", 960, 540, 34, Color.WHITE, true, Paint.Align.CENTER, 0.04f);
            return;
        }
        App selected = pinnedApps.get(Math.floorMod(selection, pinnedApps.size()));
        drawText(canvas, "\u25C6  APLICACI\u00D3N SELECCIONADA  \u25C6", 960, 253, 16, CYAN, true, Paint.Align.CENTER, 0.25f);
        drawText(canvas, selected.label.toUpperCase(spanish), 960, 308, 54, Color.WHITE, true, Paint.Align.CENTER, 0.035f);
        drawText(canvas, "PORTAL DE REPRODUCCI\u00D3N  \u00B7  SISTEMA EN L\u00CDNEA", 960, 344, 15, 0xD6DDE9F8, false, Paint.Align.CENTER, 0.12f);
        drawCarousel(canvas);
        drawBottomActions(canvas);
        drawText(canvas, "MODO " + timeOfDay().toUpperCase(spanish) + "  ······  EFECTOS LIGEROS", 110, 1022, 12, 0x9BB6C5E0, false, Paint.Align.LEFT, 0.16f);
        drawText(canvas, "← → NAVEGAR    ↑ WI-FI    ↓ ACCIONES", 1810, 1022, 12, 0x9BB6C5E0, false, Paint.Align.RIGHT, 0.12f);
        drawFocus(canvas);
    }

    private void drawHeader(Canvas canvas) {
        drawText(canvas, "SISTEMA · JUGADOR", 112, 72, 22, 0xFFD6C7FF, true, Paint.Align.LEFT, 0.25f);
        SimpleDateFormat time = new SimpleDateFormat("HH:mm", spanish);
        SimpleDateFormat weekday = new SimpleDateFormat("EEEE", spanish);
        SimpleDateFormat date = new SimpleDateFormat("dd 'DE' MMMM", spanish);
        drawText(canvas, time.format(new Date()), 110, 180, 92, Color.WHITE, false, Paint.Align.LEFT, -0.05f);
        paint.setColor(0xCC65DFFF);
        paint.setStrokeWidth(2);
        canvas.drawLine(302, 120, 302, 188, paint);
        drawText(canvas, weekday.format(new Date()).toUpperCase(spanish), 334, 145, 19, 0xFFE1E9FA, true, Paint.Align.LEFT, 0.13f);
        drawText(canvas, date.format(new Date()).toUpperCase(spanish), 334, 179, 19, 0xFFE1E9FA, true, Paint.Align.LEFT, 0.13f);
        drawAngularPanel(canvas, 1555, 58, 1710, 126, 0x8050AFFF, 0x6658D6FF, 11);
        drawText(canvas, "RANGO ACTUAL", 1632, 82, 12, 0xC5C7D5EE, true, Paint.Align.CENTER, 0.20f);
        drawText(canvas, "S · CAZADOR", 1632, 111, 20, CYAN, true, Paint.Align.CENTER, 0.10f);
        drawText(canvas, "SISTEMA EN LÍNEA", 1632, 148, 11, 0xAFC4D3ED, false, Paint.Align.CENTER, 0.16f);
        boolean wifi = wifiConnected();
        int wifiColor = wifi ? CYAN : 0xFFFF8794;
        boolean wifiFocused = zone == 1 && !appLibrary;
        drawAngularPanel(canvas, 1750, 69, 1810, 129,
                wifiFocused ? 0xA820557A : 0x6650AFFF, wifiFocused ? Color.WHITE : 0x7758D6FF, 9);
        if (wifiFocused) drawCornerMarks(canvas, 1747, 66, 1813, 132, 13, Color.WHITE, 1f);
        drawWifi(canvas, 1780, 99, wifiColor);
    }

    private void drawCarousel(Canvas canvas) {
        final int n = pinnedApps.size();
        final float[] steps = {-2f, -1f, 0f, 1f, 2f};
        final float[] scales = {0.58f, 0.80f, 1f, 0.80f, 0.58f};
        for (int i = 0; i < steps.length; i++) {
            int offset = (int) steps[i];
            App app = pinnedApps.get(Math.floorMod(selection + offset, n));
            drawAppCard(canvas, app, offset, scales[i]);
        }
    }

    private void drawAppCard(Canvas canvas, App app, int offset, float scale) {
        float centerX = 960 + offset * 258f;
        float centerY = 586 + (offset == 0 ? 0 : 17);
        float width = 340f * scale;
        float height = 366f * scale;
        RectF cardBounds = new RectF(centerX - width / 2f, centerY - height / 2f,
                centerX + width / 2f, centerY + height / 2f);
        rect.set(cardBounds);
        boolean focused = offset == 0 && zone == 0;
        int local = canvas.save();
        canvas.rotate(offset * -2.2f, centerX, centerY);
        drawAngularPanel(canvas, rect.left, rect.top, rect.right, rect.bottom,
                focused ? 0xB5091834 : 0x825090D0, focused ? Color.WHITE : 0x805C9BCE, 18f * scale);
        float cut = 26f * scale;
        drawCornerMarks(canvas, cardBounds.left, cardBounds.top, cardBounds.right, cardBounds.bottom, cut,
                focused ? Color.WHITE : 0x886BD8F2, scale);
        float iconSize = 136f * scale;
        float iconCy = centerY - 6f * scale;
        if (app.icon != null) {
            int iconSave = canvas.save();
            float pad = iconSize * .08f;
            rect.set(centerX - iconSize / 2 + pad, iconCy - iconSize / 2 + pad,
                    centerX + iconSize / 2 - pad, iconCy + iconSize / 2 - pad);
            canvas.clipRect(rect);
            app.icon.setBounds(Math.round(rect.left), Math.round(rect.top), Math.round(rect.right), Math.round(rect.bottom));
            app.icon.draw(canvas);
            canvas.restoreToCount(iconSave);
        }
        drawText(canvas, app.label, centerX, centerY + 91f * scale, 27f * scale, Color.WHITE, true, Paint.Align.CENTER, 0.01f);
        drawText(canvas, String.format(spanish, "PORTAL · %02d", pinnedApps.indexOf(app) + 1), centerX,
                centerY + 124f * scale, 12f * scale, 0xAFC2D1E8, false, Paint.Align.CENTER, 0.17f);
        if (focused) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f);
            paint.setColor(CYAN);
            cardBounds.inset(-9, -9);
            drawCutRect(canvas, cardBounds, 22f, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        canvas.restoreToCount(local);
    }

    private void drawBottomActions(Canvas canvas) {
        String[] labels = {"ENTRADAS", "AJUSTES", "TODAS LAS APPS"};
        float[] widths = {248, 224, 330};
        float gap = 18;
        float total = widths[0] + widths[1] + widths[2] + gap * 2;
        float x = (DESIGN_W - total) / 2f;
        for (int i = 0; i < labels.length; i++) {
            float w = widths[i];
            boolean active = zone == 2 && buttonSelection == i;
            drawAngularPanel(canvas, x, 963, x + w, 1018,
                    active ? 0xB51A3C61 : 0x78303A5B,
                    active ? CYAN : 0x795AA3D8, 10);
            float glyphX = x + 34;
            int glyphColor = active ? Color.WHITE : CYAN;
            if (i == 0) drawInputGlyph(canvas, glyphX, 990, glyphColor);
            else if (i == 1) drawGear(canvas, glyphX, 990, glyphColor);
            else drawAppsGlyph(canvas, glyphX, 990, glyphColor);
            drawText(canvas, labels[i], x + w / 2 + 15, 998, 13, active ? Color.WHITE : 0xE0D9E6FA,
                    true, Paint.Align.CENTER, 0.12f);
            x += w + gap;
        }
    }

    private void drawLibrary(Canvas canvas) {
        drawCorners(canvas);
        drawHeader(canvas);
        drawText(canvas, "TODAS LAS APPS", 110, 280, 40, Color.WHITE, true, Paint.Align.LEFT, 0.08f);
        drawText(canvas, "SISTEMA \u00B7 ARCHIVO DE APLICACIONES", 112, 311, 14, CYAN, true, Paint.Align.LEFT, 0.2f);
        int columns = 6, rowsVisible = 4;
        int row = librarySelection / columns;
        if (row < libraryFirstRow) libraryFirstRow = row;
        if (row >= libraryFirstRow + rowsVisible) libraryFirstRow = row - rowsVisible + 1;
        float cellW = 280, cellH = 166, startX = 120, startY = 354;
        int start = libraryFirstRow * columns;
        int end = Math.min(allApps.size(), start + columns * rowsVisible);
        for (int i = start; i < end; i++) {
            int r = (i - start) / columns, c = (i - start) % columns;
            float x = startX + c * cellW, y = startY + r * cellH;
            boolean focused = i == librarySelection;
            drawAngularPanel(canvas, x, y, x + cellW - 16, y + cellH - 18,
                    focused ? 0xA81C4269 : 0x73303A5B, focused ? CYAN : 0x5F5DA3CE, 11);
            Drawable icon = allApps.get(i).icon;
            if (icon != null) {
                int sz = 64;
                icon.setBounds(Math.round(x + 18), Math.round(y + 22), Math.round(x + 18 + sz), Math.round(y + 22 + sz));
                icon.draw(canvas);
            }
            drawText(canvas, allApps.get(i).label, x + 96, y + 61, 18, Color.WHITE, focused, Paint.Align.LEFT, 0.01f);
        }
        drawText(canvas, "OK ABRIR  \u00B7  ATR\u00C1S VOLVER", 1810, 1020, 13, 0xBFE2EBFA, false, Paint.Align.RIGHT, 0.12f);
        if (!allApps.isEmpty()) drawFocus(canvas);
    }

    private void drawFocus(Canvas canvas) {
        if (appLibrary && !allApps.isEmpty()) {
            int row = librarySelection / 6 - libraryFirstRow;
            int col = librarySelection % 6;
            float left = 120 + col * 280, top = 354 + row * 166;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f);
            paint.setColor(Color.WHITE);
            drawCutRect(canvas, new RectF(left - 3, top - 3, left + 267, top + 151), 15, paint);
            paint.setStyle(Paint.Style.FILL);
        } else if (zone == 2) {
            float[] widths = {248, 224, 330};
            float gap = 18, total = widths[0] + widths[1] + widths[2] + gap * 2;
            float left = (DESIGN_W - total) / 2f;
            for (int i = 0; i < buttonSelection; i++) left += widths[i] + gap;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f);
            paint.setColor(Color.WHITE);
            drawCutRect(canvas, new RectF(left - 4, 959, left + widths[buttonSelection] + 4, 1022), 12, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private void drawInputGlyph(Canvas canvas, float x, float y, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f);
        paint.setColor(color);
        canvas.drawRoundRect(x - 14, y - 10, x + 14, y + 10, 3, 3, paint);
        canvas.drawLine(x - 7, y + 15, x + 7, y + 15, paint);
        canvas.drawLine(x, y + 10, x, y + 15, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawGear(Canvas canvas, float x, float y, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(3.2f);
        paint.setStrokeCap(Paint.Cap.SQUARE);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            canvas.drawLine(x + (float)Math.cos(a) * 11, y + (float)Math.sin(a) * 11,
                    x + (float)Math.cos(a) * 16, y + (float)Math.sin(a) * 16, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        canvas.drawCircle(x, y, 10, paint);
        canvas.drawCircle(x, y, 3.8f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawAppsGlyph(Canvas canvas, float x, float y, int color) {
        paint.setColor(color);
        for (int row = 0; row < 2; row++) for (int col = 0; col < 2; col++)
            canvas.drawRoundRect(x - 9 + col * 12, y - 9 + row * 12,
                    x + 1 + col * 12, y + 1 + row * 12, 2, 2, paint);
    }

    private void drawCorners(Canvas canvas) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.4f);
        paint.setColor(0x668BC9F8);
        float inset = 24, length = 26;
        canvas.drawLine(inset, inset, inset + length, inset, paint);
        canvas.drawLine(inset, inset, inset, inset + length, paint);
        canvas.drawLine(DESIGN_W - inset, inset, DESIGN_W - inset - length, inset, paint);
        canvas.drawLine(DESIGN_W - inset, inset, DESIGN_W - inset, inset + length, paint);
        canvas.drawLine(inset, DESIGN_H - inset, inset + length, DESIGN_H - inset, paint);
        canvas.drawLine(inset, DESIGN_H - inset, inset, DESIGN_H - inset - length, paint);
        canvas.drawLine(DESIGN_W - inset, DESIGN_H - inset, DESIGN_W - inset - length, DESIGN_H - inset, paint);
        canvas.drawLine(DESIGN_W - inset, DESIGN_H - inset, DESIGN_W - inset, DESIGN_H - inset - length, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawAngularPanel(Canvas canvas, float left, float top, float right, float bottom,
                                  int fill, int stroke, float cut) {
        rect.set(left, top, right, bottom);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(translucent(fill));
        path.reset();
        path.moveTo(left + cut, top);
        path.lineTo(right, top);
        path.lineTo(right, bottom - cut);
        path.lineTo(right - cut, bottom);
        path.lineTo(left, bottom);
        path.lineTo(left, top + cut);
        path.close();
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.6f);
        paint.setColor(stroke);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private int translucent(int color) {
        int alpha = Math.round(Color.alpha(color) * (tileOpacity / 100f));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private void drawCutRect(Canvas canvas, RectF bounds, float cut, Paint brush) {
        path.reset();
        path.moveTo(bounds.left + cut, bounds.top);
        path.lineTo(bounds.right, bounds.top);
        path.lineTo(bounds.right, bounds.bottom - cut);
        path.lineTo(bounds.right - cut, bounds.bottom);
        path.lineTo(bounds.left, bounds.bottom);
        path.lineTo(bounds.left, bounds.top + cut);
        path.close();
        canvas.drawPath(path, brush);
    }

    private void drawCornerMarks(Canvas canvas, float left, float top, float right, float bottom, float size,
                                 int color, float scale) {
        paint.setColor(color);
        paint.setStrokeWidth(2.4f * scale);
        float p = 14 * scale;
        float l = Math.max(14, size);
        canvas.drawLine(left + p, top + p + l, left + p, top + p, paint);
        canvas.drawLine(left + p, top + p, left + p + l, top + p, paint);
        canvas.drawLine(right - p - l, bottom - p, right - p, bottom - p, paint);
        canvas.drawLine(right - p, bottom - p - l, right - p, bottom - p, paint);
    }

    private void drawWifi(Canvas canvas, float cx, float cy, int color) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.4f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        rect.set(cx - 18, cy - 19, cx + 18, cy + 17);
        canvas.drawArc(rect, 225, 90, false, paint);
        rect.inset(8, 8);
        canvas.drawArc(rect, 225, 90, false, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy + 11, 3.2f, paint);
    }

    private void drawText(Canvas canvas, String text, float x, float y, float size, int color, boolean medium,
                          Paint.Align align, float tracking) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTypeface(Typeface.create("sans-serif" + (medium ? "-medium" : "-light"), Typeface.NORMAL));
        paint.setTextAlign(align);
        paint.setLetterSpacing(tracking);
        String safe = text == null ? "" : text;
        if (align == Paint.Align.CENTER) safe = TextUtils.ellipsize(safe, new android.text.TextPaint(paint), 730, TextUtils.TruncateAt.END).toString();
        paint.setShadowLayer(2, 0, 2, 0x77000000);
        canvas.drawText(safe, x, y, paint);
        paint.clearShadowLayer();
        paint.setLetterSpacing(0);
    }

    private String timeOfDay() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 5 && hour < 12 ? "ma\u00F1ana" : hour >= 12 && hour < 19 ? "tarde" : "noche";
    }

    private boolean wifiConnected() {
        ConnectivityManager manager = activity.getSystemService(ConnectivityManager.class);
        if (manager == null) return false;
        NetworkCapabilities caps = manager.getNetworkCapabilities(manager.getActiveNetwork());
        return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    private void openSelected() {
        if (appLibrary) {
            if (librarySelection >= 0 && librarySelection < allApps.size()) launch(allApps.get(librarySelection));
            return;
        }
        if (zone == 0) {
            if (!pinnedApps.isEmpty()) launch(pinnedApps.get(Math.floorMod(selection, pinnedApps.size())));
        } else if (zone == 1) actions.openWifi();
        else if (zone == 2) {
            if (buttonSelection == 0) actions.openInputs();
            else if (buttonSelection == 1) actions.openSettings();
            else {
                if (!libraryLoaded) {
                    loadLibraryApps();
                    libraryLoaded = true;
                }
                appLibrary = true;
                zone = 0;
                librarySelection = 0;
                libraryFirstRow = 0;
                invalidate();
            }
        }
    }

    private void launch(App app) {
        if (app == null || app.launchIntent == null) return;
        try {
            Intent launch = new Intent(app.launchIntent);
            launch.setFlags(launch.getFlags() & ~(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            activity.startActivity(launch);
        } catch (RuntimeException ignored) {
            // Keep Home usable when a package removes its leanback entry between the query and a click.
        }
    }

    boolean handleRemoteKey(KeyEvent event) {
        int code = event.getKeyCode();
        boolean handled = code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT
                || code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN
                || code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_MENU;
        if (!handled) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if ((code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                    || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A
                    || code == KeyEvent.KEYCODE_MENU) && event.getRepeatCount() > 0) return true;
            int mapped = code == KeyEvent.KEYCODE_BUTTON_A ? KeyEvent.KEYCODE_DPAD_CENTER : code;
            return onKeyDown(mapped, event);
        }
        return true;
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (appLibrary) return onLibraryKey(keyCode, event);
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                if (zone == 0 && !pinnedApps.isEmpty()) selection = Math.floorMod(selection - 1, pinnedApps.size());
                else if (zone == 2) buttonSelection = Math.max(0, buttonSelection - 1);
                invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (zone == 0 && !pinnedApps.isEmpty()) selection = Math.floorMod(selection + 1, pinnedApps.size());
                else if (zone == 2) buttonSelection = Math.min(BUTTONS.length - 1, buttonSelection + 1);
                invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                zone = zone == 2 ? 0 : 1;
                invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                zone = 2;
                invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                openSelected(); return true;
            case KeyEvent.KEYCODE_MENU:
                actions.openWifi(); return true;
            case KeyEvent.KEYCODE_BACK:
                if (zone != 0) { zone = 0; invalidate(); }
                return true;
            default:
                return super.onKeyDown(keyCode, event);
        }
    }

    private boolean onLibraryKey(int keyCode, KeyEvent event) {
        if (allApps.isEmpty()) {
            if (keyCode == KeyEvent.KEYCODE_BACK) { appLibrary = false; invalidate(); return true; }
            return true;
        }
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT: librarySelection = Math.max(0, librarySelection - 1); break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: librarySelection = Math.min(allApps.size() - 1, librarySelection + 1); break;
            case KeyEvent.KEYCODE_DPAD_UP: librarySelection = Math.max(0, librarySelection - 6); break;
            case KeyEvent.KEYCODE_DPAD_DOWN: librarySelection = Math.min(allApps.size() - 1, librarySelection + 6); break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER: openSelected(); return true;
            case KeyEvent.KEYCODE_BACK: appLibrary = false; zone = 2; buttonSelection = 2; invalidate(); return true;
            default: return super.onKeyDown(keyCode, event);
        }
        invalidate();
        return true;
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.AdapterView");
        info.setText(appLibrary ? "Todas las aplicaciones" : "Sistema Jugador, " + (pinnedApps.isEmpty() ? "sin aplicaciones" : pinnedApps.get(selection).label));
        info.setScrollable(true);
    }
}
