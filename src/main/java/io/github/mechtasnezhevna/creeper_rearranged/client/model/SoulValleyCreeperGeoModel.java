package io.github.mechtasnezhevna.creeper_rearranged.client.model;

import io.github.mechtasnezhevna.creeper_rearranged.CreeperRearranged;
import io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper.SoulValleyCreeper;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

/**
 * GeckoLib model wrapper for the soul valley creeper.
 *
 * <p>The default entity asset paths are resolved automatically:
 * {@code geo/entity/soul_valley_creeper.geo.json}, {@code textures/entity/soul_valley_creeper.png}
 * and {@code animations/entity/soul_valley_creeper.animation.json}.
 */
public class SoulValleyCreeperGeoModel extends DefaultedEntityGeoModel<SoulValleyCreeper>
{
    public SoulValleyCreeperGeoModel()
    {
        super(ResourceLocation.fromNamespaceAndPath(CreeperRearranged.MODID, "soul_valley_creeper"));
    }
}
