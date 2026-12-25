package ruby.bamboo.client;

import com.google.common.collect.MapMaker;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import ruby.bamboo.BambooMod;
import ruby.bamboo.util.NbtUtil;

/** 描繪公仔用的替身生物。放置的公仔、物品圖示與調整介面共用。 */
public final class FigureDummies {
    /** 以資料物件本身為鍵，不必每格把整份 NBT 拿來比對；公仔消失後項目自動釋放。 */
    private static final Map<CustomData, Entity> BY_DATA = new MapMaker().weakKeys().makeMap();
    private static final Map<String, Entity> WITHOUT_DATA = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();
    private static @Nullable Level cachedLevel;

    private FigureDummies() {
    }

    public record Drawable(EntityRenderer<Entity, EntityRenderState> renderer, EntityRenderState state) {
    }

    public static @Nullable Entity get(Level level, String id, CustomData data) {
        if (cachedLevel != level) {
            BY_DATA.clear();
            WITHOUT_DATA.clear();
            FAILED.clear();
            cachedLevel = level;
        }
        if (FAILED.contains(id)) {
            return null;
        }
        Entity dummy = data.isEmpty() ? WITHOUT_DATA.get(id) : BY_DATA.get(data);
        if (dummy == null) {
            dummy = build(level, id, data);
            if (dummy == null) {
                return null;
            }
            if (data.isEmpty()) {
                WITHOUT_DATA.put(id, dummy);
            } else {
                BY_DATA.put(data, dummy);
            }
        }
        return dummy;
    }

    private static @Nullable Entity build(Level level, String id, CustomData data) {
        try {
            var type = NbtUtil.entityType(id);
            Entity dummy = type.isEmpty() ? null : type.get().create(level, new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true));
            if (!(dummy instanceof LivingEntity living)) {
                FAILED.add(id);
                return null;
            }
            if (!data.isEmpty()) {
                living.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data.copyTag()));
            }
            living.setId(-1);
            // 替身不會 tick；停在 4 可避開女僕模型閉眼的那幾格
            living.tickCount = 4;
            living.setDeltaMovement(Vec3.ZERO);
            living.setPose(Pose.STANDING);
            living.hurtTime = 0;
            living.deathTime = 0;
            living.setCustomName(null);
            if (living instanceof Bat bat) {
                bat.setResting(false);
            } else if (living instanceof Axolotl axolotl) {
                axolotl.setPlayingDead(false);
            } else if (living instanceof Cat cat) {
                cat.setLying(false);
            }
            return living;
        } catch (RuntimeException e) {
            FAILED.add(id);
            BambooMod.LOGGER.error("無法建立公仔替身 {}", id, e);
            return null;
        }
    }

    /** 每次都產生新的描繪狀態，同一個替身可以同時以不同姿勢出現在多處。 */
    @SuppressWarnings("unchecked")
    public static @Nullable Drawable extract(Entity dummy, Vec3 pos, float yaw, CompoundTag pose, int light) {
        try {
            dummy.setPos(pos);
            dummy.xo = dummy.xOld = pos.x;
            dummy.yo = dummy.yOld = pos.y;
            dummy.zo = dummy.zOld = pos.z;
            dummy.setYRot(yaw);
            dummy.yRotO = yaw;
            dummy.setXRot(0.0F);
            dummy.xRotO = 0.0F;
            if (dummy instanceof LivingEntity living) {
                living.yBodyRot = living.yBodyRotO = yaw;
                living.yHeadRot = living.yHeadRotO = yaw;
            }
            var renderer = (EntityRenderer<Entity, EntityRenderState>) (EntityRenderer<?, ?>)
                    Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(dummy);
            EntityRenderState state = renderer.createRenderState();
            renderer.extractRenderState(dummy, state, 0.0F);
            state.lightCoords = light;
            state.nameTag = null;
            state.scoreText = null;
            state.shadowRadius = 0.0F;
            state.shadowPieces.clear();
            state.displayFireAnimation = false;
            state.outlineColor = 0;
            state.setRenderData(FigurePose.KEY, pose);
            return new Drawable(renderer, state);
        } catch (RuntimeException e) {
            String id = net.minecraft.world.entity.EntityType.getKey(dummy.getType()).toString();
            FAILED.add(id);
            BambooMod.LOGGER.error("無法描繪公仔 {}", id, e);
            return null;
        }
    }
}
