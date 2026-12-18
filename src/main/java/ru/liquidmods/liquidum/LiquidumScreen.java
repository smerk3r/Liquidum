package ru.liquidmods.liquidum;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LiquidumScreen extends Screen {
    public LiquidumScreen() {
        super(Text.literal("Liquidum"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = this.height / 2 - 68;
        int width = 220;

        addDrawableChild(ButtonWidget.builder(toggle("Cache", LiquidumClient.CONFIG.cacheEnabled), button -> {
            LiquidumClient.CONFIG.cacheEnabled = !LiquidumClient.CONFIG.cacheEnabled;
            LiquidumClient.CONFIG.save();
            button.setMessage(toggle("Cache", LiquidumClient.CONFIG.cacheEnabled));
        }).dimensions(center - width / 2, y, width, 20).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(toggle("Instant cache capture", LiquidumClient.CONFIG.instantCacheDisplay), button -> {
            LiquidumClient.CONFIG.instantCacheDisplay = !LiquidumClient.CONFIG.instantCacheDisplay;
            LiquidumClient.CONFIG.save();
            button.setMessage(toggle("Instant cache capture", LiquidumClient.CONFIG.instantCacheDisplay));
        }).dimensions(center - width / 2, y, width, 20).build());

        y += 26;
        addDrawableChild(ButtonWidget.builder(toggle("Smart flight priority", LiquidumClient.CONFIG.smartFlightPriority), button -> {
            LiquidumClient.CONFIG.smartFlightPriority = !LiquidumClient.CONFIG.smartFlightPriority;
            LiquidumClient.CONFIG.save();
            button.setMessage(toggle("Smart flight priority", LiquidumClient.CONFIG.smartFlightPriority));
        }).dimensions(center - width / 2, y, width, 20).build());

        y += 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Render range: " + LiquidumClient.CONFIG.renderDistance + " chunks"), button -> {
            LiquidumClient.CONFIG.renderDistance += 5;
            if (LiquidumClient.CONFIG.renderDistance > 100) LiquidumClient.CONFIG.renderDistance = 5;
            LiquidumClient.CONFIG.save();
            button.setMessage(Text.literal("Render range: " + LiquidumClient.CONFIG.renderDistance + " chunks"));
        }).dimensions(center - width / 2, y, width, 20).build());

        y += 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - width / 2, y, width, 20).build());
    }

    private static Text toggle(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "LIQUIDUM", width / 2, height / 2 - 105, 0xFFE6D7FF);
        context.drawCenteredTextWithShadow(textRenderer, "Local terrain cache • Sodium required", width / 2, height / 2 - 91, 0xFFB8A8CC);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(null);
    }
}
