package ruby.bamboo.crafting.grind;

import java.util.Optional;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class GrindInput {
    private final Optional<TagKey<Item>> tag;
    private final Item item;
    private final int count;

    private GrindInput(Optional<TagKey<Item>> tag, Item item, int count) {
        this.tag = tag;
        this.item = item;
        this.count = Math.max(1, count);
    }

    public static GrindInput of(Item item, int count) {
        return new GrindInput(Optional.empty(), item, count);
    }

    public static GrindInput ofTag(TagKey<Item> tag, int count) {
        return new GrindInput(Optional.of(tag), Items.AIR, count);
    }

    public boolean isTag() {
        return tag.isPresent();
    }

    public Optional<TagKey<Item>> tag() {
        return tag;
    }

    public Item item() {
        return item;
    }

    public int count() {
        return count;
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return tag.isPresent() ? stack.is(tag.get()) : stack.is(item);
    }
}
