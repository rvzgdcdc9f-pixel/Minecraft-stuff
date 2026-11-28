package com.example.bzflip;

/** Runtime settings (persisted by ConfigIO; change with /bzflip set ...). */
public class Settings {
    public static double taxPct = 1.25;          // Bazaar sell tax; lower if you have the upgrade
    public static double minVolumePerHour = 200; // min of weekly buy/sell volume, per hour
    public static double minBuyPrice = 100;      // ignore very cheap items
    public static double maxBuyPrice = 5_000_000;// your purse limit per item
    public static double minMarginPct = 2.0;     // ignore razor thin margins
    public static double maxMarginPct = 60.0;    // huge margins are usually manipulated/dead markets
    public static double budget = 1_000_000;     // coins you want to put into one flip
    public static double maxSellMinutes = 15;    // sell offer must fill within this long
    public static double maxBuyMinutes = 15;     // buy order must fill within this long
    public static double fillShare = 0.5;        // fraction of market flow you realistically capture (0-1)
    public static int hudRows = 5;
    public static boolean hudEnabled = true;

    // HUD placement
    public static int hudX = 6;
    public static int hudY = 6;
    public static float hudScale = 1.0f;
}
