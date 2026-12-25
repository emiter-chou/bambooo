package ruby.bamboo.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.capsule.CapsuleRules;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.util.NbtUtil;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.entity.FigureEntity;

public class MonsterFigureItem extends Item {
    /** 最小與預設的公仔高度（格）；最大就是實物大小。 */
    public static final float MIN_HEIGHT = 0.25F;
    public static final float DEFAULT_HEIGHT = 0.5F;

    public MonsterFigureItem(Item.Properties properties) {
        super(properties);
    }

    public record FigureData(String entityId, CustomData data, float scale, CustomData pose) {
    }

    public static float realHeight(String entityId) {
        return NbtUtil.entityType(entityId).map(type -> Math.max(0.1F, type.getHeight())).orElse(1.0F);
    }

    public static float defaultScale(String entityId) {
        return Math.min(1.0F, DEFAULT_HEIGHT / realHeight(entityId));
    }

    public static float minScale(String entityId) {
        return Math.min(1.0F, MIN_HEIGHT / realHeight(entityId));
    }

    public static ItemStack create(String entityId, CustomData data, float scale, CustomData pose) {
        ItemStack stack = new ItemStack(BambooItems.MONSTER_FIGURE.get());
        stack.set(BambooDataComponents.FIGURE_ENTITY_ID.get(), entityId);
        stack.set(BambooDataComponents.FIGURE_SCALE.get(), scale);
        if (!data.isEmpty()) {
            stack.set(BambooDataComponents.FIGURE_DATA.get(), data);
        }
        if (!pose.isEmpty()) {
            stack.set(BambooDataComponents.FIGURE_POSE.get(), pose);
        }
        return stack;
    }

    public static @Nullable FigureData read(ItemStack stack) {
        String id = stack.get(BambooDataComponents.FIGURE_ENTITY_ID.get());
        if (id == null || id.isEmpty()) {
            return null;
        }
        return new FigureData(id, stack.getOrDefault(BambooDataComponents.FIGURE_DATA.get(), CustomData.EMPTY),
                stack.getOrDefault(BambooDataComponents.FIGURE_SCALE.get(), defaultScale(id)),
                stack.getOrDefault(BambooDataComponents.FIGURE_POSE.get(), CustomData.EMPTY));
    }

    private static double snap(double v) {
        return Math.round(v * 4.0D) / 4.0D;
    }

    /** 放在點到的位置；蹲下時水平方向對齊四分之一格。公仔面向放置的人。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        FigureData figure = read(context.getItemInHand());
        if (figure == null) {
            return InteractionResult.PASS;
        }
        BlockPos clicked = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(clicked).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        Vec3 at = context.getClickLocation();
        if (context.getClickedFace() != Direction.UP) {
            at = new Vec3(at.x, clicked.getY(), at.z);
        }
        if (player != null && player.isShiftKeyDown()) {
            at = new Vec3(snap(at.x), at.y, snap(at.z));
        }
        FigureEntity entity = new FigureEntity(BambooEntities.FIGURE.get(), level);
        entity.setFigure(figure);
        float yaw = player != null ? player.getYRot() + 180.0F : 180.0F;
        entity.setFigureYaw(yaw);
        entity.snapTo(at.x, at.y, at.z, yaw, 0.0F);
        if (!level.addFreshEntity(entity)) {
            return InteractionResult.FAIL;
        }
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_STAND_PLACE, SoundSource.PLAYERS, 0.7F, 1.0F);
        if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag flag) {
        FigureData figure = read(stack);
        if (figure == null) {
            builder.accept(Component.translatable("tooltip.bamboomod.figure.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        builder.accept(Component.translatable("tooltip.bamboomod.figure.contains",
                CapsuleRules.describeEntityId(figure.entityId())).withStyle(ChatFormatting.AQUA));
        figure.data().copyTag().read("CustomName", ComponentSerialization.CODEC)
                .ifPresent(name -> builder.accept(name.copy().withStyle(ChatFormatting.ITALIC)));
        builder.accept(Component.translatable("tooltip.bamboomod.figure.size",
                String.format("%.2f", realHeight(figure.entityId()) * figure.scale())).withStyle(ChatFormatting.GRAY));
    }
}
