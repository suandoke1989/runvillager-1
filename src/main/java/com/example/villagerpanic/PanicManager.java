package com.example.villagerpanic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public final class PanicManager {

    private static final int PANIC_DURATION_TICKS = 160;
    private static final double FLEE_SPEED = 1.1D;
    private static final double SPREAD_RADIUS = 16.0D;
    private static final double FLEE_DISTANCE = 16.0D;
    private static final long BRAIN_MEMORY_TICKS = 200L;

    private static final Map<UUID, Integer> PANIC_TICKS = new HashMap<>();
    private static final Map<UUID, Villager> PANICKING_VILLAGERS = new HashMap<>();

    private PanicManager() {
    }

    public static void spreadPanic(Villager hurtVillager, DamageSource source) {
        Entity attackerEntity = source.getEntity();
        LivingEntity attacker = attackerEntity instanceof LivingEntity living ? living : null;

        panic(hurtVillager, attacker);
        playAlarmSound(hurtVillager);

        for (Villager nearby : hurtVillager.level().getEntitiesOfClass(
                Villager.class,
                hurtVillager.getBoundingBox().inflate(SPREAD_RADIUS),
                v -> v != hurtVillager && v.isAlive())) {
            panic(nearby, attacker);
        }
    }

    private static void panic(Villager villager, LivingEntity attacker) {
        if (attacker != null && attacker != villager) {
            villager.setLastHurtByMob(attacker);
            villager.getBrain().setMemoryWithReplacement(MemoryModuleType.HURT_BY_ENTITY, attacker, BRAIN_MEMORY_TICKS);
        }
        PANIC_TICKS.put(villager.getUUID(), PANIC_DURATION_TICKS);
        PANICKING_VILLAGERS.put(villager.getUUID(), villager);
        navigateAway(villager, attacker);
    }

    private static void navigateAway(Villager villager, LivingEntity attacker) {
        Vec3 delta;
        if (attacker != null && attacker.isAlive()) {
            delta = villager.position().subtract(attacker.position());
        } else {
            double angle = villager.getRandom().nextDouble() * Math.PI * 2.0D;
            delta = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
        }

        Vec3 flat = new Vec3(delta.x, 0.0D, delta.z);
        if (flat.lengthSqr() < 1.0E-4D) {
            flat = new Vec3(1.0D, 0.0D, 0.0D);
        }
        flat = flat.normalize();

        double targetX = villager.getX() + flat.x * FLEE_DISTANCE;
        double targetZ = villager.getZ() + flat.z * FLEE_DISTANCE;
        villager.getNavigation().moveTo(targetX, villager.getY(), targetZ, FLEE_SPEED);
    }

    public static void tick() {
        if (PANIC_TICKS.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<UUID, Integer>> iterator = PANIC_TICKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            Villager villager = PANICKING_VILLAGERS.get(entry.getKey());

            if (villager == null || !villager.isAlive() || villager.isRemoved()) {
                iterator.remove();
                PANICKING_VILLAGERS.remove(entry.getKey());
                continue;
            }

            int ticksLeft = entry.getValue() - 1;
            if (ticksLeft <= 0) {
                iterator.remove();
                PANICKING_VILLAGERS.remove(entry.getKey());
                continue;
            }
            entry.setValue(ticksLeft);

            if (ticksLeft % 10 == 0) {
                navigateAway(villager, villager.getLastHurtByMob());
            }
        }
    }

    private static void playAlarmSound(Villager villager) {
        villager.playSound(SoundEvents.VILLAGER_NO, 1.0F, 1.0F);
    }
}
