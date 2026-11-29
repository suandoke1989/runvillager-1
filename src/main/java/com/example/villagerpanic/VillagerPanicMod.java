package com.example.villagerpanic;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(VillagerPanicMod.MOD_ID)
public class VillagerPanicMod {

    public static final String MOD_ID = "villagerpanic";

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

    public static final Supplier<SoundEvent> VILLAGER_DEATH_CRY =
            SOUND_EVENTS.register("goldaaa",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "goldaaa")));

    public VillagerPanicMod(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(this::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(this::onDeath);
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
    }

    private void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Villager villager && !villager.level().isClientSide()) {
            PanicManager.spreadPanic(villager, event.getSource());
        }
    }

    private void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Villager villager && !villager.level().isClientSide()) {
            villager.level().playSound(null, villager.getX(), villager.getY(), villager.getZ(),
                    VILLAGER_DEATH_CRY.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    private void onServerTick(ServerTickEvent.Post event) {
        PanicManager.tick();
    }
}
