package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.NumberSetting;

public class HitBox extends Module {

    private static HitBox instance;

    private final NumberSetting expand = add(new NumberSetting("Expand", 0.3, 0.05, 1.0, 0.05, "b"));

    public HitBox() {
        super("HitBox", "放大其他实体的碰撞箱，更容易打中", Category.COMBAT);
        instance = this;
    }

    /** Used by the entity mixin, avoids a module lookup on every bounding box query. */
    public static double expansion() {
        return instance != null && instance.isEnabled() ? instance.expand.getValue() : 0.0D;
    }

    @Override
    public boolean isVisible() {
        return true;
    }
}
