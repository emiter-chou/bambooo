package ruby.bamboo.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class ShurikenEntity extends ThrowableItemProjectile {
    private float damage = 2.0F;
    private int poisonLevel = 0;
    private int critLevel = 0;
    private int pickpocketLevel = 0;

    public ShurikenEntity(EntityType<? extends ShurikenEntity> type, Level level) {
        super(type, level);
    }

    public ShurikenEntity(Level level, LivingEntity owner, ItemStack stack, float damage) {
        super(BambooEntities.SHURIKEN.get(), owner, level, stack);
        this.damage = damage;
    }

    public void setEnchantLevels(int poisonLevel, int critLevel, int pickpocketLevel) {
        this.poisonLevel = poisonLevel;
        this.critLevel = critLevel;
        this.pickpocketLevel = pickpocketLevel;
    }

    @Override
    protected Item getDefaultItem() {
        return BambooItems.SHURIKEN_STONE.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (this.level() instanceof ServerLevel sl) {
            float dmg = this.damage;
            if (this.critLevel > 0 && this.random.nextFloat() < 0.15F * this.critLevel) {
                dmg *= 1.5F;
            }
            target.hurtServer(sl, this.damageSources().thrown(this, this.getOwner()), dmg);
            if (target instanceof LivingEntity living) {
                if (this.poisonLevel > 0) {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * this.poisonLevel, Math.max(0, this.poisonLevel - 1)));
                }
                if (this.pickpocketLevel > 0 && this.random.nextFloat() < 0.10F * this.pickpocketLevel) {
                    ItemStack loot = this.random.nextBoolean() ? new ItemStack(Items.GOLD_NUGGET) : new ItemStack(Items.EMERALD);
                    living.spawnAtLocation(sl, loot);
                }
            }
        }
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            this.spawnAtLocation((ServerLevel) this.level(), this.getItem().copy());
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("damage", this.damage);
        output.putInt("poisonLevel", this.poisonLevel);
        output.putInt("critLevel", this.critLevel);
        output.putInt("pickpocketLevel", this.pickpocketLevel);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.damage = input.getFloatOr("damage", 2.0F);
        this.poisonLevel = input.getIntOr("poisonLevel", 0);
        this.critLevel = input.getIntOr("critLevel", 0);
        this.pickpocketLevel = input.getIntOr("pickpocketLevel", 0);
    }
}
