package com.example.bzflip;

/**
 * @param size          recommended order size (items) that should fill within the time limits
 * @param buyMinutes    estimated minutes for your buy order to fill
 * @param sellMinutes   estimated minutes for your sell offer to fill
 * @param totalProfit   profitEach * size
 * @param coinsPerHour  totalProfit / full cycle time (buy + sell)
 */
public record Flip(String id, double buyOrder, double sellOffer, double profitEach,
                   double marginPct, double volumePerHour, int size,
                   double buyMinutes, double sellMinutes, double totalProfit,
                   double coinsPerHour) {

    public String prettyName() {
        String[] parts = id.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(' ');
        }
        return sb.toString().trim();
    }
}
