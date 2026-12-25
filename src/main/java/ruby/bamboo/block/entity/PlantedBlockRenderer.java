package ruby.bamboo.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.block.PlantedBlock;

/** 竹盆與花壇上的植物：方塊類用立體的方塊模型，其餘用物品模型。 */
public class PlantedBlockRenderer implements BlockEntityRenderer<PlantedBlockEntity, PlantedBlockRenderer.PlantedRenderState> {
    private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
    private final BlockModelResolver blockModels;
    private final ItemModelResolver itemModels;

    private static final class Plant {
        final BlockModelRenderState block = new BlockModelRenderState();
        final ItemStackRenderState item = new ItemStackRenderState();
        float x;
        float z;
        float scale;
    }

    public static class PlantedRenderState extends BlockEntityRenderState {
        final List<Plant> plants = new ArrayList<>();
        float height;
    }

    public PlantedBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.blockModels = context.blockModelResolver();
        this.itemModels = context.itemModelResolver();
    }

    @Override
    public PlantedRenderState createRenderState() {
        return new PlantedRenderState();
    }

    @Override
    public void extractRenderState(PlantedBlockEntity be, PlantedRenderState state, float partialTick,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.plants.clear();
        if (!(be.getBlockState().getBlock() instanceof PlantedBlock block)) {
            return;
        }
        state.height = block.plantHeight();
        // 花壇本身不透光，植物長在上面一格
        if (state.height >= 1.0F && be.getLevel() != null) {
            state.lightCoords = LightCoordsUtil.getLightCoords(be.getLevel(), be.getBlockPos().above());
        }
        for (PlantedBlockEntity.PlantEntry e : be.getPlants()) {
            Plant plant = new Plant();
            float[] at = block.toWorld(be.getBlockState(), e.offsetX(), e.offsetZ());
            plant.x = at[0];
            plant.z = at[1];
            plant.scale = e.scale();
            if (e.stack().getItem() instanceof BlockItem item) {
                this.blockModels.update(plant.block, item.getBlock().defaultBlockState(), DISPLAY_CONTEXT);
            }
            if (plant.block.isEmpty()) {
                this.itemModels.updateForTopItem(plant.item, e.stack(), ItemDisplayContext.FIXED, be.getLevel(), null, 0);
            }
            state.plants.add(plant);
        }
    }

    @Override
    public void submit(PlantedRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (Plant plant : state.plants) {
            pose.pushPose();
            if (plant.block.isEmpty()) {
                pose.translate(0.5F + plant.x, state.height + 0.04F, 0.5F + plant.z);
                pose.scale(plant.scale, plant.scale, plant.scale);
                plant.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            } else {
                pose.translate(0.5F + plant.x - 0.5F * plant.scale, state.height, 0.5F + plant.z - 0.5F * plant.scale);
                pose.scale(plant.scale, plant.scale, plant.scale);
                plant.block.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            }
            pose.popPose();
        }
    }
}
