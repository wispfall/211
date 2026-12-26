package com.mc.mod211.entity;

import com.mc.mod211.Mod211;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES =
            DeferredRegister.createEntities(Mod211.MODID);

    /**
     * 实体「211」。碰撞箱：宽 0.6、高 2.11 格。
     * 注：Minecraft 的碰撞箱只支持正方形底面，无法单独设置 0.3 的厚度。
     */
    public static final Supplier<EntityType<WhiteCreature>> WHITE_CREATURE = ENTITY_TYPES.registerEntityType(
            "white_creature",
            WhiteCreature::new,
            MobCategory.CREATURE,
            builder -> builder.sized(0.6F, 2.11F).eyeHeight(1.9F));
}
