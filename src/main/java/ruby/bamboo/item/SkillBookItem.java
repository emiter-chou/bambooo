package ruby.bamboo.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ruby.bamboo.core.init.BambooAttachments;
import ruby.bamboo.skill.SkillStorage;
import ruby.bamboo.skill.SkillType;

public class SkillBookItem extends Item {
    private final SkillType skillType;

    public SkillBookItem(SkillType skillType, Item.Properties properties) {
        super(properties.durability(5));
        this.skillType = skillType;
    }

    public SkillType getSkillType() {
        return skillType;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            SkillStorage storage = player.getData(BambooAttachments.SKILL_DATA.get());
            boolean up = storage.addXp(skillType, 60);
            int lvl = storage.getLevel(skillType);
            player.sendOverlayMessage(Component.literal(
                    skillType.getId().toUpperCase() + (up ? " LEVEL UP! Lv." : " +60 XP (Lv.") + lvl + ")"));
            if (up) {
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.1F);
            } else {
                level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.7F, 1.1F);
            }
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
