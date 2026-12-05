package com.hoshino.cti.mixin.L2;

import com.aetherteam.aether.entity.monster.Swet;
import com.aetherteam.aether.entity.monster.dungeon.Sentry;
import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.register.TinkerCuriosModifier;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.content.item.wand.TraitAdderWand;
import dev.xkmc.l2hostility.content.traits.base.MobTrait;
import dev.xkmc.l2hostility.content.traits.highlevel.GrowthTrait;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.world.entity.ArmoredSlimeEntity;

@Mixin(value = GrowthTrait.class,remap = false)
public abstract class GrowTraitMixin extends MobTrait {
    public GrowTraitMixin(ChatFormatting format) {
        super(format);
    }
    /**
     * @author firefly
     * @reason 不让史维特带这个词条
     */
    @Overwrite
    public boolean allow(@NotNull LivingEntity le, int difficulty, int maxModLv) {
        return le instanceof Slime && super.allow(le, difficulty, maxModLv)&&!(le instanceof Swet)&&!(le instanceof ArmoredSlimeEntity)&&!(le instanceof Sentry);
    }
    @Inject(method = "tick",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Slime;m_7839_(IZ)V"), cancellable = true)
    private void setSize(LivingEntity mob, int level, CallbackInfo ci){
        if(mob instanceof Slime slime){
            if(slime.getTarget() instanceof Player player){
                if(GetModifierLevel.curioHasModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId())){
                    ci.cancel();
                    return;
                }
                var slimes=slime.level.getEntitiesOfClass(Slime.class,new AABB(slime.getOnPos()).inflate(8));
                if(slimes.size()>6){
                    ci.cancel();
                    return;
                }
            }
            MobTraitCap cap = MobTraitCap.HOLDER.get(slime);
            int iterationCount = slime.getPersistentData().getInt("cti:iteration");
            if (iterationCount > 2) {
                // 本方法运行在 MobTraitCap.tick 对 traits(LinkedHashMap) 的 forEach 中，
                // 此处直接 remove 会在遍历结束时抛 ConcurrentModificationException 导致服务端崩溃；
                // L2 自带的 removeTrait 在遍历期间只会把等级置 0 且不同步，因此推迟到本 tick 结束后再移除并同步。
                if (slime.level instanceof ServerLevel serverLevel && cap.hasTrait(this)) {
                    MobTrait trait = this;
                    MinecraftServer server = serverLevel.getServer();
                    server.tell(new TickTask(server.getTickCount(), () -> {
                        if (!slime.isRemoved() && cap.hasTrait(trait)) {
                            cap.removeTrait(trait);
                            cap.syncToClient(slime);
                        }
                    }));
                }
                ci.cancel();
                return;
            }
            var size = slime.getSize();
            slime.setSize(Math.max(size, level + 2), true);
            ci.cancel();
        }
    }
}
