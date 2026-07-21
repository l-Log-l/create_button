package ai.log.crb;

import ai.log.crb.menu.RedButtonMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CRBMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, CreateRedButton.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<RedButtonMenu>> RED_BUTTON_MENU =
            MENUS.register("linked_red_button",
                    () -> IMenuTypeExtension.create(RedButtonMenu::new));

    public static void register(net.neoforged.bus.api.IEventBus bus) {
        MENUS.register(bus);
    }
}