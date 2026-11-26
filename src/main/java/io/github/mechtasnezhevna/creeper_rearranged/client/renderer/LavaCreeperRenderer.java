package io.github.mechtasnezhevna.creeper_rearranged.client.renderer;

import io.github.mechtasnezhevna.creeper_rearranged.client.model.LavaCreeperGeoModel;
import io.github.mechtasnezhevna.creeper_rearranged.entity.lava_creeper.LavaCreeper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * GeckoLib renderer for the lava creeper. Extending {@link VariantCreeperRenderer} provides the
 * vanilla fuse swelling and white flash, so a detonating lava creeper swells and flashes exactly
 * like a vanilla creeper.
 */
@OnlyIn(Dist.CLIENT)
public class LavaCreeperRenderer extends VariantCreeperRenderer<LavaCreeper>
{
    public LavaCreeperRenderer(EntityRendererProvider.Context context)
    {
        super(context, new LavaCreeperGeoModel());
    }
}
