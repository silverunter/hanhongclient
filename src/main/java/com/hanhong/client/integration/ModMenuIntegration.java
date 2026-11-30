package com.hanhong.client.integration;

import com.hanhong.client.ui.ClickGuiScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Hooks the click GUI into Mod Menu so the client is opened from the mod list
 * (Mods -> HanHongClient -> the config button) instead of a hotkey.
 *
 * This class is only ever loaded by Mod Menu itself, which keeps it harmless when
 * Mod Menu is not installed.
 */
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ClickGuiScreen(parent);
    }
}
