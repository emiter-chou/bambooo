package ruby.bamboo.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlackjackScreen extends Screen {
    private List<Integer> deck = new ArrayList<>();
    private final List<Integer> player = new ArrayList<>();
    private final List<Integer> dealer = new ArrayList<>();
    private boolean roundActive = false;
    private int wins = 0;
    private int losses = 0;
    private int pushes = 0;
    private String status = "Press Deal to start";
    private Button hitBtn, standBtn, dealBtn;

    public BlackjackScreen() {
        super(Component.literal("Blackjack"));
        deal();
    }

    private int draw() {
        if (deck.isEmpty()) deck = CardRenderUtil.shuffledDeck();
        return deck.remove(deck.size() - 1);
    }

    private void deal() {
        if (deck.size() < 12) deck = CardRenderUtil.shuffledDeck();
        player.clear();
        dealer.clear();
        player.add(draw());
        dealer.add(draw());
        player.add(draw());
        dealer.add(draw());
        roundActive = true;
        if (score(player) == 21) {
            stand();
        } else {
            status = "Hit or Stand?";
        }
        updateButtons();
    }

    private void hit() {
        if (!roundActive) return;
        player.add(draw());
        int sc = score(player);
        if (sc > 21) {
            roundActive = false;
            losses++;
            status = "Bust! (" + sc + ") Dealer wins.";
        } else if (sc == 21) {
            stand();
        }
        updateButtons();
    }

    private void stand() {
        if (!roundActive) return;
        roundActive = false;
        while (score(dealer) < 17) dealer.add(draw());
        int ps = score(player);
        int ds = score(dealer);
        if (ds > 21 || ps > ds) {
            wins++;
            status = "You Win! (" + ps + " vs " + ds + ")";
        } else if (ps < ds) {
            losses++;
            status = "Dealer Wins (" + ds + " vs " + ps + ")";
        } else {
            pushes++;
            status = "Push (" + ps + ")";
        }
        updateButtons();
    }

    private void updateButtons() {
        if (hitBtn != null) hitBtn.active = roundActive;
        if (standBtn != null) standBtn.active = roundActive;
        if (dealBtn != null) dealBtn.active = !roundActive;
    }

    private static int score(List<Integer> hand) {
        int sum = 0;
        int aces = 0;
        for (int c : hand) {
            int r = CardRenderUtil.rank(c);
            if (r == 0) { sum += 11; aces++; }
            else if (r >= 10) sum += 10;
            else sum += r + 1;
        }
        while (sum > 21 && aces > 0) { sum -= 10; aces--; }
        return sum;
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int y = this.height - 34;
        hitBtn = this.addRenderableWidget(Button.builder(Component.literal("Hit"), b -> hit()).bounds(cx - 125, y, 58, 20).build());
        standBtn = this.addRenderableWidget(Button.builder(Component.literal("Stand"), b -> stand()).bounds(cx - 62, y, 58, 20).build());
        dealBtn = this.addRenderableWidget(Button.builder(Component.literal("Deal"), b -> deal()).bounds(cx + 2, y, 58, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose()).bounds(cx + 66, y, 58, 20).build());
        updateButtons();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int cx = this.width / 2;
        g.fill(cx - 140, 20, cx + 140, this.height - 42, 0xCC114422);
        g.text(this.font, "Blackjack  W:" + wins + " L:" + losses + " P:" + pushes, cx - 80, 28, 0xFFD966, true);

        g.text(this.font, "Dealer (" + (roundActive ? "?" : score(dealer)) + ")", cx - 120, 48, 0xFFFFFF, false);
        for (int i = 0; i < dealer.size(); i++) {
            int x = cx - 120 + i * 34;
            if (roundActive && i == 1) CardRenderUtil.drawCardBack(g, x, 62);
            else CardRenderUtil.drawCardFace(g, this.font, x, 62, dealer.get(i), false);
        }

        g.text(this.font, "Player (" + score(player) + ")", cx - 120, 114, 0xFFFFFF, false);
        for (int i = 0; i < player.size(); i++) {
            CardRenderUtil.drawCardFace(g, this.font, cx - 120 + i * 34, 128, player.get(i), false);
        }

        g.text(this.font, status, cx - this.font.width(status) / 2, 180, 0xFFFFFF, true);
    }
}
