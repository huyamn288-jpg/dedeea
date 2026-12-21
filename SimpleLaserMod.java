package com.example.simplelaser;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SimpleLaserMod implements ModInitializer {

    private static final List<ActiveLaser> ACTIVE_LASERS = new ArrayList<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("leser")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    ServerCommandSource source = context.getSource();
                    ServerWorld world = source.getWorld();
                    Vec3d pos = source.getPosition();

                    Entity entity = source.getEntity();
                    if (entity instanceof ServerPlayerEntity player) {
                        Vec3d look = player.getRotationVec(1.0f);
                        Vec3d target = player.getPos().add(look.x * 10, 0, look.z * 10);
                        int groundY = world.getTopY(
                            Heightmap.Type.MOTION_BLOCKING,
                            (int) Math.floor(target.x),
                            (int) Math.floor(target.z)
                        );
                        pos = new Vec3d(Math.floor(target.x) + 0.5, groundY, Math.floor(target.z) + 0.5);
                    }

                    ACTIVE_LASERS.add(new ActiveLaser(world, pos, 100)); // 5 seconds
                    world.playSound(
                        null,
                        BlockPos.ofFloored(pos),
                        SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                        SoundCategory.WEATHER,
                        3.0f,
                        0.8f
                    );

                    source.sendFeedback(() -> Text.literal("§b[Laser] §fتم إطلاق الليزر!"), false);
                    return 1;
                })
            );
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<ActiveLaser> it = ACTIVE_LASERS.iterator();
            while (it.hasNext()) {
                if (it.next().tick()) {
                    it.remove();
                }
            }
        });
    }

    private static class ActiveLaser {
        private final ServerWorld world;
        private final Vec3d target;
        private int ticksLeft;
        private int age = 0;

        public ActiveLaser(ServerWorld world, Vec3d target, int durationTicks) {
            this.world = world;
            this.target = target;
            this.ticksLeft = durationTicks;
        }

        public boolean tick() {
            age++;
            ticksLeft--;

            double topY = 320.0;
            double startY = target.y;

            for (double y = startY; y <= topY; y += 2.0) {
                world.spawnParticles(
                    ParticleTypes.END_ROD,
                    target.x, y, target.z,
                    2, 0.15, 0.5, 0.15, 0.0
                );
                world.spawnParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    target.x, y, target.z,
                    3, 0.6, 0.5, 0.6, 0.02
                );
            }

            world.spawnParticles(
                ParticleTypes.EXPLOSION,
                target.x, startY + 0.5, target.z,
                1, 0.8, 0.2, 0.8, 0.0
            );

            if (age % 10 == 0) {
                Box box = new Box(
                    target.x - 2.0, startY - 2.0, target.z - 2.0,
                    target.x + 2.0, topY, target.z + 2.0
                );
                for (Entity e : world.getOtherEntities(null, box)) {
                    e.damage(world, world.getDamageSources().magic(), 6.0f);
                    e.setOnFireFor(4);
                }
            }

            return ticksLeft <= 0;
        }
    }
}
