package com.mc.mod211;

import com.mc.mod211.entity.ModEntities;
import com.mc.mod211.entity.WhiteCreature;
import com.mc.mod211.entity.client.WhiteCreatureRenderer;
import com.mc.mod211.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(Mod211.MODID)
public class Mod211 {
    public static final String MODID = "mod211";

    public Mod211(IEventBus modEventBus) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerRenderers);
        // 刷怪蛋放进原版的"刷怪蛋"分类
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.WHITE_CREATURE_SPAWN_EGG);
        }
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.WHITE_CREATURE.get(), WhiteCreature.createAttributes().build());
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WHITE_CREATURE.get(), WhiteCreatureRenderer::new);
    }
}
