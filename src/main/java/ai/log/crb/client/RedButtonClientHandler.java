package ai.log.crb.client;

import ai.log.crb.CRBItems;
import ai.log.crb.CreateRedButton;
import ai.log.crb.network.RedButtonBindPayload;
import ai.log.crb.network.RedButtonInputPayload;
import ai.log.crb.sound.ModSounds;

import com.simibubi.create.foundation.utility.ControlsUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = CreateRedButton.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class RedButtonClientHandler {
    private static Mode mode = Mode.IDLE;
    private static BlockPos bindingTarget;
    private static Collection<Integer> currentlyPressed = new HashSet<>();
    private static int packetCooldown;
    private static final int PACKET_RATE = 5;

    private RedButtonClientHandler() {}

    public static boolean isActive() {
        return mode != Mode.IDLE;
    }

    public static boolean isButtonPressed() {
        // Space/jump is index 4 in ControlsUtil.getControls()
        return mode == Mode.ACTIVE && currentlyPressed.contains(4);
    }

    public static void toggle() {
        if (mode == Mode.IDLE) {
            mode = Mode.ACTIVE;

            Minecraft.getInstance().player.playSound(ModSounds.S_ON.get(), 1.0F, 1.0F);
        } else {
            mode = Mode.IDLE;
            onReset();

            Minecraft.getInstance().player.playSound(ModSounds.S_OFF.get(), 1.0F, 1.0F);
        }
    }

    public static void beginBinding(BlockPos position) {
        if (mode == Mode.IDLE) {
            mode = Mode.BIND;
            bindingTarget = position;
        } else {
            mode = Mode.IDLE;
            onReset();
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        RedButtonItemRenderer.tick();

        if (mode == Mode.IDLE) {
            return;
        }
        if (packetCooldown > 0) {
            packetCooldown--;
        }

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        if (player.isSpectator()) {
            mode = Mode.IDLE;
            onReset();
            return;
        }
        if ((!mainHand.is(CRBItems.LINKED_RED_BUTTON.get()) && !offHand.is(CRBItems.LINKED_RED_BUTTON.get()))
                || minecraft.screen != null
                || InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_ESCAPE)) {
            mode = Mode.IDLE;
            onReset();
            return;
        }

        // Read actual key states exactly like Create's LinkedControllerClientHandler
        List<KeyMapping> controls = ControlsUtil.getControls();
        Collection<Integer> pressedKeys = new HashSet<>();
        for (int i = 0; i < controls.size(); i++) {
            if (ControlsUtil.isActuallyPressed(controls.get(i))) {
                pressedKeys.add(i);
            }
        }

        Collection<Integer> newKeys = new HashSet<>(pressedKeys);
        Collection<Integer> releasedKeys = currentlyPressed;
        newKeys.removeAll(releasedKeys);
        releasedKeys.removeAll(pressedKeys);

        if (mode == Mode.ACTIVE) {
            // We only care about jump (index 4 = space) for our single button
            boolean justPressed = newKeys.contains(4);
            boolean justReleased = releasedKeys.contains(4);

            if (justReleased) {
                PacketDistributor.sendToServer(new RedButtonInputPayload(false));
            }
            if (justPressed) {
                Minecraft.getInstance().player.playSound(ModSounds.CLICK.get(), 1.0F, 1.0F);

                PacketDistributor.sendToServer(new RedButtonInputPayload(true));
                packetCooldown = PACKET_RATE;
            }
            // Keepalive
            if (packetCooldown == 0 && pressedKeys.contains(4)) {
                PacketDistributor.sendToServer(new RedButtonInputPayload(true));
                packetCooldown = PACKET_RATE;
            }
        }

        if (mode == Mode.BIND) {
            for (Integer key : newKeys) {
                if (bindingTarget != null) {
                    PacketDistributor.sendToServer(new RedButtonBindPayload(bindingTarget));
                }
                mode = Mode.IDLE;
                break;
            }
        }

        currentlyPressed = pressedKeys;
        // Consume ALL movement controls while active, exactly like Create's LinkedControllerClientHandler.
        // This must happen every tick BEFORE movement is processed to prevent any movement.
        controls.forEach(kb -> kb.setDown(false));

        // Direct override of player input controls to fully block jumping and movements
        // resolving issues with direct GLFW input polling causing jerky motion/bunnyhopping.
        if (player.input != null) {
            player.input.jumping = false;
            player.input.shiftKeyDown = false;
            player.input.left = false;
            player.input.right = false;
            player.input.up = false;
            player.input.down = false;
            player.input.forwardImpulse = 0.0f;
            player.input.leftImpulse = 0.0f;
        }
    }

    private static void onReset() {
        ControlsUtil.getControls().forEach(kb -> kb.setDown(ControlsUtil.isActuallyPressed(kb)));
        packetCooldown = 0;
        bindingTarget = null;

        if (!currentlyPressed.isEmpty()) {
            PacketDistributor.sendToServer(new RedButtonInputPayload(false));
        }
        currentlyPressed.clear();
    }

    private enum Mode {
        IDLE, ACTIVE, BIND
    }
}
