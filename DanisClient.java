package de.danismp.ahbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/**
 * DanisMP Client: Modul-Menü (/dgui), HUD und Fullbright.
 * Der AH-Bot (AhBotClient) wird im Menü gesteuert.
 */
public class DanisClient implements ClientModInitializer {

    static boolean hud = true;
    static boolean fullbright = false;

    private static boolean openGui;
    private static boolean addedNightVision;

    @Override
    public void onInitializeClient() {
        // Menü per /dgui öffnen. Erst im nächsten Tick, sonst schließt der Chat es wieder.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("dgui").executes(ctx -> {
                    openGui = true;
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openGui) {
                openGui = false;
                mc.setScreen(new ClickGuiScreen());
            }
            if (mc.player != null) applyFullbright(mc);
        });

        HudRenderCallback.EVENT.register(DanisClient::renderHud);
    }

    private static void applyFullbright(MinecraftClient mc) {
        boolean has = mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION);
        if (fullbright && !has) {
            mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
            addedNightVision = true;
        } else if (!fullbright && addedNightVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }

    private static void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!hud || mc.player == null || mc.options.hudHidden) return;

        var tr = mc.textRenderer;
        int x = 4, y = 4, step = 11;
        ctx.drawTextWithShadow(tr, "FPS: " + mc.getCurrentFps(), x, y, 0xFFFFFFFF);
        y += step;
        ctx.drawTextWithShadow(tr, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY()
                + " " + mc.player.getBlockZ(), x, y, 0xFFFFFFFF);
        AhBotClient bot = AhBotClient.INSTANCE;
        if (bot != null && bot.isRunning()) {
            y += step;
            ctx.drawTextWithShadow(tr, "AH-Bot: aktiv", x, y, 0xFF55FF55);
        }
    }
}
