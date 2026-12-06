package com.automace.mixin;

import com.automace.AutoMaceClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void automace$onDoAttack(CallbackInfoReturnable<Boolean> cir) {
        AutoMaceClient.getSwapManager().onBeforeAttack((MinecraftClient) (Object) this);
    }
}
