package com.hoshino.cti.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quek.undergarden.client.UndergardenClient;

@Mixin(value = UndergardenClient.class, remap = false)
public class UnderGardenClientMixin {
    /**
     * 致毒效果的专用生命值覆盖层会按当前生命值和伤害吸收量绘制心形图标，
     * 这两个数值异常时会绘制大量图标并卡死客户端。这里直接禁止该覆盖层绘制。
     */
    @Inject(method = "renderVirulenceHearts", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cti$disableVirulenceHeartRendering(int width, int height, PoseStack poseStack,
                                                            ForgeGui gui, Player player, CallbackInfo ci) {
        ci.cancel();
    }
}
