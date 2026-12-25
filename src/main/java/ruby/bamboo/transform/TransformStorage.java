package ruby.bamboo.transform;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

/**
 * 変身状態の保存。空文字 = 人間(未変身)。
 * Entity名で引き直すため Identifier 文字列のみ保持する。
 */
public class TransformStorage {

    public static final MapCodec<TransformStorage> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("entity", "").forGetter(TransformStorage::getEntityId),
            Codec.INT.optionalFieldOf("creeper_fuse", -1).forGetter(TransformStorage::getCreeperFuse),
            Codec.LONG.optionalFieldOf("creeper_cd", 0L).forGetter(TransformStorage::getCreeperCd),
            Codec.LONG.optionalFieldOf("ender_cd", 0L).forGetter(TransformStorage::getEnderCd),
            Codec.LONG.optionalFieldOf("bite_cd", 0L).forGetter(TransformStorage::getBiteCd),
            Codec.LONG.optionalFieldOf("split_cd", 0L).forGetter(TransformStorage::getSplitCd),
            Codec.INT.optionalFieldOf("egg_timer", 0).forGetter(TransformStorage::getEggTimer),
            Codec.STRING.optionalFieldOf("last_food", "").forGetter(TransformStorage::getLastFood),
            Codec.LONG.optionalFieldOf("last_food_tick", -1000L).forGetter(TransformStorage::getLastFoodTick),
            Codec.BOOL.optionalFieldOf("sheared", false).forGetter(TransformStorage::isSheared),
            Codec.BOOL.optionalFieldOf("glide_on", false).forGetter(TransformStorage::isGlideOn),
            // 0.7.0 早期版本的欄位，只讀不寫
            Codec.STRING.optionalFieldOf("type", "").forGetter(s -> "")
    ).apply(i, (entity, fuse, creeperCd, enderCd, biteCd, splitCd, egg, food, foodTick, sheared, glide, oldType) -> {
        TransformStorage s = new TransformStorage();
        s.entityId = entity.isEmpty() && !oldType.isEmpty() && !oldType.equals("none") ? "minecraft:" + oldType : entity;
        s.creeperFuse = fuse;
        s.creeperCd = creeperCd;
        s.enderCd = enderCd;
        s.biteCd = biteCd;
        s.splitCd = splitCd;
        s.eggTimer = egg;
        s.lastFood = food;
        s.lastFoodTick = foodTick;
        s.sheared = sheared;
        s.glideOn = glide;
        return s;
    }));

    /** client 只需要知道變成什麼。 */
    public static final StreamCodec<ByteBuf, TransformStorage> SYNC_CODEC = ByteBufCodecs.STRING_UTF8.map(id -> {
        TransformStorage s = new TransformStorage();
        s.entityId = id;
        return s;
    }, TransformStorage::getEntityId);


    private String entityId = "";
    /** クリーパー自爆の fuse カウント(-1 = 待機中ではない)。 */
    private int creeperFuse = -1;
    private long creeperCd = 0L;
    private long enderCd = 0L;
    private long biteCd = 0L;
    private long splitCd = 0L;
    private int eggTimer = 0;
    private String lastFood = "";
    private long lastFoodTick = -1000L;
    private boolean sheared = false;
    /** 滑空のトグル状態 (true = 滑空有効。地上でOFF・空中スペースで反転)。 */
    private boolean glideOn = false;

    public String getEntityId() {
        return entityId != null ? entityId : "";
    }

    public void setEntityId(String id) {
        this.entityId = id != null ? id : "";
        this.creeperFuse = -1;
        this.sheared = false;
        this.glideOn = false;
    }

    public boolean isHuman() {
        return getEntityId().isEmpty();
    }

    public void clear() {
        setEntityId("");
    }

    public int getCreeperFuse() {
        return creeperFuse;
    }

    public void setCreeperFuse(int v) {
        creeperFuse = v;
    }

    public long getCreeperCd() {
        return creeperCd;
    }

    public void setCreeperCd(long v) {
        creeperCd = v;
    }

    public long getEnderCd() {
        return enderCd;
    }

    public void setEnderCd(long v) {
        enderCd = v;
    }

    public long getBiteCd() {
        return biteCd;
    }

    public void setBiteCd(long v) {
        biteCd = v;
    }

    public long getSplitCd() {
        return splitCd;
    }

    public void setSplitCd(long v) {
        splitCd = v;
    }

    public int getEggTimer() {
        return eggTimer;
    }

    public void setEggTimer(int v) {
        eggTimer = v;
    }

    public String getLastFood() {
        return lastFood;
    }

    public long getLastFoodTick() {
        return lastFoodTick;
    }

    public void setLastFood(String id, long tick) {
        lastFood = id != null ? id : "";
        lastFoodTick = tick;
    }

    public boolean isSheared() {
        return sheared;
    }

    public void setSheared(boolean v) {
        sheared = v;
    }

    public boolean isGlideOn() {
        return glideOn;
    }

    public void setGlideOn(boolean v) {
        glideOn = v;
    }
}
