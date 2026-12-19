package com.cynorra.tubespot.util;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.cynorra.tubespot.R;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Renders branded 1080x1920 (9:16) share cards for Stories / Reels covers / TikTok and sends them
 * through the system share sheet. The caption carries a tracked Play link (referrer = inviter uid),
 * because links inside an image are not tappable.
 */
public final class ShareCardUtil {

    public static final String KIND_WRAPPED = "wrapped";
    public static final String KIND_STREAK = "streak";
    public static final String KIND_PLAYLIST = "playlist";
    public static final String KIND_CONCERT = "concert";

    private static final int W = 1080, H = 1920;

    private ShareCardUtil() {}

    /**
     * @param kicker small label on top (e.g. "YOUR WEEK")
     * @param big    hero text (e.g. "7 days")
     * @param lines  up to 4 supporting lines
     */
    public static void share(Context c, String kind, String uid, String kicker, String big, String[] lines) {
        try {
            Bitmap bmp = render(c, kicker, big, lines);
            File dir = new File(c.getCacheDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, "share_card_" + kind + ".png");
            try (FileOutputStream os = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            Uri uri = FileProvider.getUriForFile(c, c.getPackageName() + ".fileprovider", f);

            String link = ReferralManager.inviteLink(uid, "card_" + kind);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/png");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_TEXT, c.getString(R.string.share_card_caption, link));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send, c.getString(R.string.story_share_chooser));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(c, c.getString(R.string.story_card_failed), Toast.LENGTH_SHORT).show();
        }
    }

    static Bitmap render(Context c, String kicker, String big, String[] lines) {
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, W, H,
                new int[]{0xFF070707, 0xFF0F1712, 0xFF14091A}, null, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, W, H, bg);

        // Soft glow blobs
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setColor(0x331DB954);
        cv.drawCircle(W * 0.85f, H * 0.18f, 380, glow);
        glow.setColor(0x33D62976);
        cv.drawCircle(W * 0.1f, H * 0.78f, 420, glow);

        // Brand (kept inside the Stories safe zone: top ~250px and bottom ~340px stay light)
        TextPaint brand = text(0xFF1DB954, 64, true);
        cv.drawText("TubeSpot", 90, 300, brand);

        TextPaint kick = text(0xCCFFFFFF, 52, true);
        kick.setLetterSpacing(0.12f);
        cv.drawText(safe(kicker).toUpperCase(), 90, 640, kick);

        TextPaint hero = text(0xFFFFFFFF, 190, true);
        drawWrapped(cv, safe(big), hero, 90, 700, W - 180);

        float y = 1100;
        TextPaint body = text(0xFFEDEDED, 58, false);
        if (lines != null) {
            for (String l : lines) {
                if (l == null || l.isEmpty()) continue;
                RectF pill = new RectF(90, y - 70, W - 90, y + 40);
                Paint pp = new Paint(Paint.ANTI_ALIAS_FLAG);
                pp.setColor(0x22FFFFFF);
                cv.drawRoundRect(pill, 40, 40, pp);
                cv.drawText(ellipsize(l, body, W - 240), 130, y, body);
                y += 150;
            }
        }

        TextPaint foot = text(0xFFFFFFFF, 54, true);
        cv.drawText(c.getString(R.string.share_card_footer), 90, H - 260, foot);
        TextPaint foot2 = text(0x99FFFFFF, 40, false);
        cv.drawText("#TubeSpot", 90, H - 195, foot2);
        return bmp;
    }

    private static TextPaint text(int color, float size, boolean bold) {
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
        return p;
    }

    private static void drawWrapped(Canvas cv, String s, TextPaint p, float x, float y, int width) {
        // Shrink long hero text until it fits in two lines.
        while (p.getTextSize() > 80 && p.measureText(s) > width * 2f) p.setTextSize(p.getTextSize() - 10);
        StaticLayout sl = StaticLayout.Builder.obtain(s, 0, s.length(), p, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setMaxLines(2).build();
        cv.save();
        cv.translate(x, y);
        sl.draw(cv);
        cv.restore();
    }

    private static String ellipsize(String s, Paint p, float maxW) {
        if (p.measureText(s) <= maxW) return s;
        int n = p.breakText(s, true, maxW - p.measureText("..."), null);
        return s.substring(0, Math.max(0, n)) + "...";
    }

    private static String safe(String s) { return s == null ? "" : s; }
}
