package com.example.vharok.registry;

import com.example.vharok.Vharok;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Vharok.ID);

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Vharok.ID, name)));
    }

    public static final RegistryObject<SoundEvent> AMBIENT = reg("vharok.ambient");
    public static final RegistryObject<SoundEvent> SPAWN = reg("vharok.spawn");
    public static final RegistryObject<SoundEvent> RUMBLE = reg("vharok.rumble");
    public static final RegistryObject<SoundEvent> ATTACK = reg("vharok.attack");
    public static final RegistryObject<SoundEvent> HURT = reg("vharok.hurt");
    public static final RegistryObject<SoundEvent> DEATH = reg("vharok.death");
    public static final RegistryObject<SoundEvent> PORTAL = reg("vharok.portal");
    public static final RegistryObject<SoundEvent> SWORD_WARN = reg("vharok.sword_warn");
    public static final RegistryObject<SoundEvent> SWORD_IMPACT = reg("vharok.sword_impact");
    public static final RegistryObject<SoundEvent> WORM_BITE = reg("worm.bite");
    public static final RegistryObject<SoundEvent> KATANA_SWING = reg("katana.swing");
    public static final RegistryObject<SoundEvent> KATANA_SLASH = reg("katana.slash");
}
