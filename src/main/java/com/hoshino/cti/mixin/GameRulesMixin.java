package com.hoshino.cti.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * 将 gamerule keepInventory 的默认值由 false 改为 true。
 * <p>
 * 原版静态初始化为:
 * {@code RULE_KEEPINVENTORY = register("keepInventory", PLAYER, BooleanValue.create(false))}
 * <p>
 * 这里通过 slice 将注入范围限定在 "keepInventory" 与 "doMobSpawning" 两个常量之间,
 * 即只修改 keepInventory 对应的那一次 {@code create(Z)} 调用参数, 不影响其他规则。
 * <p>
 * 注意: 只影响新生成的世界; 旧世界的 level.dat 已显式保存了该规则值, 不会被覆盖。
 */
@Mixin(GameRules.class)
public abstract class GameRulesMixin {

    @ModifyArg(
            method = "<clinit>",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=keepInventory"),
                    to = @At(value = "CONSTANT", args = "stringValue=doMobSpawning")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/GameRules$BooleanValue;create(Z)Lnet/minecraft/world/level/GameRules$Type;"
            )
    )
    private static boolean cti$keepInventoryDefaultTrue(boolean defaultValue) {
        return true;
    }
}
