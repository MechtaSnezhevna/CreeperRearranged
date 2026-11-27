package io.github.mechtasnezhevna.creeper_rearranged.registry;

import io.github.mechtasnezhevna.creeper_rearranged.CreeperRearranged;
import io.github.mechtasnezhevna.creeper_rearranged.entity.cherreeper.Cherreeper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.creepaler.Creepaler;
import io.github.mechtasnezhevna.creeper_rearranged.entity.creepop.Creepop;
import io.github.mechtasnezhevna.creeper_rearranged.entity.creepot.Creepot;
import io.github.mechtasnezhevna.creeper_rearranged.entity.crimper.Crimper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.endper.Endper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.honeeper.Honeeper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.item.SoulCorruptedPrimedTnt;
import io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper.LavaCreeper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.item.UnderwaterPrimedTnt;
import io.github.mechtasnezhevna.creeper_rearranged.entity.phanper.Phanper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.sculkper.Sculkper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper.SoulValleyCreeper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.warper.Warper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.wiskelper.Wiskelper;
import io.github.mechtasnezhevna.creeper_rearranged.entity.withper.Withper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central registry for the mod's entity types: the creeper variants and the underwater TNT's primed entity.
 *
 * <p>To add a new variant:
 * <ol>
 *   <li>Add a {@code DeferredHolder} here, mirroring {@link #HONEEPER}.</li>
 *   <li>Create the entity class (extend {@code VariantCreeper}).</li>
 *   <li>Register its attributes in {@code CreeperRearranged#registerEntityAttributes}.</li>
 *   <li>Register a renderer on the client ({@code ModClient}).</li>
 * </ol>
 */
public final class ModEntities
{
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreeperRearranged.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Honeeper>> HONEEPER = ENTITY_TYPES.register(
        "honeeper",
        () -> EntityType.Builder.<Honeeper>of(Honeeper::new, MobCategory.MONSTER)
            .sized(0.7F, 1.5F)
            .clientTrackingRange(8)
            .build("honeeper")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Endper>> ENDPER = ENTITY_TYPES.register(
        "endper",
        () -> EntityType.Builder.<Endper>of(Endper::new, MobCategory.MONSTER)
            .sized(0.6F, 2.8F)
            .clientTrackingRange(8)
            .build("endper")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Crimper>> CRIMPER = ENTITY_TYPES.register(
        "crimper",
        () -> EntityType.Builder.<Crimper>of(Crimper::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .eyeHeight(1.2F)
            .clientTrackingRange(8)
            .build("crimper")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Warper>> WARPER = ENTITY_TYPES.register(
        "warper",
        () -> EntityType.Builder.<Warper>of(Warper::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .build("warper")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Cherreeper>> CHERREEPER = ENTITY_TYPES.register(
        "cherreeper",
        () -> EntityType.Builder.<Cherreeper>of(Cherreeper::new, MobCategory.MONSTER)
            .sized(0.7F, 1.7F)
            .eyeHeight(1.3F)
            .clientTrackingRange(8)
            .build("cherreeper")
    );

    /**
     * Phanper - a phantom that dives at players and blows itself up. Same hitbox, eye height and
     * tracking range as the vanilla phantom.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Phanper>> PHANPER = ENTITY_TYPES.register(
        "phanper",
        () -> EntityType.Builder.<Phanper>of(Phanper::new, MobCategory.MONSTER)
            .sized(0.9F, 0.5F)
            .eyeHeight(0.175F)
            .clientTrackingRange(8)
            .build("phanper")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Creepop>> CREEPOP = ENTITY_TYPES.register(
        "creepop",
        () -> EntityType.Builder.<Creepop>of(Creepop::new, MobCategory.MONSTER)
            .sized(0.9F, 1.1F)
            .eyeHeight(0.55F)
            .clientTrackingRange(8)
            .build("creepop")
    );

    /**
     * Creepaler - the pale garden creeper. Same hitbox, eye height and tracking range as the
     * vanilla creeper. It never needs its own spawn placement or biome modifier: it replaces
     * vanilla creeper spawns in the dark forest through {@code CreeperHooks#onFinalizeSpawn}.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Creepaler>> CREEPALER = ENTITY_TYPES.register(
        "creepaler",
        () -> EntityType.Builder.<Creepaler>of(Creepaler::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .build("creepaler")
    );

    /**
     * Creepot - a creeper variant that sleeps inside a terracotta pot. It is dug out of suspicious
     * sand and gravel as a sleeping item, and has a 1/10 chance to grow in place of a trial chamber
     * decorated pot. Same hitbox and tracking range as the vanilla creeper.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Creepot>> CREEPOT = ENTITY_TYPES.register(
        "creepot",
        () -> EntityType.Builder.<Creepot>of(Creepot::new, MobCategory.MONSTER)
            .sized(0.85F, 1.25F)
            .eyeHeight(1.05F)
            .clientTrackingRange(8)
            .build("creepot")
    );

    /**
     * Wiskelper - a wither-skeleton creeper that replaces 2% of the natural wither skeleton spawns
     * in nether fortresses through {@code CreeperHooks#onFinalizeSpawn}. Sized close to the wither
     * skeleton to fit its taller model.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Wiskelper>> WISKELPER = ENTITY_TYPES.register(
        "wiskelper",
        () -> EntityType.Builder.<Wiskelper>of(Wiskelper::new, MobCategory.MONSTER)
            .sized(0.7F, 2.0F)
            .eyeHeight(1.9F)
            .clientTrackingRange(8)
            .build("wiskelper")
    );

    /**
     * Withper (凋苦灵) - a flying creeper boss summoned like the wither from a T of soul sand whose
     * centre block is a block of creeper soul. Its builder mirrors the wither's: same hitbox, fire
     * immunity, wither-rose immunity and tracking range.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Withper>> WITHPER = ENTITY_TYPES.register(
        "withper",
        () -> EntityType.Builder.<Withper>of(Withper::new, MobCategory.MONSTER)
            .fireImmune()
            .immuneTo(Blocks.WITHER_ROSE)
            .sized(0.9F, 2.2F)
            .clientTrackingRange(10)
            .build("withper")
    );

    /**
     * Sculkper (苦匿怕) - a sculk creeper of the deep dark. Same hitbox, eye height and tracking
     * range as the vanilla creeper; its spawn placement and biome modifier handle the rare natural
     * deep-dark spawns.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<Sculkper>> SCULKPER = ENTITY_TYPES.register(
        "sculkper",
        () -> EntityType.Builder.<Sculkper>of(Sculkper::new, MobCategory.MONSTER)
            .sized(1F, 4.0F)
            .clientTrackingRange(8)
            .build("sculkper")
    );

    /**
     * Lava Creeper (熔力怕) - a basalt deltas creeper that walks on lava like a strider, shoots
     * blaze fireballs and spits magma cubes, and self-destructs with the vanilla creeper blast
     * below 6 health. Same hitbox, eye height and tracking range as the creeper; the fire immunity
     * keeps lava and open flames from ever hurting it.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<LavaCreeper>> LAVA_CREEPER = ENTITY_TYPES.register(
        "lava_creeper",
        () -> EntityType.Builder.<LavaCreeper>of(LavaCreeper::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F)
            .eyeHeight(1.6F)
            .fireImmune()
            .clientTrackingRange(8)
            .build("lava_creeper")
    );

    /**
     * Soul Valley Creeper (灵魂谷力怕) - a creeper of the soul sand valley that survives its own
     * blast and loses its soul. Same hitbox, eye height and tracking range as the vanilla creeper;
     * its spawn placement and biome modifier handle the natural soul-sand-valley spawns.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<SoulValleyCreeper>> SOUL_VALLEY_CREEPER = ENTITY_TYPES.register(
        "soul_valley_creeper",
        () -> EntityType.Builder.<SoulValleyCreeper>of(SoulValleyCreeper::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .eyeHeight(1.2F)
            .clientTrackingRange(8)
            .build("soul_valley_creeper")
    );

    /**
     * The primed entity of the underwater TNT. Its builder mirrors vanilla's {@code EntityType.TNT}
     * so the blast has the same reach, hitbox and client tracking.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<UnderwaterPrimedTnt>> UNDERWATER_TNT = ENTITY_TYPES.register(
        "underwater_tnt",
        () -> EntityType.Builder.<UnderwaterPrimedTnt>of(UnderwaterPrimedTnt::new, MobCategory.MISC)
            .fireImmune()
            .sized(0.98F, 0.98F)
            .eyeHeight(0.15F)
            .clientTrackingRange(10)
            .updateInterval(10)
            .build("underwater_tnt")
    );

    /**
     * The primed entity of the soul corrupted TNT. Same builder as the underwater TNT: the blast
     * keeps vanilla TNT's reach and hitbox, and only adds withering to its victims.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<SoulCorruptedPrimedTnt>> SOUL_CORRUPTED_TNT = ENTITY_TYPES.register(
        "soul_corrupted_tnt",
        () -> EntityType.Builder.<SoulCorruptedPrimedTnt>of(SoulCorruptedPrimedTnt::new, MobCategory.MISC)
            .fireImmune()
            .sized(0.98F, 0.98F)
            .eyeHeight(0.15F)
            .clientTrackingRange(10)
            .updateInterval(10)
            .build("soul_corrupted_tnt")
    );

    private ModEntities()
    {
    }
}
