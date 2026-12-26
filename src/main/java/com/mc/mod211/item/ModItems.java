package com.mc.mod211.item;

import com.mc.mod211.Mod211;
import com.mc.mod211.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Mod211.MODID);

    /** 刷怪蛋，颜色纯白（0xFFFFFF）。 */
    public static final DeferredItem<Item> WHITE_CREATURE_SPAWN_EGG = ITEMS.register(
            "white_creature_spawn_egg",
            () -> new SpawnEggItem(
                    ModEntities.WHITE_CREATURE.get(), 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
}
