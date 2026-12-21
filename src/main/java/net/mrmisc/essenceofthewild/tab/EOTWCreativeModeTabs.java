package net.mrmisc.essenceofthewild.tab;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.mrmisc.essenceofthewild.EssenceOfTheWildMod;
import net.mrmisc.essenceofthewild.block.EOTWBlocks;
import net.mrmisc.essenceofthewild.item.EOTWItems;

import java.util.function.Supplier;

public class EOTWCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EssenceOfTheWildMod.MOD_ID);

    public static RegistryObject<CreativeModeTab> SPAWN_EGG_TAB =
            createNewTabWithItemIcon("spawn_egg_tab", "Essence Of The Wild Spawn Eggs", ()-> EOTWItems.SHEEP_SPAWN_EGG.get(), (pParameters, pOutput) -> {
                pOutput.accept(EOTWItems.SHEEP_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.PIG_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.WARTHOG_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.FOX_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.CAT_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.WOLF_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.COW_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.MOOSHROOM_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.CHICKEN_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.DUCK_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.RABBIT_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.HARE_SPAWN_EGG.get());
                if (EOTWItems.FERRET_SPAWN_EGG.isPresent()) {
                    pOutput.accept(EOTWItems.FERRET_SPAWN_EGG.get());
                }
                pOutput.accept(EOTWItems.RAT_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.SPIDER_SPAWN_EGG.get());
                pOutput.accept(EOTWItems.CAVE_SPIDER_SPAWN_EGG.get());
            });

    public static RegistryObject<CreativeModeTab> FOOD_TAB =
            createNewTabWithItemIcon("food_tab", "Essence Of The Wild Food", ()-> EOTWItems.VANILLA_ICECREAM.get(), (pParameters, pOutput) -> {
                pOutput.accept(EOTWItems.CONE.get());
                pOutput.accept(EOTWItems.VANILLA_ICECREAM.get());
                pOutput.accept(EOTWItems.CHOCOLATE_ICECREAM.get());
                pOutput.accept(EOTWItems.STRAWBERRY_ICECREAM.get());
                pOutput.accept(EOTWItems.FIRE_RESISTANCE_ICECREAM.get());
                pOutput.accept(EOTWItems.SPEED_ICECREAM.get());
                pOutput.accept(EOTWItems.JUMP_BOOST_ICECREAM.get());
                pOutput.accept(EOTWItems.SHEEP_MILK_BUCKET.get());
                pOutput.accept(EOTWItems.SHEEP_CHEESE.get());
                pOutput.accept(EOTWItems.SHEEP_CHEESE_WEDGE.get());
                pOutput.accept(EOTWItems.MANGO.get());
                pOutput.accept(EOTWItems.STRAWBERRY.get());
                pOutput.accept(EOTWItems.RED_ONION.get());
            });
    public static RegistryObject<CreativeModeTab> NATURAL_TAB =
            createNewTabWithBlockIcon("natural_tab", "Essence Of The Wild Natural Stuff", ()-> EOTWBlocks.MANGO_LOG.get(), (pParameters, pOutput) -> {
                pOutput.accept(EOTWBlocks.MANGO_SAPLING.get());
                pOutput.accept(EOTWBlocks.MANGO_LOG.get());
                pOutput.accept(EOTWBlocks.STRIPPED_MANGO_LOG.get());
                pOutput.accept(EOTWBlocks.MANGO_LEAVES.get());
                pOutput.accept(EOTWBlocks.VANILLA_LEAVES.get());
                pOutput.accept(EOTWBlocks.NEST.get());
                pOutput.accept(EOTWItems.DUCK_EGG.get());
                pOutput.accept(EOTWItems.DUCK_FEATHER.get());
                pOutput.accept(EOTWItems.VANILLA_FLOWER.get());
                pOutput.accept(EOTWItems.VANILLA_STICK.get());
                if (EOTWBlocks.DIRT_BURROW_BLOCK.isPresent()) {
                    pOutput.accept(EOTWBlocks.DIRT_BURROW_BLOCK.get());
                }
                if (EOTWBlocks.SAND_BURROW_BLOCK.isPresent()) {
                    pOutput.accept(EOTWBlocks.SAND_BURROW_BLOCK.get());
                }
                if (EOTWBlocks.MUD_BURROW_BLOCK.isPresent()) {
                    pOutput.accept(EOTWBlocks.MUD_BURROW_BLOCK.get());
                }
            });
            
    public static RegistryObject<CreativeModeTab> MANMADE_TAB =
            createNewTabWithBlockIcon("manmade_tab", "Essence Of The Wild Blocks And Items", ()-> EOTWBlocks.WOODEN_FREEZER.get(), (pParameters, pOutput) -> {
                pOutput.accept(EOTWBlocks.MANGO_WOOD.get());
                pOutput.accept(EOTWBlocks.STRIPPED_MANGO_WOOD.get());
                pOutput.accept(EOTWBlocks.MANGO_PLANKS.get());
                pOutput.accept(EOTWBlocks.MANGO_SLAB.get());
                pOutput.accept(EOTWBlocks.MANGO_STAIRS.get());
                pOutput.accept(EOTWBlocks.MANGO_TRAPDOOR.get());
                pOutput.accept(EOTWBlocks.MANGO_DOOR.get());
                pOutput.accept(EOTWBlocks.MANGO_FENCE.get());
                pOutput.accept(EOTWBlocks.MANGO_FENCE_GATE.get());
                pOutput.accept(EOTWBlocks.MANGO_BUTTON.get());
                pOutput.accept(EOTWBlocks.MANGO_PRESURE_PLATE.get());
                pOutput.accept(EOTWItems.MANGO_SIGN.get());
                pOutput.accept(EOTWItems.MANGO_HANGING_SIGN.get());
                pOutput.accept(EOTWBlocks.WOODEN_FREEZER.get());
                pOutput.accept(EOTWBlocks.CHEESE_MAKER.get());
                pOutput.accept(EOTWItems.ICE_CUBES.get());
                pOutput.accept(EOTWItems.ICE_AXE.get());
                pOutput.accept(EOTWItems.UNDERWATER_ARROW.get());
                pOutput.accept(EOTWItems.WEB_CANNON.get());
                EOTWBlocks.getRolledWool().forEach(wool -> pOutput.accept(wool.get()));
                EOTWBlocks.getSleepingBags().forEach(sb -> pOutput.accept(sb.get()));
        });
        

    public static RegistryObject<CreativeModeTab> createNewTabWithItemIcon(
            String name,
            String title,
            Supplier<Item> icon,
            CreativeModeTab.DisplayItemsGenerator generator) {

        return TABS.register(name,
                () -> CreativeModeTab.builder()
                        .title(Component.literal(title))
                        .icon(() -> new ItemStack(icon.get()))
                        .displayItems(generator)
                        .build());
    }

    public static RegistryObject<CreativeModeTab> createNewTabWithBlockIcon(
            String name,
            String title,
            Supplier<Block> icon,
            CreativeModeTab.DisplayItemsGenerator generator) {

        return TABS.register(name,
                () -> CreativeModeTab.builder()
                        .title(Component.literal(title))
                        .icon(() -> new ItemStack(icon.get()))
                        .displayItems(generator)
                        .build());
    }
}
