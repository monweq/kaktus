package net.kaktus.mod.mixin;

import net.kaktus.mod.SkinChanger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void kaktus$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        if (SkinChanger.override != null && (Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(SkinChanger.override);
        }
    }
}
