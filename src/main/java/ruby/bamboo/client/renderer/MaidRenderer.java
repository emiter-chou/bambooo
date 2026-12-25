package ruby.bamboo.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.client.model.MaidModel;
import ruby.bamboo.client.model.VillagerHatModel;
import ruby.bamboo.core.init.BambooItems;

/** 穿上女僕裝的村民：攔下原版村民的繪製，改用女僕模型、配件、職業帽子與手持物。 */
@EventBusSubscriber(value = Dist.CLIENT)
public class MaidRenderer extends LivingEntityRenderer<Villager, VillagerRenderState, MaidModel> {
    private static final ContextKey<HeldItems> HELD = new ContextKey<>(id("maid_held_items"));
    private static final Set<String> ACCESSORIES = Set.of("white", "black", "green");
    private static final Set<String> HATTED = Set.of("armorer", "butcher", "cartographer", "cleric", "farmer",
            "fisherman", "fletcher", "librarian", "shepherd");

    private static @Nullable MaidRenderer instance;

    /** 有這份資料就代表村民穿著女僕裝。 */
    private record HeldItems(ItemStackRenderState right, ItemStackRenderState left) {
    }

    public MaidRenderer(EntityRendererProvider.Context context) {
        super(context, new MaidModel(MaidModel.Pass.BODY), 0.4F);
        this.addLayer(new AccessoryLayer(this));
        this.addLayer(new HeldItemLayer(this));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, path);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        instance = new MaidRenderer(event.getContext());
    }

    @SubscribeEvent
    public static void onRegisterModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(VillagerRenderer.class, (villager, state) -> {
            HeldItems held = null;
            if (instance != null && villager.getItemBySlot(EquipmentSlot.CHEST).is(BambooItems.MAID_CLOTHES.get())) {
                held = new HeldItems(new ItemStackRenderState(), new ItemStackRenderState());
                instance.itemModelResolver.updateForLiving(held.right, villager.getItemHeldByArm(HumanoidArm.RIGHT),
                        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, villager);
                instance.itemModelResolver.updateForLiving(held.left, villager.getItemHeldByArm(HumanoidArm.LEFT),
                        ItemDisplayContext.THIRD_PERSON_LEFT_HAND, villager);
            }
            state.setRenderData(HELD, held);
            state.setRenderData(MaidModel.SITTING, villager.isPassenger());
        });
    }

    @SubscribeEvent
    public static void onRenderVillager(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (instance != null && event.getRenderer() instanceof VillagerRenderer
                && event.getRenderState() instanceof VillagerRenderState state && state.getRenderData(HELD) != null) {
            event.setCanceled(true);
            instance.submit(state, event.getPoseStack(), event.getSubmitNodeCollector(),
                    Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState);
        }
    }

    @Override
    public VillagerRenderState createRenderState() {
        return new VillagerRenderState();
    }

    @Override
    protected void scale(VillagerRenderState state, PoseStack poseStack) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    private static String profession(VillagerRenderState state) {
        return state.villagerData == null ? "none"
                : state.villagerData.profession().unwrapKey().map(k -> k.identifier().getPath()).orElse("none");
    }

    /** 衣服顏色依職業。 */
    private static String color(VillagerRenderState state) {
        return switch (profession(state)) {
            case "weaponsmith" -> "red";
            case "toolsmith" -> "yellow";
            case "mason" -> "black";
            case "leatherworker" -> "brown";
            case "asobinin" -> "green";
            case "fish_collector" -> "blue";
            default -> "white";
        };
    }

    @Override
    public Identifier getTextureLocation(VillagerRenderState state) {
        return id("textures/entity/maid/maid_" + color(state) + ".png");
    }

    /** 呆毛、眼鏡與職業帽子。 */
    private static final class AccessoryLayer extends RenderLayer<VillagerRenderState, MaidModel> {
        private final MaidModel accessories = new MaidModel(MaidModel.Pass.ACCESSORY);
        private final MaidModel lens = new MaidModel(MaidModel.Pass.LENS);
        private final VillagerHatModel hat = new VillagerHatModel();

        AccessoryLayer(RenderLayerParent<VillagerRenderState, MaidModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state, float yRot, float xRot) {
            if (state.isInvisible) {
                return;
            }
            if (ACCESSORIES.contains(color(state))) {
                Identifier texture = id("textures/entity/maid/maid_acc_" + color(state) + ".png");
                renderColoredCutoutModel(this.accessories, texture, pose, collector, light, state, -1, 1);
                collector.order(2).submitModel(this.lens, state, pose, RenderTypes.entityTranslucent(texture), light,
                        getOverlayCoords(state, 0.0F), -1, null, state.outlineColor);
            }
            if (HATTED.contains(profession(state))) {
                renderColoredCutoutModel(this.hat, Identifier.withDefaultNamespace("textures/entity/villager/profession/" + profession(state) + ".png"),
                        pose, collector, light, state, -1, 1);
            }
        }
    }

    private static final class HeldItemLayer extends RenderLayer<VillagerRenderState, MaidModel> {
        HeldItemLayer(RenderLayerParent<VillagerRenderState, MaidModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state, float yRot, float xRot) {
            HeldItems held = state.getRenderData(HELD);
            if (held != null) {
                this.submitItem(held.right, HumanoidArm.RIGHT, pose, collector, light, state);
                this.submitItem(held.left, HumanoidArm.LEFT, pose, collector, light, state);
            }
        }

        private void submitItem(ItemStackRenderState item, HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light, VillagerRenderState state) {
            if (item.isEmpty()) {
                return;
            }
            pose.pushPose();
            (arm == HumanoidArm.LEFT ? this.getParentModel().leftArm : this.getParentModel().rightArm).translateAndRotate(pose);
            pose.rotateDegrees(Axis.XP, -90.0F);
            pose.rotateDegrees(Axis.YP, 180.0F);
            pose.translate((arm == HumanoidArm.LEFT ? -1.0F : 1.0F) / 16.0F, 0.125F, -0.625F);
            item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
    }
}
