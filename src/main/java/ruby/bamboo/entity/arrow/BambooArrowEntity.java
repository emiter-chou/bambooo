package ruby.bamboo.entity.arrow;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import org.jspecify.annotations.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

/**
 * 竹矢 (旧 EntityBambooArrow)。
 * <p>
 * 連射 (barrage): 命中後も残数がある間、追従矢を spawn する。
 * 追従矢はダメージ×0.7、命中対象の無敵時間をリセットして連続ヒットさせる。
 */
public class BambooArrowEntity extends AbstractArrow {

    /** 残り追従本数 */
    private int barrage;
    /** 追従矢の初速 (発射時の power を引き継ぐ) */
    private double followPower = 1.0D;
    /** 父類別的基礎傷害是 private，追加箭要用，所以自己記一份。 */
    private double baseDamage = 2.0D;
    private int punch;

    public BambooArrowEntity(EntityType<? extends BambooArrowEntity> type, Level level) {
        super(type, level);
    }

    public BambooArrowEntity(Level level, LivingEntity shooter, @Nullable ItemStack weapon) {
        super(BambooEntities.BAMBOO_ARROW.get(), shooter, level, new ItemStack(BambooItems.BAMBOO_ARROW.get()), weapon);
    }

    public BambooArrowEntity setBarrage(int count, double power) {
        this.barrage = count;
        this.followPower = power;
        return this;
    }

    public int getBarrage() {
        return this.barrage;
    }

    @Override
    public void tick() {
        super.tick();

        // 追従矢 spawn (旧 postUpdate 相当)
        // 命中で即消滅させず、barrage が尽きるまで次々に撃ち出す
        if (!this.level().isClientSide() && this.barrage > 0 && !this.isInGround()) {
            this.barrage--;
            BambooArrowEntity follow = new BambooArrowEntity(BambooEntities.BAMBOO_ARROW.get(), this.level());
            follow.setOwner(this.getOwner());
            follow.copyPosition(this);
            follow.shoot(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z,
                    1.0F, 0.0F);
            follow.setCritArrow(this.isCritArrow());
            follow.setBaseDamage(this.baseDamage * 0.7D);
            follow.punch = this.punch;
            if (this.isOnFire()) {
                follow.igniteForSeconds(100.0F);
            }
            follow.pickup = Pickup.ALLOWED;
            follow.setNoGravity(this.isNoGravity());
            follow.setBarrage(0, this.followPower);
            this.level().addFreshEntity(follow);
            // 発射音 (旧 playSound 相当)
            this.playSound(SoundEvents.ARROW_SHOOT, 1.0F,
                    1.0F / (this.random.nextFloat() * 0.4F + 1.2F) + (float) this.followPower * 0.5F);
        }
    }

    /**
     * 無敵時間無視で連続ヒットさせる (旧 onEntityHit の hurtResistantTime=0 相当)。
     * AbstractArrow#onHitEntity のダメージ処理後に呼ばれる doPostHurtEffects で
     * invulnerableTime を 0 に戻す。
     */
    @Override
    public void setBaseDamage(double damage) {
        super.setBaseDamage(damage);
        this.baseDamage = damage;
    }

    public double getArrowDamage() {
        return this.baseDamage;
    }

    public void setPunch(int level) {
        this.punch = level;
    }

    @Override
    protected void doKnockback(LivingEntity target, DamageSource source) {
        if (this.punch > 0) {
            Vec3 push = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale(this.punch * 0.6D);
            target.push(push.x, 0.1D, push.z);
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        target.setInvulnerableTime(0);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(BambooItems.BAMBOO_ARROW.get());
    }
}
