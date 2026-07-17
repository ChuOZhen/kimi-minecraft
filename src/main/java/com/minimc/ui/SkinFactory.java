package com.minimc.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/**
 * Builds a minimal scene2d skin programmatically (white texture + tinted
 * drawables), so the project needs no external UI assets.
 */
public final class SkinFactory {

    private SkinFactory() {
    }

    public static Skin create() {
        Skin skin = new Skin();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture white = new Texture(pixmap);
        pixmap.dispose();
        skin.add("white", white);

        BitmapFont font = new BitmapFont();
        skin.add("default", font);

        Drawable whiteDrawable = skin.newDrawable("white", Color.WHITE);
        skin.add("white-drawable", whiteDrawable);

        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle labelStyle =
                new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(font, Color.WHITE);
        skin.add("default", labelStyle);

        com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle buttonStyle =
                new com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.newDrawable("white", new Color(0.25f, 0.25f, 0.28f, 1f));
        buttonStyle.over = skin.newDrawable("white", new Color(0.35f, 0.35f, 0.4f, 1f));
        buttonStyle.down = skin.newDrawable("white", new Color(0.15f, 0.15f, 0.18f, 1f));
        skin.add("default", buttonStyle);

        com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle fieldStyle =
                new com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle();
        fieldStyle.font = font;
        fieldStyle.fontColor = Color.BLACK;
        fieldStyle.background = skin.newDrawable("white", new Color(0.9f, 0.9f, 0.9f, 1f));
        fieldStyle.cursor = skin.newDrawable("white", Color.BLACK);
        fieldStyle.selection = skin.newDrawable("white", new Color(0.4f, 0.6f, 1f, 0.5f));
        skin.add("default", fieldStyle);

        com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle sliderStyle =
                new com.badlogic.gdx.scenes.scene2d.ui.Slider.SliderStyle();
        sliderStyle.background = skin.newDrawable("white", new Color(0.3f, 0.3f, 0.3f, 1f));
        sliderStyle.knob = skin.newDrawable("white", new Color(0.8f, 0.8f, 0.8f, 1f));
        skin.add("default", sliderStyle);

        com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle scrollStyle =
                new com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle();
        scrollStyle.background = skin.newDrawable("white", new Color(0.1f, 0.1f, 0.12f, 0.8f));
        skin.add("default", scrollStyle);

        return skin;
    }
}
