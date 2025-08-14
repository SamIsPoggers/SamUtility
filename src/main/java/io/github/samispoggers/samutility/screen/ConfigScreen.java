package io.github.samispoggers.samutility.screen;

import io.github.samispoggers.samutility.config.ConfigManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private final Screen parent;
    private boolean autoMLGEnabled;

    public ConfigScreen(Screen parent, boolean initialState) {
        super(Text.translatable("screen.samutility.config.title"));
        this.parent = parent;
        this.autoMLGEnabled = initialState;
    }

    @Override
    protected void init() {
        int midX = this.width / 2;
        int rowY = this.height / 3;

        // AutoMLG toggle button
        ButtonWidget toggleButton = ButtonWidget.builder(
                Text.translatable(autoMLGEnabled ? "screen.samutility.enabled" : "screen.samutility.disabled"),
                btn -> {
                    autoMLGEnabled = !autoMLGEnabled;
                    btn.setMessage(Text.translatable(autoMLGEnabled ? "screen.samutility.enabled" : "screen.samutility.disabled"));
                    ConfigManager.config.autoMLGEnabled = autoMLGEnabled; // Save instantly
                }
        ).dimensions(midX + 40, rowY, 100, 20).build();

        this.addDrawableChild(toggleButton);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        // Draw centered title
        context.drawCenteredTextWithShadow(this.textRenderer, I18n.translate("screen.samutility.config.title"), this.width / 2, 20, 0xFFFFFF);

        // Draw "AutoMLG" label left of button
        context.drawTextWithShadow(this.textRenderer, I18n.translate("screen.samutility.auto_mlg"), this.width / 2 - 100, this.height / 3 + 5, 0xFFFFFF);
    }

    @Override
    public void close() {
        assert this.client != null;
        this.client.setScreen(this.parent);
    }
}
