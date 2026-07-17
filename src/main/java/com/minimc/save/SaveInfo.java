package com.minimc.save;

/** Summary of an existing save shown in the main menu's Load Game list. */
public class SaveInfo {

    public final String name;
    public final long seed;
    public final long lastModified;

    public SaveInfo(String name, long seed, long lastModified) {
        this.name = name;
        this.seed = seed;
        this.lastModified = lastModified;
    }
}
