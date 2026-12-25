package ruby.bamboo.handler;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.SpringWaterBlock;
import ruby.bamboo.core.init.BambooBlocks;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SpringSoakHandler {
    private static final Map<SpringColor, Holder<MobEffect>> GROUP_EFFECT = new EnumMap<>(SpringColor.class);
    private static final Map<SpringColor, Integer> COLOR_GROUP = new EnumMap<>(SpringColor.class);
    private static final List<Holder<MobEffect>> RARE_EFFECTS = List.of(
            MobEffects.REGENERATION,
            MobEffects.HEALTH_BOOST,
            MobEffects.ABSORPTION,
            MobEffects.SATURATION,
            MobEffects.LUCK,
            MobEffects.SLOW_FALLING,
            MobEffects.CONDUIT_POWER,
            MobEffects.DOLPHINS_GRACE
    );

    static {
        putGroup(new SpringColor[]{SpringColor.WHITE, SpringColor.LIGHT_GRAY, SpringColor.GRAY}, 0, MobEffects.RESISTANCE);
        putGroup(new SpringColor[]{SpringColor.RED, SpringColor.ORANGE, SpringColor.BROWN}, 1, MobEffects.FIRE_RESISTANCE);
        putGroup(new SpringColor[]{SpringColor.YELLOW, SpringColor.LIME, SpringColor.GREEN}, 2, MobEffects.HASTE);
        putGroup(new SpringColor[]{SpringColor.LIGHT_BLUE, SpringColor.CYAN, SpringColor.BLUE}, 3, MobEffects.WATER_BREATHING);
        putGroup(new SpringColor[]{SpringColor.MAGENTA, SpringColor.PURPLE, SpringColor.PINK}, 4, MobEffects.NIGHT_VISION);
    }

    private static void putGroup(SpringColor[] colors, int gid, Holder<MobEffect> effect) {
        for (SpringColor c : colors) {
            GROUP_EFFECT.put(c, effect);
            COLOR_GROUP.put(c, gid);
        }
    }

    private SpringSoakHandler() {
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        Level level = entity.level();
        if (level.isClientSide() || (level.getGameTime() & 63L) != 0L || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        BlockPos center = entity.blockPosition();
        if (!level.getBlockState(center).is(BambooBlocks.SPRING_WATER.get())) {
            center = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
            if (!level.getBlockState(center).is(BambooBlocks.SPRING_WATER.get())) {
                return;
            }
        }

        // 身邊 3×3 的水色；不同顏色的溫泉相接處會混合出其他效果
        Set<SpringColor> distinct = EnumSet.noneOf(SpringColor.class);
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            BlockState s = level.getBlockState(p);
            if (s.is(BambooBlocks.SPRING_WATER.get())) {
                SpringColor c = s.getValue(SpringWaterBlock.COLOR);
                if (c == SpringColor.BLACK || c == SpringColor.VANILLA) {
                    c = SpringColor.DEFAULT;
                }
                distinct.add(c);
            }
        }
        if (distinct.isEmpty() || (distinct.size() == 1 && distinct.contains(SpringColor.DEFAULT))) {
            if (entity.getHealth() < entity.getMaxHealth()) {
                entity.heal(2.0F);
            }
            return;
        }

        Set<Integer> groups = new HashSet<>();
        boolean hasDefault = false;
        SpringColor representative = null;
        for (SpringColor c : distinct) {
            if (c == SpringColor.DEFAULT) {
                hasDefault = true;
            } else {
                Integer g = COLOR_GROUP.get(c);
                if (g != null) {
                    groups.add(g);
                    if (representative == null) {
                        representative = c;
                    }
                }
            }
        }
        int groupCount = groups.size() + (hasDefault ? 1 : 0);
        if (groupCount == 1 && representative != null) {
            apply(entity, GROUP_EFFECT.get(representative), 6000, 0);
        } else if (groupCount == 2) {
            int hash = 0;
            for (int g : groups) {
                hash = hash * 31 + g;
            }
            if (hasDefault) {
                hash = hash * 31 + 99;
            }
            apply(entity, RARE_EFFECTS.get(Math.abs(hash) % RARE_EFFECTS.size()), 6000, 0);
        } else if (groupCount >= 3) {
            apply(entity, MobEffects.POISON, 100, 0);
        }
    }

    private static void apply(LivingEntity entity, Holder<MobEffect> effect, int duration, int amp) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null && existing.getDuration() > 100) {
            return;
        }
        entity.addEffect(new MobEffectInstance(effect, duration, amp, false, true, true));
    }
}
