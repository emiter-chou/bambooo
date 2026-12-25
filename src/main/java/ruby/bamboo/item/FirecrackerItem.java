package ruby.bamboo.item;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.FirecrackerEntity;

public class FirecrackerItem extends Item implements ProjectileItem {
    public static final ResourceKey<List<DispenseBehavior>> DISPENSE_BEHAVIOR = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "firecracker"));

    public enum Type {
        /** 小: 導火線20tick、威力2.0、ブロック破壊なし */
        S(0, 20, 2.0F, false, false, false, 0.5F),
        /** 中: 導火線80tick、威力4.0(TNT相当)、通常破壊 */
        M(1, 80, 4.0F, true, false, false, 0.75F),
        /** 大: 導火線80tick、威力4.0、耐爆性無視 (破壊不能は壊さない) */
        L(2, 80, 3.0F, true, true, false, 1.0F),
        /** 中・粘着: Mに固着能力を追加 */
        M_STICKY(3, 80, 4.0F, true, false, true, 0.75F),
        /** 大・粘着: Lに固着能力を追加 */
        L_STICKY(4, 80, 3.0F, true, true, true, 1.0F);

        public final int id;
        /** 投擲から爆発までのtick数 */
        public final int fuseTicks;
        /** 爆発威力 (TNT=4.0) */
        public final float power;
        /** ブロックを破壊するか (false=S: エフェクトと音だけ) */
        public final boolean breaksBlocks;
        /** ブロックの耐爆性を無視するか (L系のみ) */
        public final boolean ignoreResistance;
        /** ブロック・エンティティに固着するか */
        public final boolean sticky;
        /** ワールド描画時のスケール (旧RenderSphereのLVスケール相当) */
        public final float renderScale;

        Type(int id, int fuseTicks, float power, boolean breaksBlocks, boolean ignoreResistance, boolean sticky, float renderScale) {
            this.id = id;
            this.fuseTicks = fuseTicks;
            this.power = power;
            this.breaksBlocks = breaksBlocks;
            this.ignoreResistance = ignoreResistance;
            this.sticky = sticky;
            this.renderScale = renderScale;
        }

        public static Type fromId(int id) {
            for (Type t : values()) {
                if (t.id == id) {
                    return t;
                }
            }
            return S;
        }

        public static Type fromStack(ItemStack stack) {
            if (stack.getItem() instanceof FirecrackerItem item) {
                return item.type;
            }
            return S;
        }
    }

    private final Type type;

    public FirecrackerItem(Type type, Item.Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return new FirecrackerEntity(level, position.x(), position.y(), position.z(), stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F,
                0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide()) {
            FirecrackerEntity entity = new FirecrackerEntity(level, player, stack);
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(entity);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.6F, 1.2F);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
