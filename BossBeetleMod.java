package com.example.bossbeetle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BossBeetleMod.MOD_ID)
public class BossBeetleMod {
    public static final String MOD_ID = "bossbeetle";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<EntityType<BossEntity>> BOSS = ENTITIES.register("boss",
            () -> EntityType.Builder.of(BossEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.8f).clientTrackingRange(10).build("boss"));

    public static final RegistryObject<EntityType<BeetleCarEntity>> BEETLE_CAR = ENTITIES.register("beetle_car",
            () -> EntityType.Builder.of(BeetleCarEntity::new, MobCategory.MISC)
                    .sized(1.9f, 1.6f).clientTrackingRange(10).build("beetle_car"));

    public static final RegistryObject<Item> BOSS_EGG = ITEMS.register("boss_spawn_egg",
            () -> new ForgeSpawnEggItem(BOSS, 0x15151a, 0xe6dcc8, new Item.Properties()));

    public static final RegistryObject<Item> BEETLE_CAR_ITEM = ITEMS.register("beetle_car",
            () -> new BeetleCarItem(new Item.Properties().stacksTo(1)));

    public BossBeetleMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::onAttributes);
        bus.addListener(this::onCreativeTab);
        MinecraftForge.EVENT_BUS.register(new VillageSpawner());
    }

    private void onAttributes(EntityAttributeCreationEvent event) {
        event.put(BOSS.get(), BossEntity.createAttributes().build());
        event.put(BEETLE_CAR.get(), BeetleCarEntity.createAttributes().build());
    }

    private void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(BOSS_EGG);
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(BEETLE_CAR_ITEM);
    }
}
