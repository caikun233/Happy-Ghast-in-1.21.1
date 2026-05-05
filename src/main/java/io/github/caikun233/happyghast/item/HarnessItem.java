package io.github.caikun233.happyghast.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class HarnessItem extends Item implements DyeableLeatherItem {
    public static final int DEFAULT_COLOR = 0xA06540;

    public HarnessItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement("display");
        return (display != null && display.contains("color", 99))
                ? display.getInt("color")
                : DEFAULT_COLOR;
    }
}
