package ro.supervisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

public class Effects {
    static LivingEntity target;
    static int targetTicks;

    private static boolean wasOnGround = true;
    private static double circleX, circleY, circleZ;
    private static int circleAge = -1;

    static void onHit(LivingEntity entity) {
        target = entity;
        targetTicks = 80;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (!SuperVisual.config.hitParticles || mc.world == null) return;

        DustParticleEffect dust = new DustParticleEffect(SuperVisual.config.rgb(), 1.2f);
        double y = entity.getY() + entity.getHeight() * 0.6;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            mc.world.addParticleClient(dust,
                    entity.getX() + Math.cos(a) * 0.7, y, entity.getZ() + Math.sin(a) * 0.7, 0, 0, 0);
        }
        for (int i = 0; i < 10; i++) {
            mc.world.addParticleClient(ParticleTypes.ENCHANTED_HIT, entity.getX(), y, entity.getZ(),
                    Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);
        }
    }

    static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            target = null;
            circleAge = -1;
            return;
        }
        if (mc.isPaused()) return;

        if (target != null && (--targetTicks <= 0 || target.isRemoved())) target = null;

        DustParticleEffect dust = new DustParticleEffect(SuperVisual.config.rgb(), 0.8f);

        // Jump circle: porneste cand parasesti solul in sus
        boolean onGround = player.isOnGround();
        if (SuperVisual.config.jumpCircle && wasOnGround && !onGround && player.getVelocity().y > 0) {
            circleX = player.getX();
            circleY = Math.floor(player.getY() * 16) / 16 + 0.05;
            circleZ = player.getZ();
            circleAge = 0;
        }
        wasOnGround = onGround;

        if (circleAge >= 0) {
            double r = 0.4 + circleAge * 0.2;
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI * 2 / 32;
                mc.world.addParticleClient(dust,
                        circleX + Math.cos(a) * r, circleY, circleZ + Math.sin(a) * r, 0, 0, 0);
            }
            if (++circleAge > 6) circleAge = -1;
        }

        if (SuperVisual.config.trail && player.getVelocity().horizontalLengthSquared() > 0.005) {
            mc.world.addParticleClient(dust, player.getX(), player.getY() + 0.15, player.getZ(), 0, 0, 0);
        }
    }
}
