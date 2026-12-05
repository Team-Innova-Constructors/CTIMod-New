package com.hoshino.cti.Event;

import com.hoshino.cti.Cti;
import com.hoshino.cti.Items.SlimeCanItem;
import com.hoshino.cti.library.modifier.CtiModifierHook;
import com.hoshino.cti.library.modifier.hooks.LeftClickModifierHook;
import com.hoshino.cti.library.modifier.hooks.OnDeathModifierHook;
import com.hoshino.cti.library.modifier.hooks.OnHoldingPreventDeathHook;
import com.hoshino.cti.library.modifier.hooks.SlotStackModifierHook;
import com.hoshino.cti.register.CtiItem;
import com.hoshino.cti.util.CommonUtil;
import com.hoshino.cti.util.EquipmentUtil;
import com.xiaoyue.tinkers_ingenuity.content.effects.mob.Excited;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Cti.MOD_ID)
public class ToolEvents {
    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickEmpty event){
        Player player = event.getEntity();
        if (player!=null&&!(player instanceof FakePlayer)) {
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.getItem() instanceof IModifiable) {
                EquipmentSlot slot = EquipmentSlot.MAINHAND;
                LeftClickModifierHook.handleLeftClick(stack,player,slot);
            }
        }
    }
    /** 左键方块钩子的服务端冷却：玩家UUID -> 上次触发时的服务端tick */
    private static final Map<UUID, Integer> LEFT_CLICK_BLOCK_COOLDOWN = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event){
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        if (player!=null&&!(player instanceof FakePlayer)) {
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof IModifiable)) return;
            if (!player.level.isClientSide) {
                // Forge 在 handleBlockBreakAction 开头、原版距离校验之前就触发本事件，pos 由客户端任意指定：
                // 先校验交互距离，避免读取远处坐标强制同步加载区块
                if (!player.canInteractWith(pos, 1)) return;
                if (!tryConsumeLeftClickBlockCooldown(player, stack)) return;
            }
            BlockState state = player.level.getBlockState(pos);
            EquipmentSlot slot = EquipmentSlot.MAINHAND;
            LeftClickModifierHook.handleLeftClickBlock(stack,player,slot,state,pos);
        }
    }

    /**
     * 原版点击方块不会重置攻击冷却，且一次点击会以 START/ABORT/STOP 多次触发 LeftClickBlock，
     * 各左键钩子里的 getAttackStrengthScale 检查因此形同虚设，狂点方块即可无限发射投射物。
     * 这里按攻击间隔在服务端单独限流（不重置攻击冷却，避免与客户端失步削弱下一次近战）。
     * 仅对带左键钩子的工具计时。
     */
    private static boolean tryConsumeLeftClickBlockCooldown(Player player, ItemStack stack) {
        if (player.getServer() == null) return true;
        boolean hasLeftClickHook = ToolStack.from(stack).getModifierList().stream()
                .anyMatch(entry -> entry.getModifier().getHooks().hasHook(CtiModifierHook.LEFT_CLICK));
        if (!hasLeftClickHook) return true;
        int now = player.getServer().getTickCount();
        int cooldown = Math.max(2, Mth.ceil(CommonUtil.getPlayerAttackDelay(player) * 0.8f));
        Integer last = LEFT_CLICK_BLOCK_COOLDOWN.get(player.getUUID());
        if (last != null && now - last >= 0 && now - last < cooldown) return false;
        LEFT_CLICK_BLOCK_COOLDOWN.put(player.getUUID(), now);
        return true;
    }

    public static void clearLeftClickCooldown(UUID uuid) {
        LEFT_CLICK_BLOCK_COOLDOWN.remove(uuid);
    }
    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event){
        Player player = event.getEntity();
        if (player!=null&&!(player instanceof FakePlayer)) {
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.getItem() instanceof IModifiable) {
                EquipmentSlot slot = EquipmentSlot.MAINHAND;
                LeftClickModifierHook.handleLeftClickEntity(stack,player,slot,event.getTarget());
            }
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void EffectApply(MobEffectEvent.Applicable event){
        if (event.getEntity()!=null) {
            for (EquipmentSlot slot : EquipmentUtil.ALL) {
                if (event.getEntity().getItemBySlot(slot).getItem() instanceof IModifiable) {
                    ToolStack tool = ToolStack.from(event.getEntity().getItemBySlot(slot));
                    boolean notApplicable = event.getResult()== Event.Result.DENY;
                    for (ModifierEntry entry:tool.getModifierList()){
                        notApplicable = entry.getHook(CtiModifierHook.EFFECT_APPLICABLE).isNotApplicable(tool,entry,slot,event.getEffectInstance(),notApplicable);
                        if (notApplicable){
                            event.setResult(Event.Result.DENY);
                            break;
                        }
                    }
                }
            }
        }
    }
    public static boolean shouldPrevent(DamageSource source, boolean canIgnore){
        if(source.isBypassInvul()){
            return canIgnore;
        }
        return true;
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void ToolHoldingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity.level.isClientSide || !livingEntity.isDeadOrDying()) return;
        DamageSource source = event.getSource();
        EquipmentContext context = new EquipmentContext(livingEntity);
        float healthRemain = OnHoldingPreventDeathHook.onHoldingPreventDeath(CtiModifierHook.PREVENT_DEATH, context, source, livingEntity);
        if (healthRemain > 0) {
            event.setCanceled(true);
            livingEntity.setHealth(healthRemain);
            livingEntity.deathTime = 0;
            livingEntity.sendSystemMessage(Component.translatable("etshtinker.message.death_prevent").withStyle(ChatFormatting.AQUA));
            return;
        }
        OnDeathModifierHook.handleDeath(CtiModifierHook.ON_DEATH, context, source, livingEntity);
    }
    @SubscribeEvent
    public static void onStackedItemOnOther(ItemStackedOnOtherEvent event){
        if(SlotStackModifierHook.handleSlotStackOnOther(event.getCarriedItem(),event.getSlot(),event.getClickAction(),event.getPlayer())){
            event.setCanceled(true);
            SlotStackModifierHook.handleSlotStackOnMe(event.getStackedOnItem(),event.getCarriedItem(),event.getSlot(),event.getClickAction(),event.getPlayer(),event.getCarriedSlotAccess());
        } else if (SlotStackModifierHook.handleSlotStackOnMe(event.getStackedOnItem(),event.getCarriedItem(),event.getSlot(),event.getClickAction(),event.getPlayer(),event.getCarriedSlotAccess())){
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void attachCap(AttachCapabilitiesEvent<ItemStack> event){
        var stack = event.getObject();
        if (stack.getItem()== CtiItem.SLIME_CAN.get()){
            LazyOptional<ICurio> curioCap = LazyOptional.of(() -> new ICurio() {
                @Override
                public ItemStack getStack() {
                    return stack;
                }

                @Override
                public void curioTick(SlotContext slotContext) {
                    SlimeCanItem.tick(slotContext, stack);
                }
            });
            event.addCapability(CuriosCapability.ID_ITEM, new ICapabilityProvider() {
                @Override
                public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                    if (cap == CuriosCapability.ITEM) {
                        return curioCap.cast();
                    }
                    return LazyOptional.empty();
                }

                @Override
                public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap) {
                    return getCapability(cap, null);
                }
            });
            event.addListener(curioCap::invalidate);
        }
    }
}
