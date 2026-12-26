package com.example.infernalgreatsword;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InfernalGreatswordItem extends SwordItem {
    public InfernalGreatswordItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed, Settings settings) {
        super(toolMaterial, attackDamage, attackSpeed, settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {
            ServerWorld serverWorld = (ServerWorld) world;

            // Звуки замаха и вспышки огня
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0f, 0.8f);
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2f, 0.6f);

            Vec3d look = user.getRotationVec(1.0f).normalize();
            Vec3d startPos = user.getEyePos().add(0, -0.3, 0);

            Set<LivingEntity> hitEntities = new HashSet<>();

            // Вертикальный разрез: 10 шагов вперёд (дальность ~6.5 блоков)
            for (int step = 1; step <= 10; step++) {
                double dist = step * 0.65;
                Vec3d center = startPos.add(look.multiply(dist));

                // Вертикальная дуга частиц по высоте (от -1.8 до +1.8 блоков)
                for (int yIdx = -6; yIdx <= 6; yIdx++) {
                    double yOffset = yIdx * 0.3;
                    // Лёгкий изгиб волны вперёд по центру
                    double curve = (1.0 - Math.abs(yIdx) / 6.0) * 0.45;
                    Vec3d pPos = center.add(look.multiply(curve)).add(0, yOffset, 0);

                    serverWorld.spawnParticles(ParticleTypes.FLAME,
                        pPos.x, pPos.y, pPos.z, 2, 0.04, 0.04, 0.04, 0.02);

                    if (Math.abs(yIdx) % 2 == 0) {
                        serverWorld.spawnParticles(ParticleTypes.LAVA,
                            pPos.x, pPos.y, pPos.z, 1, 0.05, 0.05, 0.05, 0.0);
                    }
                    if (step % 2 == 0 && Math.abs(yIdx) <= 3) {
                        serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE,
                            pPos.x, pPos.y, pPos.z, 1, 0.08, 0.08, 0.08, 0.01);
                    }
                }

                // Хитбокс урона вдоль разреза
                Box hitBox = new Box(
                    center.x - 0.9, center.y - 1.8, center.z - 0.9,
                    center.x + 0.9, center.y + 1.8, center.z + 0.9
                );

                List<LivingEntity> targets = world.getEntitiesByClass(
                    LivingEntity.class, hitBox, e -> e != user && e.isAlive()
                );

                for (LivingEntity target : targets) {
                    if (hitEntities.add(target)) {
                        target.damage(world.getDamageSources().playerAttack(user), 14.0f);
                        target.setOnFireFor(5); // Поджигает на 5 секунд
                        target.takeKnockback(0.6, -look.x, -look.z);
                    }
                }
            }

            // Перезарядка 1.5 секунды (30 тиков) и трата прочности
            user.getItemCooldownManager().set(this, 30);
            stack.damage(2, user, p -> p.sendToolBreakStatus(hand));
        }

        // Анимация взмаха рукой
        user.swingHand(hand, true);
        return TypedActionResult.success(stack, world.isClient());
    }
}
