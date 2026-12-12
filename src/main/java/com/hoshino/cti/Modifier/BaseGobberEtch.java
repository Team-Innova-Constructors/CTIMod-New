package com.hoshino.cti.Modifier;

import com.hoshino.cti.Modifier.Base.EtchedModifier;
import com.hoshino.cti.register.CtiModifiers;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class BaseGobberEtch extends EtchedModifier {
    @Override
    public @Nullable Component validate(IToolStackView iToolStackView, ModifierEntry modifierEntry) {
        Component blocked = super.validate(iToolStackView, modifierEntry);
        if (blocked != null) {
            return blocked;
        }
        for (ModifierId etch : gobberEtchIds()) {
            if (!etch.equals(modifierEntry.getId()) && iToolStackView.getModifierLevel(etch) > 0) {
                return Component.literal("[戈伯刻印]种类的刻印同时只能存在一个");
            }
        }
        if (modifierEntry.getLevel() > 1) {
            return Component.literal("[戈伯刻印]种类的刻印同时只能存在一个");
        }
        return null;
    }


    private static ModifierId[] gobberEtchIds() {
        return new ModifierId[]{
                CtiModifiers.GOBBER_ETCH_I.getId(),
                CtiModifiers.GOBBER_ETCH_II.getId(),
                CtiModifiers.GOBBER_ETCH_III.getId()
        };
    }
}
