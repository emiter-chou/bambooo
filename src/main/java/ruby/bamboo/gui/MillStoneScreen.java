package ruby.bamboo.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import ruby.bamboo.BambooMod;

public class MillStoneScreen extends AbstractContainerScreen<MillStoneMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/gui/millstone.png");

    public MillStoneScreen(MillStoneMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
    }

    @Override
    protected void init() {
        this.titleLabelX = 0;
        this.titleLabelY = 0;
        super.init();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        if (this.menu.isGrinding()) {
            int motion = this.menu.getGrindMotion();
            if (motion >= 0 && motion < 4) {
                graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 80, y + 28, 176.0F, 16.0F * motion, 16, 16, 256, 256);
            }
            int progress = Math.max(0, Math.min(3, this.menu.getProgress()));
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 80, y + 46, 192.0F, 6.0F * progress, 16, 6, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        // Original millstone GUI renders no text labels.
    }
}
