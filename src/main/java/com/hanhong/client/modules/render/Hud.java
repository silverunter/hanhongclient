package com.hanhong.client.modules.render;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.HudRenderable;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class Hud extends Module implements HudRenderable {

    private final BooleanSetting watermark = add(new BooleanSetting("Watermark", true));
    private final BooleanSetting arrayList = add(new BooleanSetting("ArrayList", true));
    private final BooleanSetting info = add(new BooleanSetting("Info", true));
    private final BooleanSetting showKeybinds = add(new BooleanSetting("Keybinds", false));

    public Hud() {
        super("Hud", "屏幕信息叠加层", Category.RENDER);
    }

    public boolean watermark() {
        return watermark.get();
    }

    public boolean arrayList() {
        return arrayList.get();
    }

    public boolean info() {
        return info.get();
    }

    public boolean keybinds() {
        return showKeybinds.get();
    }

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        // Drawing is handled by HudRenderer so the layout code stays in one place.
    }
}
