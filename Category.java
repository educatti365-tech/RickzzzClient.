package com.rickzz.client.module;

public enum Category {
    COSMETICS("COSMÉTICOS"),
    PVP("PVP"),
    HUD("HUD"),
    OTHER("OUTROS");

    public final String label;

    Category(String label) { this.label = label; }
}
