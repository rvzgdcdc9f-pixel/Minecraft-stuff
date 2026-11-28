package com.example.bzflip;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BzFlipMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("bzflip");
    private static final long REFRESH_MS = 60_000;
    private int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        ConfigIO.load();
        BazaarService.refresh();

        // Periodic refresh (checked once per second)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++tickCounter % 20 != 0) return;
            if (System.currentTimeMillis() - BazaarService.getLastUpdateMs() > REFRESH_MS) {
                BazaarService.refresh();
            }
        });

        // HUD overlay (hidden while the move screen is open; vanilla hides it with F1)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("bzflip", "flip_panel"), (graphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!Settings.hudEnabled || mc.screen instanceof MoveHudScreen) return;
            HudRenderer.render(graphics, mc);
        });

        // Commands
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = ClientCommands.literal("bzflip");

            root.executes(ctx -> {
                List<Flip> flips = BazaarService.getFlips();
                if (flips.isEmpty()) {
                    ctx.getSource().sendFeedback(Component.literal("§cNo data yet. Try again in a few seconds."));
                    return 1;
                }
                ctx.getSource().sendFeedback(Component.literal("§6§l--- Top Bazaar Flips ---"));
                for (int i = 0; i < Math.min(10, flips.size()); i++) {
                    Flip f = flips.get(i);
                    ctx.getSource().sendFeedback(Component.literal(String.format(
                        "§e%d. %s §7| buy §f%s §7sell §f%s §7| §f%dx §7| §a+%s total §7| fills: buy §d%s §7sell §d%s §7| §b%s/h",
                        i + 1, f.prettyName(), fmt(f.buyOrder()), fmt(f.sellOffer()), f.size(),
                        fmt(f.totalProfit()), fmtMin(f.buyMinutes()), fmtMin(f.sellMinutes()),
                        fmt(f.coinsPerHour()))));
                }
                return 1;
            });

            root.then(ClientCommands.literal("refresh").executes(ctx -> {
                BazaarService.refresh();
                ctx.getSource().sendFeedback(Component.literal("§aRefreshing Bazaar data..."));
                return 1;
            }));

            root.then(ClientCommands.literal("hud").executes(ctx -> {
                Settings.hudEnabled = !Settings.hudEnabled;
                ConfigIO.save();
                ctx.getSource().sendFeedback(Component.literal("§7HUD " + (Settings.hudEnabled ? "§aon" : "§coff")));
                return 1;
            }));

            root.then(ClientCommands.literal("move").executes(ctx -> {
                Minecraft mc = Minecraft.getInstance();
                mc.execute(() -> mc.setScreen(new MoveHudScreen())); // open next tick so chat closes first
                return 1;
            }));

            var set = ClientCommands.literal("set");
            set.then(numSetting("tax", v -> Settings.taxPct = v));
            set.then(numSetting("minvolume", v -> Settings.minVolumePerHour = v));
            set.then(numSetting("minprice", v -> Settings.minBuyPrice = v));
            set.then(numSetting("maxprice", v -> Settings.maxBuyPrice = v));
            set.then(numSetting("minmargin", v -> Settings.minMarginPct = v));
            set.then(numSetting("maxmargin", v -> Settings.maxMarginPct = v));
            set.then(numSetting("budget", v -> Settings.budget = v));
            set.then(numSetting("maxsell", v -> Settings.maxSellMinutes = v));
            set.then(numSetting("maxbuy", v -> Settings.maxBuyMinutes = v));
            set.then(numSetting("fillshare", v -> Settings.fillShare = Math.max(0.05, Math.min(1.0, v))));
            set.then(numSetting("rows", v -> Settings.hudRows = (int) Math.max(1, Math.min(15, v))));
            root.then(set);

            dispatcher.register(root);
        });
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource>
    numSetting(String name, java.util.function.DoubleConsumer setter) {
        return ClientCommands.literal(name).then(
            ClientCommands.argument("value", DoubleArgumentType.doubleArg(0)).executes(ctx -> {
                double v = DoubleArgumentType.getDouble(ctx, "value");
                setter.accept(v);
                ConfigIO.save();
                BazaarService.refresh(); // recompute with new filters
                ctx.getSource().sendFeedback(Component.literal("§a" + name + " set to " + v));
                return 1;
            }));
    }

    static String fmtMin(double m) {
        return m < 1 ? "<1m" : String.format("~%.0fm", m);
    }

    static String fmt(double v) {
        if (v >= 1_000_000) return String.format("%.2fM", v / 1_000_000);
        if (v >= 10_000) return String.format("%.1fk", v / 1_000);
        return String.format("%.1f", v);
    }
}
