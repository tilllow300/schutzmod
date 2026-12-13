package de.schutzmod;

import net.minecraft.client.gui.DrawContext;

public enum Theme {
	GALAXY("Galaxy", 0xFF0B0620, 0xFF2A1250, 0xFFB388FF),
	SONNE("Sonne", 0xFFFF9A3C, 0xFFFFE27A, 0xFFFFFFFF),
	NETHER("Nether", 0xFF2B0505, 0xFFB02A0A, 0xFFFF7A2A),
	OZEAN("Ozean", 0xFF03284A, 0xFF0A7FA8, 0xFF7FE8FF),
	NEON("Neon", 0xFF0A0A14, 0xFF1A0833, 0xFF00F0FF),
	EIS("Eis", 0xFF6FB5E8, 0xFFEAF8FF, 0xFF2A6FA8);

	public final String label;
	public final int top, bottom, accent;

	Theme(String label, int top, int bottom, int accent) {
		this.label = label;
		this.top = top;
		this.bottom = bottom;
		this.accent = accent;
	}

	public static Theme current() {
		try {
			return valueOf(SchutzConfig.theme);
		} catch (Exception e) {
			return GALAXY;
		}
	}

	public Theme next() {
		Theme[] all = values();
		return all[(ordinal() + 1) % all.length];
	}

	private static float frac(double v) {
		return (float) (v - Math.floor(v));
	}

	private static void circle(DrawContext c, int cx, int cy, int r, int argb) {
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
			c.fill(cx - half, cy + dy, cx + half, cy + dy + 1, argb);
		}
	}

	private static int alpha(int a, int rgb) {
		return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF);
	}

	public void draw(DrawContext c, int w, int h) {
		double t = System.currentTimeMillis() / 1000.0;
		c.fillGradient(0, 0, w, h, top, bottom);

		switch (this) {
			case GALAXY -> {
				circle(c, (int) (w * 0.25), (int) (h * 0.3), (int) (h * 0.28), 0x187B2FFF);
				circle(c, (int) (w * 0.75), (int) (h * 0.7), (int) (h * 0.33), 0x142F6BFF);
				circle(c, (int) (w * 0.5), (int) (h * 0.5), (int) (h * 0.18), 0x18FF5CC8);
				for (int i = 0; i < 90; i++) {
					int x = (int) (frac(i * 0.61803) * w);
					int y = (int) (frac(i * 0.41421 + 0.3) * h);
					int a = (int) (110 + 145 * Math.abs(Math.sin(t * 1.5 + i)));
					int s = (i % 7 == 0) ? 2 : 1;
					c.fill(x, y, x + s, y + s, alpha(a, 0xFFFFFF));
				}
			}
			case SONNE -> {
				int sx = (int) (w * 0.78), sy = (int) (h * 0.25);
				for (int k = 5; k >= 1; k--) {
					circle(c, sx, sy, 34 + k * 16 + (int) (4 * Math.sin(t * 2)), alpha(22, 0xFFF3A0));
				}
				circle(c, sx, sy, 34, 0xFFFFF4B0);
				circle(c, sx, sy, 28, 0xFFFFFFFF);
				for (int i = 0; i < 40; i++) {
					double cyc = frac(i * 0.37 + t * 0.03 * (1 + i % 3));
					int x = (int) (frac(i * 0.61803) * w);
					int y = (int) (h - cyc * h);
					c.fill(x, y, x + 2, y + 2, alpha((int) (200 * (1 - cyc)), 0xFFFFFF));
				}
			}
			case NETHER -> {
				for (int i = 0; i < 80; i++) {
					double cyc = frac(i * 0.37 + t * 0.05 * (1 + i % 4));
					int x = (int) (frac(i * 0.61803) * w + Math.sin(t + i) * 6);
					int y = (int) (h - cyc * h);
					int s = 1 + (i % 3 == 0 ? 1 : 0);
					c.fill(x, y, x + s, y + s, alpha((int) (255 * (1 - cyc)), i % 2 == 0 ? 0xFFB030 : 0xFF5010));
				}
			}
			case OZEAN -> {
				for (int i = 0; i < 50; i++) {
					double cyc = frac(i * 0.29 + t * 0.04 * (1 + i % 3));
					int x = (int) (frac(i * 0.61803) * w + Math.sin(t * 1.3 + i) * 8);
					int y = (int) (h - cyc * h);
					int r = 2 + (i % 4);
					circle(c, x, y, r, alpha(70, 0xCFF6FF));
					circle(c, x, y, Math.max(1, r - 1), alpha(40, 0x1F8FBF));
				}
			}
			case NEON -> {
				int gridCol = alpha(55, 0x00F0FF);
				for (int x = 0; x < w; x += 24) c.fill(x, 0, x + 1, h, gridCol);
				int off = (int) ((t * 20) % 24);
				for (int y = -24 + off; y < h; y += 24) c.fill(0, y, w, y + 1, alpha(55, 0xFF00D0));
				int sweep = (int) ((t * 90) % (w + 200)) - 100;
				c.fillGradient(sweep, 0, sweep + 60, h, 0x0000F0FF, alpha(40, 0x00F0FF));
			}
			case EIS -> {
				for (int i = 0; i < 70; i++) {
					double cyc = frac(i * 0.33 + t * 0.03 * (1 + i % 3));
					int x = (int) (frac(i * 0.61803) * w + Math.sin(t + i) * 10);
					int y = (int) (cyc * h);
					int s = 1 + (i % 3 == 0 ? 1 : 0);
					c.fill(x, y, x + s, y + s, 0xFFFFFFFF);
				}
			}
		}
	}
}
