package com.shadowstatic.mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NewBlockRenderers {

    public static class ChipReaderRenderer extends GeoBlockRenderer<ChipReaderBlockEntity> {
        public ChipReaderRenderer(BlockEntityRendererProvider.Context ctx) {
            super(new DefaultedBlockGeoModel<>(new ResourceLocation("shadowstatic", "chip_reader")));
            this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    public static class ArchiveDeskRenderer extends GeoBlockRenderer<ArchiveDeskBlock.ArchiveDeskBE> {
        public ArchiveDeskRenderer(BlockEntityRendererProvider.Context ctx) {
            super(new DefaultedBlockGeoModel<>(new ResourceLocation("shadowstatic", "archive_desk")));
            this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        }

        @Override
        public void preRender(PoseStack poseStack, ArchiveDeskBlock.ArchiveDeskBE animatable, BakedGeoModel model,
                              MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                              float partialTick, int packedLight, int packedOverlay,
                              float red, float green, float blue, float alpha) {
            super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
            model.getBone("journal").ifPresent(bone -> bone.setHidden(!animatable.hasJournalOnDesk()));
        }
    }

    public static class MossySkeletonRenderer extends GeoBlockRenderer<MossySkeletonBlock.MossySkeletonBE> {
        public MossySkeletonRenderer(BlockEntityRendererProvider.Context ctx) {
            super(new DefaultedBlockGeoModel<>(new ResourceLocation("shadowstatic", "mossy_decayed_skeleton")));
        }
    }
}
