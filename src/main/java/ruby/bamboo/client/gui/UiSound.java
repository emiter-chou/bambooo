package ruby.bamboo.client.gui;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

/** 介面音效；音量與 1.20.1 的預設相同。 */
public final class UiSound {
    private UiSound() {
    }

    public static SimpleSoundInstance of(SoundEvent sound, float pitch) {
        return of(Holder.direct(sound), pitch);
    }

    public static SimpleSoundInstance of(SoundEvent sound, float pitch, float volume) {
        return SimpleSoundInstance.forUI(Holder.direct(sound), pitch, volume);
    }

    public static SimpleSoundInstance of(Holder<SoundEvent> sound, float pitch) {
        return SimpleSoundInstance.forUI(sound, pitch, 0.25F);
    }
}
