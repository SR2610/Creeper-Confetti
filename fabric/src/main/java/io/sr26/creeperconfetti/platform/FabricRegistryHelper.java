package io.sr26.creeperconfetti.platform;

import io.sr26.creeperconfetti.Constants;
import io.sr26.creeperconfetti.platform.services.IRegistryHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class FabricRegistryHelper implements IRegistryHelper {
    @Override
    public Supplier<SoundEvent> registerSound(String name) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        SoundEvent event = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
        return () -> event;
    }

    @Override
    public void registerTestFunction(String name, Consumer<GameTestHelper> testFunction) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        Registry.register(BuiltInRegistries.TEST_FUNCTION, id, testFunction);
    }
}
