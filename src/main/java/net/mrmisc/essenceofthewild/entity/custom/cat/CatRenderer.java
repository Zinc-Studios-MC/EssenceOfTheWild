package net.mrmisc.essenceofthewild.entity.custom.cat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.mrmisc.essenceofthewild.entity.util.EotwGeoModel;
import net.mrmisc.essenceofthewild.util.EOTWUtils;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class CatRenderer extends GeoEntityRenderer<CatEntity> {
    public CatRenderer(EntityRendererProvider.Context context) {
        super(context, new EotwGeoModel<CatEntity>("cat", CatRenderer::texture) {
            @Override
            public ResourceLocation getModelResource(CatEntity cat) {
                return EOTWUtils.getLoc("geo/entity/" + cat.shape() + ".geo.json");
            }

            @Override
            public void setCustomAnimations(CatEntity cat, long id, AnimationState<CatEntity> state) {
                if (!cat.resting() && !cat.licking()) {
                    var head = getAnimationProcessor().getBone("head");
                    EntityModelData data = state.getData(DataTickets.ENTITY_MODEL_DATA);
                    head.setRotX(head.getRotX() + data.headPitch() * Mth.DEG_TO_RAD);
                    head.setRotY(head.getRotY() + data.netHeadYaw() * Mth.DEG_TO_RAD);
                }
            }
        });
        shadowRadius = 0.4F;
        addRenderLayer(new CatCollarLayer(this));
        addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Override
            protected ItemStack getStackForBone(GeoBone bone, CatEntity cat) {
                return bone.getName().equals("mouth") ? cat.getMainHandItem() : null;
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, CatEntity cat) {
                return ItemDisplayContext.NONE;
            }

            @Override
            protected void renderStackForBone(PoseStack pose, GeoBone bone, ItemStack stack, CatEntity cat,
                                              MultiBufferSource buffers, float partialTick, int light, int overlay) {
                pose.mulPose(Axis.XP.rotationDegrees(90));
                float scale = 0.4F;
                pose.scale(scale, scale, scale);
                super.renderStackForBone(pose, bone, stack, cat, buffers, partialTick, light, overlay);
            }
        });
    }

    private static ResourceLocation texture(CatEntity cat) {
        return EOTWUtils.getLoc("textures/entity/cat/" + (cat.resting() ? "sleeping_" : "") + cat.coat() + ".png");
    }
}
