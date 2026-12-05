package com.hoshino.cti.Items;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public record RandomReward(Supplier<Item> itemSupplier, int minAmount, int randomAdd) {
    public RandomReward(Item item, int minAmount, int randomAdd) {
        this(() -> item, minAmount, randomAdd);
    }

    public Item item() {
        Item resolved = itemSupplier.get();
        return resolved != null ? resolved : Items.AIR;
    }

    public ItemStack roll(RandomSource random) {
        Item resolved = item();
        if (resolved == Items.AIR) {
            return ItemStack.EMPTY;
        }
        int amount = minAmount + (randomAdd > 0 ? random.nextInt(randomAdd + 1) : 0);
        return new ItemStack(resolved, amount);
    }
}
