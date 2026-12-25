package ruby.bamboo.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import ruby.bamboo.BambooMod;

/** 模組清單的「設定」按鈕。 */
@Mod(value = BambooMod.MOD_ID, dist = Dist.CLIENT)
public class BambooClientMod {
    public BambooClientMod(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
