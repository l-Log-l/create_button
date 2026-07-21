package ai.log.crb.client;

import ai.log.crb.CreateRedButton;
import ai.log.crb.menu.RedButtonMenu;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class RedButtonScreen extends AbstractContainerScreen<RedButtonMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            CreateRedButton.MODID, "textures/gui/curiosities_3.png");
    private static final ResourceLocation PLAYER_INVENTORY = ResourceLocation.fromNamespaceAndPath(
            "create", "textures/gui/player_inventory.png");

    public RedButtonScreen(RedButtonMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 179;
        imageHeight = 109 + 4 + 108; // top panel + gap + player inventory
        titleLabelX = 15;
        titleLabelY = 4;
        inventoryLabelY = imageHeight;  // hide default label
    }

    @Override
    protected void init() {
        super.init();

        // Same reset and confirm controls and coordinates as LinkedControllerScreen.
        IconButton resetButton = new IconButton(leftPos + 117, topPos + 85, AllIcons.I_TRASH);
        resetButton.withCallback(() -> {
            menu.clearContents();
            menu.sendClearPacket();
        });
        addRenderableWidget(resetButton);

        IconButton confirmButton = new IconButton(leftPos + 146, topPos + 85, AllIcons.I_CONFIRM);
        confirmButton.withCallback(() -> minecraft.player.closeContainer());
        addRenderableWidget(confirmButton);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // Upper panel from curiosities_3 (same layout as Create's curiosities_2 LINKED_CONTROLLER segment)
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, 179, 109, 256, 256);
        // Player inventory
        int invX = leftPos;
        int invY = topPos + 109 + 4;
        graphics.blit(PLAYER_INVENTORY, invX, invY, 0, 0, 176, 108, 256, 256);
        // Title
        graphics.drawString(font, title, leftPos + 15, topPos + 4, 0x592424, false);
        // 3D item preview on the right side, same as LinkedControllerScreen
        GuiGameElement.of(menu.contentHolder).<GuiGameElement.GuiRenderBuilder>at(
                leftPos + imageWidth - 4, topPos + 109 - 56, -200)
                .scale(5)
                .render(graphics);
    }

    @Override
    protected void containerTick() {
        if (!ItemStack.matches(menu.player.getMainHandItem(), menu.contentHolder))
            menu.player.closeContainer();
        super.containerTick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
