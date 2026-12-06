package marchack.events;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import marchack.PlayerSkeleton;
import marchack.data.ModPlayerData;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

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
    public static void onTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean rebound = player.getData(ModPlayerData.REBOUND);
        float rot = player.getData(ModPlayerData.ROT);
        if (rot==0.4F && rebound==true) {
            player.setData(ModPlayerData.REBOUND, false);
        }
        if (rebound) {
            float next = Mth.approach(rot, 0.4F, -0.01F);
            player.setData(ModPlayerData.ROT, next);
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

        public static final ByteBufferBuilder BUFFER_DECAY = new ByteBufferBuilder(1536);
        public static final ByteBufferBuilder BUFFER_DECAL = new ByteBufferBuilder(1536);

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
