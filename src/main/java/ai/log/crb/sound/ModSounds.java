package ai.log.crb.sound;

import ai.log.crb.CreateRedButton;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, CreateRedButton.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CLICK =
            register("click");

    public static final DeferredHolder<SoundEvent, SoundEvent> S_ON =
            register("s_on");

    public static final DeferredHolder<SoundEvent, SoundEvent> S_OFF =
            register("s_off");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        ResourceLocation.fromNamespaceAndPath(CreateRedButton.MODID, name)));
    }
}