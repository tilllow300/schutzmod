package de.schutzmod;

import de.schutzmod.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;

public class LockOverlay {
	private static final int OUTLINE = 0xFF000000;
	private static final int RED = 0xFFE03030;
	private static final int GREEN = 0xFF30D050;

	public static void render(HandledScreen<?> screen, DrawContext ctx) {
		HandledScreenAccessor acc = (HandledScreenAccessor) screen;
		for (Slot slot : screen.getScreenHandler().slots) {
			Protectable p = SchutzConfig.lockIconFor(slot.getStack());
			if (p == null) continue;
			boolean open = SchutzConfig.tempUnlocked.contains(p);
			drawLock(ctx, acc.schutz$getX() + slot.x + 10, acc.schutz$getY() + slot.y, open);
		}
	}

	private static void drawLock(DrawContext c, int x, int y, boolean open) {
		int col = open ? GREEN : RED;
		// Umriss
		c.fill(x - 1, y - 1, x + 7, y + 8, OUTLINE);
		// Buegel
		c.fill(x + 1, y, x + 5, y + 1, col);
		c.fill(x + 1, y, x + 2, y + 3, col);
		if (!open) c.fill(x + 4, y, x + 5, y + 3, col);
		// Koerper
		c.fill(x, y + 3, x + 6, y + 7, col);
		c.fill(x + 2, y + 4, x + 4, y + 6, 0xFF202020);
	}

	/** Liegt die Maus auf dem Schloss dieses Slots? */
	public static boolean hitIcon(HandledScreenAccessor acc, Slot slot) {
		MinecraftClient mc = MinecraftClient.getInstance();
		double mx = mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth();
		double my = mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight();
		int ix = acc.schutz$getX() + slot.x + 10;
		int iy = acc.schutz$getY() + slot.y;
		return mx >= ix - 1 && mx <= ix + 7 && my >= iy - 1 && my <= iy + 8;
	}
}
