package com.hoshino.cti.integration.jei;

import com.c2h6s.etshtinker.tools.stats.PlasmaGeneratorMaterialStats;
import com.c2h6s.etshtinker.tools.stats.ionizerMaterialStats;
import com.hoshino.cti.Plugin.JEIPlugin;
import com.hoshino.cti.client.TConJEITraitHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.BatteryMaterialStats;
import com.xiaoyue.tinkers_ingenuity.content.tools.stats.LaserMediumMaterialStats;
import com.xiaoyue.tinkers_ingenuity.register.TIItems;
import me.paypur.tconjei.jei.AbstractMaterialStatsCategory;
import me.paypur.tconjei.jei.MaterialStatsWrapper;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.client.materials.MaterialTooltipCache;
import slimeknights.tconstruct.library.materials.stats.IMaterialStats;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TinkerLaserGunStatsCategory extends AbstractMaterialStatsCategory {
    public TinkerLaserGunStatsCategory(IGuiHelper guiHelper) {
        super(guiHelper);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, TIItems.LASER_GUN.get().getRenderTool());
        this.title = Component.literal("镭射枪");
        this.recipeType = JEIPlugin.LASER_GUN_STATS;
        this.tag = TinkerTags.Items.MELEE;
    }

    public void draw(MaterialStatsWrapper wrapper, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        TConJEITraitHelper.drawMaterialHeader(wrapper, stack);

        final int color = MaterialTooltipCache.getColor(wrapper.getMaterialId()).getValue();
        float lineNumber = 2f;

        Optional<LaserMediumMaterialStats> laserMediumMaterialStats = wrapper.getStats(LaserMediumMaterialStats.ID);
        Optional<BatteryMaterialStats> batteryMaterialStats = wrapper.getStats(BatteryMaterialStats.ID);

        // TRAITS: one separate group per distinct part type trait list
        List<IMaterialStats> presentStats = new ArrayList<>();
        laserMediumMaterialStats.ifPresent(presentStats::add);
        batteryMaterialStats.ifPresent(presentStats::add);
        List<TConJEITraitHelper.TraitLine> traitLines = TConJEITraitHelper.buildTraitLines(wrapper, presentStats);
        TConJEITraitHelper.drawTraitLines(stack, traitLines, lineNumber);


        if (batteryMaterialStats.isPresent()) {
            var battery = batteryMaterialStats.get();
            TConJEITraitHelper.drawComponent(stack, battery.getLocalizedName().withStyle(ChatFormatting.UNDERLINE), 0, lineNumber++, color, true);
            TConJEITraitHelper.drawStatComponent(stack, battery.getLocalizedInfo().get(0), lineNumber++);
            TConJEITraitHelper.drawStatComponent(stack, battery.getLocalizedInfo().get(1), lineNumber++);
            lineNumber += TConJEITraitHelper.LINE_SPACING;
        }
        if (laserMediumMaterialStats.isPresent()) {
            var laserMedium = laserMediumMaterialStats.get();
            TConJEITraitHelper.drawComponent(stack, laserMedium.getLocalizedName().withStyle(ChatFormatting.UNDERLINE), 0, lineNumber++, color, true);
            TConJEITraitHelper.drawStatComponent(stack, laserMedium.getLocalizedInfo().get(0), lineNumber++);
            TConJEITraitHelper.drawStatComponent(stack, laserMedium.getLocalizedInfo().get(1), lineNumber++);
        }
    }

    @Nonnull
    public List<Component> getTooltipStrings(MaterialStatsWrapper wrapper, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        // MATERIAL
        List<Component> material = TConJEITraitHelper.getMaterialFlavorTooltip(wrapper, mouseX, mouseY);
        if (!material.isEmpty()) {
            return material;
        }

        float lineNumber = 2f;

        Optional<LaserMediumMaterialStats> laserMediumMaterialStats = wrapper.getStats(LaserMediumMaterialStats.ID);
        Optional<BatteryMaterialStats> batteryMaterialStats = wrapper.getStats(BatteryMaterialStats.ID);

        // TRAITS: check each drawn trait line so the tooltip matches the hovered trait
        List<IMaterialStats> presentStats = new ArrayList<>();
        laserMediumMaterialStats.ifPresent(presentStats::add);
        batteryMaterialStats.ifPresent(presentStats::add);
        List<TConJEITraitHelper.TraitLine> traitLines = TConJEITraitHelper.buildTraitLines(wrapper, presentStats);
        List<Component> traitTooltips = TConJEITraitHelper.getTraitLineTooltips(traitLines, mouseX, mouseY, lineNumber);
        if (!traitTooltips.isEmpty()) {
            return traitTooltips;
        }

        if (batteryMaterialStats.isPresent()) {
            lineNumber++;
            var battery = batteryMaterialStats.get();
            Optional<List<Component>> component = Stream.of(
                            TConJEITraitHelper.getStatTooltip(battery, 0, mouseX, mouseY, lineNumber++),
                            TConJEITraitHelper.getStatTooltip(battery, 1, mouseX, mouseY, lineNumber++))
                    .filter(list -> !list.isEmpty())
                    .findFirst();
            if (component.isPresent()) {
                return component.get();
            }
            lineNumber += TConJEITraitHelper.LINE_SPACING;
        }
        if (laserMediumMaterialStats.isPresent()) {
            lineNumber++;
            var generator = laserMediumMaterialStats.get();
            Optional<List<Component>> component = Stream.of(
                            TConJEITraitHelper.getStatTooltip(generator, 0, mouseX, mouseY, lineNumber++),
                            TConJEITraitHelper.getStatTooltip(generator, 1, mouseX, mouseY, lineNumber++))
                    .filter(list -> !list.isEmpty())
                    .findFirst();
            if (component.isPresent()) {
                return component.get();
            }
        }

        return List.of();
    }
}
