package com.example.aura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

/**
 * Client-side particle visuals: wings behind the back and shooting stars.
 * (Sky, moon, stars and fog are done by EnvironmentAttributeProbeMixin.)
 * Nothing here touches the camera, so there is no screen shake.
 */
public final class VisualFx {

	private VisualFx() {
	}

	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		ClientLevel level = mc.level;
		if (p == null || level == null || mc.isPaused() || p.isSpectator()) return;
		RandomSource r = p.getRandom();

		// no wings in first person: otherwise their particles fly across the screen when the camera turns
		if (AuraClient.wings && !mc.options.getCameraType().isFirstPerson()) wings(level, p, r);
		if (AuraClient.stars) shootingStar(level, p, r);
	}

	/** Overall wing size. */
	private static final double WING_SCALE = 0.50;
	private static final int FEATHER_COUNT = 8;

	// scratch values for the current tick (the game ticks on one thread)
	private static double sRx, sRz, sFx, sFz, sY, sFlap;

	/** Wing arm: rises from the shoulder to a pointed tip, up and outwards (u = outwards, v = up). */
	private static double armU(double t) {
		return 1.7 * t;
	}

	private static double armV(double t) {
		return 1.3 * Math.pow(t, 0.85);
	}

	/**
	 * Feathered wing seen from behind: a pointed arm and long feathers that start on the arm and
	 * end on a straight diagonal line (long at the tip, short at the body), plus a shorter second
	 * row of feathers - a classic wing, not a half circle.
	 */
	private static void wings(ClientLevel level, LocalPlayer p, RandomSource r) {
		if (p.tickCount % 2 != 0) return;
		double yaw = Math.toRadians(p.yBodyRot);
		sFx = -Math.sin(yaw);
		sFz = Math.cos(yaw);
		sRx = -Math.cos(yaw);
		sRz = -Math.sin(yaw);
		sY = p.getY() + (p.isCrouching() ? 1.15 : 1.40);
		sFlap = Math.sin(p.tickCount * 0.15) * 0.22;

		for (int side = -1; side <= 1; side += 2) {
			// arm
			for (int i = 0; i <= 10; i++) {
				double t = i / 10.0;
				point(level, p, side, armU(t), armV(t), false);
			}
			// feathers
			for (int k = 0; k < FEATHER_COUNT; k++) {
				double t = (k + 1) / (double) FEATHER_COUNT;
				double bu = armU(t);
				double bv = armV(t);
				// ends lie on a diagonal from the body (low) to the tip (higher), a bit ragged
				double eu = 0.15 + 1.75 * t;
				double ev = -0.80 + 0.95 * t + (k % 2 == 0 ? 0.0 : 0.14);
				// long row
				featherLine(level, p, side, bu, bv, eu, ev, 7);
				// short row (covert feathers)
				featherLine(level, p, side, bu, bv, bu + (eu - bu) * 0.5, bv + (ev - bv) * 0.5, 3);
			}
		}
	}

	private static void featherLine(ClientLevel level, LocalPlayer p, int side,
			double u0, double v0, double u1, double v1, int steps) {
		for (int i = 1; i <= steps; i++) {
			double t = i / (double) steps;
			// last two points of a feather are purple
			point(level, p, side, u0 + (u1 - u0) * t, v0 + (v1 - v0) * t, i >= steps - 1 && steps >= 5);
		}
	}

	private static void point(ClientLevel level, LocalPlayer p, int side, double u, double v, boolean purple) {
		u *= WING_SCALE;
		v *= WING_SCALE * 0.75;
		// flap = rotation of the wing plane around the shoulder
		double cu = u * Math.cos(sFlap) - v * Math.sin(sFlap);
		double cv = u * Math.sin(sFlap) + v * Math.cos(sFlap);
		double back = 0.42 + 0.10 * cu;
		double x = p.getX() + sRx * side * (0.10 + cu) - sFx * back;
		double z = p.getZ() + sRz * side * (0.10 + cu) - sFz * back;
		double y = sY + cv;
		level.addParticle(purple ? ParticleTypes.WITCH : ParticleTypes.SQUID_INK, x, y, z, 0.0, 0.0, 0.0);
	}

	/** Every now and then a bright streak crosses the sky above the player. */
	private static void shootingStar(ClientLevel level, LocalPlayer p, RandomSource r) {
		if (r.nextInt(240) != 0) return;
		double ang = r.nextDouble() * Math.PI * 2.0;
		double d = 12.0 + r.nextDouble() * 10.0;
		double sx = p.getX() + Math.cos(ang) * d;
		double sz = p.getZ() + Math.sin(ang) * d;
		double sy = p.getY() + 18.0 + r.nextDouble() * 8.0;

		double dirAng = ang + Math.PI / 2.0 + (r.nextDouble() - 0.5);
		double dx = Math.cos(dirAng);
		double dz = Math.sin(dirAng);
		double dy = -0.35;

		for (int i = 0; i < 24; i++) {
			double t = i * 0.7;
			level.addParticle(ParticleTypes.END_ROD,
					sx + dx * t, sy + dy * t, sz + dz * t,
					dx * 0.35, dy * 0.35, dz * 0.35);
		}
	}
}
