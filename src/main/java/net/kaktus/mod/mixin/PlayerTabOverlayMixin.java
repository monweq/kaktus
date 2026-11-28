package net.kaktus.mod.mixin;

import net.kaktus.mod.NameChanger;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void kaktus$name(CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(NameChanger.replace(cir.getReturnValue()));
    }
}
