package net.mrmisc.essenceofthewild.entity.custom.cat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.mrmisc.essenceofthewild.util.EOTWUtils;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class CatCollarLayer extends GeoRenderLayer<CatEntity> {
    public CatCollarLayer(GeoRenderer<CatEntity> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, CatEntity cat, BakedGeoModel model, RenderType renderType,
                       MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
        if (!cat.isTame() || cat.isInvisible()) {
            return;
        }
        RenderType type = RenderType.entityCutoutNoCull(EOTWUtils.getLoc("textures/entity/cat/collar_" + cat.shape() + "_texture.png"));
        float[] color = cat.getCollarColor().getTextureDiffuseColors();
        getRenderer().reRender(model, pose, buffers, cat, type, buffers.getBuffer(type), partialTick,
                light, overlay, color[0], color[1], color[2], 1);
    }
}
