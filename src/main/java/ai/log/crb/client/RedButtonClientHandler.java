package ai.log.crb.client;

import ai.log.crb.CRBItems;
import ai.log.crb.CRBKeys;
import ai.log.crb.CreateRedButton;
import ai.log.crb.network.RedButtonInputPayload;
import ai.log.crb.sound.ModSounds;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.foundation.utility.ControlsUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = CreateRedButton.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class RedButtonClientHandler {

    private static Mode mode = Mode.IDLE;
    private static boolean wasPressed;
    private static int packetCooldown;
    private static final int PACKET_RATE = 5;

    private RedButtonClientHandler() {}

    public static boolean isActive() {
        return mode == Mode.ACTIVE;
    }

    public static boolean isButtonPressed() {
        return mode == Mode.ACTIVE && CRBKeys.ACTIVATE.isPressed();
    }

    public static void toggle() {
        Minecraft mc = Minecraft.getInstance();

        if (mode == Mode.IDLE) {
            mode = Mode.ACTIVE;
            if (mc.player != null)
                mc.player.playSound(ModSounds.S_ON.get(), 1.0F, 1.0F);
        } else {
            mode = Mode.IDLE;
            onReset();
            if (mc.player != null)
                mc.player.playSound(ModSounds.S_OFF.get(), 1.0F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null)
            return;

        RedButtonItemRenderer.tick();

        if (mode == Mode.IDLE)
            return;

        if (packetCooldown > 0)
            packetCooldown--;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        if (player.isSpectator()
                || (!main.is(CRBItems.LINKED_RED_BUTTON.get()) && !off.is(CRBItems.LINKED_RED_BUTTON.get()))
                || mc.screen != null
                || InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_ESCAPE)) {
            mode = Mode.IDLE;
            onReset();
            return;
        }

        boolean pressed = CRBKeys.ACTIVATE.isPressed();

        if (pressed && !wasPressed) {
            player.playSound(ModSounds.CLICK.get(), 1.0F, 1.0F);
            PacketDistributor.sendToServer(new RedButtonInputPayload(true));
            packetCooldown = PACKET_RATE;
        }

        if (!pressed && wasPressed) {
            PacketDistributor.sendToServer(new RedButtonInputPayload(false));
        }

        if (pressed && packetCooldown <= 0) {
            PacketDistributor.sendToServer(new RedButtonInputPayload(true));
            packetCooldown = PACKET_RATE;
        }

        wasPressed = pressed;

        ControlsUtil.getControls().forEach(k -> k.setDown(false));

        if (player.input != null) {
            player.input.jumping = false;
            player.input.shiftKeyDown = false;
            player.input.left = false;
            player.input.right = false;
            player.input.up = false;
            player.input.down = false;
            player.input.forwardImpulse = 0;
            player.input.leftImpulse = 0;
        }
    }

    private static void onReset() {
        ControlsUtil.getControls().forEach(k -> k.setDown(ControlsUtil.isActuallyPressed(k)));

        packetCooldown = 0;

        if (wasPressed) {
            PacketDistributor.sendToServer(new RedButtonInputPayload(false));
        }

        wasPressed = false;
    }

    private enum Mode {
        IDLE,
        ACTIVE
    }
}