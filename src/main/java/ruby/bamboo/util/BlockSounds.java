package ruby.bamboo.util;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundCollection;
import net.minecraft.world.level.block.state.BlockState;

/** 26.4.1 的方塊音效改成資料驅動且可能不存在，這裡統一補預設值。 */
public final class BlockSounds {
    private BlockSounds() {
    }

    public static SoundEvent breakOf(BlockSoundCollection<Optional<Holder<SoundEvent>>> set) {
        return value(set.breakSound());
    }

    public static SoundEvent placeOf(BlockSoundCollection<Optional<Holder<SoundEvent>>> set) {
        return value(set.placeSound());
    }

    public static SoundEvent stepOf(BlockSoundCollection<Optional<Holder<SoundEvent>>> set) {
        return value(set.stepSound());
    }

    public static SoundEvent hit(LevelReader level, BlockPos pos, BlockState state) {
        return state.getSoundsAsHolder(level).map(h -> value(h.value().hitSound())).orElseGet(() -> value(SoundEvents.WOOD.hitSound()));
    }

    public static SoundEvent place(LevelReader level, BlockPos pos, BlockState state) {
        return state.getSoundsAsHolder(level).map(h -> value(h.value().placeSound())).orElseGet(() -> value(SoundEvents.WOOD.placeSound()));
    }

    public static SoundEvent breaking(LevelReader level, BlockPos pos, BlockState state) {
        return state.getSoundsAsHolder(level).map(h -> value(h.value().breakSound())).orElseGet(() -> value(SoundEvents.WOOD.breakSound()));
    }

    private static SoundEvent value(Optional<Holder<SoundEvent>> sound) {
        return sound.map(Holder::value).orElse(SoundEvents.STONE_BUTTON_CLICK_OFF);
    }
}
