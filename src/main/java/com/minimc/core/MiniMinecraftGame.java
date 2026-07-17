package com.minimc.core;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.minimc.audio.AudioManager;
import com.minimc.ui.MainMenuScreen;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application root. Owns cross-screen state (settings, audio) and switches
 * between the main menu and game screens. Per spec section 5 it contains no
 * gameplay logic itself.
 */
public class MiniMinecraftGame extends Game {

    private final Path savesRoot = Paths.get("saves");
    public final AudioManager audio = new AudioManager();

    /** Test hook: when true, a fixed-seed world is launched directly and the
     * app exits by itself after a few hundred rendered frames. */
    public boolean smokeTest;
    public long smokeSeed = 123456789L;

    private Preferences prefs;
    private int renderDistance = 6;

    @Override
    public void create() {
        prefs = Gdx.app.getPreferences("mini-minecraft");
        renderDistance = Math.max(2, Math.min(12, prefs.getInteger("renderDistance", 6)));
        audio.setVolume(prefs.getFloat("musicVolume", 0.5f));
        audio.startMusic();

        if (smokeTest) {
            setScreen(new GameScreen(this, smokeSeed, "smoke", false));
        } else {
            setScreen(new MainMenuScreen(this));
        }
    }

    public Path getSavesRoot() {
        return savesRoot;
    }

    public int getRenderDistance() {
        return renderDistance;
    }

    public void setRenderDistance(int renderDistance) {
        this.renderDistance = Math.max(2, Math.min(12, renderDistance));
        prefs.putInteger("renderDistance", this.renderDistance);
        prefs.flush();
    }

    public void setMusicVolume(float volume) {
        audio.setVolume(volume);
        prefs.putFloat("musicVolume", volume);
        prefs.flush();
    }

    public void startNewGame(long seed) {
        String saveName = "world-" + Long.toUnsignedString(seed & 0xFFFFFF) + "-"
                + System.currentTimeMillis() % 100000;
        switchScreen(new GameScreen(this, seed, saveName, false));
    }

    public void loadGame(String saveName) {
        switchScreen(new GameScreen(this, 0L, saveName, true));
    }

    public void returnToMenu() {
        switchScreen(new MainMenuScreen(this));
    }

    /** Replaces the current screen and disposes the old one (Game.setScreen
     * only hides it). */
    private void switchScreen(Screen next) {
        Screen old = getScreen();
        setScreen(next);
        if (old != null) {
            old.dispose();
        }
    }

    @Override
    public void dispose() {
        audio.dispose();
        super.dispose();
    }
}
