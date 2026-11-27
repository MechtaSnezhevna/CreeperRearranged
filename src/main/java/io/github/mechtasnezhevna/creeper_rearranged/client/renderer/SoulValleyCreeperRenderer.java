package io.github.mechtasnezhevna.creeper_rearranged.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.mechtasnezhevna.creeper_rearranged.client.model.SoulValleyCreeperGeoModel;
import io.github.mechtasnezhevna.creeper_rearranged.entity.soul_valley_creeper.SoulValleyCreeper;
import java.util.Set;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

/**
 * GeckoLib renderer for the soul valley creeper. Extending {@link VariantCreeperRenderer} provides
 * the vanilla fuse swelling and white flash, so a fusing soul valley creeper swells and flashes
 * exactly like a vanilla creeper.
 *
 * <p>Its soul parts - the wisp with its limbs, the head souls, the soul fire and the body souls -
 * are re-drawn with the translucent emissive render type at full sky light on top of the normal
 * pass, glowing like the glow squid and as bright as soul fire.
 */
@OnlyIn(Dist.CLIENT)
public class SoulValleyCreeperRenderer extends VariantCreeperRenderer<SoulValleyCreeper>
{
    /** Bones whose faces glow like soul fire. */
    private static final Set<String> GLOW_BONES = Set.of(
        "wisp", "leftarm", "rightarm", "leftleg", "rightleg", "head_souls", "soul_fire", "body_souls"
    );

    public SoulValleyCreeperRenderer(EntityRendererProvider.Context context)
    {
        super(context, new SoulValleyCreeperGeoModel());
        this.addRenderLayer(new SoulGlowLayer());
    }

    /**
     * Re-draws the soul bones into a translucent emissive buffer at full light. The animation
     * already collapses these bones to nothing in the soul-lost state, so the glow follows the
     * souls that are actually present.
     */
    private final class SoulGlowLayer extends GeoRenderLayer<SoulValleyCreeper>
    {
        private SoulGlowLayer()
        {
            super(SoulValleyCreeperRenderer.this);
        }

        @Override
        public void renderForBone(PoseStack poseStack, SoulValleyCreeper animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick,
                                  int packedLight, int packedOverlay)
        {
            if (!GLOW_BONES.contains(bone.getName())) {
                return;
            }
            RenderType glowRenderType = RenderType.entityTranslucentEmissive(getTextureResource(animatable));
            getRenderer().renderCubesOfBone(
                poseStack,
                bone,
                bufferSource.getBuffer(glowRenderType),
                LightTexture.FULL_SKY,
                packedOverlay,
                Color.WHITE.argbInt()
            );
        }
    }
}
