package com.reggarf.mods.create_dimension.api;

import com.reggarf.mods.better_lib.popup.api.PopupTheme;
import com.reggarf.mods.better_lib.popup.api.WelcomePopupButton;
import com.reggarf.mods.better_lib.popup.api.WelcomePopupData;
import com.reggarf.mods.better_lib.popup.api.WelcomePopupPlugin;
import com.reggarf.mods.better_lib.popup.api.WelcomePopupPlugins;
import com.reggarf.mods.create_dimension.CreateDimensionMod;
import com.reggarf.mods.create_dimension.config.ModConfig;

public class WelcomePlugin implements WelcomePopupPlugin {

    @Override
    public String getModId() {
        return CreateDimensionMod.MODID;
    }

    @Override
    public String getModName() {
        return "Create: Dimension, Steamworks Realm";
    }

    @Override
    public boolean enabled() {
        return !ModConfig.SPEC.isLoaded() || ModConfig.COMMON.ENABLE_IN_GAME_MESSAGE.get();
    }

    @Override
    public int getAccentColor() {
        return 0xF7C742;
    }

    @Override
    public PopupTheme getTheme() {
        return PopupTheme.MODERN;
    }

    @Override
    public WelcomePopupData getPopupData() {
        return WelcomePopupData.builder()
                .title("Create: Dimension")
                .subtitle("STEAMWORKS REALM")
                .theme(PopupTheme.MODERN)
                .accentColor(0xF7C742)
                .addText("Create: Dimension, Steamworks Realm adds a layered mining dimension built for automation and large-scale ore extraction.", 0xFFFFFF)
                .addText("Need help, found a bug, or missing a modded ore? Use command !report or the links below to get support and stay updated:", 0xCCCCCC)
                .addBlankLine()
                .highlightBox("ZAP-HOSTING CODE", "Reggarf-1047", "20% OFF", "Click to copy promo code")
                .addButton(WelcomePopupButton.discord("https://discord.gg/kb6BntpcYq"))
                .addButton(WelcomePopupButton.reportBug("https://github.com/Reggarfgod/Create-Dimension/issues"))
                .addButton(WelcomePopupButton.secondary("ZAP-Hosting", "https://zap-hosting.com/reggarf", "Support Reggarf (20% off)"))
                .addButton(WelcomePopupButton.secondary("CurseForge", "https://www.curseforge.com/minecraft/mc-mods/create-dimension-steamworks-realm", "Config & Updates"))
                .build();
    }

    public static void register() {
        WelcomePopupPlugins.register(new WelcomePlugin());
    }
}
