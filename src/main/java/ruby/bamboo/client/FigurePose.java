package ruby.bamboo.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import ruby.bamboo.BambooMod;
import ruby.bamboo.mixin.client.ModelPartAccessor;

/** 公仔的關節角度：{部位: [x, y, z]}，單位是度，疊加在模型原本的角度上。 */
public final class FigurePose {
    public static final ContextKey<CompoundTag> KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "figure_pose"));

    private static final List<String> COMMON = List.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg");

    private FigurePose() {
    }

    public record Part(String key, String label, ModelPart part) {
    }

    /** 可以各自轉動的部位。子部位（例如雞喙）跟著父部位動，所以不另外列出。 */
    public static List<Part> parts(Model<?> model) {
        ModelPart at = model.root();
        String prefix = "";
        Map<String, ModelPart> children = children(at);
        // 有些模型整個掛在單一的骨架節點底下，往下找到真正分岔的那一層
        while (children.size() == 1) {
            var only = children.entrySet().iterator().next();
            if (children(only.getValue()).isEmpty()) {
                break;
            }
            prefix += only.getKey() + "/";
            children = children(only.getValue());
        }
        List<Part> parts = new ArrayList<>();
        for (var e : children.entrySet()) {
            parts.add(new Part(prefix + e.getKey(), e.getKey(), e.getValue()));
        }
        parts.sort(java.util.Comparator.<Part>comparingInt(p -> {
            int i = COMMON.indexOf(p.label());
            return i < 0 ? COMMON.size() : i;
        }).thenComparing(Part::key));
        return parts;
    }

    private static Map<String, ModelPart> children(ModelPart part) {
        return ((ModelPartAccessor) (Object) part).bamboomod$children();
    }

    public static void applyFrom(Model<?> model, Object state) {
        if (state instanceof EntityRenderState entity) {
            CompoundTag pose = entity.getRenderData(KEY);
            if (pose != null && !pose.isEmpty()) {
                apply(model, pose);
            }
        }
    }

    private static void apply(Model<?> model, CompoundTag pose) {
        for (var e : fromTag(pose).entrySet()) {
            ModelPart part = model.root();
            for (String name : e.getKey().split("/")) {
                part = part.hasChild(name) ? part.getChild(name) : null;
                if (part == null) {
                    break;
                }
            }
            if (part != null) {
                float[] v = e.getValue();
                part.xRot += (float) Math.toRadians(v[0]);
                part.yRot += (float) Math.toRadians(v[1]);
                part.zRot += (float) Math.toRadians(v[2]);
            }
        }
    }

    public static CompoundTag toTag(Map<String, float[]> angles) {
        CompoundTag tag = new CompoundTag();
        angles.forEach((key, v) -> {
            if (v[0] != 0.0F || v[1] != 0.0F || v[2] != 0.0F) {
                ListTag list = new ListTag();
                for (float f : v) {
                    list.add(FloatTag.valueOf(f));
                }
                tag.put(key, list);
            }
        });
        return tag;
    }

    public static Map<String, float[]> fromTag(CompoundTag pose) {
        Map<String, float[]> out = new LinkedHashMap<>();
        for (String key : pose.keySet()) {
            ListTag list = pose.getListOrEmpty(key);
            if (list.size() == 3) {
                out.put(key, new float[]{list.getFloatOr(0, 0.0F), list.getFloatOr(1, 0.0F), list.getFloatOr(2, 0.0F)});
            }
        }
        return out;
    }
}
