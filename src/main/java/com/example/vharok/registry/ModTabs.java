package com.example.vharok.registry;

import com.example.vharok.Vharok;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Vharok.ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vharok"))
                    .icon(() -> new ItemStack(ModItems.BLACK_KATANA.get()))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.ALTAR.get());
                        out.accept(ModItems.BLACK_KATANA.get());
                        out.accept(ModItems.VHAROK_SPAWN_EGG.get());
                    }).build());
}
