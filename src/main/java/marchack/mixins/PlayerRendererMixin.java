package marchack.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import marchack.PlayerSkeleton;
import marchack.data.ModPlayerData;
import marchack.events.ModClientEvents;
import marchack.rottenplayer.Rottenplayer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.data.models.model.TexturedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelDataManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @WrapOperation(method = "renderHand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private void rottenplayer$onRenderHand(ModelPart instance, PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, Operation<Void> original,
                                           PoseStack poseStack_, MultiBufferSource buffer_, int combinedLight, AbstractClientPlayer player, ModelPart rendererArm, ModelPart rendererArmwear) {
        float rot = player.getData(ModPlayerData.ROT);
        Rottenplayer.LOGGER.info(String.valueOf(rot));
        if (player.getData(ModPlayerData.ROT)>0.4F) {
            ResourceLocation skin = player.getSkin().texture();
            MultiBufferSource.BufferSource source = MultiBufferSource.immediate(ModClientEvents.CustomRenderTypes.BUFFER_DECAY);
            RenderSystem.setShaderTexture(0, skin);
            VertexConsumer vc1 = source.getBuffer(ModClientEvents.CustomRenderTypes.DECAY);
            int l = FastColor.ARGB32.color(Mth.floor(rot * 255.0F), -1);
            if (instance == rendererArm) {
                instance.render(poseStack, vc1, packedLight, packedOverlay, l);
            }
            if (instance == rendererArmwear) {
                instance.render(poseStack, vc1, packedLight, packedOverlay, l);
            }
            source.endBatch();

            VertexConsumer vc2 = source.getBuffer(RenderType.entityDecal(skin));
            if (instance == rendererArm) {
                instance.render(poseStack, vc2, packedLight, packedOverlay, -1);
            }
            if (instance == rendererArmwear) {
                instance.render(poseStack, vc2, packedLight, packedOverlay, -1);
            }
            source.endBatch();

            poseStack.pushPose();
            boolean isRight = player.getMainArm() == HumanoidArm.RIGHT;
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition part = mesh.getRoot();
            part.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(40, 16).mirror(!isRight).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                    PartPose.ZERO);
            ModelPart bone = LayerDefinition.create(mesh, 64, 32).bakeRoot();
            bone.copyFrom(rendererArm);

            VertexConsumer vcBone = buffer_.getBuffer(RenderType.entityCutoutNoCull(PlayerSkeleton.SKELETON_TEXTURE));
            bone.render(poseStack, vcBone, packedLight, packedOverlay);
            poseStack.popPose();
        } else {
            original.call(instance, poseStack, buffer, packedLight, packedOverlay);
        }
    }
}
