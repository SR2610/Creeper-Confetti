package io.sr26.creeperconfetti.platform;

import io.sr26.creeperconfetti.Constants;
import io.sr26.creeperconfetti.platform.services.IRegistryHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class NeoForgeRegistryHelper implements IRegistryHelper {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Constants.MOD_ID);
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, Constants.MOD_ID);

    @Override
    public Supplier<SoundEvent> registerSound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Constants.MOD_ID, name)));
    }

    @Override
    public void registerTestFunction(String name, Consumer<GameTestHelper> testFunction) {
        TEST_FUNCTIONS.register(name, () -> testFunction);
    }
}
