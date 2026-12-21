package com.example.vharok.registry;

import com.example.vharok.Vharok;
import com.example.vharok.entity.FallingBlackSword;
import com.example.vharok.entity.VharokEntity;
import com.example.vharok.entity.VoidWormEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Vharok.ID);

    public static final RegistryObject<EntityType<VharokEntity>> VHAROK = ENTITIES.register("vharok",
            () -> EntityType.Builder.of(VharokEntity::new, MobCategory.MONSTER)
                    .sized(1.2f, 3.2f).fireImmune().clientTrackingRange(10).build("vharok"));

    public static final RegistryObject<EntityType<VoidWormEntity>> WORM = ENTITIES.register("void_worm",
            () -> EntityType.Builder.of(VoidWormEntity::new, MobCategory.MONSTER)
                    .sized(0.8f, 0.6f).build("void_worm"));

    public static final RegistryObject<EntityType<FallingBlackSword>> SWORD = ENTITIES.register("black_sword",
            () -> EntityType.Builder.<FallingBlackSword>of(FallingBlackSword::new, MobCategory.MISC)
                    .sized(0.5f, 2f).fireImmune().clientTrackingRange(10).updateInterval(1).build("black_sword"));
}
