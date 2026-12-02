package dev.tracers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EnchantTracersClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TracerConfig.load();

        WorldRenderEvents.LAST.register(TracerRenderer::render);

        // Przycisk "Tracery" w prawym dolnym rogu menu ESC
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;

            ButtonWidget btn = ButtonWidget.builder(Text.literal("Tracery"),
                            b -> client.setScreen(new TracerScreen(screen)))
                    .dimensions(w - 106, h - 26, 100, 20)
                    .build();

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> btn.render(ctx, mx, my, delta));
            ScreenMouseEvents.afterMouseClick(screen).register((s, mx, my, button) -> {
                btn.mouseClicked(mx, my, button);
            });
        });
    }
}
