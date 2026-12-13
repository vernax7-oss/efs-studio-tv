// © EFS Studio
package studio.efs.braviahome;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * "Bar": the photo fills the screen and one glass bar at the bottom shows six tiles at a time.
 * Left and right go round; up and down jump by a whole bar; up from the first six leads to the pills.
 * The focused app's name is above the bar. Tiles follow the Look settings like in the other layouts.
 */
class BarLayout {

    static final int COLUMNS = 6;

    static void build(final MainActivity a, LinearLayout host, final Look look) {
        final int n = a.orderedApps.size();
        if (n == 0) return;

        int screen = a.getResources().getDisplayMetrics().widthPixels;
        final int gap = Math.round(screen * 0.016f);
        final int w = Math.round(screen * 0.128f), h = w * 9 / 16;
        int liftX = Math.round(w * 0.07f), liftY = Math.round(h * 0.1f);   // room for the focused tile to grow
        int pad = gap / 2;
        int barWidth = COLUMNS * w + (COLUMNS - 1) * gap + 2 * liftX + 2 * pad;

        final TextView title = new TextView(a);
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(18);
        title.setTypeface(look.typeface());
        title.setShadowLayer(8f, 0f, 2f, 0xCC000000);
        title.setSingleLine(true);
        title.setPadding(pad + liftX, 0, 0, a.dp(6));
        title.setVisibility(look.labelsShown() ? View.VISIBLE : View.INVISIBLE);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(barWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.gravity = Gravity.CENTER_HORIZONTAL;
        host.addView(title, tp);

        FrameLayout bar = new FrameLayout(a);
        GradientDrawable glass = new GradientDrawable();
        glass.setColor(0x59101016);
        glass.setCornerRadius(h * 0.25f);
        glass.setStroke(a.dp(1), 0x33FFFFFF);
        bar.setBackground(glass);
        bar.setPadding(pad, pad, pad, pad);

        final HorizontalScrollView strip = new HorizontalScrollView(a);
        strip.setFocusable(false);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        strip.setClipToPadding(false);
        strip.setClipChildren(false);   // otherwise the focused tile is cut back to its normal size
        strip.setPadding(liftX, liftY, liftX, liftY);
        final LinearLayout row = new LinearLayout(a);
        row.setClipChildren(false);

        for (int i = 0; i < n; i++) {
            final MainActivity.AppEntry app = a.orderedApps.get(i);
            final FrameLayout tile = new FrameLayout(a);
            final int radius = a.dp(10);
            tile.setBackground(look.tileBackground(radius, a.brandColor(app.packageName)));
            tile.setFocusable(true);
            tile.setFocusableInTouchMode(true);
            // the Cleaner icon carries its own name, so it gets more of the tile to stay readable
            HomeLayouts.fillTileContent(a, tile, app, look, CleanerIcon.PACKAGE.equals(app.packageName) ? 60 : 44, false);
            tile.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean hasFocus) {
                    HomeLayouts.ring(a, v, hasFocus, 10);
                    v.animate().scaleX(hasFocus ? 1.1f : 1f).scaleY(hasFocus ? 1.1f : 1f).setDuration(140).start();
                    if (hasFocus) {
                        title.setText(app.label);
                        // the scroll view stops at its very edge and would cut the grown tile; keep its padding free
                        strip.post(new Runnable() {
                            @Override public void run() {
                                int view = strip.getWidth() - strip.getPaddingLeft() - strip.getPaddingRight();
                                int x = Math.max(tile.getRight() - view, Math.min(strip.getScrollX(), tile.getLeft()));
                                if (x != strip.getScrollX()) strip.smoothScrollTo(x, 0);
                            }
                        });
                    }
                }
            });
            tile.setOnKeyListener(new View.OnKeyListener() {
                @Override public boolean onKey(View v, int code, KeyEvent e) {
                    if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
                    int i = row.indexOfChild(v), to;
                    switch (code) {
                        case KeyEvent.KEYCODE_DPAD_RIGHT: to = (i + 1) % n; break;
                        case KeyEvent.KEYCODE_DPAD_LEFT: to = (i + n - 1) % n; break;
                        case KeyEvent.KEYCODE_DPAD_DOWN: to = i + COLUMNS < n ? i + COLUMNS : i % COLUMNS % n; break;
                        case KeyEvent.KEYCODE_DPAD_UP:
                            if (i < COLUMNS) { a.focusTabs(); return true; }
                            to = i - COLUMNS; break;
                        default: return false;
                    }
                    row.getChildAt(to).requestFocus();   // a step to the side scrolls just enough by itself
                    if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN) {
                        strip.smoothScrollTo(row.getChildAt(to / COLUMNS * COLUMNS).getLeft(), 0);
                    }
                    return true;
                }
            });
            HomeLayouts.bindApp(a, tile, app);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
            if (i < n - 1) lp.rightMargin = gap;
            row.addView(tile, lp);
        }

        strip.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, h));
        bar.addView(strip, new FrameLayout.LayoutParams(barWidth - 2 * pad, h + 2 * liftY));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(barWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.gravity = Gravity.CENTER_HORIZONTAL;
        bp.bottomMargin = a.dp(14);
        host.addView(bar, bp);
    }
}
