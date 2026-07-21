package ai.log.crb.item;

import java.util.function.Consumer;

import ai.log.crb.client.RedButtonClientHandler;
import ai.log.crb.client.RedButtonItemRenderer;
import ai.log.crb.menu.RedButtonMenu;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/** A one-channel version of Create's Linked Controller. */
public class LinkedRedButtonItem extends Item implements MenuProvider {
    public LinkedRedButtonItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!player.isShiftKeyDown() && AllBlocks.REDSTONE_LINK.has(context.getLevel().getBlockState(context.getClickedPos()))) {
            if (context.getLevel().isClientSide) {
                RedButtonClientHandler.beginBinding(context.getClickedPos());
            }
            player.getCooldowns().addCooldown(this, 2);
            return InteractionResult.SUCCESS;
        }
        return use(context.getLevel(), player, context.getHand()).getResult();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
            if (!level.isClientSide && player.mayBuild()) {
                player.openMenu(this, buffer -> ItemStack.STREAM_CODEC.encode(buffer, stack));
            }
            return InteractionResultHolder.success(stack);
        }

        if (!player.isShiftKeyDown() && level.isClientSide) {
            RedButtonClientHandler.toggle();
            player.getCooldowns().addCooldown(this, 2);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inventory, Player player) {
        return new RedButtonMenu(id, inventory, player.getMainHandItem());
    }

    @Override
    public Component getDisplayName() {
        return getDescription();
    }

    
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        // Prevent equip/unequip flip-animation when the button state or frequencies change
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand) {
        // Disable the vanity combat swing animation when using this item
        return true;
    }

    public static ItemStackHandler getFrequencyItems(ItemStack stack) {
        ItemStackHandler inventory = new ItemStackHandler(2);
        if (stack.has(AllDataComponents.LINKED_CONTROLLER_ITEMS)) {
            ItemHelper.fillItemStackHandler(stack.getOrDefault(AllDataComponents.LINKED_CONTROLLER_ITEMS,
                    ItemContainerContents.EMPTY), inventory);
        }
        return inventory;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(SimpleCustomRenderer.create(this, new RedButtonItemRenderer()));
    }
}
