package ruby.bamboo.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.wish.WishManager;
import ruby.bamboo.core.wish.WishMenu;
import ruby.bamboo.handler.WishEventHandler;

/** C→S：從選單選好的願望，只送選項代號。 */
public record WishChoicePacket(String key) implements CustomPacketPayload {
    public static final Type<WishChoicePacket> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "wish_choice"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WishChoicePacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.stringUtf8(64), WishChoicePacket::key, WishChoicePacket::new);

    @Override
    public Type<WishChoicePacket> type() {
        return TYPE;
    }

    public static void handle(WishChoicePacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player) {
                accept(player, msg.key);
            }
        });
    }

    /** 代號不存在時不消耗許願機會。 */
    public static boolean accept(ServerPlayer player, String key) {
        WishMenu.Choice choice = WishMenu.byKey(key);
        if (choice == null) {
            BambooMod.LOGGER.warn("Unknown wish choice from {}", player.getName().getString());
            return false;
        }
        if (!WishEventHandler.validateAndConsumePending(player)) {
            BambooMod.LOGGER.warn("Wish choice without valid pending from {}", player.getName().getString());
            return false;
        }
        WishManager.executeChoice(player, choice, WishEventHandler.pollWand(player.getUUID()));
        return true;
    }
}
