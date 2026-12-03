package dev.tracers;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.function.Supplier;

public class TracerScreen extends Screen {
    private static final int PER_PAGE = 9;

    private final Screen parent;
    private int page = 0;

    public TracerScreen(Screen parent) {
        super(Text.literal("Enchant Tracers"));
        this.parent = parent;
    }

    private int pages() {
        return (TracerConfig.ENCHANTS.size() + PER_PAGE - 1) / PER_PAGE;
    }

    private ButtonWidget cycle(int x, int y, int w, Supplier<Text> label, Runnable action) {
        return ButtonWidget.builder(label.get(), b -> {
            action.run();
            b.setMessage(label.get());
        }).dimensions(x, y, w, 20).build();
    }

    @Override
    protected void init() {
        TracerConfig c = TracerConfig.get();
        int cx = width / 2;
        int left = cx - 154;
        int right = cx + 4;
        int w = 150;

        addDrawableChild(cycle(left, 28, w,
                () -> Text.literal("Tracery: " + (c.enabled ? "WŁ" : "WYŁ")),
                () -> c.enabled = !c.enabled));
        addDrawableChild(cycle(right, 28, w,
                () -> Text.literal("Tryb: " + (c.requireAll ? "wszystkie wybrane" : "dowolny wybrany")),
                () -> c.requireAll = !c.requireAll));

        addDrawableChild(new LevelSlider(left, 52, w, c));
        addDrawableChild(cycle(right, 52, w,
                () -> Text.literal("Dystans: " + (TracerConfig.DISTANCES[c.distanceIndex] == 0
                        ? "bez limitu" : TracerConfig.DISTANCES[c.distanceIndex] + " m")),
                () -> c.distanceIndex = (c.distanceIndex + 1) % TracerConfig.DISTANCES.length));

        addDrawableChild(cycle(left, 76, w,
                () -> Text.literal("Grubość linii: " + c.lineWidth),
                () -> c.lineWidth = c.lineWidth % 5 + 1));
        addDrawableChild(cycle(right, 76, w,
                () -> Text.literal("Kolor: " + TracerConfig.COLOR_NAMES[c.colorIndex]),
                () -> c.colorIndex = (c.colorIndex + 1) % TracerConfig.COLORS.length));

        // Siatka enchantów 3x3 ze stronicowaniem
        List<String> all = TracerConfig.ENCHANTS;
        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < all.size(); i++) {
            String id = all.get(start + i);
            int col = i % 3;
            int row = i / 3;
            int x = cx - 154 + col * 104;
            int y = 104 + row * 22;
            addDrawableChild(cycle(x, y, 100, () -> enchLabel(id, c), () -> {
                if (!c.selected.remove(id)) c.selected.add(id);
            }));
        }

        ButtonWidget prev = ButtonWidget.builder(Text.literal("< Poprzednia"), b -> {
            page = (page - 1 + pages()) % pages();
            clearAndInit();
        }).dimensions(cx - 154, 174, 100, 20).build();
        ButtonWidget next = ButtonWidget.builder(Text.literal("Następna >"), b -> {
            page = (page + 1) % pages();
            clearAndInit();
        }).dimensions(cx + 54, 174, 100, 20).build();
        prev.active = next.active = pages() > 1;
        addDrawableChild(prev);
        addDrawableChild(next);

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(cx - 100, 198, 200, 20).build());
    }

    /** Suwak minimalnego poziomu enchantu: 1-100. */
    private static class LevelSlider extends SliderWidget {
        private final TracerConfig cfg;

        LevelSlider(int x, int y, int w, TracerConfig cfg) {
            super(x, y, w, 20, Text.empty(), (cfg.minLevel - 1) / 99.0);
            this.cfg = cfg;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Min. poziom: " + cfg.minLevel));
        }

        @Override
        protected void applyValue() {
            cfg.minLevel = 1 + (int) Math.round(value * 99);
        }
    }

    private Text enchLabel(String id, TracerConfig c) {
        MutableText name = Text.translatable("enchantment.minecraft." + id);
        boolean on = c.selected.contains(id);
        return Text.literal(on ? "✔ " : "").append(name)
                .formatted(on ? Formatting.GREEN : Formatting.GRAY);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Strona " + (page + 1) + "/" + pages()), width / 2, 180, 0xAAAAAA);
    }

    @Override
    public void close() {
        TracerConfig.save();
        if (client != null) client.setScreen(parent);
    }
}
