package com.example.villagerpanic;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class VillagerPanicMod implements ModInitializer {

    public static final SoundEvent VILLAGER_DEATH_CRY = SoundEvent.of(Identifier.of("villagerpanic", "goldaaa"));

    @Override
    public void onInitialize() {
        Registry.register(Registries.SOUND_EVENT, Identifier.of("villagerpanic", "goldaaa"), VILLAGER_DEATH_CRY);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (amount > 0.0F && entity instanceof VillagerEntity villager && !villager.getWorld().isClient) {
                PanicManager.spreadPanic(villager, source);
            }
            return true;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof VillagerEntity villager && !villager.getWorld().isClient) {
                villager.getWorld().playSound(null, villager.getX(), villager.getY(), villager.getZ(),
                        VILLAGER_DEATH_CRY, SoundCategory.NEUTRAL, 0.6F, 1.0F);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> PanicManager.tick());
    }
}
