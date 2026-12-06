package marchack.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import marchack.data.ModPlayerData;
import marchack.events.ModClientEvents;
import marchack.rottenplayer.Rottenplayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;
import java.util.SequencedMap;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> {

    @Shadow protected abstract boolean isBodyVisible(T livingEntity);

    @Shadow @Nullable protected abstract RenderType getRenderType(T livingEntity, boolean bodyVisible, boolean translucent, boolean glowing);

    @Shadow public static int getOverlayCoords(LivingEntity livingEntity, float u) {
        throw new AssertionError();
    }

    @Shadow protected abstract float getWhiteOverlayProgress(T livingEntity, float partialTicks);

    @Shadow protected M model;

    protected LivingEntityRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Unique
    private static final ByteBufferBuilder EXTRA_BUFFER = new ByteBufferBuilder(1536);

    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void rottenplayer$onRender(EntityModel instance, PoseStack poseStack, VertexConsumer vertexConsumer,
                                       int packedLight, int packedOverlay, int color, Operation<Void> original,
                                       T entity, float entityYaw, float partialTicks, PoseStack poseStack_, MultiBufferSource buffer, int packedLight_) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean flag = this.isBodyVisible(entity);
        boolean flag1 = !flag && !entity.isInvisibleTo(minecraft.player);
        boolean flag2 = minecraft.shouldEntityAppearGlowing(entity);
        RenderType rendertype = this.getRenderType(entity, flag, flag1, flag2);
        if (rendertype != null) {
            VertexConsumer vertexconsumer = buffer.getBuffer(rendertype);
            int i = getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, partialTicks));
            float rot = minecraft.player.getData(ModPlayerData.ROT);
            if (entity instanceof Player && rot>0.4F) {
                ResourceLocation skin = minecraft.player.getSkin().texture();

                SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers = new Object2ObjectLinkedOpenHashMap<>();
                fixedBuffers.put(ModClientEvents.CustomRenderTypes.DECAY, ModClientEvents.CustomRenderTypes.BUFFER_DECAY);
                fixedBuffers.put(RenderType.entityDecal(skin), ModClientEvents.CustomRenderTypes.BUFFER_DECAL);

                MultiBufferSource.BufferSource source = MultiBufferSource.immediateWithBuffers(fixedBuffers, EXTRA_BUFFER);

                VertexConsumer vertexConsumer1 = source.getBuffer(ModClientEvents.CustomRenderTypes.DECAY);
                RenderSystem.setShaderTexture(0, skin);
                VertexConsumer vertexConsumer2 = source.getBuffer(RenderType.entityDecal(skin));

                int l = FastColor.ARGB32.color(Mth.floor(rot * 255.0F), -1);
                original.call(instance, poseStack, VertexMultiConsumer.create(vertexConsumer1, vertexConsumer2), packedLight, i, l); // -1073741825
                source.endBatch(ModClientEvents.CustomRenderTypes.DECAY);
                source.endBatch(RenderType.entityDecal(skin));
            } else {
                original.call(instance, poseStack, vertexconsumer, packedLight, i, flag1 ? 654311423 : -1);
            }
        }

    }

}
