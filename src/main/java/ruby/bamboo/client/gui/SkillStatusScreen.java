package ruby.bamboo.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.skill.SkillType;

public class SkillStatusScreen extends Screen {
    public SkillStatusScreen() {
        super(Component.literal("Skill Status"));
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
                .bounds(this.width / 2 - 40, this.height - 32, 80, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int x0 = this.width / 2 - 120;
        int y0 = 24;
        graphics.fill(x0 - 10, y0 - 10, x0 + 250, y0 + SkillType.values().length * 14 + 18, 0xCC1A1A22);
        graphics.text(this.font, this.title, this.width / 2 - 30, y0 - 4, 0xFFD966, true);
        Minecraft mc = Minecraft.getInstance();
        SkillStorage storage = mc.player != null ? mc.player.getData(BambooAttachments.SKILL_DATA.get()) : new SkillStorage();
        int y = y0 + 12;
        for (SkillType t : SkillType.values()) {
            int lvl = storage.getLevel(t);
            int xp = storage.getXp(t);
            int req = Math.max(1, SkillType.requiredFor(lvl));
            graphics.text(this.font, t.getId() + "  Lv." + lvl, x0, y, 0xFFFFFF, false);
            int barX = x0 + 115;
            graphics.fill(barX, y + 1, barX + 120, y + 9, 0xFF333344);
            int fillW = lvl >= SkillType.DEFAULT_MAX_LEVEL ? 120 : (int) (120.0F * Math.min(1.0F, (float) xp / req));
            graphics.fill(barX, y + 1, barX + fillW, y + 9, 0xFF55CC66);
            y += 14;
        }
    }
}
