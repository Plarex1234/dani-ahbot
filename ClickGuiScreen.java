package de.danismp.ahbot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Modul-Menü: öffnen mit /dgui */
public class ClickGuiScreen extends Screen {

    // bleiben erhalten, wenn das Menü neu geöffnet wird
    private static String itemTxt = "mace";
    private static String maxTxt = "";
    private static String sellTxt = "";

    private ButtonWidget hudBtn, fbBtn, ahBtn;

    public ClickGuiScreen() {
        super(Text.literal("DanisMP Client"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 80;

        hudBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            DanisClient.hud = !DanisClient.hud;
            refresh();
        }).dimensions(cx - 100, y, 200, 20).build());

        fbBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            DanisClient.fullbright = !DanisClient.fullbright;
            refresh();
        }).dimensions(cx - 100, y + 24, 200, 20).build());

        y += 64;
        TextFieldWidget item = new TextFieldWidget(textRenderer, cx - 100, y, 200, 20, Text.literal("Item"));
        item.setPlaceholder(Text.literal("Item (z.B. mace)"));
        item.setText(itemTxt);
        item.setChangedListener(s -> itemTxt = s);
        addDrawableChild(item);

        TextFieldWidget max = new TextFieldWidget(textRenderer, cx - 100, y + 24, 200, 20, Text.literal("Max"));
        max.setPlaceholder(Text.literal("Maximal-Kaufpreis (z.B. 5000 oder 5k)"));
        max.setText(maxTxt);
        max.setChangedListener(s -> maxTxt = s);
        addDrawableChild(max);

        TextFieldWidget sell = new TextFieldWidget(textRenderer, cx - 100, y + 48, 200, 20, Text.literal("Sell"));
        sell.setPlaceholder(Text.literal("Verkaufspreis (z.B. 9000 oder 9k)"));
        sell.setText(sellTxt);
        sell.setChangedListener(s -> sellTxt = s);
        addDrawableChild(sell);

        ahBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> toggleBot())
                .dimensions(cx - 100, y + 76, 200, 20).build());

        refresh();
    }

    private void toggleBot() {
        AhBotClient bot = AhBotClient.INSTANCE;
        if (bot == null) return;
        if (bot.isRunning()) {
            bot.stop("Gestoppt.");
            refresh();
            return;
        }
        Double max = num(maxTxt);
        Double sell = num(sellTxt);
        if (max == null || sell == null) {
            AhBotClient.say("Bitte Maximal-Kaufpreis und Verkaufspreis als Zahl eintragen.");
            return;
        }
        bot.start(itemTxt.trim(), max, sell);
        close(); // Menü zu, damit der Bot das AH-Fenster nutzen kann
    }

    private void refresh() {
        hudBtn.setMessage(label("HUD (FPS, Koordinaten)", DanisClient.hud));
        fbBtn.setMessage(label("Fullbright", DanisClient.fullbright));
        AhBotClient bot = AhBotClient.INSTANCE;
        boolean on = bot != null && bot.isRunning();
        ahBtn.setMessage(Text.literal(on ? "AH-Bot: AN (klicken zum Stoppen)" : "AH-Bot starten"));
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "AN" : "AUS"));
    }

    /** akzeptiert z.B. 5000, 5.000, 5k, 1,5m */
    private static Double num(String s) {
        s = s.trim().toLowerCase();
        String suffix = null;
        if (s.endsWith("k") || s.endsWith("m")) {
            suffix = s.substring(s.length() - 1);
            s = s.substring(0, s.length() - 1);
        }
        return AhBotClient.parseAmount(s, suffix);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 100, 0xFFFFFFFF);
    }
}
