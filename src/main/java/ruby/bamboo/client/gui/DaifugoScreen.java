package ruby.bamboo.client.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class DaifugoScreen extends Screen {
    @SuppressWarnings("unchecked")
    private final List<Integer>[] hands = new List[4]; // 0=player, 1..3=CPU
    private final List<Integer> selected = new ArrayList<>();
    private final List<Integer> table = new ArrayList<>();
    private int turn = 0;
    private int lastPlayer = -1;
    private boolean revolution = false;
    private String status = "Your turn!";
    private boolean gameOver = false;

    public DaifugoScreen() {
        super(Component.literal("Daifugo"));
        for (int i = 0; i < 4; i++) hands[i] = new ArrayList<>();
        newGame();
    }

    private int strength(int card) {
        int r = CardRenderUtil.rank(card); // A=0, 2=1, 3=2 .. K=12
        int base;
        if (r == 0) base = 11;      // A
        else if (r == 1) base = 12; // 2
        else base = r - 2;          // 3->0 .. K->10
        return revolution ? (12 - base) : base;
    }

    private void sortHand(int p) {
        hands[p].sort(Comparator.comparingInt(this::strength).thenComparingInt(CardRenderUtil::suit));
    }

    private void newGame() {
        for (int i = 0; i < 4; i++) hands[i].clear();
        selected.clear();
        table.clear();
        revolution = false;
        gameOver = false;
        turn = 0;
        lastPlayer = -1;
        List<Integer> deck = CardRenderUtil.shuffledDeck();
        for (int i = 0; i < deck.size(); i++) hands[i % 4].add(deck.get(i));
        for (int i = 0; i < 4; i++) sortHand(i);
        status = "Your turn! Select card(s) of same rank";
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int y = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("Play"), b -> playSelected()).bounds(cx - 135, y, 60, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Pass"), b -> passTurn()).bounds(cx - 70, y, 60, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("New Game"), b -> newGame()).bounds(cx - 5, y, 70, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose()).bounds(cx + 70, y, 60, 20).build());
    }

    private boolean isValidPlay(List<Integer> cards) {
        if (cards.isEmpty()) return false;
        int rank = CardRenderUtil.rank(cards.get(0));
        for (int c : cards) if (CardRenderUtil.rank(c) != rank) return false;
        if (table.isEmpty()) return true;
        return cards.size() == table.size() && strength(cards.get(0)) > strength(table.get(0));
    }

    private void playCards(int p, List<Integer> cards) {
        hands[p].removeAll(cards);
        table.clear();
        table.addAll(cards);
        lastPlayer = p;
        if (cards.size() >= 4) {
            revolution = !revolution;
            for (int i = 0; i < 4; i++) sortHand(i);
        }
        if (hands[p].isEmpty()) {
            gameOver = true;
            status = (p == 0 ? "YOU WIN!" : "CPU " + p + " wins!");
            return;
        }
        if (CardRenderUtil.rank(cards.get(0)) == 7) { // 8-clear
            table.clear();
            lastPlayer = -1;
            status = (p == 0 ? "You" : "CPU " + p) + " played 8 (Clear!)";
            turn = p;
        } else {
            turn = (p + 1) % 4;
        }
    }

    private void playSelected() {
        if (gameOver || turn != 0) return;
        if (!isValidPlay(selected)) {
            status = "Invalid play!";
            return;
        }
        List<Integer> played = new ArrayList<>(selected);
        selected.clear();
        playCards(0, played);
        runCpuTurns();
    }

    private void passTurn() {
        if (gameOver || turn != 0) return;
        selected.clear();
        turn = 1;
        runCpuTurns();
    }

    private void runCpuTurns() {
        int guard = 0;
        while (!gameOver && turn != 0 && guard++ < 16) {
            if (turn == lastPlayer) {
                table.clear();
                lastPlayer = -1;
            }
            List<Integer> best = findCpuPlay(turn);
            if (best != null) {
                playCards(turn, best);
            } else {
                turn = (turn + 1) % 4;
            }
        }
        if (!gameOver && turn == lastPlayer) {
            table.clear();
            lastPlayer = -1;
            status = "All passed — your lead!";
        }
    }

    private List<Integer> findCpuPlay(int p) {
        List<Integer> h = hands[p];
        int needCount = table.isEmpty() ? 1 : table.size();
        for (int i = 0; i < h.size(); i++) {
            int c = h.get(i);
            List<Integer> group = new ArrayList<>();
            for (int x : h) if (CardRenderUtil.rank(x) == CardRenderUtil.rank(c)) group.add(x);
            if (group.size() >= needCount) {
                List<Integer> cand = group.subList(0, needCount);
                if (isValidPlay(cand)) return new ArrayList<>(cand);
            }
        }
        return null;
    }

    private int handStartX() {
        int spacing = Math.min(26, Math.max(14, (this.width - 60) / Math.max(1, hands[0].size())));
        return this.width / 2 - (hands[0].size() * spacing) / 2;
    }

    private int handSpacing() {
        return Math.min(26, Math.max(14, (this.width - 60) / Math.max(1, hands[0].size())));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int cx = this.width / 2;
        g.fill(cx - 160, 12, cx + 160, this.height - 34, 0xCC222244);
        g.text(this.font, "Daifugo" + (revolution ? " [REV]" : "") + "  CPU1:" + hands[1].size()
                + " CPU2:" + hands[2].size() + " CPU3:" + hands[3].size(), cx - 120, 20, 0xFFD966, true);
        g.text(this.font, status, cx - this.font.width(status) / 2, 38, 0xFFFFFF, false);

        // Table
        int tx = cx - (table.size() * 32) / 2;
        for (int i = 0; i < table.size(); i++) {
            CardRenderUtil.drawCardFace(g, this.font, tx + i * 32, 70, table.get(i), false);
        }

        // Player hand
        int hx = handStartX();
        int sp = handSpacing();
        int hy = this.height - 84;
        for (int i = 0; i < hands[0].size(); i++) {
            int c = hands[0].get(i);
            boolean sel = selected.contains(c);
            CardRenderUtil.drawCardFace(g, this.font, hx + i * sp, sel ? hy - 8 : hy, c, sel);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (!event.isLeftMouse() || gameOver || turn != 0) return false;
        int hx = handStartX();
        int sp = handSpacing();
        int hy = this.height - 84;
        for (int i = hands[0].size() - 1; i >= 0; i--) {
            int c = hands[0].get(i);
            boolean sel = selected.contains(c);
            int y = sel ? hy - 8 : hy;
            int w = (i == hands[0].size() - 1) ? CardRenderUtil.CARD_W : sp;
            if (CardRenderUtil.hit(event.x(), event.y(), hx + i * sp, y, w, CardRenderUtil.CARD_H)) {
                if (sel) selected.remove((Integer) c);
                else selected.add(c);
                return true;
            }
        }
        return false;
    }
}
