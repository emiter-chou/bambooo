package ruby.bamboo.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class CardRenderUtil {
    public static final int CARD_W = 30;
    public static final int CARD_H = 42;
    private static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    private static final String[] SUITS = {"\u2660", "\u2665", "\u2666", "\u2663"}; // ♠ ♥ ♦ ♣

    private CardRenderUtil() {
    }

    /** Card encoding: 0..51 where suit = card / 13 (0=S,1=H,2=D,3=C), rank = card % 13 (0=A..12=K). */
    public static int suit(int card) {
        return card / 13;
    }

    public static int rank(int card) {
        return card % 13;
    }

    public static boolean isRed(int card) {
        int s = suit(card);
        return s == 1 || s == 2;
    }

    public static String rankText(int card) {
        return RANKS[rank(card)];
    }

    public static String suitText(int card) {
        return SUITS[suit(card)];
    }

    public static List<Integer> shuffledDeck() {
        List<Integer> deck = new ArrayList<>(52);
        for (int i = 0; i < 52; i++) {
            deck.add(i);
        }
        Collections.shuffle(deck);
        return deck;
    }

    public static void drawEmptySlot(GuiGraphicsExtractor g, int x, int y, Font font, String label) {
        g.fill(x, y, x + CARD_W, y + CARD_H, 0x55000000);
        drawBorder(g, x, y, CARD_W, CARD_H, 0xAAFFFFFF);
        if (label != null && !label.isEmpty()) {
            g.text(font, label, x + (CARD_W - font.width(label)) / 2, y + CARD_H / 2 - 4, 0xAAFFFFFF, false);
        }
    }

    public static void drawCardBack(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + CARD_W, y + CARD_H, 0xFF224488);
        g.fill(x + 2, y + 2, x + CARD_W - 2, y + CARD_H - 2, 0xFF3366AA);
        drawBorder(g, x, y, CARD_W, CARD_H, 0xFFEEEEEE);
    }

    public static void drawCardFace(GuiGraphicsExtractor g, Font font, int x, int y, int card, boolean selected) {
        g.fill(x, y, x + CARD_W, y + CARD_H, selected ? 0xFFFFEE99 : 0xFFF7F7F0);
        drawBorder(g, x, y, CARD_W, CARD_H, selected ? 0xFFFF8800 : 0xFF333333);
        int color = isRed(card) ? 0xFFCC2222 : 0xFF181818;
        String r = rankText(card);
        String s = suitText(card);
        g.text(font, r + s, x + 2, y + 2, color, false);
        g.text(font, s, x + (CARD_W - font.width(s)) / 2, y + 18, color, false);
    }

    public static void drawBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    public static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
