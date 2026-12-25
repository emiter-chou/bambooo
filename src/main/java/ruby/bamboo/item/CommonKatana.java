package ruby.bamboo.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.Level;
import ruby.bamboo.entity.KaginawaHookEntity;

public class CommonKatana extends Item {
    private static final Map<UUID, KaginawaHookEntity> ACTIVE_HOOKS = new ConcurrentHashMap<>();

    public CommonKatana(Item.Properties properties) {
        super(properties.sword(ToolMaterial.IRON, 3.0F, -2.4F).stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            KaginawaHookEntity existing = ACTIVE_HOOKS.remove(player.getUUID());
            if (existing != null && !existing.isRemoved()) {
                existing.discard();
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.7F, 1.0F);
            } else {
                KaginawaHookEntity hook = new KaginawaHookEntity(level, player);
                level.addFreshEntity(hook);
                ACTIVE_HOOKS.put(player.getUUID(), hook);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.7F, 1.1F);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
