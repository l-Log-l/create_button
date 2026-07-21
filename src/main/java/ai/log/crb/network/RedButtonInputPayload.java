package ai.log.crb.network;

import ai.log.crb.CRBItems;
import ai.log.crb.CreateRedButton;
import ai.log.crb.item.LinkedRedButtonItem;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerServerHandler;
import net.createmod.catnip.data.Couple;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RedButtonInputPayload(boolean pressed) implements CustomPacketPayload {
    public static final Type<RedButtonInputPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateRedButton.MODID, "red_button_input"));
    public static final StreamCodec<ByteBuf, RedButtonInputPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RedButtonInputPayload::pressed,
            RedButtonInputPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RedButtonInputPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) {
                return;
            }
            ItemStack controller = getHeldController(player);
            if (controller.isEmpty()) {
                return;
            }

            ItemStackHandler frequencies = LinkedRedButtonItem.getFrequencyItems(controller);
            Couple<Frequency> frequency = Couple.create(
                    Frequency.of(frequencies.getStackInSlot(0)),
                    Frequency.of(frequencies.getStackInSlot(1)));
            LinkedControllerServerHandler.receivePressed(player.level(), player.blockPosition(), player.getUUID(),
                    java.util.List.of(frequency), payload.pressed());
        });
    }

    static ItemStack getHeldController(ServerPlayer player) {
        if (player.getMainHandItem().is(CRBItems.LINKED_RED_BUTTON.get())) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().is(CRBItems.LINKED_RED_BUTTON.get())) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }
}
