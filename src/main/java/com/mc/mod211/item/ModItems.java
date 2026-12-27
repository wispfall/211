package com.mc.mod211.item;

import com.mc.mod211.Mod211;
import com.mc.mod211.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 211 的物品注册。
 * <p>
 * 1.21.10 的刷怪蛋：{@code SpawnEggItem} 只接收 Item.Properties，
 * 对应实体通过 {@code properties.spawnEgg(实体类型)} 写进数据组件（官方文档写法）。
 */
public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Mod211.MODID);

    /** 211 的刷怪蛋。 */
    public static final DeferredItem<SpawnEggItem> WHITE_CREATURE_SPAWN_EGG = ITEMS.register(
            "white_creature_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .spawnEgg(ModEntities.WHITE_CREATURE.get())));
}
