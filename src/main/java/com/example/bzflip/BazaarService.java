package com.example.bzflip;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class BazaarService {
    private static final String URL = "https://api.hypixel.net/v2/skyblock/bazaar";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    private static final AtomicReference<List<Flip>> latest = new AtomicReference<>(List.of());
    private static volatile long lastUpdateMs = 0;
    private static volatile boolean inFlight = false;

    public static List<Flip> getFlips() { return latest.get(); }
    public static long getLastUpdateMs() { return lastUpdateMs; }

    public static void refresh() {
        if (inFlight) return;
        inFlight = true;
        HttpRequest req = HttpRequest.newBuilder(URI.create(URL))
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", "BzFlipHelper/1.0")
                .GET().build();

        HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
            .thenAccept(resp -> {
                try {
                    if (resp.statusCode() != 200) return;
                    latest.set(compute(JsonParser.parseString(resp.body()).getAsJsonObject()));
                    lastUpdateMs = System.currentTimeMillis();
                } catch (Exception e) {
                    BzFlipMod.LOGGER.warn("Failed to parse bazaar data", e);
                }
            })
            .whenComplete((v, t) -> inFlight = false);
    }

    private static List<Flip> compute(JsonObject root) {
        List<Flip> out = new ArrayList<>();
        if (!root.has("products")) return out;
        double taxMult = 1.0 - Settings.taxPct / 100.0;

        for (Map.Entry<String, com.google.gson.JsonElement> e : root.getAsJsonObject("products").entrySet()) {
            JsonObject qs = e.getValue().getAsJsonObject().getAsJsonObject("quick_status");
            // API naming: sellPrice = best buy order (what instant-sellers get),
            //             buyPrice  = best sell offer (what instant-buyers pay)
            double bestBuyOrder = qs.get("sellPrice").getAsDouble();
            double bestSellOffer = qs.get("buyPrice").getAsDouble();
            if (bestBuyOrder <= 0 || bestSellOffer <= 0) continue;

            // Undercut / outbid by 0.1 coins
            double myBuy = bestBuyOrder + 0.1;
            double mySell = bestSellOffer - 0.1;
            if (myBuy < Settings.minBuyPrice || myBuy > Settings.maxBuyPrice) continue;

            double profit = mySell * taxMult - myBuy;
            double margin = profit / myBuy * 100.0;
            if (profit <= 0 || margin < Settings.minMarginPct || margin > Settings.maxMarginPct) continue;

            double buyWeek = qs.get("buyMovingWeek").getAsDouble();   // items instant-bought (fills sell offers)
            double sellWeek = qs.get("sellMovingWeek").getAsDouble(); // items instant-sold (fills buy orders)
            double volHr = Math.min(buyWeek, sellWeek) / 168.0;
            if (volHr < Settings.minVolumePerHour) continue;

            // Items per minute you can realistically capture on each side
            double sellRate = (buyWeek / 10080.0) * Settings.fillShare;  // sell offer fills from instant-buyers
            double buyRate = (sellWeek / 10080.0) * Settings.fillShare;  // buy order fills from instant-sellers
            if (sellRate <= 0 || buyRate <= 0) continue;

            // Size the flip so BOTH sides fit inside the time limits, within budget and the 71,680 order cap
            double sizeByBudget = Settings.budget / myBuy;
            double sizeBySell = sellRate * Settings.maxSellMinutes;
            double sizeByBuy = buyRate * Settings.maxBuyMinutes;
            int size = (int) Math.floor(Math.min(Math.min(sizeByBudget, 71_680), Math.min(sizeBySell, sizeByBuy)));
            if (size < 10) continue; // not worth the effort

            double sellMin = size / sellRate;
            double buyMin = size / buyRate;
            double total = profit * size;
            double perHour = total / ((buyMin + sellMin) / 60.0);

            out.add(new Flip(e.getKey(), myBuy, mySell, profit, margin, volHr,
                    size, buyMin, sellMin, total, perHour));
        }
        out.sort(Comparator.comparingDouble(Flip::coinsPerHour).reversed());
        return out;
    }
}
