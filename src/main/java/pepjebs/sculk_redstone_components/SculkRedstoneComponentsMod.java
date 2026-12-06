package pepjebs.sculk_redstone_components;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pepjebs.sculk_redstone_components.blocks.CalibratorBlock;
import pepjebs.sculk_redstone_components.blocks.RetainerBlock;
import pepjebs.sculk_redstone_components.blocks.ShriekerBlock;

import java.util.function.Function;

public class SculkRedstoneComponentsMod implements ModInitializer {

    public static String MOD_ID = "sculk_redstone_components";
    public static Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static Identifier CALIBRATOR_ID = Identifier.fromNamespaceAndPath(MOD_ID, "calibrator");
    public static Identifier RETAINER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "retainer");
    public static Identifier SHRIEKER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "shrieker");

    // CreativeModeTabs keeps its keys private in 26.3
    private static final ResourceKey<net.minecraft.world.item.CreativeModeTab> REDSTONE_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("redstone_blocks"));

    @Override
    public void onInitialize() {
        Block retainer = registerBlock(RETAINER_ID, RetainerBlock::new, BlockBehaviour.Properties.of());
        Item retainerItem = registerBlockItem(RETAINER_ID, retainer);
        Block shrieker = registerBlock(SHRIEKER_ID, ShriekerBlock::new, BlockBehaviour.Properties.of().noOcclusion());
        Item shriekerItem = registerBlockItem(SHRIEKER_ID, shrieker);
        Block calibrator = registerBlock(CALIBRATOR_ID, CalibratorBlock::new, BlockBehaviour.Properties.of());
        Item calibratorItem = registerBlockItem(CALIBRATOR_ID, calibrator);

        CreativeModeTabEvents.modifyOutputEvent(REDSTONE_TAB).register(output -> {
            output.insertAfter(Items.COMPARATOR, calibratorItem);
            output.insertAfter(calibratorItem, retainerItem);
            output.insertAfter(retainerItem, shriekerItem);
        });
        BlockEntityTypes.COMPARATOR.addValidBlock(calibrator);
        BlockEntityTypes.COMPARATOR.addValidBlock(retainer);
        BlockEntityTypes.COMPARATOR.addValidBlock(shrieker);
    }

    private static Block registerBlock(Identifier id, Function<BlockBehaviour.Properties, Block> factory,
                                       BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id)));
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    private static Item registerBlockItem(Identifier id, Block block) {
        return Registry.register(BuiltInRegistries.ITEM, id,
                new BlockItem(block, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    }
}
