package com.minimc.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

/**
 * Audio system (spec section 25). No sound effects are required; this is an
 * optional background-music hook plus the extension point for future sounds.
 * If assets/music.ogg exists it is looped at the configured volume; the game
 * ships without assets, so by default this is a no-op.
 */
public class AudioManager {

    private Music music;
    private float volume = 0.5f;

    /** Loads and starts background music if the optional file is present. */
    public void startMusic() {
        if (music != null) {
            return;
        }
        try {
            if (Gdx.files != null && Gdx.files.internal("music.ogg").exists()) {
                music = Gdx.audio.newMusic(Gdx.files.internal("music.ogg"));
                music.setLooping(true);
                music.setVolume(volume);
                music.play();
            }
        } catch (Exception e) {
            // Music is optional; a missing/corrupt file must not break the game.
            System.err.println("[AudioManager] Could not start music: " + e);
        }
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
        if (music != null) {
            music.setVolume(this.volume);
        }
    }

    public float getVolume() {
        return volume;
    }

    /** Future extension point: play a named sound effect. */
    public void playSound(String name) {
        // Intentionally empty: no block/entity sounds required by the spec.
    }

    public void dispose() {
        if (music != null) {
            music.dispose();
            music = null;
        }
    }
}
