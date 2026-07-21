package ai.log.crb;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import ai.log.crb.sound.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(CreateRedButton.MODID)
public class CreateRedButton {

    public static final String MODID = "create_red_button";
    public static final String NAME = "Create: Red Button";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateRedButton(IEventBus modEventBus, ModContainer modContainer) {
        
        CRBRegistrate.REGISTRATE.registerEventListeners(modEventBus);

        CRBItems.register();
        CRBMenus.register(modEventBus);
        CRBCreativeTabs.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
    }
}