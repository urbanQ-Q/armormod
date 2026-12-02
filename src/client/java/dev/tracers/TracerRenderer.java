package dev.tracers;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TracerRenderer {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static void render(WorldRenderContext ctx) {
        TracerConfig cfg = TracerConfig.get();
        if (!cfg.enabled || cfg.selected.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack ms = ctx.matrixStack();
        if (ms == null) return;

        float tickDelta = ctx.tickCounter().getTickDelta(true);
        Camera cam = ctx.camera();
        Vec3d camPos = cam.getPos();
        double maxDist = TracerConfig.DISTANCES[cfg.distanceIndex];

        List<Vec3d> ends = new ArrayList<>();
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isSpectator() || !p.isAlive()) continue;
            if (maxDist > 0 && p.distanceTo(mc.player) > maxDist) continue;
            if (!matches(p, cfg)) continue;

            Vec3d pos = p.getLerpedPos(tickDelta).add(0, p.getHeight() / 2.0, 0);
            ends.add(pos.subtract(camPos)); // współrzędne względem kamery
        }
        if (ends.isEmpty()) return;

        // Początek linii: punkt tuż przed kamerą, w kierunku celownika
        Vec3d start = Vec3d.fromPolar(cam.getPitch(), cam.getYaw()).multiply(0.6);

        Matrix4f mat = ms.peek().getPositionMatrix();
        int argb = 0xFF000000 | TracerConfig.COLORS[cfg.colorIndex];

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.lineWidth(cfg.lineWidth);

        BufferBuilder buf = Tessellator.getInstance()
                .begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (Vec3d end : ends) {
            buf.vertex(mat, (float) start.x, (float) start.y, (float) start.z).color(argb);
            buf.vertex(mat, (float) end.x, (float) end.y, (float) end.z).color(argb);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());

        RenderSystem.lineWidth(1.0f);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    /** Czy któryś element armora gracza ma wybrany enchant (lub wszystkie – zależnie od trybu). */
    private static boolean matches(PlayerEntity p, TracerConfig cfg) {
        Set<String> found = new HashSet<>();
        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = p.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            for (var entry : stack.getEnchantments().getEnchantmentEntries()) {
                if (entry.getIntValue() < cfg.minLevel) continue;
                entry.getKey().getKey().ifPresent(key -> {
                    if (key.getValue().getNamespace().equals("minecraft")) {
                        found.add(key.getValue().getPath());
                    }
                });
            }
        }
        if (found.isEmpty()) return false;
        if (cfg.requireAll) return found.containsAll(cfg.selected);
        for (String s : cfg.selected) {
            if (found.contains(s)) return true;
        }
        return false;
    }
}
