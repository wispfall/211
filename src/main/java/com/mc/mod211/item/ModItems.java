package com.mc.mod211.item;

import com.mc.mod211.Mod211;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 211 的物品注册。
 * <p>
 * 说明：1.21.9 起 {@code SpawnEggItem} 改为数据驱动，构造器只接收
 * {@link net.minecraft.world.item.Item.Properties}，实体与颜色改由数据文件绑定。
 * 因此这里暂不注册刷怪蛋，需要时用数据包补。
 */
public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Mod211.MODID);
}
