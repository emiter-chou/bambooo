package ruby.bamboo.core.init;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.CapsuleBallEntity;
import ruby.bamboo.entity.ChairEntity;
import ruby.bamboo.entity.FigureEntity;
import ruby.bamboo.entity.FirecrackerEntity;
import ruby.bamboo.entity.FireflyEntity;
import ruby.bamboo.entity.FishingBobberEntity;
import ruby.bamboo.entity.KaginawaHookEntity;
import ruby.bamboo.entity.KakezikuEntity;
import ruby.bamboo.entity.ShurikenEntity;
import ruby.bamboo.entity.WindEntity;
import ruby.bamboo.entity.ZabutonEntity;
import ruby.bamboo.entity.arrow.BambooArrowEntity;
import ruby.bamboo.entity.arrow.ExplodeArrowEntity;
import ruby.bamboo.entity.arrow.LightArrowEntity;
import ruby.bamboo.entity.arrow.TorchArrowEntity;
import ruby.bamboo.entity.companion.DolphinCompanionEntity;
import ruby.bamboo.entity.companion.LlamaCompanionEntity;

@EventBusSubscriber(modid = BambooMod.MOD_ID)
public final class BambooEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(BambooMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<KakezikuEntity>> KAKEZIKU = ENTITIES.registerEntityType(
            "kakeziku", KakezikuEntity::new, MobCategory.MISC,
            b -> b.sized(1.0F, 1.0F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE));

    public static final DeferredHolder<EntityType<?>, EntityType<ChairEntity>> HUTON_CHAIR = ENTITIES.registerEntityType(
            "huton_chair", ChairEntity::new, MobCategory.MISC,
            b -> b.sized(0.3F, 0.3F).clientTrackingRange(10).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<KaginawaHookEntity>> KAGINAWA_HOOK = ENTITIES.registerEntityType(
            "kaginawa_hook", KaginawaHookEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(64).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<WindEntity>> WIND = ENTITIES.registerEntityType(
            "wind", WindEntity::new, MobCategory.MISC,
            b -> b.sized(5.0F, 5.0F).clientTrackingRange(64).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<BambooArrowEntity>> BAMBOO_ARROW = ENTITIES.registerEntityType(
            "bamboo_arrow", BambooArrowEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<TorchArrowEntity>> TORCH_ARROW = ENTITIES.registerEntityType(
            "torch_arrow", TorchArrowEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<LightArrowEntity>> LIGHT_ARROW = ENTITIES.registerEntityType(
            "light_arrow", LightArrowEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<ExplodeArrowEntity>> EXPLODE_ARROW = ENTITIES.registerEntityType(
            "explode_arrow", ExplodeArrowEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<ShurikenEntity>> SHURIKEN = ENTITIES.registerEntityType(
            "shuriken", ShurikenEntity::new, MobCategory.MISC,
            b -> b.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<FirecrackerEntity>> FIRECRACKER = ENTITIES.registerEntityType(
            "firecracker", FirecrackerEntity::new, MobCategory.MISC,
            b -> b.sized(0.25F, 0.25F).clientTrackingRange(10).updateInterval(2));

    public static final DeferredHolder<EntityType<?>, EntityType<ZabutonEntity>> ZABUTON = ENTITIES.registerEntityType(
            "zabuton", ZabutonEntity::new, MobCategory.MISC,
            b -> b.sized(1.0F, 0.125F).clientTrackingRange(10).updateInterval(1));

    // === Wave 5 ===
    public static final DeferredHolder<EntityType<?>, EntityType<FishingBobberEntity>> FISHING_BOBBER = ENTITIES.registerEntityType(
            "fishing_bobber", FishingBobberEntity::new, MobCategory.MISC,
            b -> b.sized(0.25F, 0.25F).clientTrackingRange(64).updateInterval(2));

    public static final DeferredHolder<EntityType<?>, EntityType<CapsuleBallEntity>> CAPSULE_BALL = ENTITIES.registerEntityType(
            "capsule_ball", CapsuleBallEntity::new, MobCategory.MISC,
            b -> b.sized(0.25F, 0.25F).clientTrackingRange(64).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<FigureEntity>> FIGURE = ENTITIES.registerEntityType(
            "figure", FigureEntity::new, MobCategory.MISC,
            b -> b.sized(1.0F, 1.0F).clientTrackingRange(64).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<FireflyEntity>> FIREFLY = ENTITIES.registerEntityType(
            "firefly", FireflyEntity::new, MobCategory.AMBIENT,
            b -> b.sized(0.4F, 0.4F).clientTrackingRange(10).updateInterval(2));

    public static final DeferredHolder<EntityType<?>, EntityType<DolphinCompanionEntity>> DOLPHIN_COMPANION = ENTITIES.registerEntityType(
            "dolphin_companion", DolphinCompanionEntity::new, MobCategory.CREATURE,
            b -> b.sized(0.9F, 0.6F).eyeHeight(0.3F).clientTrackingRange(10).updateInterval(1));

    public static final DeferredHolder<EntityType<?>, EntityType<LlamaCompanionEntity>> LLAMA_COMPANION = ENTITIES.registerEntityType(
            "llama_companion", LlamaCompanionEntity::new, MobCategory.CREATURE,
            // 座位與眼睛高度同原版駱馬；不寫座位會坐在碰撞箱頂端，看起來像飄著
            b -> b.sized(0.9F, 1.87F).eyeHeight(1.7765F).passengerAttachments(new Vec3(0.0, 1.37, -0.3))
                    .clientTrackingRange(10).updateInterval(1));

    @SubscribeEvent
    public static void onAttributeCreate(EntityAttributeCreationEvent event) {
        event.put(FIREFLY.get(), FireflyEntity.createAttributes().build());
        event.put(DOLPHIN_COMPANION.get(), DolphinCompanionEntity.createAttributes().build());
        event.put(LLAMA_COMPANION.get(), LlamaCompanionEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(FIREFLY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                FireflyEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static final DeferredRegister<EntityDataSerializer<?>> DATA_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, BambooMod.MOD_ID);

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<CustomData>> CUSTOM_DATA_SERIALIZER =
            DATA_SERIALIZERS.register("custom_data", () -> EntityDataSerializer.forValueType(CustomData.STREAM_CODEC));

    private BambooEntities() {
    }
}
