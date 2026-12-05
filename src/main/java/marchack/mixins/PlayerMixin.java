package marchack.mixins;

import marchack.data.ModPlayerData;
import marchack.items.ModItems;
import marchack.rottenplayer.Rottenplayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "eat", at = @At("HEAD"))
    private void rottenplayer$onEat(Level level, ItemStack food, FoodProperties foodProperties, CallbackInfoReturnable<ItemStack> cir) {
        if (level.isClientSide()) return;

        Player player = (Player) (Object) this;
        float rot = player.getData(ModPlayerData.ROT);
        boolean rebound = player.getData(ModPlayerData.REBOUND);

        Rottenplayer.LOGGER.info(String.valueOf(rot));
        if (player.hasData(ModPlayerData.ROT) && player.hasData(ModPlayerData.ROT)) {

            if (food.is(Items.ROTTEN_FLESH)) {
                if (rot<1F) {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SKELETON_CONVERTED_TO_STRAY, SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.2F);
                    player.setData(ModPlayerData.ROT, rot+0.05F);
                    player.syncData(ModPlayerData.ROT);
                }
            }

            if (food.is(ModItems.REBOUND_STEW)) {
                player.setData(ModPlayerData.REBOUND, true);
            }

            if (food.is(ModItems.ROTTEN_STEW)) {
                if (rot<1F) {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SKELETON_CONVERTED_TO_STRAY, SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.2F);
                    if (rot<0.75F) player.setData(ModPlayerData.ROT, 0.75F); else player.setData(ModPlayerData.ROT, 1F);
                }
            }
        }
    }
}
