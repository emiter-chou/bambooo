package ruby.bamboo.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class SolitaireScreen extends Screen {
    private final List<Integer> stock = new ArrayList<>();
    private final List<Integer> waste = new ArrayList<>();
    @SuppressWarnings("unchecked")
    private final List<Integer>[] foundations = new List[4];
    @SuppressWarnings("unchecked")
    private final List<Integer>[] tableau = new List[7];
    private final int[] faceUpStart = new int[7];

    // Selection: zone 0=waste, 1=foundation, 2=tableau
    private int selZone = -1;
    private int selPile = -1;
    private int selIndex = -1;
    private String message = "";

    public SolitaireScreen() {
        super(Component.literal("Solitaire"));
        for (int i = 0; i < 4; i++) foundations[i] = new ArrayList<>();
        for (int i = 0; i < 7; i++) tableau[i] = new ArrayList<>();
        newGame();
    }

    private void newGame() {
        stock.clear();
        waste.clear();
        for (int i = 0; i < 4; i++) foundations[i].clear();
        for (int i = 0; i < 7; i++) tableau[i].clear();
        List<Integer> deck = CardRenderUtil.shuffledDeck();
        int idx = 0;
        for (int col = 0; col < 7; col++) {
            for (int row = 0; row <= col; row++) {
                tableau[col].add(deck.get(idx++));
            }
            faceUpStart[col] = col;
        }
        while (idx < deck.size()) stock.add(deck.get(idx++));
        clearSelection();
        message = "Click Stock or move cards";
    }

    private void clearSelection() {
        selZone = -1;
        selPile = -1;
        selIndex = -1;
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
        return this.width / 2 - (7 * 36) / 2;
    }

    private int topY() {
        return 24;
    }

    private int tabY() {
        return topY() + CardRenderUtil.CARD_H + 14;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int bx = baseX();
        int ty = topY();
        g.fill(bx - 12, 8, bx + 7 * 36 + 6, this.height - 32, 0xCC115522);
        g.text(this.font, "Solitaire  " + message, bx, 12, 0xFFFFFF, true);

        // Stock & Waste
        if (stock.isEmpty()) {
            CardRenderUtil.drawEmptySlot(g, bx, ty, this.font, "R");
        } else {
            CardRenderUtil.drawCardBack(g, bx, ty);
        }
        if (waste.isEmpty()) {
            CardRenderUtil.drawEmptySlot(g, bx + 36, ty, this.font, "");
        } else {
            CardRenderUtil.drawCardFace(g, this.font, bx + 36, ty, waste.get(waste.size() - 1), selZone == 0);
        }

        // Foundations
        for (int f = 0; f < 4; f++) {
            int fx = bx + (f + 3) * 36;
            if (foundations[f].isEmpty()) {
                CardRenderUtil.drawEmptySlot(g, fx, ty, this.font, "A");
            } else {
                CardRenderUtil.drawCardFace(g, this.font, fx, ty,
                        foundations[f].get(foundations[f].size() - 1), selZone == 1 && selPile == f);
            }
        }

        // Tableau
        int tby = tabY();
        for (int c = 0; c < 7; c++) {
            int cx = bx + c * 36;
            List<Integer> pile = tableau[c];
            if (pile.isEmpty()) {
                CardRenderUtil.drawEmptySlot(g, cx, tby, this.font, "K");
            } else {
                for (int r = 0; r < pile.size(); r++) {
                    int cy = tby + r * 12;
                    if (r < faceUpStart[c]) {
                        CardRenderUtil.drawCardBack(g, cx, cy);
                    } else {
                        boolean sel = selZone == 2 && selPile == c && r >= selIndex;
                        CardRenderUtil.drawCardFace(g, this.font, cx, cy, pile.get(r), sel);
                    }
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (!event.isLeftMouse()) return false;
        double mx = event.x();
        double my = event.y();
        int bx = baseX();
        int ty = topY();

        // Stock click
        if (CardRenderUtil.hit(mx, my, bx, ty, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
            clearSelection();
            if (!stock.isEmpty()) {
                waste.add(stock.remove(stock.size() - 1));
            } else {
                while (!waste.isEmpty()) stock.add(waste.remove(waste.size() - 1));
            }
            return true;
        }

        // Waste click
        if (CardRenderUtil.hit(mx, my, bx + 36, ty, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H) && !waste.isEmpty()) {
            int card = waste.get(waste.size() - 1);
            if (doubleClick && tryAutoFoundation(card, 0, -1)) return true;
            if (selZone == 0) clearSelection();
            else { selZone = 0; selPile = -1; selIndex = waste.size() - 1; }
            return true;
        }

        // Foundation clicks
        for (int f = 0; f < 4; f++) {
            int fx = bx + (f + 3) * 36;
            if (CardRenderUtil.hit(mx, my, fx, ty, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
                if (selZone != -1 && canMoveSingleToFoundation(f)) {
                    moveSelectionToFoundation(f);
                    checkWin();
                    return true;
                }
                if (!foundations[f].isEmpty()) {
                    selZone = 1; selPile = f; selIndex = foundations[f].size() - 1;
                } else clearSelection();
                return true;
            }
        }

        // Tableau clicks
        int tby = tabY();
        for (int c = 0; c < 7; c++) {
            int cx = bx + c * 36;
            List<Integer> pile = tableau[c];
            if (pile.isEmpty()) {
                if (CardRenderUtil.hit(mx, my, cx, tby, CardRenderUtil.CARD_W, CardRenderUtil.CARD_H)) {
                    if (selZone != -1 && canMoveToTableau(c)) {
                        moveSelectionToTableau(c);
                    } else clearSelection();
                    return true;
                }
                continue;
            }
            for (int r = pile.size() - 1; r >= faceUpStart[c]; r--) {
                int cy = tby + r * 12;
                int h = (r == pile.size() - 1) ? CardRenderUtil.CARD_H : 12;
                if (CardRenderUtil.hit(mx, my, cx, cy, CardRenderUtil.CARD_W, h)) {
                    if (selZone == -1) {
                        if (doubleClick && r == pile.size() - 1 && tryAutoFoundation(pile.get(r), 2, c)) {
                            checkWin();
                            return true;
                        }
                        selZone = 2; selPile = c; selIndex = r;
                    } else if (selZone == 2 && selPile == c && selIndex == r) {
                        clearSelection();
                    } else if (canMoveToTableau(c)) {
                        moveSelectionToTableau(c);
                    } else {
                        selZone = 2; selPile = c; selIndex = r;
                    }
                    return true;
                }
            }
        }
        clearSelection();
        return false;
    }

    private List<Integer> selectedCards() {
        if (selZone == 0) return List.of(waste.get(waste.size() - 1));
        if (selZone == 1) return List.of(foundations[selPile].get(foundations[selPile].size() - 1));
        if (selZone == 2) return new ArrayList<>(tableau[selPile].subList(selIndex, tableau[selPile].size()));
        return List.of();
    }

    private boolean canMoveSingleToFoundation(int f) {
        List<Integer> cards = selectedCards();
        if (cards.size() != 1) return false;
        int card = cards.get(0);
        return canPlaceOnFoundation(card, f);
    }

    private boolean canPlaceOnFoundation(int card, int f) {
        List<Integer> pile = foundations[f];
        if (pile.isEmpty()) return CardRenderUtil.rank(card) == 0;
        int top = pile.get(pile.size() - 1);
        return CardRenderUtil.suit(top) == CardRenderUtil.suit(card)
                && CardRenderUtil.rank(card) == CardRenderUtil.rank(top) + 1;
    }

    private boolean tryAutoFoundation(int card, int zone, int pileIdx) {
        for (int f = 0; f < 4; f++) {
            if (canPlaceOnFoundation(card, f)) {
                selZone = zone;
                selPile = pileIdx;
                selIndex = (zone == 0) ? waste.size() - 1 : tableau[pileIdx].size() - 1;
                moveSelectionToFoundation(f);
                return true;
            }
        }
        return false;
    }

    private void removeSelection() {
        if (selZone == 0) {
            waste.remove(waste.size() - 1);
        } else if (selZone == 1) {
            foundations[selPile].remove(foundations[selPile].size() - 1);
        } else if (selZone == 2) {
            List<Integer> src = tableau[selPile];
            src.subList(selIndex, src.size()).clear();
            if (!src.isEmpty() && faceUpStart[selPile] >= src.size()) {
                faceUpStart[selPile] = src.size() - 1;
            }
        }
    }

    private void moveSelectionToFoundation(int f) {
        int card = selectedCards().get(0);
        removeSelection();
        foundations[f].add(card);
        clearSelection();
    }

    private boolean canMoveToTableau(int dst) {
        if (selZone == 2 && selPile == dst) return false;
        List<Integer> cards = selectedCards();
        if (cards.isEmpty()) return false;
        int lead = cards.get(0);
        List<Integer> target = tableau[dst];
        if (target.isEmpty()) return CardRenderUtil.rank(lead) == 12;
        int top = target.get(target.size() - 1);
        return CardRenderUtil.isRed(lead) != CardRenderUtil.isRed(top)
                && CardRenderUtil.rank(lead) == CardRenderUtil.rank(top) - 1;
    }

    private void moveSelectionToTableau(int dst) {
        List<Integer> cards = selectedCards();
        removeSelection();
        tableau[dst].addAll(cards);
        clearSelection();
    }

    private void checkWin() {
        int total = 0;
        for (int f = 0; f < 4; f++) total += foundations[f].size();
        if (total == 52) message = "YOU WIN!";
    }
}
