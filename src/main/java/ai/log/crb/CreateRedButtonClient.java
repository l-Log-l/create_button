package ai.log.crb;

import ai.log.crb.client.RedButtonScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = CreateRedButton.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CreateRedButtonClient {
    private CreateRedButtonClient() {}

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(CRBMenus.RED_BUTTON_MENU.get(), RedButtonScreen::new);
    }
}
