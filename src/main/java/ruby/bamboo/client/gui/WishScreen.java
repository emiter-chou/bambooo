package ruby.bamboo.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.Nullable;
import ruby.bamboo.core.wish.WishMenu;
import ruby.bamboo.network.WishChoicePacket;
import ruby.bamboo.network.WishRequestPacket;
import ruby.bamboo.util.Regs;

import java.util.List;

/**
 * 許願畫面：先選分類，再選願望，最後按「許願」確認。想自由輸入的人走「自己寫」。
 * 選取與確認分成兩步，避免按錯就用掉難得的機會。
 */
public class WishScreen extends Screen {

    private static final int TILE_W = 72;
    private static final int TILE_H = 44;
    private static final int GAP = 4;
    private static final int GRID_TOP = 36;
    private static final int FOOTER = 50;
    private static final int GOLD = 0xFFFFD84A;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int HINT = 0xFFD8D8D8;

    @Nullable
    private WishMenu.Category category;
    @Nullable
    private WishMenu.Choice selected;
    private boolean writing;
    private int page;
    private int pages = 1;
    private String typed = "";

    @Nullable
    private EditBox editBox;
    @Nullable
    private Button wishButton;

    /** 上一個旅行地點找不到，請玩家重選。 */
    private boolean retry;

    public WishScreen() {
        this(false);
    }

    public WishScreen(boolean retry) {
        super(Component.translatable("bamboomod.wish.title"));
        this.retry = retry;
    }

    @Override
    protected void init() {
        this.editBox = null;
        this.wishButton = null;
        if (this.writing) {
            this.initWriting();
        } else if (this.category != null) {
            this.initChoices(this.category);
        } else {
            this.initHome();
        }
    }

    private void initHome() {
        List<WishMenu.Category> all = WishMenu.CATEGORIES;
        int columns = 4;
        int rows = (all.size() + columns) / columns;
        int left = (this.width - columns * (TILE_W + GAP) + GAP) / 2;
        int top = Math.max(GRID_TOP, (this.height - rows * (TILE_H + GAP)) / 2);
        for (int i = 0; i <= all.size(); i++) {
            int x = left + i % columns * (TILE_W + GAP);
            int y = top + i / columns * (TILE_H + GAP);
            if (i == all.size()) {
                this.addRenderableWidget(new Tile(x, y, new ItemStack(Items.WRITABLE_BOOK),
                        Component.translatable("bamboomod.wish.menu.category.write"), null, b -> this.open(null, true)));
            } else {
                WishMenu.Category c = all.get(i);
                this.addRenderableWidget(new Tile(x, y, icon(c.icon()), c.label(), null, b -> this.open(c, false)));
            }
        }
    }

    private void initChoices(WishMenu.Category current) {
        List<WishMenu.Choice> choices = current.choices();
        int columns = Math.clamp((this.width - 16 + GAP) / (TILE_W + GAP), 1, 7);
        int rows = Math.max(1, (this.height - FOOTER - GRID_TOP + GAP) / (TILE_H + GAP));
        int perPage = columns * rows;
        this.pages = (choices.size() + perPage - 1) / perPage;
        this.page = Math.clamp(this.page, 0, this.pages - 1);
        int from = this.page * perPage;
        int shown = Math.min(perPage, choices.size() - from);
        // 每頁的左緣一致，翻頁時格子不會跳動；只有一列時置中
        int usedColumns = Math.min(columns, choices.size());
        int left = (this.width - usedColumns * (TILE_W + GAP) + GAP) / 2;
        for (int i = 0; i < shown; i++) {
            WishMenu.Choice choice = choices.get(from + i);
            this.addRenderableWidget(new Tile(left + i % columns * (TILE_W + GAP), GRID_TOP + i / columns * (TILE_H + GAP),
                    icon(choice.icon()), choice.label(), choice, b -> this.select(choice)));
        }
        if (this.pages > 1) {
            int y = this.height - 26;
            Button previous = this.addRenderableWidget(Button.builder(Component.literal("◀"), b -> this.turn(-1))
                    .bounds(this.width - 76, y, 20, 20).build());
            Button next = this.addRenderableWidget(Button.builder(Component.literal("▶"), b -> this.turn(1))
                    .bounds(this.width - 28, y, 20, 20).build());
            previous.active = this.page > 0;
            next.active = this.page < this.pages - 1;
        }
        this.addFooter();
        this.wishButton.active = this.selected != null;
    }

    private void initWriting() {
        this.editBox = new EditBox(this.font, this.width / 2 - 120, this.height / 2 - 30, 240, 20, this.title);
        this.editBox.setMaxLength(30);
        this.editBox.setValue(this.typed);
        this.editBox.setResponder(text -> {
            this.typed = text;
            if (this.wishButton != null) {
                this.wishButton.active = !text.isBlank();
            }
        });
        this.addRenderableWidget(this.editBox);
        this.setInitialFocus(this.editBox);
        this.addFooter();
        this.wishButton.active = !this.typed.isBlank();
    }

    private void addFooter() {
        int y = this.height - 26;
        this.addRenderableWidget(Button.builder(Component.translatable("bamboomod.wish.menu.back"), b -> this.open(null, false))
                .bounds(8, y, 60, 20).build());
        this.wishButton = this.addRenderableWidget(Button.builder(Component.translatable("bamboomod.wish.button"), b -> this.sendWish())
                .bounds(this.width / 2 - 50, y, 100, 20).build());
    }

    private void open(@Nullable WishMenu.Category next, boolean write) {
        this.category = next;
        this.writing = write;
        this.retry = false;
        this.selected = null;
        this.page = 0;
        this.rebuildWidgets();
    }

    private void select(WishMenu.Choice choice) {
        this.selected = choice;
        if (this.wishButton != null) {
            this.wishButton.active = true;
        }
    }

    private void turn(int direction) {
        this.page += direction;
        this.selected = null;
        this.rebuildWidgets();
    }

    private void sendWish() {
        if (this.writing) {
            String wish = this.typed.replaceAll("\\p{Cntrl}", "").trim();
            if (wish.isEmpty()) {
                return;
            }
            ClientPacketDistributor.sendToServer(new WishRequestPacket(wish));
        } else if (this.selected != null) {
            ClientPacketDistributor.sendToServer(new WishChoicePacket(this.selected.key()));
        } else {
            return;
        }
        this.onClose();
    }

    private static ItemStack icon(String id) {
        Item item = Regs.get(BuiltInRegistries.ITEM, Identifier.parse(id));
        return new ItemStack(item == null ? Items.PAPER : item);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        int cx = this.width / 2;
        gfx.centeredText(this.font, this.title.copy().withStyle(ChatFormatting.GOLD), cx, 8, WHITE);
        if (this.writing) {
            gfx.centeredText(this.font, Component.translatable("bamboomod.wish.menu.hint.write"), cx, 21, HINT);
            int y = this.height / 2;
            for (int i = 1; i <= 3; i++) {
                gfx.centeredText(this.font, Component.translatable("bamboomod.wish.menu.example." + i), cx, y + i * 12, HINT);
            }
        } else if (this.category == null) {
            gfx.centeredText(this.font, Component.translatable(this.retry ? "bamboomod.wish.menu.hint.retry" : "bamboomod.wish.menu.hint.home"),
                    cx, 21, this.retry ? GOLD : HINT);
        } else {
            gfx.centeredText(this.font, this.category.label(), cx, 21, WHITE);
            Component line = this.selected == null
                    ? Component.translatable("bamboomod.wish.menu.hint.choose")
                    : Component.translatable("bamboomod.wish.menu.selected", this.selected.sentence());
            gfx.centeredText(this.font, line, cx, this.height - 40, this.selected == null ? HINT : GOLD);
            if (this.pages > 1) {
                gfx.centeredText(this.font, (this.page + 1) + "/" + this.pages, this.width - 42, this.height - 20, WHITE);
            }
        }
        super.extractRenderState(gfx);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (this.writing && (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER)
                && this.getFocused() == this.editBox) {
            this.sendWish();
            return true;
        }
        // Esc 先回上一層，避免誤按就失去這次機會
        if (key == InputConstants.KEY_ESCAPE && (this.writing || this.category != null)) {
            this.open(null, false);
            return true;
        }
        return super.keyPressed(event);
    }

    /** 上圖下字的大按鈕。 */
    private final class Tile extends Button {
        private final ItemStack icon;
        @Nullable
        private final WishMenu.Choice choice;

        private Tile(int x, int y, ItemStack icon, Component label, @Nullable WishMenu.Choice choice, OnPress onPress) {
            super(x, y, TILE_W, TILE_H, label, onPress, DEFAULT_NARRATION);
            this.icon = icon;
            this.choice = choice;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor gfx) {
            this.extractDefaultSprite(gfx);
            gfx.pose().pushMatrix();
            gfx.pose().translate(this.getX() + (this.getWidth() - 24) / 2.0F, this.getY() + 4);
            gfx.pose().scale(1.5F, 1.5F);
            gfx.item(this.icon, 0, 0);
            gfx.pose().popMatrix();
            gfx.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE).acceptScrollingWithDefaultCenter(
                    this.getMessage(), this.getX() + 3, this.getX() + this.getWidth() - 3, this.getY() + 29, this.getY() + this.getHeight() - 2);
            if (this.choice != null && this.choice == WishScreen.this.selected) {
                gfx.outline(this.getX() - 1, this.getY() - 1, this.getWidth() + 2, this.getHeight() + 2, GOLD);
                gfx.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), GOLD);
            }
        }
    }
}
