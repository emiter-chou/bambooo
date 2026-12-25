package ruby.bamboo.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.entity.FishTrapBlockEntity;

public class FishTrapScreen extends AbstractContainerScreen<FishTrapMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/gui/fish_trap.png");

    public FishTrapScreen(FishTrapMenu menu, Inventory playerInventory, Component title) {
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

        int progress = this.menu.getProgress();
        if (progress > 0) {
            int width = (int) ((float) progress / FishTrapBlockEntity.MAX_PROGRESS * 22);
            if (width > 0) {
                graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 76, y + 36, 176.0F, 1.0F, Math.min(width, 22), 15, 256, 256);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        // No labels on fish trap GUI.
    }
}
