package ruby.bamboo.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class FreeCellScreen extends Screen {
    private final Integer[] cells = new Integer[4];
    @SuppressWarnings("unchecked")
    private final List<Integer>[] foundations = new List[4];
    @SuppressWarnings("unchecked")
    private final List<Integer>[] cascades = new List[8];

    // zone: 0=freecell, 1=foundation, 2=cascade
    private int selZone = -1;
    private int selPile = -1;
    private String message = "";

    public FreeCellScreen() {
        super(Component.literal("FreeCell"));
        for (int i = 0; i < 4; i++) foundations[i] = new ArrayList<>();
        for (int i = 0; i < 8; i++) cascades[i] = new ArrayList<>();
        newGame();
    }

    private void newGame() {
        for (int i = 0; i < 4; i++) { cells[i] = null; foundations[i].clear(); }
        for (int i = 0; i < 8; i++) cascades[i].clear();
        List<Integer> deck = CardRenderUtil.shuffledDeck();
        for (int i = 0; i < deck.size(); i++) cascades[i % 8].add(deck.get(i));
        selZone = -1; selPile = -1;
        message = "Move all cards to foundations";
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("New Game"), b -> newGame())
                .bounds(this.width / 2 - 90, this.height - 26, 80, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
                .bounds(this.width / 2 + 10, this.height - 26, 80, 20).build());
    }

    private int baseX() {
        return this.width / 2 - (8 * 34) / 2;
    }

    private int topY() {
        return 24;
    }

    private int casY() {
        return topY() + CardRenderUtil.CARD_H + 14;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int bx = baseX();
        int ty = topY();
        g.fill(bx - 10, 8, bx + 8 * 34 + 6, this.height - 32, 0xCC114433);
        g.text(this.font, "FreeCell  " + message, bx, 12, 0xFFFFFF, true);

        for (int i = 0; i < 4; i++) {
            int x = bx + i * 34;
            if (cells[i] == null) CardRenderUtil.drawEmptySlot(g, x, ty, this.font, "F");
            else CardRenderUtil.drawCardFace(g, this.font, x, ty, cells[i], selZone == 0 && selPile == i);
        }
        for (int i = 0; i < 4; i++) {
            int x = bx + (i + 4) * 34;
            if (foundations[i].isEmpty()) CardRenderUtil.drawEmptySlot(g, x, ty, this.font, "A");
            else CardRenderUtil.drawCardFace(g, this.font, x, ty,
                    foundations[i].get(foundations[i].size() - 1), selZone == 1 && selPile == i);
        }
        int cy0 = casY();
        for (int c = 0; c < 8; c++) {
            int x = bx + c * 34;
            List<Integer> pile = cascades[c];
            if (pile.isEmpty()) CardRenderUtil.drawEmptySlot(g, x, cy0, this.font, "");
            else {
                for (int r = 0; r < pile.size(); r++) {
                    boolean sel = selZone == 2 && selPile == c && r == pile.size() - 1;
                    CardRenderUtil.drawCardFace(g, this.font, x, cy0 + r * 12, pile.get(r), sel);
                }
            }
        }
    }

    private Integer getSelectedCard() {
        if (selZone == 0) return cells[selPile];
        if (selZone == 2 && !cascades[selPile].isEmpty()) return cascades[selPile].get(cascades[selPile].size() - 1);
        return null;
    }

    private void popSelected() {
        if (selZone == 0) cells[selPile] = null;
        else if (selZone == 2) cascades[selPile].remove(cascades[selPile].size() - 1);
        selZone = -1; selPile = -1;
    }

    private boolean canPlaceFoundation(int card, int f) {
        List<Integer> pile = foundations[f];
        if (pile.isEmpty()) return CardRenderUtil.rank(card) == 0;
        int top = pile.get(pile.size() - 1);
        return CardRenderUtil.suit(top) == CardRenderUtil.suit(card)
                && CardRenderUtil.rank(card) == CardRenderUtil.rank(top) + 1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (!event.isLeftMouse()) return false;
        double mx = event.x();
        double my = event.y();
        int bx = baseX();
        int ty = topY();

        // Free cells
        for (int i = 0; i < 4; i++) {
            int x = bx + i * 34;
            if (CardRenderUtil.hit(mx, my, x, ty, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
                Integer sel = getSelectedCard();
                if (cells[i] == null && sel != null) {
                    popSelected();
                    cells[i] = sel;
                } else if (cells[i] != null) {
                    if (selZone == 0 && selPile == i) { selZone = -1; selPile = -1; }
                    else { selZone = 0; selPile = i; }
                }
                return true;
            }
        }

        // Foundations
        for (int f = 0; f < 4; f++) {
            int x = bx + (f + 4) * 34;
            if (CardRenderUtil.hit(mx, my, x, ty, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
                Integer sel = getSelectedCard();
                if (sel != null && canPlaceFoundation(sel, f)) {
                    popSelected();
                    foundations[f].add(sel);
                    int total = 0;
                    for (List<Integer> p : foundations) total += p.size();
                    if (total == 52) message = "YOU WIN!";
                }
                return true;
            }
        }

        // Cascades
        int cy0 = casY();
        for (int c = 0; c < 8; c++) {
            int x = bx + c * 34;
            List<Integer> pile = cascades[c];
            int yTop = pile.isEmpty() ? cy0 : cy0 + (pile.size() - 1) * 12;
            if (CardRenderUtil.hit(mx, my, x, yTop, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
                Integer sel = getSelectedCard();
                if (sel != null && !(selZone == 2 && selPile == c)) {
                    if (pile.isEmpty() || (CardRenderUtil.isRed(sel) != CardRenderUtil.isRed(pile.get(pile.size() - 1))
                            && CardRenderUtil.rank(sel) == CardRenderUtil.rank(pile.get(pile.size() - 1)) - 1)) {
                        popSelected();
                        pile.add(sel);
                        return true;
                    }
                }
                if (!pile.isEmpty()) {
                    if (doubleClick) {
                        int card = pile.get(pile.size() - 1);
                        for (int f = 0; f < 4; f++) {
                            if (canPlaceFoundation(card, f)) {
                                pile.remove(pile.size() - 1);
                                foundations[f].add(card);
                                selZone = -1; selPile = -1;
                                return true;
                            }
                        }
                    }
                    if (selZone == 2 && selPile == c) { selZone = -1; selPile = -1; }
                    else { selZone = 2; selPile = c; }
                }
                return true;
            }
        }
        selZone = -1; selPile = -1;
        return false;
    }
}
