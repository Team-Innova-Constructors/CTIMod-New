package com.hoshino.cti.Modifier.Replace;

import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierTraitHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;

import java.util.List;

public class ReworkedOmnipotent extends NoLevelsModifier implements ModifierTraitHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFIER_TRAITS);
    }

    @Override
    public void addTraits(IToolContext context, ModifierEntry modifier, TraitBuilder builder, boolean firstEncounter) {
        if (firstEncounter){
            var statsIdOptional = context.getHook(ToolHooks.TOOL_MATERIALS).getStatTypes(context.getDefinition()).stream().findFirst();
            statsIdOptional.ifPresent(materialStatsId -> context.getMaterials().getList().stream().findFirst().ifPresent(material -> {
                MaterialRegistry.getInstance().getTraits(material.getId(), materialStatsId).forEach(entry->{
                    if (!MODIFIER_BLACK_LIST.contains(entry.getId())){
                        builder.add(new ModifierEntry(entry.getId(),entry.getLevel()*2));
                    }
                });
            }));
        }
    }
    private static final List<ModifierId> MODIFIER_BLACK_LIST=List.of(
            new ModifierId("cti:the_relic"),
            new ModifierId("cti:shadow_of_vigrid"),
            new ModifierId("cti:full"),
            new ModifierId("cti:omnipotent"),
            new ModifierId("cti:industrial"),
            new ModifierId("cti:industrial_armor"),
            new ModifierId("cti:refined")
    );
}
