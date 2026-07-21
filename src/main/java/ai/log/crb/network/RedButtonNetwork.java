package ai.log.crb.network;

import ai.log.crb.CreateRedButton;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CreateRedButton.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class RedButtonNetwork {
    private RedButtonNetwork() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(RedButtonInputPayload.TYPE, RedButtonInputPayload.STREAM_CODEC, RedButtonInputPayload::handle);
        registrar.playToServer(RedButtonBindPayload.TYPE, RedButtonBindPayload.STREAM_CODEC, RedButtonBindPayload::handle);
    }
}
