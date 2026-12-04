package com.hoshino.cti.Items;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class DimensionInfoItem extends Item {
    public static final String KEY_DIMENSION = "dimension";
    public DimensionInfoItem() {
        super(new Item.Properties());
    }

    @Override
    public @NotNull String getDescriptionId(ItemStack pStack) {
        var tag = pStack.getTag();
        String s = tag != null ? tag.getString(KEY_DIMENSION) : "";
        if (!s.isEmpty()){
            ResourceLocation location = ResourceLocation.tryParse(s);
            if (location!=null){
                return "dimension."+location.toLanguageKey();
            }
        }
        return super.getDescriptionId(pStack);
    }
}
