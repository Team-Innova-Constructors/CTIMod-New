package com.hoshino.cti.Entity.Projectiles;

import com.c2h6s.etshtinker.util.attackUtil;
import com.hoshino.cti.Entity.DisposibleFakePlayer;
import com.hoshino.cti.netwrok.CtiPacketHandler;
import com.hoshino.cti.netwrok.packet.PRailgunItemS2C;
import com.xiaoyue.tinkers_ingenuity.content.tools.definition.ToolDefinitions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.TinkerTools;

import java.util.List;

public class TinkerRailgunProjectile extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> DATA_STACK = SynchedEntityData.defineId(TinkerRailgunProjectile.class, EntityDataSerializers.ITEM_STACK);
    public MaterialNBT materialNBT;
    public ToolStack tool;
    public ItemStack stack;
    public float damageMul = 40;

    public TinkerRailgunProjectile(EntityType<? extends AbstractArrow> p_36721_, Level p_36722_, ItemStack itemStack, ModifiableItem item) {
        super(p_36721_, p_36722_);
        setStack(itemStack);
        rebuildToolFromStack(itemStack, item);
    }

    private void rebuildToolFromStack(ItemStack itemStack, ModifiableItem item) {
        if (itemStack.getItem() instanceof ToolPartItem toolPartItem) {
            if (item == TinkerTools.cleaver.get()) {
                materialNBT = new MaterialNBT(List.of(MaterialVariant.of(toolPartItem.getMaterial(itemStack)), MaterialVariant.of(toolPartItem.getMaterial(itemStack)), MaterialVariant.of(toolPartItem.getMaterial(itemStack)), MaterialVariant.of(toolPartItem.getMaterial(itemStack))));
            } else {
                materialNBT = new MaterialNBT(List.of(MaterialVariant.of(toolPartItem.getMaterial(itemStack)), MaterialVariant.of(toolPartItem.getMaterial(itemStack)), MaterialVariant.of(toolPartItem.getMaterial(itemStack))));
            }
            tool = ToolStack.createTool(item, ToolDefinitions.RAPIER, materialNBT);
            if (item == TinkerTools.cleaver.get()) {
                tool.addModifier(TinkerModifiers.severing.getId(), 18);
            }
            tool.rebuildStats();
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STACK, ItemStack.EMPTY);
    }

    public ItemStack getStack() {
        ItemStack synced = this.entityData.get(DATA_STACK);
        return synced.isEmpty() && this.stack != null ? this.stack : synced;
    }

    public void setStack(ItemStack newStack) {
        this.stack = newStack == null ? ItemStack.EMPTY : newStack.copy();
        this.entityData.set(DATA_STACK, this.stack);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        ItemStack current = getStack();
        if (!current.isEmpty()) {
            compound.put("RailgunStack", current.save(new CompoundTag()));
        }
        if (this.tool != null) {
            ResourceLocation toolKey = ForgeRegistries.ITEMS.getKey(this.tool.getItem());
            if (toolKey != null) {
                compound.putString("ToolItem", toolKey.toString());
            }
        }
        compound.putFloat("DamageMul", this.damageMul);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("RailgunStack", CompoundTag.TAG_COMPOUND)) {
            ItemStack loaded = ItemStack.of(compound.getCompound("RailgunStack"));
            setStack(loaded);
            ModifiableItem targetItem = null;
            if (compound.contains("ToolItem", CompoundTag.TAG_STRING)) {
                ResourceLocation rl = ResourceLocation.tryParse(compound.getString("ToolItem"));
                if (rl != null && ForgeRegistries.ITEMS.getValue(rl) instanceof ModifiableItem modItem) {
                    targetItem = modItem;
                }
            }
            if (targetItem == null) {
                targetItem = TinkerTools.cleaver.get();
            }
            rebuildToolFromStack(loaded, targetItem);
        }
        if (compound.contains("DamageMul")) {
            this.damageMul = compound.getFloat("DamageMul");
        }
    }

    @Override
    public boolean isNoGravity() {
        return this.tickCount <= 50;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 1200) {
            this.discard();
        }
    }

    public void sendItemS2CPacket(ServerPlayer targetPlayer) {
        CtiPacketHandler.sendToPlayer(new PRailgunItemS2C(this, getStack()), targetPlayer);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity entity = result.getEntity();
        Entity at = this.getOwner();
        if (at instanceof Player player && this.tool != null && player.level instanceof ServerLevel serverLevel) {
            entity.invulnerableTime = 0;
            DisposibleFakePlayer fakePlayer = DisposibleFakePlayer.getOrCreate(serverLevel);
            try {
                fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, tool.createStack());
                fakePlayer.setPos(player.getX(), player.getY(), player.getZ());
                fakePlayer.setDeltaMovement(player.getDeltaMovement());
                fakePlayer.setHealth(Math.max(1.0f, player.getHealth()));
                fakePlayer.setExperienceLevels(player.experienceLevel);
                fakePlayer.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
                fakePlayer.setItemSlot(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD).copy());
                fakePlayer.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
                fakePlayer.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
                fakePlayer.setXRot(player.getXRot());
                fakePlayer.setYRot(player.getYRot());
                fakePlayer.setYHeadRot(player.getYHeadRot());
                ToolAttackUtil.attackEntity(tool, player, InteractionHand.MAIN_HAND, entity, () -> 1, true);
                entity.invulnerableTime = 0;
                attackUtil.attackEntity(tool, fakePlayer, InteractionHand.MAIN_HAND, entity, () -> 1, false, EquipmentSlot.MAINHAND, tool.getStats().get(ToolStats.ATTACK_DAMAGE) * damageMul, true, true, true, true, 0);
                entity.invulnerableTime = 0;
            } finally {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    fakePlayer.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }
        super.onHitEntity(result);
    }

    @Override
    protected ItemStack getPickupItem() {
        return getStack().copy();
    }
}
