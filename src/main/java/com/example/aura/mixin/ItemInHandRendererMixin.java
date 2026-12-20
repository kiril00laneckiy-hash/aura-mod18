package com.example.aura.mixin;

import com.example.aura.AuraClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * First-person looks: sword smaller, lower, tilted, with a straight forward poke instead of the vanilla swing; raised shield lower.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

	/** Lift of the sword (blocks). */
	private static final float AURA_LIFT = 0.14f;
	/** The sword sits a bit forward (blocks). */
	private static final float AURA_FORWARD = 0.12f;
	/** How far the blade turns forward on a hit (degrees); the handle does not move. */
	private static final float AURA_POKE = 22.0f;
	/** Size of the sword in hand. */
	private static final float AURA_SCALE = 0.72f;
	/** Roll of the sword (degrees). 90 = lying flat, horizontal. */
	private static final float AURA_TILT = 90.0f;
	/** Lean of the blade forward/back (degrees). */
	private static final float AURA_LEAN = 0.0f;
	/** How far a raised shield moves down (blocks). */
	private static final float AURA_SHIELD_DROP = 0.45f;

	@Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"), cancellable = true, require = 0)
	private void aura$horizontalSwing(PoseStack poseStack, HumanoidArm arm, float swingProgress, CallbackInfo ci) {
		if (!AuraClient.swordTweak) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		if (arm != mc.player.getMainArm()) return;
		if (!mc.player.getMainHandItem().is(ItemTags.SWORDS)) return;

		int side = arm == HumanoidArm.RIGHT ? 1 : -1;
		float s = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI); // 0 -> 1 -> 0 during the swing

		// vanilla moves the whole hand forward/down on a swing (translate in renderArmWithItem,
		// outside this method). Undo exactly that movement, so only our poke remains.
		float root = Mth.sqrt(swingProgress);
		float vx = -0.4f * Mth.sin(root * (float) Math.PI);
		float vy = 0.2f * Mth.sin(root * (float) Math.PI * 2.0f);
		float vz = -0.2f * Mth.sin(swingProgress * (float) Math.PI);
		poseStack.translate(-side * vx, -vy, -vz);

		// higher and a bit forward; on a hit the sword goes straight forward a few pixels and back
		poseStack.translate(0.0f, AURA_LIFT, -AURA_FORWARD);
		poseStack.scale(AURA_SCALE, AURA_SCALE, AURA_SCALE);
		// the handle stays in place; the blade turns forward around the hand, so only the blade moves
		poseStack.mulPose(Axis.YP.rotationDegrees(-side * s * AURA_POKE));
		// lie horizontally
		poseStack.mulPose(Axis.ZP.rotationDegrees(side * AURA_TILT));
		poseStack.mulPose(Axis.XP.rotationDegrees(AURA_LEAN));

		ci.cancel();
	}

	/**
	 * Vanilla lowers the weapon after every swing (the "equip height" follows the attack cooldown),
	 * which looks like the sword going down. With the sword tweak the sword stays in place.
	 */
	@Inject(method = "applyItemArmTransform", at = @At("HEAD"), cancellable = true, require = 0)
	private void aura$noSwordDip(PoseStack poseStack, HumanoidArm arm, float equipProgress, CallbackInfo ci) {
		if (!AuraClient.swordTweak) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		if (arm != mc.player.getMainArm()) return;
		if (!mc.player.getMainHandItem().is(ItemTags.SWORDS)) return;
		int side = arm == HumanoidArm.RIGHT ? 1 : -1;
		poseStack.translate(side * 0.56f, -0.52f, -0.72f);
		ci.cancel();
	}

	@Inject(method = "applyItemArmTransform", at = @At("HEAD"), require = 0)
	private void aura$lowerShield(PoseStack poseStack, HumanoidArm arm, float equipProgress, CallbackInfo ci) {
		if (!AuraClient.handsTweak) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		if (!mc.player.isUsingItem() || !mc.player.getUseItem().is(Items.SHIELD)) return;
		HumanoidArm shieldArm = mc.player.getUsedItemHand() == InteractionHand.MAIN_HAND
				? mc.player.getMainArm()
				: mc.player.getMainArm().getOpposite();
		if (arm != shieldArm) return;
		poseStack.translate(0.0f, -AURA_SHIELD_DROP, 0.0f);
	}
}
