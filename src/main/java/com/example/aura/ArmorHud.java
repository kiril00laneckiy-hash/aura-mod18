package com.example.aura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Armor durability (icon + percent) to the right of the hotbar. */
public final class ArmorHud {

	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private ArmorHud() {
	}

	public static void render(GuiGraphics g) {
		if (!AuraClient.armorHud) return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || p.isSpectator()) return;

		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		int x = w / 2 + 122;
		// bottom piece (boots) at hotbar level, the rest stacked above it
		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack stack = p.getItemBySlot(SLOTS[i]);
			if (stack.isEmpty()) continue;
			int y = h - 22 + (i - 3) * 17;
			g.renderItem(stack, x, y);
			if (stack.isDamageableItem()) {
				int max = stack.getMaxDamage();
				int left = max - stack.getDamageValue();
				int percent = Math.max(0, Math.min(100, Math.round(left * 100.0f / max)));
				int color = 0xFF000000 | stack.getBarColor();
				g.drawString(mc.font, percent + "%", x + 19, y + 4, color);
			}
		}
	}
}
