package marchack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import marchack.data.ModPlayerData;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;


public class PlayerSkeleton extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public static final ResourceLocation SKELETON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private final HumanoidModel<AbstractClientPlayer> skeletonModel;

    public PlayerSkeleton(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.skeletonModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.SKELETON));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, AbstractClientPlayer livingEntity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {

        if (livingEntity.getData(ModPlayerData.ROT)>0.4F) {
            poseStack.pushPose();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(SKELETON_TEXTURE));
            skeletonModel.rightArm.copyFrom(getParentModel().rightArm);
            skeletonModel.rightArm.yScale = getParentModel().rightArm.yScale - .01f;
            skeletonModel.rightArm.xScale = getParentModel().rightArm.xScale - .01f;
            skeletonModel.rightArm.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            skeletonModel.rightLeg.copyFrom(getParentModel().rightLeg);
            skeletonModel.rightLeg.yScale = getParentModel().rightLeg.yScale - .01f;
            skeletonModel.rightLeg.xScale = getParentModel().rightLeg.xScale - .001f;
            skeletonModel.rightLeg.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            skeletonModel.leftArm.copyFrom(getParentModel().leftArm);
            skeletonModel.leftArm.yScale = getParentModel().leftArm.yScale - .01f;
            skeletonModel.leftArm.xScale = getParentModel().leftArm.xScale - .01f;
            skeletonModel.leftArm.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            skeletonModel.leftLeg.copyFrom(getParentModel().leftLeg);
            skeletonModel.leftLeg.yScale = getParentModel().leftLeg.yScale - .01f;
            skeletonModel.leftLeg.xScale = getParentModel().leftLeg.xScale - .001f;
            skeletonModel.leftLeg.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            skeletonModel.head.copyFrom(getParentModel().head);
            skeletonModel.head.offsetScale(new Vector3f(-.1f, -.1f, -.1f));
            skeletonModel.head.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            skeletonModel.body.copyFrom(getParentModel().body);
            skeletonModel.body.offsetScale(new Vector3f(-.1f, -.1f, -.1f));
            skeletonModel.body.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }
}
