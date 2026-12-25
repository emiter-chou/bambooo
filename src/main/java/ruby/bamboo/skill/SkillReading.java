package ruby.bamboo.skill;

import ruby.bamboo.network.BambooNetwork;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.util.Prediction;
import net.minecraft.tags.BlockTags;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooItems;
import ruby.bamboo.item.SkillBookItem;
import ruby.bamboo.network.SkillReadClosePacket;
import ruby.bamboo.network.SkillReadOpenPacket;

/**
 * 読書セッション管理 (サーバー権威、feat-spec-skill §4)。
 * 100tick完走で成功率ロール。移動・被弾・持替・閉屏で中断 (耐久消費なし・クールなし)。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SkillReading {

    public static final int DURATION_TICKS = 100;
    public static final int FAIL_COOLDOWN_TICKS = 100;

    private record Session(SkillType type, InteractionHand hand, double x, double y, double z, long start) {
    }

    private static final Map<UUID, Session> ACTIVE = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN_UNTIL = new HashMap<>();

    private SkillReading() {
    }

    public static void start(ServerPlayer sp, SkillType type, InteractionHand hand) {
        if (ACTIVE.containsKey(sp.getUUID())) {
            return;
        }
        long now = sp.level().getGameTime();
        Long until = COOLDOWN_UNTIL.get(sp.getUUID());
        if (until != null && now < until) {
            sp.sendOverlayMessage(Component.translatable("message.bamboomod.skill.read_cooldown"));
            return;
        }
        boolean[] maxed = { false };
        SkillHelper.get(sp).ifPresent(s -> maxed[0] = s.isMaxed(type));
        if (maxed[0]) {
            sp.sendOverlayMessage(Component.translatable("message.bamboomod.skill.read_maxed"));
            return;
        }
        ACTIVE.put(sp.getUUID(),
                new Session(type, hand, sp.getX(), sp.getY(), sp.getZ(), now));
        sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.read_start",
                Component.translatable("item.bamboomod.skill_book_" + type.getId())));
        BambooNetwork.send(sp, new SkillReadOpenPacket(type.getId()));
    }

    /** クライアント閉屏 (Esc等) による黙っての中断。 */
    public static void onClientCancel(ServerPlayer sp) {
        ACTIVE.remove(sp.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        Session s = ACTIVE.get(sp.getUUID());
        if (s == null) {
            return;
        }
        ItemStack cur = sp.getItemInHand(s.hand());
        if (!(cur.getItem() instanceof SkillBookItem b) || b.getSkill() != s.type()) {
            cancel(sp, Component.translatable("message.bamboomod.skill.read_cancel"));
            return;
        }
        double dx = sp.getX() - s.x();
        double dy = sp.getY() - s.y();
        double dz = sp.getZ() - s.z();
        if (dx * dx + dy * dy + dz * dz > 0.25D) {
            cancel(sp, Component.translatable("message.bamboomod.skill.read_cancel"));
            return;
        }
        if (sp.level().getGameTime() - s.start() >= DURATION_TICKS) {
            finish(sp, s);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        if (ACTIVE.containsKey(sp.getUUID())) {
            cancel(sp, Component.translatable("message.bamboomod.skill.read_cancel"));
        }
    }

    private static void cancel(ServerPlayer sp, Component msg) {
        ACTIVE.remove(sp.getUUID());
        BambooNetwork.send(sp, new SkillReadClosePacket());
        sp.sendOverlayMessage(msg);
    }

    private static void finish(ServerPlayer sp, Session s) {
        ACTIVE.remove(sp.getUUID());
        BambooNetwork.send(sp, new SkillReadClosePacket());
        ItemStack stack = sp.getItemInHand(s.hand());
        if (!(stack.getItem() instanceof SkillBookItem b) || b.getSkill() != s.type()) {
            return;
        }
        final double[] prob = { 1.0D };
        final int[] lv = { 0 };
        final int[] acquired = { 0 };
        SkillHelper.get(sp).ifPresent(st -> {
            lv[0] = st.getLevel(s.type());
            if (lv[0] > 0) {
                prob[0] = 0.05D + 0.95D * st.getProgress(s.type());
            }
            for (SkillType t : SkillType.values()) {
                if (st.isAcquired(t)) {
                    acquired[0]++;
                }
            }
        });
        if (sp.getRandom().nextDouble() < prob[0]) {
            SkillHelper.get(sp).ifPresent(st -> st.grantByBook(s.type()));
            SkillEffects.applyPersistent(sp);
            SkillHelper.sync(sp);
            if (!sp.getAbilities().instabuild) {
                stack.shrink(1);
            }
            sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.levelup",
                    Component.translatable("skill.bamboomod." + s.type().getId() + ".name"),
                    SkillHelper.getLevel(sp, s.type())));
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.0F);
            if (acquired[0] == 0 && BambooItems.STATUS_BOOK != null) {
                ItemStack book = new ItemStack(BambooItems.STATUS_BOOK.get());
                if (!sp.getInventory().add(book)) {
                    sp.drop(book, false, Prediction.SERVER_ONLY);
                }
            }
        } else {
            if (!sp.getAbilities().instabuild) {
                int d = stack.getDamageValue() + 1;
                if (d >= stack.getMaxDamage()) {
                    stack.shrink(1);
                    sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                            SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8F, 1.0F);
                } else {
                    stack.setDamageValue(d);
                }
            }
            COOLDOWN_UNTIL.put(sp.getUUID(), sp.level().getGameTime() + FAIL_COOLDOWN_TICKS);
            demerit(sp, lv[0]);
        }
    }

    // ===== 失敗デメリット =====

    private static void demerit(ServerPlayer sp, int lv) {
        RandomSource r = sp.getRandom();
        boolean peaceful = sp.level().getDifficulty() == Difficulty.PEACEFUL;
        double roll = r.nextDouble() * 100.0D;
        if (roll < 50.0D) {
            sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.demerit_confusing"));
            return;
        }
        if (peaceful) {
            double share = 50.0D / 3.0D;
            if (roll < 50.0D + share) {
                demeritHp(sp);
            } else if (roll < 50.0D + share * 2.0D) {
                demeritHunger(sp);
            } else {
                demeritWarp(sp);
            }
            return;
        }
        if (roll < 65.0D) {
            demeritHp(sp);
        } else if (roll < 80.0D) {
            demeritHunger(sp);
        } else if (roll < 90.0D) {
            demeritWarp(sp);
        } else {
            demeritSwarm(sp, lv);
        }
    }

    private static void demeritHp(ServerPlayer sp) {
        sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.demerit_hp"));
        if (sp.getHealth() > 1.0F) {
            sp.setHealth(1.0F);
        } else {
            sp.hurtOrSimulate(sp.damageSources().magic(), 1000.0F);
        }
    }

    private static void demeritHunger(ServerPlayer sp) {
        sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.demerit_hunger"));
        sp.getFoodData().setFoodLevel(0);
        sp.getFoodData().setSaturation(0.0F);
    }

    private static void demeritWarp(ServerPlayer sp) {
        sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.demerit_warp"));
        RandomSource r = sp.getRandom();
        for (int i = 0; i < 8; i++) {
            double nx = sp.getX() + (r.nextBoolean() ? 1 : -1) * (8.0D + r.nextDouble() * 8.0D);
            double nz = sp.getZ() + (r.nextBoolean() ? 1 : -1) * (8.0D + r.nextDouble() * 8.0D);
            double ny = sp.getY() + r.nextInt(5) - 2;
            if (sp.randomTeleport(nx, ny, nz, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
                break;
            }
        }
    }

    private static final List<EntityType<?>> OVERWORLD_SWARM = List.of(
            EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.SPIDER, EntityTypes.WITCH, EntityTypes.SLIME);
    private static final List<EntityType<?>> NETHER_SWARM = List.of(
            EntityTypes.MAGMA_CUBE, EntityTypes.BLAZE, EntityTypes.WITHER_SKELETON, EntityTypes.PIGLIN);
    private static final List<EntityType<?>> END_SWARM = List.of(
            EntityTypes.ENDERMAN, EntityTypes.ENDERMITE, EntityTypes.PHANTOM);

    private static void demeritSwarm(ServerPlayer sp, int lv) {
        sp.sendSystemMessage(Component.translatable("message.bamboomod.skill.demerit_swarm"));
        ServerLevel level = sp.level();
        List<EntityType<?>> table;
        if (level.dimension() == Level.NETHER) {
            table = NETHER_SWARM;
        } else if (level.dimension() == Level.END) {
            table = END_SWARM;
        } else {
            table = OVERWORLD_SWARM;
        }
        RandomSource r = sp.getRandom();
        int count = Math.max(2, lv * 2);
        for (int i = 0; i < count; i++) {
            EntityType<?> type = table.get(r.nextInt(table.size()));
            double a = r.nextDouble() * Math.PI * 2.0D;
            double rad = 5.0D + r.nextDouble() * 3.0D;
            int x = Mth.floor(sp.getX() + Math.cos(a) * rad);
            int z = Mth.floor(sp.getZ() + Math.sin(a) * rad);
            int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
            Entity e = type.create(level, new EntitySpawnRequest(EntitySpawnReason.EVENT, true));
            if (!(e instanceof Mob mob)) {
                continue;
            }
            mob.snapTo(x + 0.5D, y, z + 0.5D, r.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.EVENT, null);
            level.addFreshEntity(mob);
        }
    }

    /** ログアウト時の掃除。 */
    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player p = event.getEntity();
        ACTIVE.remove(p.getUUID());
        COOLDOWN_UNTIL.remove(p.getUUID());
    }
}
