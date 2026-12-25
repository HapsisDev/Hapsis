package grnk.hapsis.testmod.creative;

import grnk.hapsis.testmod.HapsisTestmod;
import grnk.hapsis.testmod.block.TestBlocks;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class TestCreativeTab {
    private TestCreativeTab() {}

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, HapsisTestmod.id("test_blocks"),
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.hapsis-testmod.test_blocks"))
                        .icon(() -> new ItemStack(TestBlocks.BUTTON_PANEL.item()))
                        .displayItems((parameters, output) -> {
                            output.accept(TestBlocks.BUTTON_PANEL.item());
                            output.accept(TestBlocks.TOGGLE.item());
                            output.accept(TestBlocks.SLIDER.item());
                            output.accept(TestBlocks.LEVER.item());
                            output.accept(TestBlocks.VALVE.item());
                            output.accept(TestBlocks.ITEM_SLOTS.item());
                        })
                        .build());
    }
}
