package com.example.skyaura;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class KillEffects {

    private KillEffects() {
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            SkyAuraConfig config = SkyAuraConfig.get();

            if (!config.killEffectsEnabled) {
                return;
            }

            if (!(source.getAttacker() instanceof ServerPlayerEntity)) {
                return;
            }

            if (!(entity.getEntityWorld() instanceof ServerWorld world)) {
                return;
            }

            double x = entity.getX();
            double y = entity.getY() + entity.getHeight() * 0.5;
            double z = entity.getZ();
            int count = Math.max(5, config.particleCount);

            world.spawnParticles(
                    ParticleTypes.END_ROD,
                    x, y, z,
                    count,
                    0.35, 0.5, 0.35,
                    0.03
            );

            world.spawnParticles(
                    ParticleTypes.TOTEM_OF_UNDYING,
                    x, y + 0.2, z,
                    count / 2,
                    0.4, 0.6, 0.4,
                    0.08
            );

            world.spawnParticles(
                    ParticleTypes.ELECTRIC_SPARK,
                    x, y, z,
                    count / 2,
                    0.4, 0.7, 0.4,
                    0.05
            );
        });
    }
}
