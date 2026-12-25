package ruby.bamboo.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import ruby.bamboo.capsule.CapsuleTier;
import ruby.bamboo.core.init.BambooDataComponents;
import ruby.bamboo.core.init.BambooEntities;
import ruby.bamboo.core.init.BambooItems;

public class CapsuleBallEntity extends ThrowableItemProjectile {
    private CapsuleTier tier = CapsuleTier.N;

    public CapsuleBallEntity(EntityType<? extends CapsuleBallEntity> type, Level level) {
        super(type, level);
    }

    public CapsuleBallEntity(Level level, LivingEntity owner, ItemStack stack, CapsuleTier tier) {
        super(BambooEntities.CAPSULE_BALL.get(), owner, level, stack);
        this.tier = tier;
    }

    @Override
    protected Item getDefaultItem() {
        return BambooItems.CAPSULE_BALL.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) {
            return;
        }
        Entity target = result.getEntity();
        ServerLevel sl = (ServerLevel) this.level();
        if (target instanceof Mob mob && mob.getMaxHealth() <= 150.0F) {
            float hpRatio = 1.0F - (mob.getHealth() / Math.max(1.0F, mob.getMaxHealth()));
            float chance = Math.min(1.0F, 0.25F + hpRatio * 0.55F + tier.bonusChance);
            if (tier == CapsuleTier.UR || this.random.nextFloat() < chance) {
                String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
                ItemStack fig = new ItemStack(BambooItems.MONSTER_FIGURE.get());
                fig.set(BambooDataComponents.FIGURE_ENTITY_ID.get(), entityId);
                this.spawnAtLocation(sl, fig);
                sl.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.5F);
                if (this.getOwner() instanceof net.minecraft.world.entity.player.Player p) {
                    p.sendOverlayMessage(Component.literal("Captured: " + entityId));
                }
                mob.discard();
                this.discard();
                return;
            }
        }
        this.spawnAtLocation(sl, this.getItem().copy());
        this.discard();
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
        output.putInt("tier", this.tier.ordinal());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.tier = CapsuleTier.byOrdinal(input.getIntOr("tier", 0));
    }
}
