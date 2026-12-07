package wynntitles.mc.screen.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws an element's background, such as a sprite stretched over its bounds. */
@FunctionalInterface
public interface Painter {
	void paint(GuiGraphicsExtractor graphics, Element element);
}
