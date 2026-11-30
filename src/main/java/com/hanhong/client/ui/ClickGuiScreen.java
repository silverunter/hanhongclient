package com.hanhong.client.ui;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.config.ConfigManager;
import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.ColorSetting;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.setting.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Silver-style click GUI: neon sidebar, module cards with switches and a live settings panel.
 */
public class ClickGuiScreen extends Screen {

    private static final float PANEL_W = 600.0F;
    private static final float PANEL_H = 376.0F;
    private static final float TITLE_H = 46.0F;
    private static final float SIDEBAR_W = 56.0F;
    private static final float SETTINGS_W = 172.0F;
    private static final float PAD = 14.0F;
    private static final float CARD_H = 34.0F;
    private static final float CARD_GAP = 6.0F;

    private static final int[] COLOR_PRESETS = {
            0xFFFF2E5E, 0xFFFF8A3D, 0xFFFFE14D, 0xFF4ADE80,
            0xFF38BDF8, 0xFFA78BFA, 0xFFF472B6, 0xFFFFFFFF
    };

    private final Category[] categories = Category.values();

    private Category category = Category.COMBAT;
    private Module selected;
    private String query = "";
    private boolean queryFocused;

    private float scroll;
    private float scrollTarget;
    private float settingsScroll;
    private float settingsScrollTarget;

    private long openedAt;
    private float windowOffsetX;
    private float windowOffsetY;
    private boolean draggingWindow;
    private float dragOffsetX;
    private float dragOffsetY;

    private final Screen parent;

    /** Shrinks the whole panel when the GUI scale leaves less room than the fixed layout needs. */
    private float viewScale = 1.0F;
    private float viewCenterX;
    private float viewCenterY;

    private NumberSetting draggingSlider;
    private float sliderLeft;
    private float sliderWidth;

    // cached layout
    private float panelX;
    private float panelY;
    private float contentX;
    private float contentY;
    private float contentW;
    private float contentH;
    private float listY;
    private float listH;
    private float cardW;
    private int columns = 2;
    private float settingsX;
    private float settingsY;
    private float settingsH;

    public ClickGuiScreen() {
        this(null);
    }

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("HanHongClient"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        windowOffsetX = 0.0F;
        windowOffsetY = 0.0F;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Custom backdrop, vanilla blur/dim is intentionally skipped.
    }

    private float easeOut() {
        float progress = Math.min(1.0F, (System.currentTimeMillis() - openedAt) / 180.0F);
        return 1.0F - (float) Math.pow(1.0F - progress, 3.0);
    }

    private void layout() {
        viewCenterX = width / 2.0F;
        viewCenterY = height / 2.0F;
        viewScale = Math.min(1.0F, Math.min((width - 24.0F) / PANEL_W, (height - 24.0F) / PANEL_H));
        if (viewScale < 0.4F) {
            viewScale = 0.4F;
        }

        panelX = (width - PANEL_W) / 2.0F + windowOffsetX;
        panelY = (height - PANEL_H) / 2.0F + windowOffsetY;

        contentX = panelX + SIDEBAR_W + PAD;
        contentY = panelY + TITLE_H + 8.0F;
        float bottom = panelY + PANEL_H - 26.0F;
        contentH = bottom - contentY;

        boolean showSettings = selected != null;
        contentW = panelX + PANEL_W - PAD - contentX - (showSettings ? SETTINGS_W + 12.0F : 0.0F);

        columns = contentW >= 260.0F ? 2 : 1;
        cardW = (contentW - CARD_GAP * (columns - 1)) / columns;
        listY = contentY + 28.0F;
        listH = contentH - 28.0F;

        settingsX = panelX + PANEL_W - PAD - SETTINGS_W;
        settingsY = contentY;
        settingsH = contentH;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        layout();
        scroll += (scrollTarget - scroll) * 0.28F;
        settingsScroll += (settingsScrollTarget - settingsScroll) * 0.28F;

        float ease = easeOut();
        float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 900.0));

        Render2D.rect(context, 0, 0, width, height, Theme.withAlpha(Theme.BACKDROP, (int) (0xC7 * ease)));

        var matrices = context.getMatrices();
        float scale = viewScale * (0.975F + 0.025F * ease);
        matrices.pushMatrix();
        matrices.translate(viewCenterX, viewCenterY);
        matrices.scale(scale, scale);
        matrices.translate(-viewCenterX, -viewCenterY);

        // panel glow + body
        Render2D.glow(context, panelX, panelY, PANEL_W, PANEL_H, 12.0F, Theme.ACCENT, 9, 0.35F + 0.25F * pulse);
        Render2D.roundRect(context, panelX - 1, panelY - 1, PANEL_W + 2, PANEL_H + 2, 13.0F, Theme.BORDER);
        Render2D.roundRectGradient(context, panelX, panelY, PANEL_W, PANEL_H, 12.0F, Theme.PANEL_TOP, Theme.PANEL_BOTTOM);
        Render2D.roundRect(context, panelX + 1, panelY + 1, PANEL_W - 2, 1.0F, 0.5F, Theme.BORDER_SOFT);

        renderTitle(context, mouseX, mouseY, pulse);
        renderSidebar(context, mouseX, mouseY);
        renderContent(context, mouseX, mouseY);
        if (selected != null) {
            renderSettings(context, mouseX, mouseY);
        }
        renderFooter(context);

        matrices.popMatrix();
    }

    private void renderTitle(DrawContext context, int mouseX, int mouseY, float pulse) {
        // logo tile
        Render2D.roundRectGradient(context, panelX + 16, panelY + 12, 22, 22, 7.0F, Theme.ACCENT, Theme.ACCENT_DARK);
        Render2D.glow(context, panelX + 16, panelY + 12, 22, 22, 7.0F, Theme.ACCENT, 5, 0.45F + 0.3F * pulse);
        Render2D.scaledText(context, "H", panelX + 22.5F, panelY + 16.5F, 1.5F, 0xFFFFFFFF, false);

        Render2D.scaledText(context, "HANHONG", panelX + 46, panelY + 11, 1.25F, Theme.TEXT, true);
        Render2D.text(context, "CLIENT", panelX + 46.5F, panelY + 27, Theme.ACCENT, false);
        Render2D.text(context, "v" + HanHongClient.VERSION, panelX + 46 + Render2D.textWidth("CLIENT") + 5,
                panelY + 27, Theme.TEXT_MUTED, false);

        // close button
        float closeSize = 22.0F;
        float closeX = panelX + PANEL_W - PAD - closeSize + 2;
        float closeY = panelY + 12;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, closeSize, closeSize);
        Render2D.roundRect(context, closeX, closeY, closeSize, closeSize, 7.0F,
                closeHover ? Theme.withAlpha(Theme.ACCENT, 60) : Theme.CARD);
        Icons.CLOSE.draw(context, closeX + closeSize / 2.0F, closeY + closeSize / 2.0F, 10.0F,
                closeHover ? Theme.ACCENT : Theme.TEXT_DIM);

        // search field
        float searchW = 148.0F;
        float searchH = 22.0F;
        float searchX = closeX - 8 - searchW;
        float searchY = closeY;
        boolean searchHover = inside(mouseX, mouseY, searchX, searchY, searchW, searchH);
        Render2D.roundRect(context, searchX, searchY, searchW, searchH, 7.0F, Theme.CARD);
        if (queryFocused) {
            Render2D.strokeRoundRect(context, searchX, searchY, searchW, searchH, 7.0F, 1.0F, Theme.withAlpha(Theme.ACCENT, 170));
        }
        Icons.SEARCH.draw(context, searchX + 12, searchY + searchH / 2.0F, 10.0F,
                queryFocused ? Theme.ACCENT : Theme.TEXT_MUTED);
        String display = query.isEmpty() ? "搜索模块…" : query;
        int color = query.isEmpty() ? Theme.TEXT_MUTED : Theme.TEXT;
        Render2D.text(context, display, searchX + 22, searchY + 7, color, false);
        if (queryFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
            float caret = searchX + 22 + Render2D.textWidth(query) + 1;
            Render2D.rect(context, caret, searchY + 6, 1.0F, 10.0F, Theme.ACCENT);
        }
        if (searchHover && query.isEmpty()) {
            // subtle affordance only, no extra visuals needed
        }
    }

    private void renderSidebar(DrawContext context, int mouseX, int mouseY) {
        float itemSize = 36.0F;
        float gap = 7.0F;
        float x = panelX + (SIDEBAR_W - itemSize) / 2.0F + 1;
        float y = panelY + TITLE_H + 8.0F;

        Render2D.roundRect(context, panelX + SIDEBAR_W, panelY + TITLE_H, 1.0F, PANEL_H - TITLE_H - 12, 0.5F,
                Theme.withAlpha(0xFFFFFFFF, 8));

        for (Category value : categories) {
            boolean active = value == category && query.isEmpty();
            boolean hover = inside(mouseX, mouseY, x, y, itemSize, itemSize);

            if (active) {
                Render2D.roundRectGradient(context, x, y, itemSize, itemSize, 8.0F,
                        Theme.withAlpha(Theme.ACCENT, 70), Theme.withAlpha(Theme.ACCENT, 26));
                Render2D.strokeRoundRect(context, x, y, itemSize, itemSize, 8.0F, 1.0F, Theme.withAlpha(Theme.ACCENT, 200));
                Render2D.glow(context, x, y, itemSize, itemSize, 8.0F, Theme.ACCENT, 4, 0.5F);
            } else if (hover) {
                Render2D.roundRect(context, x, y, itemSize, itemSize, 8.0F, Theme.CARD_HOVER);
            }

            int iconColor = active ? Theme.TEXT : (hover ? Theme.TEXT_DIM : Theme.TEXT_MUTED);
            icon(value).draw(context, x + itemSize / 2.0F, y + itemSize / 2.0F, 15.0F, iconColor);

            // active marker
            if (active) {
                Render2D.roundRect(context, x - 6, y + itemSize / 2.0F - 7, 2.5F, 14, 1.25F, Theme.ACCENT);
            }

            if (hover) {
                Render2D.text(context, value.chinese, x + itemSize + 10, y + itemSize / 2.0F - 4,
                        Theme.TEXT_DIM, false);
            }
            y += itemSize + gap;
        }
    }

    private Icons icon(Category category) {
        return switch (category) {
            case COMBAT -> Icons.CROSSHAIR;
            case MOVEMENT -> Icons.RUN;
            case RENDER -> Icons.CUBE;
            case PLAYER -> Icons.USER;
            case MISC -> Icons.GEAR;
        };
    }

    private void renderContent(DrawContext context, int mouseX, int mouseY) {
        List<Module> modules = visibleModules();
        String header = query.isEmpty() ? category.title : "Search";
        Render2D.scaledText(context, header.toUpperCase(), contentX, contentY, 1.1F, Theme.TEXT, true);
        Render2D.text(context, query.isEmpty() ? category.chinese : "全部", contentX + Render2D.textWidth(header.toUpperCase()) * 1.1F + 8,
                contentY + 3, Theme.TEXT_MUTED, false);
        Render2D.textRight(context, modules.size() + " modules", contentX + contentW, contentY + 2, Theme.TEXT_MUTED, false);
        Render2D.rect(context, contentX, contentY + 18, contentW, 1.0F, Theme.withAlpha(0xFFFFFFFF, 10));

        int rows = (int) Math.ceil(modules.size() / (double) columns);
        float totalHeight = rows * CARD_H + Math.max(0, rows - 1) * CARD_GAP;
        float maxScroll = Math.max(0.0F, totalHeight - listH);
        scrollTarget = Math.max(0.0F, Math.min(maxScroll, scrollTarget));
        scroll = Math.max(0.0F, Math.min(maxScroll, scroll));

        Render2D.enableScissor(context, (int) contentX, (int) listY, (int) (contentX + contentW), (int) (listY + listH));
        for (int i = 0; i < modules.size(); i++) {
            int row = i / columns;
            int column = i % columns;
            float x = contentX + column * (cardW + CARD_GAP);
            float y = listY + row * (CARD_H + CARD_GAP) - scroll;
            if (y + CARD_H < listY - 2 || y > listY + listH + 2) {
                continue;
            }
            renderCard(context, modules.get(i), x, y, mouseX, mouseY);
        }
        Render2D.disableScissor(context);

        if (modules.isEmpty()) {
            Render2D.textCentered(context, "没有匹配的模块", contentX + contentW / 2.0F, listY + 20, Theme.TEXT_MUTED, false);
        }

        if (totalHeight > listH) {
            float trackX = contentX + contentW - 2;
            float thumbH = Math.max(24.0F, listH * (listH / totalHeight));
            float thumbY = listY + (listH - thumbH) * (scroll / Math.max(1.0F, maxScroll));
            Render2D.roundRect(context, trackX, listY, 2.0F, listH, 1.0F, Theme.withAlpha(0xFFFFFFFF, 10));
            Render2D.roundRect(context, trackX, thumbY, 2.0F, thumbH, 1.0F, Theme.withAlpha(Theme.ACCENT, 150));
        }
    }

    private void renderCard(DrawContext context, Module module, float x, float y, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, x, y, cardW, CARD_H);
        boolean enabled = module.isEnabled();
        boolean isSelected = module == selected;

        int background = enabled ? Theme.CARD_ACTIVE : Theme.CARD;
        if (hover) {
            background = Theme.lerp(background, Theme.CARD_HOVER, 0.65F);
        }
        Render2D.roundRect(context, x, y, cardW, CARD_H, 8.0F, background);

        if (enabled) {
            Render2D.glow(context, x, y, cardW, CARD_H, 8.0F, Theme.ACCENT, 3, 0.28F);
            Render2D.roundRect(context, x, y + 7, 2.0F, CARD_H - 14, 1.0F, Theme.ACCENT);
        }
        if (isSelected) {
            Render2D.strokeRoundRect(context, x, y, cardW, CARD_H, 8.0F, 1.0F, Theme.withAlpha(Theme.ACCENT, 150));
        }

        Render2D.text(context, module.getName(), x + 10, y + 6, enabled ? Theme.TEXT : Theme.TEXT_DIM, true);
        Render2D.scaledText(context, module.getDescription(), x + 10, y + 19, 0.72F, Theme.TEXT_MUTED, false);

        Icons.CHEVRON.draw(context, x + cardW - 46, y + CARD_H / 2.0F, 9.0F,
                isSelected || hover ? Theme.TEXT_DIM : Theme.withAlpha(Theme.TEXT_MUTED, 120));
        drawSwitch(context, x + cardW - 34, y + CARD_H / 2.0F, 24.0F, 13.0F, enabled);
    }

    private void drawSwitch(DrawContext context, float x, float centerY, float w, float h, boolean on) {
        float y = centerY - h / 2.0F;
        Render2D.roundRect(context, x, y, w, h, h / 2.0F, on ? Theme.ACCENT : Theme.SWITCH_OFF);
        if (on) {
            Render2D.glow(context, x, y, w, h, h / 2.0F, Theme.ACCENT, 3, 0.5F);
        }
        float knob = h - 4.0F;
        float knobX = on ? x + w - knob - 2.0F : x + 2.0F;
        Render2D.circle(context, knobX + knob / 2.0F, centerY, knob / 2.0F, on ? 0xFFFFFFFF : Theme.SWITCH_KNOB);
    }

    private void renderSettings(DrawContext context, int mouseX, int mouseY) {
        Render2D.roundRect(context, settingsX, settingsY, SETTINGS_W, settingsH, 10.0F, Theme.SIDEBAR);
        Render2D.strokeRoundRect(context, settingsX, settingsY, SETTINGS_W, settingsH, 10.0F, 1.0F, Theme.BORDER);

        float innerX = settingsX + 12;
        float innerW = SETTINGS_W - 24;

        Render2D.circle(context, innerX + 3, settingsY + 16, 3.0F, Theme.ACCENT);
        Render2D.text(context, selected.getName(), innerX + 11, settingsY + 12, Theme.TEXT, true);
        Render2D.scaledText(context, selected.getDescription(), innerX, settingsY + 26, 0.72F, Theme.TEXT_MUTED, false);
        Render2D.rect(context, settingsX + 10, settingsY + 40, SETTINGS_W - 20, 1.0F, Theme.withAlpha(0xFFFFFFFF, 10));

        List<Setting<?>> settings = selected.getSettings();
        float viewTop = settingsY + 46;
        float viewHeight = settingsH - 58;
        if (settings.isEmpty()) {
            Render2D.textCentered(context, "该模块没有可配置项", settingsX + SETTINGS_W / 2.0F, viewTop + 10, Theme.TEXT_MUTED, false);
            return;
        }

        float total = 0.0F;
        for (Setting<?> setting : settings) {
            total += rowHeight(setting) + 6.0F;
        }
        float maxScroll = Math.max(0.0F, total - viewHeight);
        settingsScrollTarget = Math.max(0.0F, Math.min(maxScroll, settingsScrollTarget));
        settingsScroll = Math.max(0.0F, Math.min(maxScroll, settingsScroll));

        Render2D.enableScissor(context, (int) settingsX, (int) viewTop, (int) (settingsX + SETTINGS_W), (int) (viewTop + viewHeight));
        float y = viewTop - settingsScroll;
        for (Setting<?> setting : settings) {
            float height = rowHeight(setting);
            renderSettingRow(context, setting, innerX, y, innerW, height, mouseX, mouseY);
            y += height + 6.0F;
        }
        Render2D.disableScissor(context);
    }

    private float rowHeight(Setting<?> setting) {
        return setting instanceof NumberSetting ? 34.0F : 24.0F;
    }

    private void renderSettingRow(DrawContext context, Setting<?> setting, float x, float y, float w, float height,
                                  int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, x, y, w, height);
        Render2D.roundRect(context, x - 4, y, w + 8, height, 6.0F, hover ? Theme.CARD_HOVER : Theme.CARD);
        Render2D.text(context, setting.getName(), x + 4, y + (setting instanceof NumberSetting ? 5 : 8), Theme.TEXT_DIM, false);

        if (setting instanceof BooleanSetting bool) {
            drawSwitch(context, x + w - 26, y + height / 2.0F, 22.0F, 12.0F, bool.get());
        } else if (setting instanceof NumberSetting number) {
            Render2D.textRight(context, number.displayValue(), x + w - 4, y + 5, Theme.ACCENT_SOFT, false);
            float trackX = x + 4;
            float trackW = w - 8;
            float trackY = y + 24;
            Render2D.roundRect(context, trackX, trackY, trackW, 3.0F, 1.5F, Theme.SWITCH_OFF);
            float filled = trackW * number.getProgress();
            Render2D.roundRect(context, trackX, trackY, Math.max(3.0F, filled), 3.0F, 1.5F, Theme.ACCENT);
            Render2D.circle(context, trackX + filled, trackY + 1.5F, 4.0F, 0xFFFFFFFF);
            Render2D.glow(context, trackX + filled - 4, trackY - 2.5F, 8, 8, 4.0F, Theme.ACCENT, 2, 0.4F);
        } else if (setting instanceof ModeSetting mode) {
            String value = mode.getValue();
            float pillW = Render2D.textWidth(value) + 12;
            Render2D.roundRect(context, x + w - pillW - 2, y + height / 2.0F - 7, pillW, 14.0F, 7.0F,
                    Theme.withAlpha(Theme.ACCENT, 40));
            Render2D.textCentered(context, value, x + w - pillW / 2.0F - 2, y + height / 2.0F - 4, Theme.ACCENT_SOFT, false);
        } else if (setting instanceof ColorSetting color) {
            Render2D.roundRect(context, x + w - 30, y + height / 2.0F - 6, 24, 12, 6.0F, 0xFF000000 | color.getRgb());
            Render2D.strokeRoundRect(context, x + w - 30, y + height / 2.0F - 6, 24, 12, 6.0F, 1.0F, Theme.BORDER);
        }
    }

    private void renderFooter(DrawContext context) {
        float y = panelY + PANEL_H - 18;
        Render2D.text(context, "HanHong", panelX + PAD, y, Theme.ACCENT, true);
        Render2D.text(context, " Client", panelX + PAD + Render2D.textWidth("HanHong"), y, Theme.TEXT_MUTED, false);
        Render2D.text(context, "·  " + HanHongClient.modules().all().stream().filter(Module::isEnabled).count()
                + " active", panelX + PAD + Render2D.textWidth("HanHong Client") + 4, y, Theme.TEXT_MUTED, false);
        Render2D.textRight(context, "R-SHIFT 开关界面 · ESC 关闭", panelX + PANEL_W - PAD, y, Theme.TEXT_MUTED, false);
    }

    // ------------------------------------------------------------- interaction

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        layout();
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        float mx = toViewX(mouseX);
        float my = toViewY(mouseY);

        if (button != 0) {
            return super.mouseClicked(click, doubled);
        }

        float closeSize = 22.0F;
        float closeX = panelX + PANEL_W - PAD - closeSize + 2;
        float closeY = panelY + 12;
        if (inside(mx, my, closeX, closeY, closeSize, closeSize)) {
            close();
            return true;
        }

        float searchW = 148.0F;
        float searchX = closeX - 8 - searchW;
        if (inside(mx, my, searchX, closeY, searchW, 22.0F)) {
            queryFocused = true;
            return true;
        }
        queryFocused = false;

        // title bar drag
        if (inside(mx, my, panelX, panelY, PANEL_W, TITLE_H)) {
            draggingWindow = true;
            dragOffsetX = mx - panelX;
            dragOffsetY = my - panelY;
            return true;
        }

        // sidebar
        float itemSize = 36.0F;
        float gap = 7.0F;
        float sx = panelX + (SIDEBAR_W - itemSize) / 2.0F + 1;
        float sy = panelY + TITLE_H + 8.0F;
        for (Category value : categories) {
            if (inside(mx, my, sx, sy, itemSize, itemSize)) {
                category = value;
                query = "";
                selected = null;
                scrollTarget = 0.0F;
                scroll = 0.0F;
                return true;
            }
            sy += itemSize + gap;
        }

        // module cards
        List<Module> modules = visibleModules();
        for (int i = 0; i < modules.size(); i++) {
            int row = i / columns;
            int column = i % columns;
            float x = contentX + column * (cardW + CARD_GAP);
            float y = listY + row * (CARD_H + CARD_GAP) - scroll;
            if (!inside(mx, my, x, y, cardW, CARD_H)) {
                continue;
            }
            Module module = modules.get(i);
            if (mx >= x + cardW - 48 && mx <= x + cardW - 40) {
                selected = module == selected ? null : module;
                settingsScrollTarget = 0.0F;
                settingsScroll = 0.0F;
            } else {
                module.toggle();
            }
            return true;
        }

        // settings rows
        if (selected != null && inside(mx, my, settingsX, settingsY, SETTINGS_W, settingsH)) {
            float innerX = settingsX + 12;
            float innerW = SETTINGS_W - 24;
            float viewTop = settingsY + 46;
            float viewHeight = settingsH - 58;
            float y = viewTop - settingsScroll;
            for (Setting<?> setting : selected.getSettings()) {
                float height = rowHeight(setting);
                if (my >= viewTop && my <= viewTop + viewHeight && inside(mx, my, innerX - 4, y, innerW + 8, height)) {
                    interact(setting, mx, y, innerW, height);
                    return true;
                }
                y += height + 6.0F;
            }
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    private void interact(Setting<?> setting, float mouseX, float y, float width, float height) {
        if (setting instanceof BooleanSetting bool) {
            bool.toggle();
        } else if (setting instanceof NumberSetting number) {
            draggingSlider = number;
            sliderLeft = settingsX + 12 + 4;
            sliderWidth = width - 8;
            updateSlider(number, mouseX);
        } else if (setting instanceof ModeSetting mode) {
            mode.cycle();
        } else if (setting instanceof ColorSetting color) {
            int current = color.getRgb();
            int index = 0;
            for (int i = 0; i < COLOR_PRESETS.length; i++) {
                if ((COLOR_PRESETS[i] & 0xFFFFFF) == current) {
                    index = i;
                    break;
                }
            }
            color.setValue(COLOR_PRESETS[(index + 1) % COLOR_PRESETS.length]);
        }
    }

    private void updateSlider(NumberSetting setting, float mouseX) {
        float progress = (mouseX - sliderLeft) / Math.max(1.0F, sliderWidth);
        setting.setFromProgress(progress);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (draggingSlider != null) {
            updateSlider(draggingSlider, toViewX(click.x()));
            return true;
        }
        if (draggingWindow) {
            windowOffsetX = toViewX(click.x()) - dragOffsetX - (width - PANEL_W) / 2.0F;
            windowOffsetY = toViewY(click.y()) - dragOffsetY - (height - PANEL_H) / 2.0F;
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingSlider = null;
        draggingWindow = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        layout();
        float mx = toViewX(mouseX);
        float my = toViewY(mouseY);
        if (selected != null && mx >= settingsX && mx <= settingsX + SETTINGS_W
                && my >= settingsY && my <= settingsY + settingsH) {
            settingsScrollTarget -= (float) verticalAmount * 18.0F;
            return true;
        }
        if (mx >= contentX && mx <= contentX + contentW && my >= listY && my <= listY + listH) {
            scrollTarget -= (float) verticalAmount * 22.0F;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    /** Screen space -> panel space (undoes the fit-to-window scale). */
    private float toViewX(double screenX) {
        return viewCenterX + ((float) screenX - viewCenterX) / viewScale;
    }

    private float toViewY(double screenY) {
        return viewCenterY + ((float) screenY - viewCenterY) / viewScale;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (queryFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                queryFocused = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
                query = query.substring(0, query.length() - 1);
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (queryFocused && query.length() < 24) {
            String typed = input.asString();
            if (!typed.isEmpty() && !Character.isISOControl(typed.charAt(0))) {
                query += typed;
                return true;
            }
        }
        return super.charTyped(input);
    }

    @Override
    public void close() {
        ConfigManager.save();
        // Opened from the mod menu: hand control back to the screen that spawned us
        // instead of dropping the player into the world / title screen.
        if (parent != null) {
            client.setScreen(parent);
        } else {
            super.close();
        }
    }

    private List<Module> visibleModules() {
        List<Module> result = new ArrayList<>();
        if (query.isEmpty()) {
            for (Module module : HanHongClient.modules().byCategory(category)) {
                if (module.isVisible()) {
                    result.add(module);
                }
            }
            return result;
        }
        String needle = query.toLowerCase();
        for (Module module : HanHongClient.modules().all()) {
            if (module.getName().toLowerCase().contains(needle)
                    || module.getDescription().toLowerCase().contains(needle)) {
                result.add(module);
            }
        }
        return result;
    }

    private boolean inside(float mouseX, float mouseY, float x, float y, float w, float h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }
}
