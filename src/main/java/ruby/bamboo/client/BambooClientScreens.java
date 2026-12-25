package ruby.bamboo.client;

import net.minecraft.client.Minecraft;
import ruby.bamboo.client.gui.trump.BlackjackScreen;
import ruby.bamboo.client.gui.trump.FreeCellScreen;
import ruby.bamboo.client.gui.StatusBookScreen;
import ruby.bamboo.client.gui.trump.SolitaireScreen;
import ruby.bamboo.client.gui.WishScreen;

public final class BambooClientScreens {
    private BambooClientScreens() {
    }

    public static void openWish() {
        Minecraft.getInstance().gui.setScreen(new WishScreen());
    }

    public static void openSkillStatus() {
        Minecraft.getInstance().gui.setScreen(new StatusBookScreen());
    }

    public static void openSolitaire() {
        Minecraft.getInstance().gui.setScreen(new SolitaireScreen());
    }

    public static void openFreeCell() {
        Minecraft.getInstance().gui.setScreen(new FreeCellScreen());
    }

    public static void openBlackjack() {
        Minecraft.getInstance().gui.setScreen(new BlackjackScreen());
    }
}
