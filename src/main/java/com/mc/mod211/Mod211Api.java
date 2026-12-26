package com.mc.mod211;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/**
 * 211 扩展模组对外 API。
 * <p>
 * 主模组（wfutobang）通过本类读取本模组注册的实体，而不需要编译期依赖。
 * 实体的模型、AI、掉落等内容都在本模组内实现。
 */
public final class Mod211Api {
    /** mod id。 */
    public static final String MODID = "mod211";

    /** 实体「211」的注册 id。 */
    public static final ResourceLocation ENTITY_ID =
            ResourceLocation.fromNamespaceAndPath(MODID, "white_creature");

    private Mod211Api() {
    }

    /** 从注册表读取实体类型；尚未注册时返回 null。 */
    public static EntityType<?> entityType() {
        return BuiltInRegistries.ENTITY_TYPE.get(ENTITY_ID)
                .map(Holder.Reference::value)
                .orElse(null);
    }

    /** 主模组是否已加载（wfutobang）。 */
    public static boolean isMainModLoaded() {
        return net.neoforged.fml.ModList.get().isLoaded("wfutobang");
    }
}
