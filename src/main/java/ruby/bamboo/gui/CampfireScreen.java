package ruby.bamboo.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import ruby.bamboo.BambooMod;

public class CampfireScreen extends AbstractContainerScreen<CampfireMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/gui/campfire.png");

    public CampfireScreen(CampfireMenu menu, Inventory playerInventory, Component title) {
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

        int fuelH = 32 - (int) (32 * (this.menu.getFuelRatio() / 100.0F));
        if (fuelH > 0) {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 10, y + 17, 176.0F, 17.0F, 12, fuelH, 256, 256);
        }

        int cookW = 23 - (int) (23 * (this.menu.getCookRatio() / 100.0F));
        if (cookW > 0) {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x + 90, y + 35, 176.0F, 0.0F, cookW, 16, 256, 256);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.isHovering(11, 9, 11, 49, graphics.mouseX(), graphics.mouseY())) {
            graphics.setTooltipForNextFrame(this.font, Component.literal(this.menu.getFuelRatio() + "%"), graphics.mouseX(), graphics.mouseY());
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        // Original campfire GUI renders no text labels.
    }
}
