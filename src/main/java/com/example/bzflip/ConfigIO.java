package com.example.bzflip;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigIO {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("bzflip.json"); }

    private static class Data {
        double taxPct = Settings.taxPct, minVolumePerHour = Settings.minVolumePerHour,
               minBuyPrice = Settings.minBuyPrice, maxBuyPrice = Settings.maxBuyPrice,
               minMarginPct = Settings.minMarginPct, maxMarginPct = Settings.maxMarginPct,
               budget = Settings.budget, maxSellMinutes = Settings.maxSellMinutes,
               maxBuyMinutes = Settings.maxBuyMinutes, fillShare = Settings.fillShare;
        int hudRows = Settings.hudRows, hudX = Settings.hudX, hudY = Settings.hudY;
        boolean hudEnabled = Settings.hudEnabled;
        float hudScale = Settings.hudScale;
    }

    public static void save() {
        try {
            Data d = new Data(); // fields snapshot current Settings values
            Files.writeString(path(), GSON.toJson(d));
        } catch (Exception e) { BzFlipMod.LOGGER.warn("Could not save config", e); }
    }

    public static void load() {
        try {
            if (!Files.exists(path())) return;
            Data d = GSON.fromJson(Files.readString(path()), Data.class);
            if (d == null) return;
            Settings.taxPct = d.taxPct; Settings.minVolumePerHour = d.minVolumePerHour;
            Settings.minBuyPrice = d.minBuyPrice; Settings.maxBuyPrice = d.maxBuyPrice;
            Settings.minMarginPct = d.minMarginPct; Settings.maxMarginPct = d.maxMarginPct;
            if (d.budget > 0) Settings.budget = d.budget;
            if (d.maxSellMinutes > 0) Settings.maxSellMinutes = d.maxSellMinutes;
            if (d.maxBuyMinutes > 0) Settings.maxBuyMinutes = d.maxBuyMinutes;
            if (d.fillShare > 0) Settings.fillShare = d.fillShare;
            Settings.hudRows = d.hudRows; Settings.hudX = d.hudX; Settings.hudY = d.hudY;
            Settings.hudEnabled = d.hudEnabled; Settings.hudScale = d.hudScale;
        } catch (Exception e) { BzFlipMod.LOGGER.warn("Could not load config", e); }
    }
}
