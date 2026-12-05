package marchack.data;

import com.mojang.serialization.Codec;
import marchack.rottenplayer.Rottenplayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModPlayerData {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Rottenplayer.MODID);

    public static final Supplier<AttachmentType<Float>> ROT = ATTACHMENTS.register(
            "rot", () -> AttachmentType.builder(() -> 0.4F)
                    .serialize(Codec.FLOAT)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.FLOAT)
                    .build());

    public static final Supplier<AttachmentType<Boolean>> REBOUND = ATTACHMENTS.register(
            "rebound", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.BOOL)
                    .build());

    public static void register(IEventBus eventBus) {
        ATTACHMENTS.register(eventBus);
    }
}
