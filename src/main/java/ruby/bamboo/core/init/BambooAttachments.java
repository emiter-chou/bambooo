package ruby.bamboo.core.init;

import ruby.bamboo.core.wish.WishStorage;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import ruby.bamboo.BambooMod;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.transform.TransformStorage;

public final class BambooAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, BambooMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SkillStorage>> SKILL_DATA =
            ATTACHMENTS.register("skill_data", () -> AttachmentType.builder(SkillStorage::new)
                    .serialize(SkillStorage.MAP_CODEC)
                    .copyOnDeath()
                    // 只有本人的 HUD／挖掘速度預測會用到
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodec(SkillStorage.MAP_CODEC.codec(), NbtAccounter::unlimitedHeap))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TransformStorage>> TRANSFORM_DATA =
            ATTACHMENTS.register("transform_data", () -> AttachmentType.builder(() -> new TransformStorage())
                    .serialize(TransformStorage.MAP_CODEC)
                    .copyOnDeath()
                    // 其他玩家也要看到變身外觀
                    .sync(TransformStorage.SYNC_CODEC)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<WishStorage>> WISH_DATA =
            ATTACHMENTS.register("wish_data", () -> AttachmentType.builder(() -> new WishStorage())
                    .serialize(WishStorage.MAP_CODEC)
                    .copyOnDeath()
                    .build());

    private BambooAttachments() {
    }
}
