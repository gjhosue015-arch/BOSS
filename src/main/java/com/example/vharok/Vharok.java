package com.example.vharok;

import com.example.vharok.entity.VharokEntity;
import com.example.vharok.entity.VoidWormEntity;
import com.example.vharok.registry.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Vharok.ID)
public class Vharok {
    public static final String ID = "vharok";

    public Vharok() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModTabs.TABS.register(bus);
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.VHAROK.get(), VharokEntity.attrs().build());
        e.put(ModEntities.WORM.get(), VoidWormEntity.attrs().build());
    }
}
