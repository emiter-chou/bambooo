package ruby.bamboo.core.wish;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** 玩家許願成功的次數；次數越多，下次觸發越容易落空，睡醒減一。 */
public class WishStorage {
    public static final MapCodec<WishStorage> MAP_CODEC = Codec.INT.optionalFieldOf("wish_count", 0)
            .xmap(WishStorage::new, WishStorage::getCount);

    private int count;

    public WishStorage() {
    }

    private WishStorage(int count) {
        setCount(count);
    }

    public int getCount() {
        return count;
    }

    public void setCount(int v) {
        count = Math.max(0, v);
    }

    public int increment() {
        if (count < Integer.MAX_VALUE) {
            count++;
        }
        return count;
    }

    /** 減一但不低於 0；有減少才回傳 true。 */
    public boolean decrement() {
        if (count > 0) {
            count--;
            return true;
        }
        return false;
    }
}
