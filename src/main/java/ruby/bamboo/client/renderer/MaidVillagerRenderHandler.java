package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.client.model.MaidModel;

@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class MaidVillagerRenderHandler {
    public static final ContextKey<Boolean> MAID_FLAG =
            new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "is_maid"));
    public static final ContextKey<String> MAID_PROF =
            new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "maid_profession"));

    private static @Nullable MaidModel maidModel;

    private MaidVillagerRenderHandler() {
    }

    private static String bodySuffix(String prof) {
        if (prof == null) {
            return "white";
        }
        return switch (prof) {
            case "weaponsmith" -> "red";
            case "toolsmith" -> "yellow";
            case "mason" -> "black";
            case "leatherworker" -> "brown";
            case "asobinin" -> "green";
            case "fish_collector" -> "blue";
            default -> "white";
        };
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        if (!Boolean.TRUE.equals(state.getRenderData(MAID_FLAG))) {
            return;
        }
        event.setCanceled(true);
        if (maidModel == null) {
            maidModel = new MaidModel(MaidModel.createBodyLayer().bakeRoot());
        }
        String suffix = bodySuffix(state.getRenderData(MAID_PROF));
        Identifier bodyTex = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID,
                "textures/entity/maid/maid_" + suffix + ".png");

        PoseStack poseStack = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        float s = state.isBaby ? 0.5F * 0.9375F : 0.9375F;
        poseStack.scale(s, s, s);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        collector.submitModel(maidModel, state, poseStack, RenderTypes.entityCutout(bodyTex),
                state.lightCoords, overlay, -1, null, state.outlineColor);
        poseStack.popPose();
    }
}
