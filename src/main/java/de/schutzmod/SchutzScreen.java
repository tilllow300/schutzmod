package de.schutzmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SchutzScreen extends Screen {
	private static final int PANEL_W = 320;
	private int panelX, panelY, panelH, labelY;

	public SchutzScreen() {
		super(Text.literal("Schutz-Menü"));
	}

	private static Text onOff(String name, boolean on) {
		return Text.literal(name + ": ")
				.append(Text.literal(on ? "AN" : "AUS").formatted(on ? Formatting.GREEN : Formatting.RED));
	}

	@Override
	protected void init() {
		Protectable[] items = Protectable.values();
		int rows = (items.length + 1) / 2;
		panelH = 28 + 3 * 24 + 16 + rows * 22 + 30;
		panelX = width / 2 - PANEL_W / 2;
		panelY = Math.max(4, (height - panelH) / 2);

		int x = panelX + 10;
		int w = PANEL_W - 20;
		int y = panelY + 28;

		addDrawableChild(ButtonWidget.builder(onOff("Schutz", SchutzConfig.enabled), b -> {
			SchutzConfig.enabled = !SchutzConfig.enabled;
			SchutzConfig.save();
			b.setMessage(onOff("Schutz", SchutzConfig.enabled));
		}).dimensions(x, y, w, 20).build());
		y += 24;

		addDrawableChild(ButtonWidget.builder(onOff("Schloss anzeigen", SchutzConfig.showLock), b -> {
			SchutzConfig.showLock = !SchutzConfig.showLock;
			SchutzConfig.tempUnlocked.clear();
			SchutzConfig.save();
			b.setMessage(onOff("Schloss anzeigen", SchutzConfig.showLock));
		}).dimensions(x, y, w, 20).build());
		y += 24;

		addDrawableChild(ButtonWidget.builder(Text.literal("Design: " + Theme.current().label), b -> {
			Theme n = Theme.current().next();
			SchutzConfig.theme = n.name();
			SchutzConfig.save();
			b.setMessage(Text.literal("Design: " + n.label));
		}).dimensions(x, y, w, 20).build());
		y += 24;

		labelY = y + 4;
		y += 16;

		int colW = (w - 6) / 2;
		for (int i = 0; i < items.length; i++) {
			Protectable p = items[i];
			int bx = x + (i % 2) * (colW + 6);
			int by = y + (i / 2) * 22;
			addDrawableChild(ButtonWidget.builder(onOff(p.label, SchutzConfig.isSelected(p)), b -> {
				SchutzConfig.toggleSelected(p);
				b.setMessage(onOff(p.label, SchutzConfig.isSelected(p)));
			}).dimensions(bx, by, colW, 20).build());
		}
		y += rows * 22 + 4;

		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
				.dimensions(x, y, w, 20).build());
	}

	@Override
	public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
		Theme theme = Theme.current();
		theme.draw(c, width, height);
		// Panel
		c.fill(panelX - 2, panelY - 2, panelX + PANEL_W + 2, panelY + panelH + 2, theme.accent | 0xFF000000);
		c.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, 0xDD0A0A12);
	}

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		super.render(c, mouseX, mouseY, delta);
		Theme theme = Theme.current();
		Text title = Text.literal("SCHUTZ-MENÜ").formatted(Formatting.BOLD);
		c.drawTextWithShadow(textRenderer, title, width / 2 - textRenderer.getWidth(title) / 2, panelY + 10,
				theme.accent | 0xFF000000);
		Text label = Text.literal("Geschützte Items (nicht droppbar)");
		c.drawTextWithShadow(textRenderer, label, width / 2 - textRenderer.getWidth(label) / 2, labelY, 0xFFCCCCCC);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
