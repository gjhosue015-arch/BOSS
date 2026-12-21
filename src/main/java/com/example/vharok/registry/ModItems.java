package com.example.vharok.registry;

import com.example.vharok.Vharok;
import com.example.vharok.item.BlackKatanaItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Vharok.ID);

    public static final RegistryObject<Item> ALTAR = ITEMS.register("altar",
            () -> new BlockItem(ModBlocks.ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLACK_KATANA = ITEMS.register("black_katana", BlackKatanaItem::new);
    public static final RegistryObject<Item> VHAROK_SPAWN_EGG = ITEMS.register("vharok_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VHAROK, 0x12001f, 0x9b30ff, new Item.Properties()));
}
