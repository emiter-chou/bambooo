package ruby.bamboo.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import ruby.bamboo.network.WishRequestPayload;

public class WishScreen extends Screen {
    private EditBox input;

    public WishScreen() {
        super(Component.literal("Bamboo Wish"));
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.input = new EditBox(this.font, cx - 100, cy - 12, 200, 20, Component.literal("Wish"));
        this.input.setMaxLength(64);
        this.addRenderableWidget(this.input);
        this.addRenderableWidget(Button.builder(Component.literal("Make Wish"), btn -> {
            ClientPacketDistributor.sendToServer(new WishRequestPayload(this.input.getValue()));
            this.onClose();
        }).bounds(cx - 50, cy + 16, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.text(this.font, this.title, this.width / 2 - 30, this.height / 2 - 32, 0xFFFFFF, true);
    }
}
