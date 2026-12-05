package io.sr26.creeperconfetti;

import io.sr26.creeperconfetti.client.CreeperConfettiConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class CreeperConfettiClient {
    public CreeperConfettiClient(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parent) -> new ConfigurationScreen(modContainer, parent, CreeperConfettiConfigScreen::createSectionScreen)
        );
    }
}
