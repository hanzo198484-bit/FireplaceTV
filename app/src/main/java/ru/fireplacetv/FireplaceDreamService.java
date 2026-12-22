package ru.fireplacetv;

import android.service.dreams.DreamService;

public class FireplaceDreamService extends DreamService {
    private FireplacePlayerView player;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        player = new FireplacePlayerView(this);
        setContentView(player);
    }

    @Override public void onDreamingStarted() {
        super.onDreamingStarted();
        if (player != null) player.startPlayback();
    }

    @Override public void onDreamingStopped() {
        if (player != null) player.stopPlayback();
        super.onDreamingStopped();
    }

    @Override public void onDetachedFromWindow() {
        if (player != null) player.release();
        super.onDetachedFromWindow();
    }
}
