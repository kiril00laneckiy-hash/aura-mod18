package com.example.aura.mixin;

import com.example.aura.AuraClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Big hitbox: other players are 5x wider for the crosshair (client side only).
 * Player width 0.6 -> 3.0, so every side grows by 1.2 blocks.
 */
@Mixin(Entity.class)
public abstract class EntityPickMixin {

	@Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true, require = 0)
	private void aura$bigHitbox(CallbackInfoReturnable<Float> cir) {
		if (!AuraClient.bigHitbox) return;
		Entity self = (Entity) (Object) this;
		if (self instanceof AbstractClientPlayer && self != Minecraft.getInstance().player) {
			cir.setReturnValue(AuraClient.hitboxMargin);
		}
	}
}
