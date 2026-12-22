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

/** Full-screen long-form fireplace playback. Audio is muxed with video to avoid a second drifting loop. */
public final class FireplacePlayerView extends FrameLayout {
    private final VideoView video;
    private final TextView status;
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
            if (!clip.isFile() || clip.length() < 1_000_000) {
                try (InputStream in = getContext().getAssets().open("scenes/fireplace.mp4");
                     FileOutputStream out = new FileOutputStream(clip)) {
                    byte[] buffer = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                    out.getFD().sync();
                }
            }
            video.setOnPreparedListener(mp -> {
                if (!started || released) return;
                mp.setLooping(true);
                mp.setVolume(1.0f, 1.0f);
                status.setVisibility(GONE);
                video.start();
            });
            video.setOnErrorListener((mp, what, extra) -> {
                status.setText("Не удалось запустить видео. Код: " + what + "/" + extra);
                status.setVisibility(VISIBLE);
                return true;
            });
            video.setOnCompletionListener(mp -> { if (started && !released) video.start(); });
            video.setVideoURI(Uri.fromFile(clip));
        } catch (Exception e) {
            status.setText("Ошибка загрузки видеосцены: " + e.getClass().getSimpleName());
            status.setVisibility(VISIBLE);
        }
    }

    public void stopPlayback() {
        started = false;
        if (video.isPlaying()) video.pause();
    }

    public void release() {
        released = true;
        started = false;
        video.stopPlayback();
    }
}
