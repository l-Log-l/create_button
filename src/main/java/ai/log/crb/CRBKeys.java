package ai.log.crb;

import java.util.function.BiConsumer;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import ai.log.crb.CreateRedButton;

@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public enum CRBKeys {

    ACTIVATE("activate", GLFW.GLFW_KEY_SPACE, "Activate Linked Red Button");

    private KeyMapping keybind;

    private final String description;
    private final String translation;
    private final int defaultKey;

    CRBKeys(String description, int defaultKey, String translation) {
        this.description = CreateRedButton.MODID + ".keyinfo." + description;
        this.translation = translation;
        this.defaultKey = defaultKey;
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        for (CRBKeys key : values()) {
            key.keybind = new KeyMapping(
                key.description,
                key.defaultKey,
                CreateRedButton.NAME
            );

            event.register(key.keybind);
        }
    }

    public boolean isPressed() {
        return keybind != null && keybind.isDown();
    }

    public KeyMapping getKeybind() {
        return keybind;
    }

    public static void provideLang(BiConsumer<String, String> consumer) {
        for (CRBKeys key : values()) {
            consumer.accept(key.description, key.translation);
        }
    }
}