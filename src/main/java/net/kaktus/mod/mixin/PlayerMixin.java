package net.kaktus.mod.mixin;

import net.kaktus.mod.NameChanger;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void kaktus$name(CallbackInfoReturnable<Component> cir) {
        if ((Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(NameChanger.replace(cir.getReturnValue()));
        }
    }
}
