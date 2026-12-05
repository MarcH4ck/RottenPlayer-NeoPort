package marchack.items;

import marchack.rottenplayer.Rottenplayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Rottenplayer.MODID);

    public static final DeferredItem<Item> REBOUND_STEW = ITEMS.registerItem("rebound_stew", Item::new, new Item.Properties()
            .food(Foods.SUSPICIOUS_STEW).stacksTo(1));

    public static final DeferredItem<Item> ROTTEN_STEW = ITEMS.registerItem("rotten_stew", Item::new, new Item.Properties()
            .food(Foods.SUSPICIOUS_STEW).stacksTo(1));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
