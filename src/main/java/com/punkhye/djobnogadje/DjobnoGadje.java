package com.punkhye.djobnogadje;
import com.punkhye.djobnogadje.blocks.BatutBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;


import com.mojang.logging.LogUtils;
import com.punkhye.djobnogadje.entities.SissRenderer;
import com.punkhye.djobnogadje.entities.KsiorRenderer;
import com.punkhye.djobnogadje.entities.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
// The value here should match an entry in the META-INF/mods.toml file

@Mod(DjobnoGadje.MODID)
public final class DjobnoGadje {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "djobnogadje";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);


    // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
    public static final RegistryObject<Block> BATUT_BLOCK =
            BLOCKS.register("batut", () ->
                    new BatutBlock(
                            BlockBehaviour.Properties.of()
                                    .setId(BLOCKS.key("batut"))
                                    .mapColor(MapColor.STONE)
                                    .noOcclusion()
                    )
            );


    // Creates a new BlockItem with the id "examplemod:example_block", combining the namespace and path
    public static final RegistryObject<Item> BATUT_BLOCK_ITEM = ITEMS.register("batut",
        () -> new BlockItem(BATUT_BLOCK.get(), new Item.Properties().setId(ITEMS.key("batut")))
    );

    public static final RegistryObject<Item> MUSIC_DISC_BATUT =
            ITEMS.register("music_disc_batut", () ->
                    new Item(new Item.Properties()
                            .setId(ITEMS.key("music_disc_batut"))
                            .stacksTo(1)
                            .jukeboxPlayable(
                                    ResourceKey.create(
                                            Registries.JUKEBOX_SONG,
                                            ResourceLocation.fromNamespaceAndPath(
                                                    MODID,
                                                    "batut_song"
                                            )
                                    )
                            )
                    )
            );

    public static final RegistryObject<Item> MUSIC_DISC_DJOBNOGADJE =
            ITEMS.register("music_disc_djobnogadje", () ->
                    new Item(new Item.Properties()
                            .setId(ITEMS.key("music_disc_djobnogadje"))
                            .stacksTo(1)
                            .jukeboxPlayable(
                                    ResourceKey.create(
                                            Registries.JUKEBOX_SONG,
                                            ResourceLocation.fromNamespaceAndPath(
                                                    MODID,
                                                    "djobnogadje_song"
                                            )
                                    )
                            )
                    )
            );

    // Creates a new food item with the id "examplemod:example_id", nutrition 1 and saturation 2
    public static final RegistryObject<Item> EXAMPLE_ITEM = ITEMS.register("example_item",
        () -> new Item(new Item.Properties()
            .setId(ITEMS.key("example_item"))
            .food(new FoodProperties.Builder()
                .alwaysEdible()
                .nutrition(1)
                .saturationModifier(2f)
                .build()
            )
        )
    );

    // Creates a creative tab with the id "examplemod:example_tab" for the example item, that is placed after the combat tab
    public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
            }).build());

    public DjobnoGadje(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        // Register the commonSetup method for modloading
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::commonSetup);
        ModEntities.ENTITY_TYPES.register(modBusGroup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modBusGroup);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modBusGroup);


        ModSounds.SOUND_EVENTS.register(modBusGroup);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modBusGroup);
        EntityAttributeCreationEvent.getBus(modBusGroup)
                .addListener(ModEntities::registerAttributes);

        // Register the item to a creative tab
        BuildCreativeModeTabContentsEvent.BUS.addListener(DjobnoGadje::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);


    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // Add the example block item to the building blocks tab
    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
            event.accept(BATUT_BLOCK_ITEM);
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MUSIC_DISC_BATUT);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MUSIC_DISC_DJOBNOGADJE);
        }


    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }

        @SubscribeEvent
        public static void registerRenderers(RegisterRenderers event) {
            event.registerEntityRenderer(
                    ModEntities.KSIOR.get(),
                    KsiorRenderer::new
            );
            event.registerEntityRenderer(
                    ModEntities.SISS.get(),
                    SissRenderer::new
            );
        }
    }
}
