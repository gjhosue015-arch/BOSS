package com.example.vharok.registry;

import com.example.vharok.Vharok;
import com.example.vharok.block.AltarBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Vharok.ID);
    public static final RegistryObject<Block> ALTAR = BLOCKS.register("altar", AltarBlock::new);
}
