package ruby.bamboo.skill;

import ruby.bamboo.crafting.cooking.CookingRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.CraftingRecipe;
import java.util.stream.Stream;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import ruby.bamboo.BambooMod;

/**
 * 使用ベース xp 付与 (feat-spec-skill §2)。
 * 方針: 入りやすい行動=1、交渉=材料価値で1〜5。
 * 未所持スキルへの加算は Storage 側で無視される。
 * 同期は上昇時のみ (statsu 本の開封時同期は Phase3 で追加)。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class SkillXpEvents {

    private SkillXpEvents() {
    }

    // ===== 採掘3種 + 運 =====

    @SubscribeEvent
    public static void onBreak(BreakBlockEvent event) {
        if (event.isCanceled() || event.getPlayer() == null) {
            return;
        }
        Player player = event.getPlayer();
        if (player.level().isClientSide() || !(player instanceof ServerPlayer)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        // 適正ツールでのみ付与 (草・葉などの不適物は除外)。isCorrectToolForDrops 準拠
        if (!held.isCorrectToolForDrops(event.getState())) {
            return;
        }
        if (held.is(ItemTags.PICKAXES)) {
            SkillHelper.addXp(player, SkillType.PICKAXE, 1);
            if (event.getState().is(Tags.BlockItems.ORES.block())) {
                SkillHelper.addXp(player, SkillType.LUCK, 1);
            }
        } else if (held.is(ItemTags.AXES)) {
            SkillHelper.addXp(player, SkillType.AXE, 1);
        } else if (held.is(ItemTags.SHOVELS)) {
            SkillHelper.addXp(player, SkillType.SHOVEL, 1);
        }
    }

    // ===== 剣・二刀流・射撃 =====

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof Projectile) {
            SkillHelper.addXp(player, SkillType.SHOOTING, 1);
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.is(ItemTags.SWORDS)) {
            SkillHelper.addXp(player, SkillType.SWORD, 1);
            ItemStack off = player.getOffhandItem();
            if (off.is(ItemTags.SWORDS)) {
                SkillHelper.addXp(player, SkillType.DUAL_WIELD, 1);
            }
        }
    }

    // ===== 解剖 =====

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Entity killer = event.getSource().getEntity();
        if (killer instanceof ServerPlayer player) {
            SkillHelper.addXp(player, SkillType.ANATOMY, 1);
        }
    }

    // ===== 盾 =====

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            SkillHelper.addXp(player, SkillType.SHIELD, 1);
        }
    }

    // ===== 交渉 (材料価値で1〜5) =====

    @SubscribeEvent
    public static void onTrade(TradeWithVillagerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int count = event.getMerchantOffer().getCostA().getCount()
                + event.getMerchantOffer().getCostB().getCount();
        int amount = Math.max(1, Math.min(5, 1 + count / 16));
        SkillHelper.addXp(player, SkillType.NEGOTIATION, amount);
    }

    // ===== 速度・水泳 (バニラ統計値の差分積算) =====
    // walk/swim系カスタム統計のみを見るため、飛行・騎乗・ボートの混入なし。
    // 基準値は Cap 保持 (ログアウト掃除不要・メモリリークなし)。

    /** 速度: 5000cm(50BL)で1xp、水泳: 2000cm(20BL)で1xp。 */
    private static final long SPEED_CM = 5000L;
    private static final long SWIM_CM = 2000L;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getEntity().isPassenger()) {
            return;
        }
        var stats = sp.getStats();
        int walk = stats.getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM))
                + stats.getValue(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))
                + stats.getValue(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM))
                + stats.getValue(Stats.CUSTOM.get(Stats.WALK_ON_WATER_ONE_CM))
                + stats.getValue(Stats.CUSTOM.get(Stats.WALK_UNDER_WATER_ONE_CM));
        int swim = stats.getValue(Stats.CUSTOM.get(Stats.SWIM_ONE_CM));
        SkillHelper.get(sp).ifPresent(s -> {
            long dw = (long) walk - s.getWalkBase();
            s.setWalkBase(walk);
            if (dw > 0) {
                if (!s.isAcquired(SkillType.SPEED) || s.isMaxed(SkillType.SPEED)) {
                    s.setWalkAcc(0);
                } else {
                    long acc = s.getWalkAcc() + dw;
                    while (acc >= SPEED_CM) {
                        acc -= SPEED_CM;
                        SkillHelper.addXp(sp, SkillType.SPEED, 1);
                        if (s.isMaxed(SkillType.SPEED)) {
                            acc = 0;
                            break;
                        }
                    }
                    s.setWalkAcc(acc);
                }
            }
            long dsw = (long) swim - s.getSwimBase();
            s.setSwimBase(swim);
            if (dsw > 0) {
                if (!s.isAcquired(SkillType.SWIM) || s.isMaxed(SkillType.SWIM)) {
                    s.setSwimAcc(0);
                } else {
                    long acc = s.getSwimAcc() + dsw;
                    while (acc >= SWIM_CM) {
                        acc -= SWIM_CM;
                        SkillHelper.addXp(sp, SkillType.SWIM, 1);
                        if (s.isMaxed(SkillType.SWIM)) {
                            acc = 0;
                            break;
                        }
                    }
                    s.setSwimAcc(acc);
                }
            }
        });
    }

    // ===== 成長率回復1: 料理を食べる =====
    // 食材の種類数だけ、解放済み全スキルの成長率を回復 (上限300はsetGrowthでクランプ)。

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        ItemStack eaten = event.getItem();
        if (eaten.get(DataComponents.FOOD) == null) {
            return;
        }
        int kinds = countIngredientKinds(sp.level(), eaten);
        if (kinds <= 0) {
            return;
        }
        boolean[] changed = { false };
        SkillHelper.get(sp).ifPresent(s -> {
            for (SkillType t : SkillType.values()) {
                if (s.isAcquired(t) && s.getGrowth(t) < SkillStorage.GROWTH_MAX) {
                    s.setGrowth(t, s.getGrowth(t) + kinds);
                    changed[0] = true;
                }
            }
        });
        if (changed[0]) {
            SkillHelper.sync(sp);
        }
    }

    // ===== 成長率回復2: 睡眠 =====
    // 起床時に+25。ただし100が上限 (99→100、100以上は不変)。布団の睡眠も対象。

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        boolean[] changed = { false };
        SkillHelper.get(sp).ifPresent(s -> {
            for (SkillType t : SkillType.values()) {
                int g = s.getGrowth(t);
                if (s.isAcquired(t) && g < SkillStorage.GROWTH_START) {
                    s.setGrowth(t, Math.min(SkillStorage.GROWTH_START, g + 25));
                    changed[0] = true;
                }
            }
        });
        if (changed[0]) {
            SkillHelper.sync(sp);
        }
    }

    /** 料理の食材種類数。囲炉裏・作業台レシピの最大値、なければ1 (素材自体)。 */
    private static int countIngredientKinds(ServerLevel level, ItemStack food) {
        // 潜在回復1: 特殊回復食 (レシピの異種数に代えて固定値)
        if (food.is(Items.GOLDEN_APPLE)
                || food.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return 8;
        }
        if (food.is(Items.GOLDEN_CARROT)) {
            return 5;
        }
        int best = 0;
        for (var holder : level.recipeAccess().getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (recipe instanceof CookingRecipe cooking) {
                if (ItemStack.isSameItem(cooking.output(), food)) {
                    best = Math.max(best, kinds(cooking.layout().map(p -> p.ingredients().stream().flatMap(java.util.Optional::stream), java.util.List::stream)));
                }
            } else if (recipe instanceof CraftingRecipe crafting && resultMatches(crafting, food)) {
                best = Math.max(best, kinds(crafting.placementInfo().ingredients().stream()));
            }
        }
        return Math.max(1, best);
    }

    private static boolean resultMatches(CraftingRecipe recipe, ItemStack food) {
        return recipe.display().stream().anyMatch(d -> d.result() instanceof SlotDisplay.ItemStackSlotDisplay s
                ? s.stack().item().value() == food.getItem()
                : d.result() instanceof SlotDisplay.ItemSlotDisplay i && i.item().value() == food.getItem());
    }

    private static int kinds(Stream<Ingredient> ingredients) {
        Set<Item> kinds = new HashSet<>();
        ingredients.forEach(ing -> ing.items().findFirst().ifPresent(h -> kinds.add(h.value())));
        return kinds.size();
    }
}
