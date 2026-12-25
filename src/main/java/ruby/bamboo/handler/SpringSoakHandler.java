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
import ruby.bamboo.block.SpringBlock;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.core.init.BambooBlocks;
import ruby.bamboo.core.init.SpringFluids;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SpringSoakHandler {
    private static final Map<SpringColor, Holder<MobEffect>> GROUP_EFFECT = new EnumMap<>(SpringColor.class);
    private static final Map<SpringColor, Integer> COLOR_GROUP = new EnumMap<>(SpringColor.class);
    private static final List<Holder<MobEffect>> RARE_EFFECTS = List.of(
            MobEffects.REGENERATION,
            MobEffects.ABSORPTION,
            MobEffects.LUCK,
            MobEffects.SLOW_FALLING,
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

    private static boolean isSpringFluid(Level level, BlockPos pos) {
        var f = level.getFluidState(pos).getType();
        return f == SpringFluids.SPRING_WATER_SOURCE.get();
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
        BlockPos feet = entity.blockPosition();
        BlockPos eye = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
        if (!isSpringFluid(level, feet) && !isSpringFluid(level, eye)) {
            return;
        }

        Set<SpringColor> distinct = EnumSet.noneOf(SpringColor.class);
        for (BlockPos p : BlockPos.betweenClosed(feet.offset(-4, -2, -4), feet.offset(4, 2, 4))) {
            BlockState s = level.getBlockState(p);
            if (s.is(BambooBlocks.SPRING_BLOCK.get())) {
                SpringColor c = s.getValue(SpringBlock.COLOR);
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
            apply(entity, GROUP_EFFECT.get(representative), 400, 0);
        } else if (groupCount == 2) {
            int hash = 0;
            for (int g : groups) {
                hash = hash * 31 + g;
            }
            if (hasDefault) {
                hash = hash * 31 + 99;
            }
            apply(entity, RARE_EFFECTS.get(Math.abs(hash) % RARE_EFFECTS.size()), 400, 0);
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
