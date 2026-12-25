package ruby.bamboo.core.init;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import ruby.bamboo.BambooMod;
import ruby.bamboo.capability.ColoredLightStorage;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.transform.TransformStorage;

public final class BambooAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, BambooMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ColoredLightStorage>> COLORED_LIGHT =
            ATTACHMENTS.register("colored_light", () -> AttachmentType.builder(ColoredLightStorage::new).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SkillStorage>> SKILL_DATA =
            ATTACHMENTS.register("skill_data", () -> AttachmentType.builder(SkillStorage::new)
                    .serialize(SkillStorage.MAP_CODEC)
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TransformStorage>> TRANSFORM_DATA =
            ATTACHMENTS.register("transform_data", () -> AttachmentType.builder(() -> new TransformStorage())
                    .serialize(TransformStorage.MAP_CODEC)
                    .copyOnDeath()
                    .build());

    private BambooAttachments() {
    }
}
