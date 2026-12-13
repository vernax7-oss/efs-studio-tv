// © EFS Studio
package studio.efs.braviahome;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

/**
 * The launcher's own icon for EFS Cleaner TV: two arrows chasing each other in a circle with
 * "Cleaner" under them, on a transparent background so the tile's glass shows through.
 */
class CleanerIcon {

    static final String PACKAGE = "studio.efs.clean";

    static Drawable draw(Resources r) {
        int size = 256;
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFFFFFFFF);
        p.setShadowLayer(6f, 0f, 3f, 0x99000000);   // readable on glass over a bright photo

        float x = size / 2f, y = 96, radius = 68, stroke = 20;
        RectF circle = new RectF(x - radius, y - radius, x + radius, y + radius);
        for (int i = 0; i < 2; i++) {
            float start = 200 + i * 180, sweep = 125;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(circle, start, sweep, false, p);

            // arrow head at the end of the arc, pointing along the circle
            double a = Math.toRadians(start + sweep);
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            float ex = x + radius * cos, ey = y + radius * sin;
            Path head = new Path();
            head.moveTo(ex - sin * 34, ey + cos * 34);      // tip
            head.lineTo(ex + cos * 24, ey + sin * 24);
            head.lineTo(ex - cos * 24, ey - sin * 24);
            head.close();
            p.setStyle(Paint.Style.FILL);
            c.drawPath(head, p);
        }

        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(56);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText("Cleaner", x, 236, p);
        return new BitmapDrawable(r, b);
    }
}
