package ruby.bamboo.handler;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.core.init.BambooVillagers;

/** 魚收藏家每天換一批想要的魚；欄位數等於村民等級，魚種可重複。原版補貨只會重設次數，不會換內容。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class FishCollectorHandler {
    private static final String TAG_TRADE_DAY = "bamboomod:fish_trade_day";
    private static final int CHECK_INTERVAL = 100;

    private FishCollectorHandler() {
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || level.getGameTime() % CHECK_INTERVAL != 0) {
            return;
        }
        long today = level.getOverworldClockTime() / 24000L;
        for (Villager villager : level.getEntities(EntityTypes.VILLAGER,
                v -> v.getVillagerData().profession().value() == BambooVillagers.FISH_COLLECTOR.get())) {
            // 交易畫面開著時換掉會與 client 不一致，留到下次
            if (villager.getTradingPlayer() == null && villager.getPersistentData().getLongOr(TAG_TRADE_DAY, -1L) != today) {
                reroll(level, villager, today);
            }
        }
    }

    public static void reroll(ServerLevel level, Villager villager, long today) {
        int slots = Math.clamp(villager.getVillagerData().level(), 1, 5);
        var key = BambooVillagers.FISH_COLLECTOR.get().getTrades(slots);
        var set = level.registryAccess().lookupOrThrow(Registries.TRADE_SET).getOptional(key);
        if (set.isEmpty()) {
            return;
        }
        List<Holder<VillagerTrade>> pool = new ArrayList<>();
        set.get().trades().forEach(pool::add);
        LootContext context = new LootContext.Builder(new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, villager.position())
                .withParameter(LootContextParams.THIS_ENTITY, villager)
                .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                .create(LootContextParamSets.VILLAGER_TRADE)).create(set.get().randomSequence());
        MerchantOffers offers = new MerchantOffers();
        for (int i = 0; i < slots && !pool.isEmpty(); i++) {
            MerchantOffer offer = pool.get(context.getRandom().nextInt(pool.size())).value().getOffer(context);
            if (offer != null) {
                offers.add(offer);
            }
        }
        if (!offers.isEmpty()) {
            villager.setOffers(offers);
            villager.getPersistentData().putLong(TAG_TRADE_DAY, today);
        }
    }
}
