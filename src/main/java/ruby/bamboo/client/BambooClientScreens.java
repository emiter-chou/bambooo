package ruby.bamboo.client;

import net.minecraft.client.Minecraft;
import ruby.bamboo.client.gui.BlackjackScreen;
import ruby.bamboo.client.gui.DaifugoScreen;
import ruby.bamboo.client.gui.FreeCellScreen;
import ruby.bamboo.client.gui.SkillStatusScreen;
import ruby.bamboo.client.gui.SolitaireScreen;
import ruby.bamboo.client.gui.WishScreen;

public final class BambooClientScreens {
    private BambooClientScreens() {
    }

    public static void openWish() {
        Minecraft.getInstance().gui.setScreen(new WishScreen());
    }

    public static void openSkillStatus() {
        Minecraft.getInstance().gui.setScreen(new SkillStatusScreen());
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

    public static void openDaifugo() {
        Minecraft.getInstance().gui.setScreen(new DaifugoScreen());
    }
}
