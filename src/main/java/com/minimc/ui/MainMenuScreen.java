package com.minimc.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.minimc.core.MiniMinecraftGame;
import com.minimc.save.SaveInfo;
import com.minimc.save.SaveManager;

import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Main menu (spec section 23): New Game with seed input, Load Game, Settings
 * (render distance, music volume) and Exit.
 */
public class MainMenuScreen extends ScreenAdapter {

    private final MiniMinecraftGame game;
    private final Stage stage;
    private final Skin skin;
    private final Table root;

    public MainMenuScreen(MiniMinecraftGame game) {
        this.game = game;
        skin = SkinFactory.create();
        stage = new Stage(new ScreenViewport());
        root = new Table();
        root.setFillParent(true);
        stage.addActor(root);
        showMain();
    }

    private void showMain() {
        root.clear();
        root.defaults().width(320).height(44).pad(6);

        Label title = new Label("MINI MINECRAFT", skin);
        title.setFontScale(2.6f);
        root.add(title).padBottom(30).row();

        Label seedLabel = new Label("World seed (empty = random):", skin);
        root.add(seedLabel).height(24).row();

        TextField seedField = new TextField("", skin);
        seedField.setTextFieldFilter((field, c) -> Character.isDigit(c) || c == '-');
        seedField.setMessageText("123456789");
        root.add(seedField).height(36).row();

        TextButton newGame = new TextButton("New Game", skin);
        newGame.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.startNewGame(parseSeed(seedField.getText()));
            }
        });
        root.add(newGame).row();

        TextButton load = new TextButton("Load Game", skin);
        load.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showLoad();
            }
        });
        root.add(load).row();

        TextButton settings = new TextButton("Settings", skin);
        settings.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showSettings();
            }
        });
        root.add(settings).row();

        TextButton exit = new TextButton("Exit", skin);
        exit.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        root.add(exit).row();
    }

    private static long parseSeed(String text) {
        if (text == null || text.isBlank() || "-".equals(text)) {
            return new Random().nextLong();
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return text.hashCode(); // accept arbitrary text as a seed
        }
    }

    private void showLoad() {
        root.clear();
        root.defaults().width(460).height(40).pad(4);

        Label title = new Label("Load Game", skin);
        title.setFontScale(1.6f);
        root.add(title).padBottom(16).row();

        List<SaveInfo> saves = SaveManager.listSaves(game.getSavesRoot());
        if (saves.isEmpty()) {
            root.add(new Label("No saves found.", skin)).row();
        } else {
            Table list = new Table();
            list.defaults().width(440).height(36).pad(2);
            for (SaveInfo info : saves) {
                String text = info.name + "   (seed " + info.seed + ", "
                        + new Date(info.lastModified) + ")";
                TextButton button = new TextButton(text, skin);
                button.getLabel().setFontScale(0.8f);
                button.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        game.loadGame(info.name);
                    }
                });
                list.add(button).row();
            }
            ScrollPane pane = new ScrollPane(list, skin);
            pane.setFadeScrollBars(false);
            root.add(pane).height(300).row();
        }

        TextButton back = new TextButton("Back", skin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showMain();
            }
        });
        root.add(back).padTop(10).row();
    }

    private void showSettings() {
        root.clear();
        root.defaults().width(320).height(36).pad(6);

        Label title = new Label("Settings", skin);
        title.setFontScale(1.6f);
        root.add(title).padBottom(16).row();

        Label distanceLabel = new Label("Render distance: " + game.getRenderDistance(), skin);
        root.add(distanceLabel).height(24).row();
        Slider distance = new Slider(2, 12, 1, false, skin);
        distance.setValue(game.getRenderDistance());
        distance.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setRenderDistance((int) distance.getValue());
                distanceLabel.setText("Render distance: " + game.getRenderDistance());
            }
        });
        root.add(distance).row();

        Label volumeLabel = new Label("Music volume: "
                + (int) (game.audio.getVolume() * 100) + "%", skin);
        root.add(volumeLabel).height(24).padTop(16).row();
        Slider volume = new Slider(0, 1, 0.05f, false, skin);
        volume.setValue(game.audio.getVolume());
        volume.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.audio.setVolume(volume.getValue());
                volumeLabel.setText("Music volume: " + (int) (game.audio.getVolume() * 100) + "%");
            }
        });
        root.add(volume).row();

        TextButton back = new TextButton("Back", skin);
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showMain();
            }
        });
        root.add(back).padTop(20).row();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Gdx.input.setCursorCatched(false);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.08f, 0.09f, 0.11f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
