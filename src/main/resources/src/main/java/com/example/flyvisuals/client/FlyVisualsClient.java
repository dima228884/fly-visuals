ackage com.example.flyvisuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class FlyVisualsClient implements ClientModInitializer {

    private static final String CATEGORY = "Fly Visuals";

    private static final SimpleParticleType[] PARTICLES = {
            ParticleTypes.CLOUD,
            ParticleTypes.FLAME,
            ParticleTypes.END_ROD,
            ParticleTypes.GLOW,
            ParticleTypes.HEART
    };

    private static final String[] PARTICLE_NAMES = {
            "Облака", "Огонь", "Звёздочки", "Светлячки", "Сердечки"
    };

    private static boolean hudEnabled = true;
    private static boolean trailEnabled = false;
    private static int particleIndex = 0;

    private KeyMapping toggleHudKey;
    private KeyMapping toggleTrailKey;
    private KeyMapping cycleParticleKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.flyvisuals.hud", GLFW.GLFW_KEY_C, CATEGORY));
        toggleTrailKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.flyvisuals.trail", GLFW.GLFW_KEY_V, CATEGORY));
        cycleParticleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.flyvisuals.particle", GLFW.GLFW_KEY_B, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register((graphics, delta) -> drawHud(graphics));
    }

    private void onTick(Minecraft mc) {
        while (toggleHudKey.consumeClick()) {
            hudEnabled = !hudEnabled;
        }
        while (toggleTrailKey.consumeClick()) {
            trailEnabled = !trailEnabled;
            say(mc, trailEnabled ? "Fly Visuals: след полёта ВКЛЮЧЁН" : "Fly Visuals: след полёта ВЫКЛЮЧЕН");
        }
        while (cycleParticleKey.consumeClick()) {
            particleIndex = (particleIndex + 1) % PARTICLES.length;
            say(mc, "Fly Visuals: эффект " + PARTICLE_NAMES[particleIndex]);
        }

        if (!trailEnabled || mc.player == null || mc.level == null) return;

        boolean flying = mc.player.isFallFlying() || mc.player.getAbilities().flying;
        if (!flying) return;
        if (mc.player.tickCount % 3 != 0) return;

        double x = mc.player.getX();
        double y = mc.player.getY() - 0.4;
        double z = mc.player.getZ();
        double vx = mc.player.getDeltaMovement().x;
        double vy = mc.player.getDeltaMovement().y;
        double vz = mc.player.getDeltaMovement().z;

        for (int i = 0; i < 4; i++) {
            double ox = (mc.player.getRandom().nextDouble() - 0.5) * 0.8;
            double oz = (mc.player.getRandom().nextDouble() - 0.5) * 0.8;
            double oy = (mc.player.getRandom().nextDouble() - 0.5) * 0.4;
            mc.level.addParticle(PARTICLES[particleIndex],
                    x + ox, y + oy, z + oz,
                    -vx * 2.0, -vy * 0.5, -vz * 2.0);
        }
    }

    private void drawHud(GuiGraphics g) {
        if (!hudEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.font == null) return;

        long time = System.currentTimeMillis();
        float hue = (time % 2000L) / 2000.0f;
        int rainbow = java.awt.Color.HSBtoRGB(hue, 0.8f, 1.0f) | 0xFF000000;
        int gray = 0xFFAAAAAA;

        int x = 4;
        int y = 4;
        g.drawString(mc.font, "Fly Visuals", x, y, rainbow);
        y += 12;
        g.drawString(mc.font, "FPS: " + mc.getFps(), x, y, gray);
        y += 12;
        double speed = Math.sqrt(mc.player.getDeltaMovement().horizontalDistanceSqr()) * 20.0;
        g.drawString(mc.font, String.format("Скорость: %.1f м/с", speed), x, y, gray);
        y += 12;
        g.drawString(mc.font, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY()
                + " " + mc.player.getBlockZ(), x, y, gray);
        y += 12;
        g.drawString(mc.font, "Сторона: " + mc.player.getDirection().getName(), x, y, gray);
        y += 12;
        g.drawString(mc.font, "Эффект: " + PARTICLE_NAMES[particleIndex]
                + (trailEnabled ? "" : " (выкл)"), x, y, gray);
    }

    private void say(Minecraft mc, String text) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal(text), false);
        }
    }
}
