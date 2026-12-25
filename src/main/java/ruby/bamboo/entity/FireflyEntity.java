package ruby.bamboo.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ruby.bamboo.core.init.BambooItems;

public class FireflyEntity extends PathfinderMob {
    public FireflyEntity(EntityType<? extends FireflyEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount % 25 == 0) {
            double dx = (this.random.nextDouble() - 0.5D) * 0.14D;
            double dy = (this.random.nextDouble() - 0.45D) * 0.08D;
            double dz = (this.random.nextDouble() - 0.5D) * 0.14D;
            this.setDeltaMovement(dx, dy, dz);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.GLASS_BOTTLE)) {
            if (!this.level().isClientSide()) {
                if (!player.isCreative()) {
                    held.shrink(1);
                }
                ItemStack bottle = new ItemStack(BambooItems.FIREFLY_BOTTLE.get());
                if (!player.getInventory().add(bottle)) {
                    player.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), bottle);
                }
                this.discard();
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
}
