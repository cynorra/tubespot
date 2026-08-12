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

public class InstagramStoryShareUtil {

    public static void shareUserCardToInstagramStory(Context context, User user) {
        if (context == null || user == null) return;

        Bitmap bitmap = generateStoryBitmap(context, user);
        if (bitmap == null) {
            Toast.makeText(context, "Hikaye kartı oluşturulamadı.", Toast.LENGTH_SHORT).show();
            return;
        }

        File imageFile = saveBitmapToCache(context, bitmap);
        if (imageFile == null) {
            Toast.makeText(context, "Görsel önbelleğe yazılamadı.", Toast.LENGTH_SHORT).show();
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
            // Fallback: Instagram story intent not handled directly, open system share sheet
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "TubeSpot'ta müzik ikizimi keşfet! 🎧 #TubeSpot");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(shareIntent, "Hikayende Paylaş"));
        }
    }

    private static Bitmap generateStoryBitmap(Context context, User user) {
        int width = 1080;
        int height = 1920;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // 1. Background Gradient (Sleek Dark Mode with Spotify Green Glow)
        Paint bgPaint = new Paint();
        LinearGradient bgGradient = new LinearGradient(
                0, 0, 0, height,
                new int[]{0xFF0A0A0A, 0xFF121212, 0xFF071A0E},
                null,
                Shader.TileMode.CLAMP
        );
        bgPaint.setShader(bgGradient);
        canvas.drawRect(0, 0, width, height, bgPaint);

        // Decorative Glow Orbs
        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(Color.parseColor("#1DB954"));
        glowPaint.setAlpha(40);
        canvas.drawCircle(width / 2f, 300, 450, glowPaint);

        glowPaint.setColor(Color.parseColor("#E1306C"));
        glowPaint.setAlpha(30);
        canvas.drawCircle(width / 2f, height - 350, 400, glowPaint);

        // 2. Header Brand Title
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(54);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("🎵 TUBESPOT", width / 2f, 220, textPaint);

        textPaint.setColor(Color.parseColor("#B3B3B3"));
        textPaint.setTextSize(32);
        textPaint.setFakeBoldText(false);
        canvas.drawText("SPOTIFY COLLAB & MATCH", width / 2f, 275, textPaint);

        // 3. Central Card Container (Glassmorphism effect)
        RectF cardRect = new RectF(100, 360, width - 100, height - 360);
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(Color.parseColor("#222222"));
        cardPaint.setAlpha(210);
        canvas.drawRoundRect(cardRect, 48, 48, cardPaint);

        Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(3);
        cardBorderPaint.setColor(Color.parseColor("#1DB954"));
        cardBorderPaint.setAlpha(120);
        canvas.drawRoundRect(cardRect, 48, 48, cardBorderPaint);

        // User Avatar Circle Placeholder
        Paint avatarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        avatarPaint.setColor(Color.parseColor("#1DB954"));
        canvas.drawCircle(width / 2f, 520, 90, avatarPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(72);
        textPaint.setFakeBoldText(true);
        String initial = user.getName() != null && !user.getName().isEmpty() ? user.getName().substring(0, 1).toUpperCase() : "T";
        canvas.drawText(initial, width / 2f, 545, textPaint);

        // User Name
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(56);
        textPaint.setFakeBoldText(true);
        canvas.drawText(user.getName() != null ? user.getName() : "TubeSpot User", width / 2f, 680, textPaint);

        // Role & Instrument Badge
        RectF roleBadge = new RectF(width / 2f - 220, 720, width / 2f + 220, 780);
        Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgePaint.setColor(Color.parseColor("#1DB954"));
        canvas.drawRoundRect(roleBadge, 30, 30, badgePaint);

        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30);
        textPaint.setFakeBoldText(true);
        String roleText = (user.getRole() != null ? user.getRole() : "Listener") + " • " + (user.getInstrument() != null ? user.getInstrument() : "Yok");
        canvas.drawText(roleText, width / 2f, 760, textPaint);

        // Currently Playing Section
        if (user.getCurrentlyPlaying() != null && !user.getCurrentlyPlaying().isEmpty()) {
            RectF playCard = new RectF(150, 840, width - 150, 960);
            Paint playBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            playBg.setColor(Color.parseColor("#121212"));
            canvas.drawRoundRect(playCard, 24, 24, playBg);

            textPaint.setColor(Color.parseColor("#1DB954"));
            textPaint.setTextSize(30);
            textPaint.setFakeBoldText(true);
            canvas.drawText("🎧 ŞU AN DİNLİYOR", width / 2f, 890, textPaint);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(34);
            textPaint.setFakeBoldText(false);
            canvas.drawText(truncate(user.getCurrentlyPlaying(), 32), width / 2f, 935, textPaint);
        }

        // Top Artists Section
        textPaint.setColor(Color.parseColor("#E0E0E0"));
        textPaint.setTextSize(36);
        textPaint.setFakeBoldText(true);
        canvas.drawText("🔥 En Çok Dinlenen Sanatçılar", width / 2f, 1050, textPaint);

        if (user.getTopArtists() != null && !user.getTopArtists().isEmpty()) {
            int yPos = 1120;
            textPaint.setTextSize(34);
            textPaint.setFakeBoldText(false);
            textPaint.setColor(Color.parseColor("#B3B3B3"));
            int limit = Math.min(5, user.getTopArtists().size());
            for (int i = 0; i < limit; i++) {
                canvas.drawText((i + 1) + ". " + user.getTopArtists().get(i), width / 2f, yPos, textPaint);
                yPos += 55;
            }
        }

        // 4. Strava/Wrapped Style Bottom Call To Action Badge
        RectF ctaRect = new RectF(120, height - 280, width - 120, height - 160);
        Paint ctaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        LinearGradient ctaGrad = new LinearGradient(
                120, height - 280, width - 120, height - 160,
                new int[]{0xFFE1306C, 0xFF833AB4},
                null,
                Shader.TileMode.CLAMP
        );
        ctaPaint.setShader(ctaGrad);
        canvas.drawRoundRect(ctaRect, 60, 60, ctaPaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(38);
        textPaint.setFakeBoldText(true);
        canvas.drawText("TubeSpot'ta Müzik İkizini Bul! ⚡", width / 2f, height - 205, textPaint);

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
