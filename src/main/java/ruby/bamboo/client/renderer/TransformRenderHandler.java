package ruby.bamboo.client.renderer;

import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.parrot.Parrot;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.transform.TransformHelper;
import ruby.bamboo.transform.TransformRegistry;
import ruby.bamboo.util.NbtUtil;

/** 變身外觀：每位玩家各有一隻只供描繪的替身，姿勢、裝備與動畫都跟著玩家。 */
@EventBusSubscriber(modid = BambooMod.MOD_ID, value = Dist.CLIENT)
public final class TransformRenderHandler {
    /** 擷取階段算好的替身狀態，描繪階段直接送出。 */
    public record Disguise(EntityRenderer<LivingEntity, EntityRenderState> renderer, EntityRenderState state,
            float yOff, float scale) {
    }

    public static final ContextKey<Disguise> DISGUISE =
            new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "disguise"));

    private static final class FakeEntry {
        final String id;
        final LivingEntity fake;
        float yOff;

        FakeEntry(String id, LivingEntity fake, float yOff) {
            this.id = id;
            this.fake = fake;
            this.yOff = yOff;
        }
    }

    private static final Map<UUID, FakeEntry> FAKES = new ConcurrentHashMap<>();
    /** 描繪失敗過的種類退回玩家外觀，避免每格重試。 */
    private static final Set<String> FAILED = new HashSet<>();

    private TransformRenderHandler() {
    }

    private static @Nullable FakeEntry entryFor(Player player, String id) {
        FakeEntry entry = FAKES.get(player.getUUID());
        if (entry != null && entry.id.equals(id) && entry.fake.level() == player.level()) {
            return entry;
        }
        var type = NbtUtil.entityType(id);
        if (type.isEmpty() || !(type.get().create(player.level(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true))
                instanceof LivingEntity living)) {
            return null;
        }
        living.setId(-1);
        FakeEntry fresh = new FakeEntry(id, living, TransformRegistry.configOf(id).yOff());
        if (FAKES.size() > 100) {
            FAKES.clear();
        }
        FAKES.put(player.getUUID(), fresh);
        return fresh;
    }

    @SuppressWarnings("unchecked")
    public static @Nullable Disguise extract(Player player, float partialTick) {
        String id = TransformHelper.getId(player);
        if (id.isEmpty() || FAILED.contains(id)) {
            return null;
        }
        try {
            FakeEntry entry = entryFor(player, id);
            if (entry == null) {
                return null;
            }
            TransformRegistry.RaceConfig config = TransformRegistry.configOf(id);
            boolean trueModel = config.mode() == TransformRegistry.RenderMode.TRUE;
            syncFake(entry.fake, player, trueModel);
            var renderer = (EntityRenderer<LivingEntity, EntityRenderState>) (EntityRenderer<?, ?>)
                    Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entry.fake);
            EntityRenderState state = renderer.createRenderState();
            renderer.extractRenderState(entry.fake, state, partialTick);
            return new Disguise(renderer, state, trueModel ? 0.0F : entry.yOff, config.scale());
        } catch (RuntimeException | LinkageError e) {
            fail(id, e);
            return null;
        }
    }

    private static void fail(String id, Throwable e) {
        if (FAILED.add(id)) {
            BambooMod.LOGGER.error("無法描繪變身 {}", id, e);
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        Disguise disguise = event.getRenderState().getRenderData(DISGUISE);
        if (disguise == null) {
            return;
        }
        event.setCanceled(true);
        EntityRenderState state = disguise.state();
        state.lightCoords = event.getRenderState().lightCoords;
        state.nameTag = event.getRenderState().nameTag;
        state.nameTagAttachment = event.getRenderState().nameTagAttachment;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(0.0D, disguise.yOff(), 0.0D);
        poseStack.scale(disguise.scale(), disguise.scale(), disguise.scale());
        try {
            disguise.renderer().submit(state, poseStack, event.getSubmitNodeCollector(), new CameraRenderState());
        } finally {
            poseStack.popPose();
        }
    }

    /** 第一人稱手臂：人形而且有單獨手臂的生物換成牠自己的，其餘（四足、雙手抱胸的村民類）維持玩家的手。 */
    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        var avatar = event.getPlayerRenderState().avatarRenderState;
        Disguise disguise = avatar == null ? null : avatar.getRenderData(DISGUISE);
        if (disguise == null || !(disguise.renderer() instanceof LivingEntityRenderer<?, ?, ?> living)
                || !(disguise.state() instanceof LivingEntityRenderState state)
                || TransformRegistry.configOf(BuiltInRegistries.ENTITY_TYPE.getKey(state.entityType).toString()).mode() != TransformRegistry.RenderMode.TRUE) {
            return;
        }
        boolean right = event.getArm() == HumanoidArm.RIGHT;
        ModelPart root = living.getModel().root();
        String name = right ? "right_arm" : "left_arm";
        if (!root.hasChild(name)) {
            return;
        }
        ModelPart arm = root.getChild(name);
        arm.resetPose();
        arm.visible = true;
        arm.setPos(0.0F, 0.0F, 0.0F);
        arm.setRotation(0.0F, 0.0F, 0.0F);
        // 手臂長短、粗細各不相同：對齊玩家手臂的中心與手掌位置
        float[] box = {Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        arm.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (path.isEmpty()) {
                box[0] = Math.min(box[0], cube.minX);
                box[1] = Math.max(box[1], cube.maxX);
                box[2] = Math.max(box[2], cube.maxY);
            }
        });
        if (box[0] > box[1]) {
            return;
        }
        float side = right ? -1.0F : 1.0F;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(side * 5.0F / 16.0F, 2.0F / 16.0F, 0.0F);
        poseStack.rotate(Axis.ZP, side * -0.1F);
        poseStack.translate((side - (box[0] + box[1]) / 2.0F) / 16.0F, (10.0F - box[2]) / 16.0F, 0.0F);
        event.getSubmitNodeCollector().submitModelPart(arm, poseStack, RenderTypes.entityTranslucent(textureOf(living, state)),
                event.getLightCoords(), OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
        event.setCanceled(true);
    }

    @SuppressWarnings("unchecked")
    private static Identifier textureOf(LivingEntityRenderer<?, ?, ?> renderer, LivingEntityRenderState state) {
        return ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) renderer).getTextureLocation(state);
    }

    /** 替身不會自己 tick，步行與各種族的動作在這裡推進。 */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            FAKES.clear();
            FAILED.clear();
            return;
        }
        FAKES.forEach((uuid, entry) -> {
            Player player = mc.level.getPlayerByUUID(uuid);
            if (player == null || !entry.id.equals(TransformHelper.getId(player)) || entry.fake.level() != mc.level) {
                return;
            }
            entry.fake.walkAnimation.update(player.walkAnimation.speed(), 1.0F, 1.0F);
            tickSpecial(entry, player);
        });
    }

    private static void syncFake(LivingEntity fake, Player player, boolean copyHands) {
        fake.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        fake.xo = player.xo;
        fake.yo = player.yo;
        fake.zo = player.zo;
        fake.yRotO = player.yRotO;
        fake.xRotO = player.xRotO;
        fake.yBodyRot = player.yBodyRot;
        fake.yBodyRotO = player.yBodyRotO;
        fake.yHeadRot = player.yHeadRot;
        fake.yHeadRotO = player.yHeadRotO;
        fake.tickCount = player.tickCount;
        fake.hurtTime = player.hurtTime;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            boolean hidden = slot == EquipmentSlot.OFFHAND || slot == EquipmentSlot.MAINHAND && !copyHands;
            ItemStack stack = hidden ? ItemStack.EMPTY : player.getItemBySlot(slot);
            if (!ItemStack.matches(fake.getItemBySlot(slot), stack)) {
                fake.setItemSlot(slot, stack.copy());
            }
        }
    }

    private static void tickSpecial(FakeEntry entry, Player player) {
        LivingEntity fake = entry.fake;
        if (fake instanceof Parrot parrot) {
            boolean flying = player.walkAnimation.speed() > 0.08F
                    || player.getDeltaMovement().horizontalDistance() > 0.03D;
            parrot.oFlap = parrot.flap;
            parrot.oFlapSpeed = parrot.flapSpeed;
            parrot.flapSpeed = Math.clamp(parrot.flapSpeed + (flying ? 4.0F : -1.0F) * 0.3F, 0.0F, 1.0F);
            parrot.flap += 0.2F + parrot.flapSpeed * 1.8F;
            float target = flying ? 1.0F : 0.0F;
            entry.yOff += (target - entry.yOff) * 0.08F;
            if (Math.abs(target - entry.yOff) < 0.01F) {
                entry.yOff = target;
            }
        } else if (fake instanceof Chicken chicken) {
            boolean airborne = !player.onGround() && !player.isInWater() && !player.isInLava();
            chicken.oFlap = chicken.flap;
            chicken.oFlapSpeed = chicken.flapSpeed;
            chicken.flapSpeed += (airborne ? 4.0F : -1.0F) * 0.3F;
            chicken.flapSpeed = Math.clamp(chicken.flapSpeed, 0.0F, 1.0F);
            if (airborne && chicken.flapping < 1.0F) {
                chicken.flapping = 1.0F;
            }
            chicken.flapping *= 0.9F;
            chicken.flap += chicken.flapping * 2.0F;
        } else if (fake instanceof Squid squid) {
            squid.oldTentacleMovement = squid.tentacleMovement;
            squid.oldTentacleAngle = squid.tentacleAngle;
            float move = player.walkAnimation.speed();
            squid.tentacleMovement += 0.12F + Math.min(move * 0.08F, 0.4F);
            squid.tentacleAngle = 0.55F + (float) Math.sin(player.tickCount * 0.12F) * 0.22F;
            squid.xBodyRotO = squid.xBodyRot;
        } else if (fake instanceof Slime || fake instanceof MagmaCube || fake instanceof Shulker) {
            float base = TransformRegistry.configOf(entry.id).yOff();
            boolean moving = player.walkAnimation.speed() > 0.08F
                    || player.getDeltaMovement().horizontalDistance() > 0.03D;
            if (moving) {
                float amp = (fake instanceof Shulker) ? 0.18F : 0.25F;
                float hop = Math.abs(Mth.sin(player.tickCount * 0.45F)) * amp;
                entry.yOff = base + hop;
            } else {
                entry.yOff += (base - entry.yOff) * 0.3F;
                if (Math.abs(base - entry.yOff) < 0.01F) {
                    entry.yOff = base;
                }
            }
        }
    }
}
