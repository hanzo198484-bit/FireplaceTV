package ru.fireplacetv;

import android.service.dreams.DreamService;

public class FireplaceDreamService extends DreamService {
    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(true);
        setContentView(new FireplaceView(this));
    }
}
