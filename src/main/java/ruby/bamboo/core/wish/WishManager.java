package ruby.bamboo.core.wish;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.transform.TransformType;

public final class WishManager {
    private WishManager() {
    }

    public static void grantWish(ServerPlayer player, String rawWish) {
        String w = rawWish == null ? "" : rawWish.trim().toLowerCase(Locale.ROOT);
        ServerLevel level = player.level();
        if (w.contains("squid") || w.contains("烏賊") || w.contains("イカ")) {
            setTransform(player, TransformType.SQUID);
        } else if (w.contains("bat") || w.contains("蝙蝠") || w.contains("コウモリ")) {
            setTransform(player, TransformType.BAT);
        } else if (w.contains("fox") || w.contains("狐") || w.contains("キツネ")) {
            setTransform(player, TransformType.FOX);
        } else if (w.contains("dolphin") || w.contains("海豚") || w.contains("イルカ")) {
            setTransform(player, TransformType.DOLPHIN);
        } else if (w.contains("human") || w.contains("解除") || w.contains("戻") || w.equals("none")) {
            setTransform(player, TransformType.NONE);
        } else if (w.contains("diamond") || w.contains("鑽石") || w.contains("ダイヤ")) {
            give(player, new ItemStack(Items.DIAMOND, 3));
        } else if (w.contains("gold") || w.contains("金") || w.contains("ゴールド")) {
            give(player, new ItemStack(Items.GOLD_INGOT, 8));
        } else if (w.contains("gacha") || w.contains("扭蛋") || w.contains("ガチャ")) {
            give(player, new ItemStack(BambooItems.GACHA_COIN.get(), 4));
        } else if (w.contains("katana") || w.contains("刀")) {
            give(player, new ItemStack(BambooItems.COMMON_KATANA.get()));
        } else if (w.contains("maid") || w.contains("女僕") || w.contains("メイド")) {
            give(player, new ItemStack(BambooItems.MAID_CLOTHES.get()));
        } else if (w.contains("food") || w.contains("食") || w.contains("ラーメン") || w.contains("拉麵")) {
            give(player, new ItemStack(BambooItems.BAMBOO_FOODS.get(40).get(), 2));
        } else if (w.contains("heal") || w.contains("回復") || w.contains("治")) {
            player.setHealth(player.getMaxHealth());
            player.getFoodData().eat(10, 1.0F);
            player.sendSystemMessage(Component.literal("Your wish healed you!"));
        } else if (w.contains("sun") || w.contains("晴")) {
            var wd = level.getWeatherData();
            wd.setClearWeatherTime(6000);
            wd.setRainTime(0);
            wd.setThunderTime(0);
            wd.setRaining(false);
            wd.setThundering(false);
            player.sendSystemMessage(Component.literal("The skies clear!"));
        } else if (w.contains("sakura") || w.contains("櫻") || w.contains("桜")) {
            give(player, new ItemStack(BambooItems.SAKURA_GEM.get(), 2));
        } else if (w.contains("exp") || w.contains("經驗") || w.contains("経験")) {
            player.giveExperienceLevels(5);
            player.sendSystemMessage(Component.literal("Granted +5 levels!"));
        } else {
            give(player, new ItemStack(BambooItems.GACHA_COIN.get(), 2));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.1F);
    }

    private static void setTransform(ServerPlayer player, TransformType type) {
        player.getData(BambooAttachments.TRANSFORM_DATA.get()).setType(type);
        player.sendSystemMessage(Component.literal("Transformed into: " + type.id.toUpperCase(Locale.ROOT)));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.spawnAtLocation(player.level(), stack);
        }
        player.sendSystemMessage(Component.literal("Wish granted: ").append(stack.getHoverName()));
    }
}
