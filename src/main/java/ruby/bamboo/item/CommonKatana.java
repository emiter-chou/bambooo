package ruby.bamboo.item;

import org.jspecify.annotations.Nullable;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.core.component.DataComponents;
import ruby.bamboo.util.BlockSounds;
import ruby.bamboo.network.KaginawaStateManager;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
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
    public CommonKatana(Item.Properties properties) {
        super(properties.sword(ToolMaterial.IRON, 0.0F, -2.4F)
                // 攻擊不耗耐久
                .component(DataComponents.WEAPON, new Weapon(0)));
    }

    /** 依目標決定的固定傷害（4 × 倍率 + 1），取代一般劍傷害。 */
    public static float getAttackDamage(LivingEntity target) {
        float rate = switch (target) {
            case Zombie z -> 2.0F;
            case Creeper c -> 2.0F;
            case Spider s -> 2.0F;
            case Animal a -> 3.0F;
            case AbstractSkeleton s -> 1.5F;
            case Slime s -> 0.0F;
            case Blaze b -> 0.7F;
            case IronGolem g -> 0.1F;
            case SnowGolem g -> 0.1F;
            default -> 1.0F;
        };
        return 4.0F * rate + 1.0F;
    }

    /** 切麵等配方用完會留下刀。 */
    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return instance instanceof ItemStack stack && !stack.isEmpty()
                ? ItemStackTemplate.fromNonEmptyStack(stack.copyWithCount(1)) : new ItemStackTemplate(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.bamboomod.commonkatana.hook").withStyle(ChatFormatting.AQUA));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            player.getCooldowns().addCooldown(stack, 5);
            if (KaginawaStateManager.hasHook(player)) {
                KaginawaStateManager.getHook(player).discardWithCleanup();
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        BlockSounds.breakOf(SoundEvents.CHAIN), SoundSource.PLAYERS, 0.6F, 1.2F);
                return InteractionResult.SUCCESS;
            }
            KaginawaHookEntity hook = new KaginawaHookEntity(level, player);
            // 從眼前稍遠處射出，避免一開始就卡在方塊裡
            Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.5D));
            hook.snapTo(start.x, start.y, start.z, player.getYRot(), player.getXRot());
            hook.shootFromPlayer(player, player.getXRot(), player.getYRot(), 1.8F, 0.5F);
            level.addFreshEntity(hook);
            KaginawaStateManager.put(player, hook);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.7F, 1.4F);
        }
        return InteractionResult.SUCCESS;
    }
}
