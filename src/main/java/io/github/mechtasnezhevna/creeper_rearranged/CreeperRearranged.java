package io.github.mechtasnezhevna.creeper_rearranged;

import io.github.mechtasnezhevna.creeper_rearranged.client.ModClient;
import io.github.mechtasnezhevna.creeper_rearranged.entity.creepaler.Creepaler;
import io.github.mechtasnezhevna.creeper_rearranged.entity.creepot.Creepot;
import io.github.mechtasnezhevna.creeper_rearranged.entity.endper.Endper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.phanper.Phanper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.sculkper.Sculkper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper.SoulValleyCreeper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.withper.Withper;
import io.github.mechtasnezhevna.creeper_rearranged.event.*;
import io.github.mechtasnezhevna.creeper_rearranged.registry.ModBlocks;
import io.github.mechtasnezhevna.creeper_rearranged.registry.ModCreativeTabs;
import io.github.mechtasnezhevna.creeper_rearranged.registry.ModEntities;
import io.github.mechtasnezhevna.creeper_rearranged.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.entity.monster.Creeper;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreeperRearranged.MODID)
public class CreeperRearranged
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "creeper_rearranged";
    public CreeperRearranged(IEventBus modEventBus, ModContainer modContainer)
    {
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(CreeperRearranged::onCommonSetup);
        modEventBus.addListener(CreeperRearranged::registerEntityAttributes);
        modEventBus.addListener(CreeperSpawnPlacements::onRegisterSpawnPlacements);

        NeoForge.EVENT_BUS.addListener(CreeperSpawnReplacement::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(SculkperSpawning::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(HushedBellVibration::onVanillaGameEvent);
        NeoForge.EVENT_BUS.addListener(HushedBellLoot::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(GoalInjector::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(HoneeperInteractions::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(HoneeperInteractions::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(SoulTntWithering::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(HoneeperInteractions::onExplosionDetonate);
        NeoForge.EVENT_BUS.addListener(CreeperCustomSpawners::onLevelTick);
        NeoForge.EVENT_BUS.addListener(WithperSummoning::onBlockPlace);

        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(ModClient::registerRenderers);
            ModClient.registerConfig(modContainer);
        }
    }

    /**
     * Dispense behaviours have to be registered once the block registry is filled, which is why the
     * underwater TNT registers its own here instead of straight from the mod constructor.
     */
    private static void onCommonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(ModItems::registerDispenseBehaviors);
    }

    private static void registerEntityAttributes(EntityAttributeCreationEvent event)
    {
        event.put(ModEntities.HONEEPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.ENDPER.get(), Endper.createAttributes().build());
        event.put(ModEntities.CRIMPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.WARPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.CREEPOP.get(), Creeper.createAttributes().build());
        event.put(ModEntities.CHERREEPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.PHANPER.get(), Phanper.createAttributes().build());
        event.put(ModEntities.CREEPALER.get(), Creepaler.createAttributes().build());
        event.put(ModEntities.CREEPOT.get(), Creepot.createAttributes().build());
        event.put(ModEntities.WISKELPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.WITHPER.get(), Withper.createAttributes().build());
        event.put(ModEntities.SCULKPER.get(), Sculkper.createAttributes().build());
        event.put(ModEntities.LAVA_CREEPER.get(), Creeper.createAttributes().build());
        event.put(ModEntities.SOUL_VALLEY_CREEPER.get(), Creeper.createAttributes().build());
    }
}
