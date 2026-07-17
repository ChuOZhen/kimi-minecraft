package com.minimc;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.minimc.core.MiniMinecraftGame;

public class DesktopLauncher {

    public static void main(String[] args) {
        MiniMinecraftGame game = new MiniMinecraftGame();
        for (int i = 0; i < args.length; i++) {
            if ("--smoke".equals(args[i])) {
                game.smokeTest = true;
            } else if ("--seed".equals(args[i]) && i + 1 < args.length) {
                game.smokeSeed = Long.parseLong(args[++i]);
            }
        }

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Mini Minecraft Demo");
        config.setWindowedMode(1280, 720);
        config.setForegroundFPS(60);
        config.setIdleFPS(30);

        new Lwjgl3Application(game, config);
    }
}
