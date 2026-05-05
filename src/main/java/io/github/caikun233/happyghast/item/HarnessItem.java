package io.github.caikun233.happyghast.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class HarnessItem extends Item implements DyeableLeatherItem {
    public static final int DEFAULT_COLOR = 0xA06540;

    public HarnessItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getColor(ItemStack stack) {
        DyedItemColor dyedColor = stack.get(DataComponents.DYED_COLOR);
        return dyedColor != null ? dyedColor.rgb() : DEFAULT_COLOR;
    }
}
