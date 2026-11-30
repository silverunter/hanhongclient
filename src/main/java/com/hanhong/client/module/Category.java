package com.hanhong.client.module;

public enum Category {

    COMBAT("Combat", "战斗"),
    MOVEMENT("Movement", "移动"),
    RENDER("Render", "渲染"),
    PLAYER("Player", "玩家"),
    MISC("Misc", "杂项");

    public final String title;
    public final String chinese;

    Category(String title, String chinese) {
        this.title = title;
        this.chinese = chinese;
    }
}
