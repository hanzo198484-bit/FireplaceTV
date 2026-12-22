package ru.fireplacetv;

import android.content.Context;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.VideoView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Uses Android VideoView rather than a manually managed SurfaceView.
 * VideoView owns its surface lifecycle, which is more reliable on older TV firmware.
 */
public final class FireplacePlayerView extends FrameLayout {
    private final VideoView video;
    private final TextView status;
    private MediaPlayer audio;
    private boolean started;
    private boolean released;

    public FireplacePlayerView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        video = new VideoView(context);
        addView(video, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        status = new TextView(context);
        status.setTextColor(0xffeeeeee);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setText("Загрузка камина…");
        addView(status, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public void startPlayback() {
        started = true;
        if (released || video.isPlaying()) return;
        try {
            File clip = new File(getContext().getCacheDir(), "fireplace.mp4");
            if (!clip.isFile() || clip.length() < 100_000) {
                try (InputStream in = getContext().getAssets().open("scenes/fireplace.mp4");
                     FileOutputStream out = new FileOutputStream(clip)) {
                    byte[] buffer = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                }
            }
            video.setVideoURI(Uri.fromFile(clip));
            video.setOnPreparedListener(mp -> {
                if (!started || released) return;
                mp.setLooping(true);
                mp.setVolume(1.0f, 1.0f);
                status.setVisibility(GONE);
                video.start();
                startAudio();
            });
            video.setOnErrorListener((mp, what, extra) -> {
                status.setText("Не удалось запустить видео. Код: " + what + "/" + extra);
                status.setVisibility(VISIBLE);
                return true;
            });
            video.setOnCompletionListener(mp -> { if (started && !released) video.start(); });
        } catch (Exception e) {
            status.setText("Ошибка загрузки видеосцены: " + e.getClass().getSimpleName());
            status.setVisibility(VISIBLE);
        }
    }

    private void startAudio() {
        if (audio != null || !started || released) return;
        try {
            android.content.res.AssetFileDescriptor afd = getContext().getAssets().openFd("audio/crackle.mp3");
            audio = new MediaPlayer();
            audio.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            audio.setLooping(true);
            audio.setVolume(1.0f, 1.0f);
            audio.setOnPreparedListener(mp -> { if (started && !released) mp.start(); });
            audio.prepareAsync();
        } catch (Exception ignored) {
            if (audio != null) { audio.release(); audio = null; }
        }
    }

    public void stopPlayback() {
        started = false;
        if (video.isPlaying()) video.pause();
        if (audio != null) { try { audio.pause(); } catch (IllegalStateException ignored) {} }
    }

    public void release() {
        released = true;
        started = false;
        video.stopPlayback();
        if (audio != null) { try { audio.stop(); } catch (IllegalStateException ignored) {} audio.release(); audio = null; }
    }
}
