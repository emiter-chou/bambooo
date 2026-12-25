package ruby.bamboo.compat.iris;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.SpringColor;
import ruby.bamboo.block.SpringWaterBlock;
import ruby.bamboo.core.config.SpringClientConfig;
import ruby.bamboo.core.init.BambooBlocks;

/**
 * 光影包以方塊編號表判斷材質，只認得原版方塊。這裡把溫泉水補進表裡，編號沿用水或染色玻璃的。
 * 表由 Iris 建立（見 IrisBlockIdMixin），沒裝 Iris 時什麼都不會發生。
 */
@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class SpringShaderMaterial {
    /** 各維度的光影各有一張表。 */
    private static final List<WeakReference<Object2IntMap<BlockState>>> TABLES = new ArrayList<>();

    private SpringShaderMaterial() {
    }

    public static synchronized void onTableCreated(Object2IntMap<BlockState> ids) {
        TABLES.removeIf(ref -> ref.get() == null);
        TABLES.add(new WeakReference<>(ids));
        fill(ids);
    }

    private static void fill(Object2IntMap<BlockState> ids) {
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState glass = Blocks.STAINED_GLASS.white().defaultBlockState();
        boolean useGlass = SpringClientConfig.CLIENT_SPEC.isLoaded()
                && SpringClientConfig.SHADER_MATERIAL.get() == SpringClientConfig.ShaderMaterial.STAINED_GLASS;
        for (BlockState state : BambooBlocks.SPRING_WATER.get().getStateDefinition().getPossibleStates()) {
            SpringColor color = state.getValue(SpringWaterBlock.COLOR);
            boolean dyed = color != SpringColor.DEFAULT && color != SpringColor.VANILLA;
            BlockState like = useGlass && dyed ? glass : water;
            if (ids.containsKey(like)) {
                ids.put(state, ids.getInt(like));
            } else {
                ids.removeInt(state);
            }
        }
    }

    @SubscribeEvent
    public static void onConfigChanged(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != SpringClientConfig.CLIENT_SPEC) {
            return;
        }
        Minecraft.getInstance().execute(() -> {
            synchronized (SpringShaderMaterial.class) {
                if (TABLES.isEmpty()) {
                    return;
                }
                TABLES.forEach(ref -> {
                    if (ref.get() != null) {
                        fill(ref.get());
                    }
                });
            }
            Minecraft.getInstance().levelExtractor.allChanged();
        });
    }
}
