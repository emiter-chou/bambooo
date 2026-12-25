package ruby.bamboo.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class KaginawaStateManager {
    public record InputState(boolean reelIn, boolean jump) {
        public static final InputState EMPTY = new InputState(false, false);
    }

    private static final Map<UUID, InputState> STATES = new ConcurrentHashMap<>();

    public static void set(UUID playerId, boolean reelIn, boolean jump) {
        if (!reelIn && !jump) {
            STATES.remove(playerId);
        } else {
            STATES.put(playerId, new InputState(reelIn, jump));
        }
    }

    public static InputState get(UUID playerId) {
        return STATES.getOrDefault(playerId, InputState.EMPTY);
    }

    private KaginawaStateManager() {
    }
}
