package io.github.mechtasnezhevna.creeper_rearranged.client.model;

import io.github.mechtasnezhevna.creeper_rearranged.CreeperRearranged;
import io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper.LavaCreeper;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

/**
 * GeckoLib model wrapper for the lava creeper.
 *
 * <p>The default entity asset paths are resolved automatically:
 * {@code geo/entity/lava_creeper.geo.json}, {@code textures/entity/lava_creeper.png} and
 * {@code animations/entity/lava_creeper.animation.json}.
 */
public class LavaCreeperGeoModel extends DefaultedEntityGeoModel<LavaCreeper>
{
    public LavaCreeperGeoModel()
    {
        super(ResourceLocation.fromNamespaceAndPath(CreeperRearranged.MODID, "lava_creeper"));
    }
}
