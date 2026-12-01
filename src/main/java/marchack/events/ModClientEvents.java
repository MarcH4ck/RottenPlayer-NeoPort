package marchack.events;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import marchack.PlayerSkeleton;
import marchack.rottenplayer.Rottenplayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

@EventBusSubscriber(modid = Rottenplayer.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void addPlayerRenderLayer(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skinModel : event.getSkins()) {
            PlayerRenderer playerRenderer = event.getSkin(skinModel);
            if (playerRenderer != null) {
                playerRenderer.addLayer(new PlayerSkeleton(playerRenderer, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.parse("rottenplayer:decay"), DefaultVertexFormat.NEW_ENTITY), shaderInstance -> {
            AbstractTexture noiseTex = Minecraft.getInstance().getTextureManager().getTexture(ResourceLocation.parse("rottenplayer:textures/noise/noisesample.png"));
            shaderInstance.setSampler("NoiseSampler", noiseTex);
            CustomRenderTypes.modifiedAlpha = shaderInstance;
        });
    }

    public static class CustomRenderTypes extends RenderType {

        private static ShaderInstance modifiedAlpha;

        private static ShaderStateShard MODIFIED_ALPHA = new ShaderStateShard(() -> modifiedAlpha);

        public CustomRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
        }

        public static RenderType DECAY = RenderType.create(
                "modifiedAlpha",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(MODIFIED_ALPHA)
                        .setLightmapState(RenderStateShard.LIGHTMAP)
                        .setCullState(RenderStateShard.NO_CULL)
                        .createCompositeState(true)
        );
    }
}
