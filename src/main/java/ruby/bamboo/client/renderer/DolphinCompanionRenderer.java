package ruby.bamboo.client.renderer;

import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.item.DyeColor;
import ruby.bamboo.BambooMod;
import ruby.bamboo.entity.companion.DolphinCompanionEntity;

/** 海豚夥伴：灰階貼圖乘上染料顏色。 */
public class DolphinCompanionRenderer extends DolphinRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(BambooMod.MOD_ID, "textures/entity/dolphin_grayscale.png");

    private static final class State extends DolphinRenderState {
        int color = -1;
    }

    public DolphinCompanionRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public DolphinRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Dolphin entity, DolphinRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        if (entity instanceof DolphinCompanionEntity dolphin && state instanceof State colored) {
            colored.color = ARGB.opaque(diffuseColor(dolphin.getDolphinColor()));
        }
    }

    @Override
    public Identifier getTextureLocation(DolphinRenderState state) {
        return TEXTURE;
    }

    @Override
    protected int getModelTint(DolphinRenderState state) {
        return state instanceof State colored ? colored.color : -1;
    }

    private static int diffuseColor(DyeColor dye) {
        return switch (dye) {
            case WHITE -> 0xF9FFFE;
            case ORANGE -> 0xF9801D;
            case MAGENTA -> 0xC74EBD;
            case LIGHT_BLUE -> 0x3AB3DA;
            case YELLOW -> 0xFED83D;
            case LIME -> 0x80C71F;
            case PINK -> 0xF38BAA;
            case GRAY -> 0x474F52;
            case LIGHT_GRAY -> 0x9D9D97;
            case CYAN -> 0x169C9C;
            case PURPLE -> 0x8932B8;
            case BLUE -> 0x3C44AA;
            case BROWN -> 0x835432;
            case GREEN -> 0x5E7C16;
            case RED -> 0xB02E26;
            case BLACK -> 0x1D1D21;
        };
    }
}
