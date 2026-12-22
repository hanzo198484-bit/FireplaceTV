package ru.fireplacetv;

import android.content.Context;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.IOException;

/**
 * Hardware-decoded local fireplace scene.
 * Place a seamless H.264 MP4 at assets/scenes/fireplace.mp4 and optional
 * AAC/MP3 crackling audio at assets/audio/crackle.mp3.
 */
public final class FireplacePlayerView extends FrameLayout implements SurfaceHolder.Callback {
    private final SurfaceView surface;
    private final TextView status;
    private MediaPlayer video;
    private MediaPlayer audio;
    private boolean surfaceReady;
    private boolean started;
    private boolean destroyed;

    public FireplacePlayerView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        surface = new SurfaceView(context);
        addView(surface, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        surface.getHolder().addCallback(this);

        status = new TextView(context);
        status.setTextColor(0xffd7dce0);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setText("FIREPLACE TV\n\nЛокальная видеосцена пока не добавлена.\nФайл: assets/scenes/fireplace.mp4");
        status.setPadding(48, 32, 48, 32);
        addView(status, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public void startPlayback() {
        started = true;
        if (surfaceReady && !destroyed && video == null) prepareVideo();
    }

    public void stopPlayback() {
        started = false;
        releasePlayers();
    }

    public void release() {
        destroyed = true;
        started = false;
        releasePlayers();
        surface.getHolder().removeCallback(this);
    }

    private void prepareVideo() {
        try {
            video = new MediaPlayer();
            video.setDataSource(getContext().getAssets().openFd("scenes/fireplace.mp4").getFileDescriptor(),
                    getContext().getAssets().openFd("scenes/fireplace.mp4").getStartOffset(),
                    getContext().getAssets().openFd("scenes/fireplace.mp4").getLength());
            video.setDisplay(surface.getHolder());
            video.setLooping(true);
            video.setOnPreparedListener(mp -> {
                if (!started || destroyed) { mp.release(); video = null; return; }
                status.setVisibility(GONE);
                mp.start();
                prepareAudio();
            });
            video.setOnErrorListener((mp, what, extra) -> {
                status.setVisibility(VISIBLE);
                status.setText("Не удалось воспроизвести сцену.\nПроверьте формат MP4/H.264 и файл fireplace.mp4.");
                releasePlayers();
                return true;
            });
            video.prepareAsync();
        } catch (IOException | RuntimeException e) {
            if (video != null) { video.release(); video = null; }
            status.setVisibility(VISIBLE);
            status.setText("Видеосцена не найдена.\nДобавьте assets/scenes/fireplace.mp4");
        }
    }

    private void prepareAudio() {
        try {
            android.content.res.AssetFileDescriptor afd = getContext().getAssets().openFd("audio/crackle.mp3");
            audio = new MediaPlayer();
            audio.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            audio.setLooping(true);
            audio.setVolume(0.75f, 0.75f);
            audio.setOnPreparedListener(mp -> { if (started && !destroyed) mp.start(); });
            audio.prepareAsync();
        } catch (IOException | RuntimeException ignored) {
            if (audio != null) { audio.release(); audio = null; }
        }
    }

    private void releasePlayers() {
        if (audio != null) { try { audio.stop(); } catch (IllegalStateException ignored) {} audio.release(); audio = null; }
        if (video != null) { try { video.stop(); } catch (IllegalStateException ignored) {} video.release(); video = null; }
        status.setVisibility(VISIBLE);
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        surfaceReady = true;
        if (started && !destroyed) prepareVideo();
    }
    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}
    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        releasePlayers();
    }
}
