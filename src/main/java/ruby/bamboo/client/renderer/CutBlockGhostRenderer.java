package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import ruby.bamboo.BambooMod;
import ruby.bamboo.block.entity.CutPart;
import ruby.bamboo.item.CutBlockItem;

/** 手拿切塊時，用綠框標出會擺到哪裡。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class CutBlockGhostRenderer {
    private static final int COLOR = 0xFF66FF66;

    private CutBlockGhostRenderer() {
    }

    @SubscribeEvent
    public static void onSubmit(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        InteractionHand hand = mc.player.getMainHandItem().getItem() instanceof CutBlockItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack held = mc.player.getItemInHand(hand);
        if (!(held.getItem() instanceof CutBlockItem)) {
            return;
        }
        var placement = CutBlockItem.placement(held, new BlockPlaceContext(mc.player, hand, held, hit), hit);
        if (placement == null) {
            return;
        }
        Vec3 offset = Vec3.atLowerCornerOf(placement.pos()).subtract(event.getLevelRenderState().cameraRenderState.pos);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        for (CutPart part : placement.parts()) {
            event.getSubmitNodeCollector().submitShapeOutline(pose, part.shape(), RenderTypes.lines(), COLOR, 2.0F, true);
        }
        pose.popPose();
    }
}
