package com.cynorra.tubespot.util;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.cynorra.tubespot.domain.model.User;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class InstagramStoryShareUtil {

    public static void shareUserCardToInstagramStory(Context context, User user) {
        if (context == null || user == null) return;

        Bitmap bitmap = generateUltraPremiumStoryBitmap(context, user);
        if (bitmap == null) {
            Toast.makeText(context, context.getString(com.cynorra.tubespot.R.string.story_card_failed), Toast.LENGTH_SHORT).show();
            return;
        }

        File imageFile = saveBitmapToCache(context, bitmap);
        if (imageFile == null) {
            Toast.makeText(context, context.getString(com.cynorra.tubespot.R.string.story_cache_failed), Toast.LENGTH_SHORT).show();
            return;
        }

        Uri contentUri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                imageFile
        );

        Intent intent = new Intent("com.instagram.share.ADD_TO_STORY");
        intent.putExtra("source_app", context.getPackageName());
        intent.setDataAndType(contentUri, "image/png");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            // Fallback: Share via Android Share Sheet
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, context.getString(com.cynorra.tubespot.R.string.story_share_text));
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(shareIntent, context.getString(com.cynorra.tubespot.R.string.story_share_chooser)));
        }
    }

    private static Bitmap generateUltraPremiumStoryBitmap(Context context, User user) {
        int width = 1080;
        int height = 1920;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 1. Background Gradient (Deep Obsidian with Vibrant Spotify Green & Instagram Magenta Glow)
        Paint bgPaint = new Paint();
        LinearGradient bgGradient = new LinearGradient(
                0, 0, width, height,
                new int[]{0xFF070707, 0xFF0F1712, 0xFF14091A},
                null,
                Shader.TileMode.CLAMP
        );
        bgPaint.setShader(bgGradient);
        canvas.drawRect(0, 0, width, height, bgPaint);

        // Ambient Neon Glow Halos
        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(Color.parseColor("#1DB954"));
        glowPaint.setAlpha(45);
        canvas.drawCircle(200, 320, 500, glowPaint);

        glowPaint.setColor(Color.parseColor("#E1306C"));
        glowPaint.setAlpha(40);
        canvas.drawCircle(width - 180, height - 420, 550, glowPaint);

        // 2. Vinyl Record Graphic Header (Vinyl Disc & Grooves)
        float vinylCenterX = width / 2f;
        float vinylCenterY = 240f;
        Paint vinylPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        vinylPaint.setColor(Color.parseColor("#141414"));
        canvas.drawCircle(vinylCenterX, vinylCenterY, 130, vinylPaint);

        vinylPaint.setStyle(Paint.Style.STROKE);
        vinylPaint.setColor(Color.parseColor("#2A2A2A"));
        vinylPaint.setStrokeWidth(3);
        canvas.drawCircle(vinylCenterX, vinylCenterY, 110, vinylPaint);
        canvas.drawCircle(vinylCenterX, vinylCenterY, 90, vinylPaint);
        canvas.drawCircle(vinylCenterX, vinylCenterY, 70, vinylPaint);

        // Center Vinyl Axis Tag
        vinylPaint.setStyle(Paint.Style.FILL);
        vinylPaint.setColor(Color.parseColor("#1DB954"));
        canvas.drawCircle(vinylCenterX, vinylCenterY, 32, vinylPaint);
        vinylPaint.setColor(Color.BLACK);
        canvas.drawCircle(vinylCenterX, vinylCenterY, 10, vinylPaint);

        // Brand Title
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(52);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("TUBESPOT", width / 2f, 420, textPaint);

        textPaint.setColor(Color.parseColor("#1DB954"));
        textPaint.setTextSize(26);
        textPaint.setFakeBoldText(true);
        canvas.drawText("⚡ WRAPPED & MATCH PROFILE", width / 2f, 465, textPaint);

        // 3. Ultra Glassmorphic Central Card Container
        RectF cardRect = new RectF(90, 510, width - 90, height - 320);
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(Color.parseColor("#18181F"));
        cardPaint.setAlpha(225);
        canvas.drawRoundRect(cardRect, 56, 56, cardPaint);

        // Dual-Tone Gradient Border Stroke
        Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(4);
        LinearGradient strokeGrad = new LinearGradient(
                90, 510, width - 90, height - 320,
                new int[]{0xFF1DB954, 0xFFE1306C},
                null,
                Shader.TileMode.CLAMP
        );
        cardBorderPaint.setShader(strokeGrad);
        canvas.drawRoundRect(cardRect, 56, 56, cardBorderPaint);

        // User Avatar Circle Ring
        Paint avatarRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        LinearGradient avatarGrad = new LinearGradient(
                width / 2f - 90, 650, width / 2f + 90, 830,
                new int[]{0xFFE1306C, 0xFFFD1D1D, 0xFFF58529},
                null,
                Shader.TileMode.CLAMP
        );
        avatarRingPaint.setShader(avatarGrad);
        canvas.drawCircle(width / 2f, 650, 95, avatarRingPaint);

        Paint avatarInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        avatarInnerPaint.setColor(Color.parseColor("#1DB954"));
        canvas.drawCircle(width / 2f, 650, 88, avatarInnerPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(76);
        textPaint.setFakeBoldText(true);
        String initial = user.getName() != null && !user.getName().isEmpty() ? user.getName().substring(0, 1).toUpperCase(java.util.Locale.getDefault()) : "T";
        canvas.drawText(initial, width / 2f, 676, textPaint);

        // User Display Name
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(58);
        textPaint.setFakeBoldText(true);
        canvas.drawText(user.getName() != null ? user.getName() : "TubeSpot User", width / 2f, 800, textPaint);

        // Role & Instrument Badge Pill
        RectF roleBadge = new RectF(width / 2f - 240, 835, width / 2f + 240, 895);
        Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgePaint.setColor(Color.parseColor("#1DB954"));
        canvas.drawRoundRect(roleBadge, 30, 30, badgePaint);

        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(32);
        textPaint.setFakeBoldText(true);
        String roleText = (user.getRole() != null ? user.getRole() : "Listener") + " • " + (user.getInstrument() != null ? user.getInstrument() : "Yok");
        canvas.drawText(roleText, width / 2f, 876, textPaint);

        // 4. Equalizer + Currently Playing Section
        if (user.getCurrentlyPlaying() != null && !user.getCurrentlyPlaying().isEmpty()) {
            RectF playCard = new RectF(140, 940, width - 140, 1070);
            Paint playBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            playBg.setColor(Color.parseColor("#0A0A0E"));
            canvas.drawRoundRect(playCard, 28, 28, playBg);

            // Equalizer Bars
            Paint eqPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            eqPaint.setColor(Color.parseColor("#1DB954"));
            int[] barHeights = {35, 55, 25, 48, 60, 30, 42};
            float eqStartX = 180;
            for (int h : barHeights) {
                canvas.drawRoundRect(new RectF(eqStartX, 1000 - h / 2f, eqStartX + 8, 1000 + h / 2f), 4, 4, eqPaint);
                eqStartX += 16;
            }

            textPaint.setColor(Color.parseColor("#1DB954"));
            textPaint.setTextSize(28);
            textPaint.setFakeBoldText(true);
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(context.getString(com.cynorra.tubespot.R.string.story_now_playing), 310, 985, textPaint);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(36);
            textPaint.setFakeBoldText(false);
            canvas.drawText(truncate(user.getCurrentlyPlaying(), 28), 310, 1032, textPaint);
        }

        // 5. Top Artists Section (Styled Gradient Chips)
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.parseColor("#E0E0E0"));
        textPaint.setTextSize(36);
        textPaint.setFakeBoldText(true);
        canvas.drawText(context.getString(com.cynorra.tubespot.R.string.story_top_artists), width / 2f, 1140, textPaint);

        List<String> artists = user.getTopArtists();
        if (artists != null && !artists.isEmpty()) {
            int yPos = 1210;
            int limit = Math.min(4, artists.size());
            Paint chipBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            chipBg.setColor(Color.parseColor("#242430"));

            for (int i = 0; i < limit; i++) {
                RectF chipRect = new RectF(160, yPos - 38, width - 160, yPos + 22);
                canvas.drawRoundRect(chipRect, 20, 20, chipBg);

                textPaint.setColor(Color.parseColor("#1DB954"));
                textPaint.setTextSize(32);
                textPaint.setFakeBoldText(true);
                canvas.drawText((i + 1) + ". " + artists.get(i), width / 2f, yPos + 8, textPaint);

                yPos += 75;
            }
        }

        // 6. Strava / Wrapped Style Bottom Call-to-Action Pill
        RectF ctaRect = new RectF(110, height - 250, width - 110, height - 130);
        Paint ctaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        LinearGradient ctaGrad = new LinearGradient(
                110, height - 250, width - 110, height - 130,
                new int[]{0xFFE1306C, 0xFF833AB4, 0xFF405DE6},
                null,
                Shader.TileMode.CLAMP
        );
        ctaPaint.setShader(ctaGrad);
        canvas.drawRoundRect(ctaRect, 60, 60, ctaPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setFakeBoldText(true);
        canvas.drawText(context.getString(com.cynorra.tubespot.R.string.story_cta), width / 2f, height - 173, textPaint);

        return bitmap;
    }

    private static String truncate(String text, int maxChars) {
        if (text == null) return "";
        return text.length() > maxChars ? text.substring(0, maxChars - 3) + "..." : text;
    }

    private static File saveBitmapToCache(Context context, Bitmap bitmap) {
        try {
            File cachePath = new File(context.getCacheDir(), "images");
            if (!cachePath.exists()) {
                cachePath.mkdirs();
            }
            File file = new File(cachePath, "story_share.png");
            FileOutputStream stream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
