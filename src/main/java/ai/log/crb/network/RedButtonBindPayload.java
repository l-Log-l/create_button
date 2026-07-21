package ai.log.crb.network;

import ai.log.crb.CreateRedButton;
import ai.log.crb.item.LinkedRedButtonItem;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RedButtonBindPayload(BlockPos linkPosition) implements CustomPacketPayload {
    public static final Type<RedButtonBindPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateRedButton.MODID, "red_button_bind"));
    public static final StreamCodec<ByteBuf, RedButtonBindPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RedButtonBindPayload::linkPosition,
            RedButtonBindPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RedButtonBindPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) {
                return;
            }
            ItemStack controller = RedButtonInputPayload.getHeldController(player);
            if (controller.isEmpty() || !player.level().isLoaded(payload.linkPosition())) {
                return;
            }

            LinkBehaviour link = BlockEntityBehaviour.get(player.level(), payload.linkPosition(), LinkBehaviour.TYPE);
            if (link == null) {
                return;
            }

            ItemStackHandler frequencies = LinkedRedButtonItem.getFrequencyItems(controller);
            link.getNetworkKey().forEachWithContext((frequency, first) ->
                    frequencies.setStackInSlot(first ? 0 : 1, frequency.getStack().copy()));
            controller.set(AllDataComponents.LINKED_CONTROLLER_ITEMS,
                    ItemHelper.containerContentsFromHandler(frequencies));
        });
    }
}
