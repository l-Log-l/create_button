package ai.log.crb.menu;

import ai.log.crb.CRBItems;
import ai.log.crb.CRBMenus;
import ai.log.crb.CreateRedButton;
import ai.log.crb.item.LinkedRedButtonItem;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.gui.menu.HeldItemGhostItemMenu;
import com.simibubi.create.foundation.item.ItemHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RedButtonMenu extends HeldItemGhostItemMenu {
    public RedButtonMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extraData) {
        super(CRBMenus.RED_BUTTON_MENU.get(), id, inventory, extraData);
    }

    public RedButtonMenu(int id, Inventory inventory, ItemStack controller) {
        super(CRBMenus.RED_BUTTON_MENU.get(), id, inventory, controller);
    }

    @Override
    protected ItemStackHandler createGhostInventory() {
        return LinkedRedButtonItem.getFrequencyItems(contentHolder);
    }

    @Override
    protected void addSlots() {
        addPlayerSlots(8, 131);
        // Slots at the D/right-control column position in Create's Linked Controller GUI.
        // In LinkedControllerMenu the six columns start at x=12, each +24px, D is column index 3.
        // Column 0 (W): x=12, Column 1 (S): x=36, Column 2 (A): x=60, Column 3 (D): x=84
        // Row 0: y=34, Row 1: y=52
        addSlot(new SlotItemHandler(ghostInventory, 0, 84, 34));
        addSlot(new SlotItemHandler(ghostInventory, 1, 84, 52));
    }

    @Override
    protected void saveData(ItemStack controller) {
        controller.set(AllDataComponents.LINKED_CONTROLLER_ITEMS, ItemHelper.containerContentsFromHandler(ghostInventory));
    }

    @Override
    protected boolean allowRepeats() {
        return true;
    }
}
