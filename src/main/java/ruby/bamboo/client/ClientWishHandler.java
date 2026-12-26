package ruby.bamboo.client;

import net.minecraft.core.Holder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import ruby.bamboo.client.gui.WishScreen;

public class ClientWishHandler {

    public static void handleOpen(boolean retry) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null && !retry) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.TOTEM_USE), 1.0F, 0.25F));
                mc.gui.hud.setTitle(Component.translatable("bamboomod.wish.title").withStyle(ChatFormatting.GOLD));
                mc.gui.hud.setTimes(10, 70, 20);
            }
            mc.gui.setScreen(new WishScreen(retry));
        });
    }
}
