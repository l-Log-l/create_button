package ai.log.crb.client;

import ai.log.crb.CRBItems;
import ai.log.crb.CreateRedButton;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;

import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class RedButtonItemRenderer extends CustomRenderedItemModelRenderer {
    private static final PartialModel POWERED = PartialModel.of(ResourceLocation.fromNamespaceAndPath(
            CreateRedButton.MODID, "item/linked_red_button/powered"));
    private static final PartialModel BUTTON = PartialModel.of(ResourceLocation.fromNamespaceAndPath(
            CreateRedButton.MODID, "item/linked_red_button/button"));
    private static final PartialModel SAFETY_COVER = PartialModel.of(ResourceLocation.fromNamespaceAndPath(
            CreateRedButton.MODID, "item/linked_red_button/safety_cover"));

    private static final LerpedFloat EQUIP_PROGRESS = LerpedFloat.linear().startWithValue(0);
    private static final LerpedFloat COVER_PROGRESS = LerpedFloat.linear().startWithValue(0);
    private static final LerpedFloat BUTTON_PROGRESS = LerpedFloat.linear().startWithValue(0);


    private static void applyTransform(PoseStack poseStack,
                                    ItemTransform idle,
                                    ItemTransform powered,
                                    float t) {

        // Translation
        float tx = Mth.lerp(t, idle.translation.x(), powered.translation.x());
        float ty = Mth.lerp(t, idle.translation.y(), powered.translation.y());
        float tz = Mth.lerp(t, idle.translation.z(), powered.translation.z());

        // Rotation
        Quaternionf idleRot = buildRotation(
                idle.rotation.x(),
                idle.rotation.y(),
                idle.rotation.z());

        Quaternionf poweredRot = buildRotation(
                powered.rotation.x(),
                powered.rotation.y(),
                powered.rotation.z());

        Quaternionf currentRot = new Quaternionf(idleRot)
                .slerp(poweredRot, t);

        // Scale
        float sx = Mth.lerp(t, idle.scale.x(), powered.scale.x());
        float sy = Mth.lerp(t, idle.scale.y(), powered.scale.y());
        float sz = Mth.lerp(t, idle.scale.z(), powered.scale.z());

        // Relative transform
        poseStack.translate(
                tx - idle.translation.x(),
                ty - idle.translation.y(),
                tz - idle.translation.z());

        poseStack.mulPose(
                new Quaternionf(idleRot)
                        .invert()
                        .mul(currentRot));

        float rx = idle.scale.x() == 0 ? 1 : sx / idle.scale.x();
        float ry = idle.scale.y() == 0 ? 1 : sy / idle.scale.y();
        float rz = idle.scale.z() == 0 ? 1 : sz / idle.scale.z();

        poseStack.scale(rx, ry, rz);
    }
    public static void tick() {
        if (Minecraft.getInstance().isPaused()) {
            return;
        }

        boolean active = RedButtonClientHandler.isActive();
        EQUIP_PROGRESS.chase(active ? 1 : 0, .2f, Chaser.EXP);
        COVER_PROGRESS.chase(active ? 1 : 0, active ? .4f : .1f, Chaser.EXP);
        BUTTON_PROGRESS.chase(RedButtonClientHandler.isButtonPressed() ? 1 : 0, .4f, Chaser.EXP);
        EQUIP_PROGRESS.tickChaser();
        COVER_PROGRESS.tickChaser();
        BUTTON_PROGRESS.tickChaser();
    }

    @Override
    protected void render(ItemStack stack,
                        CustomRenderedItemModel model,
                        PartialItemModelRenderer renderer,
                        ItemDisplayContext transformType,
                        PoseStack poseStack,
                        MultiBufferSource buffer,
                        int light,
                        int overlay) {

        Minecraft minecraft = Minecraft.getInstance();
        boolean active = isActiveInThisHand(stack, transformType, minecraft);
        boolean inHand = isInFirstPersonHand(stack, transformType, minecraft);
        float partialTicks = AnimationTickHolder.getPartialTicks();

        // Создаем свой рендерер
        PartialItemModelRenderer crbRenderer =
                PartialItemModelRenderer.of(
                        stack,
                        transformType,
                        poseStack,
                        buffer,
                        overlay);

        poseStack.pushPose();

        if (inHand && transformType.firstPerson()) {
            float equip = EQUIP_PROGRESS.getValue(partialTicks);

            if (equip > 0) {
                ItemTransform idle =
                        model.getOriginalModel()
                                .getTransforms()
                                .getTransform(transformType);

                ItemTransform powered =
                        POWERED.get()
                                .getTransforms()
                                .getTransform(transformType);

                applyTransform(poseStack, idle, powered, equip);
            }
        }

        // Используем свой рендерер
        crbRenderer.render(active ? POWERED.get() : model.getOriginalModel(), light);

        if (!active) {
            poseStack.popPose();
            return;
        }

        renderButton(crbRenderer, poseStack, light, partialTicks);
        renderSafetyCover(crbRenderer, poseStack, light, partialTicks);

        poseStack.popPose();
    }

    private static Quaternionf buildRotation(float x, float y, float z) {
        return new Quaternionf()
            .rotateX((float) Math.toRadians(x))
            .rotateY((float) Math.toRadians(y))
            .rotateZ((float) Math.toRadians(z));
    }

    private static boolean isInFirstPersonHand(ItemStack stack, ItemDisplayContext transformType, Minecraft minecraft) {
        if (minecraft.player == null) {
            return false;
        }
        boolean rightHanded = minecraft.options.mainHand().get() == HumanoidArm.RIGHT;
        ItemDisplayContext mainHand = rightHanded ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        ItemDisplayContext offHand = rightHanded ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean controllerInMainHand = minecraft.player.getMainHandItem().is(CRBItems.LINKED_RED_BUTTON.get());

        if (transformType == mainHand) {
            return controllerInMainHand;
        }
        if (transformType == offHand) {
            return !controllerInMainHand && minecraft.player.getOffhandItem().is(CRBItems.LINKED_RED_BUTTON.get());
        }
        return false;
    }

    private static boolean isActiveInThisHand(ItemStack stack, ItemDisplayContext context, Minecraft minecraft) {
        if (!RedButtonClientHandler.isActive() || minecraft.player == null) {
            return false;
        }
        boolean rightHanded = minecraft.options.mainHand().get() == HumanoidArm.RIGHT;
        ItemDisplayContext mainHand = rightHanded ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        ItemDisplayContext offHand = rightHanded ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        boolean controllerInMainHand = minecraft.player.getMainHandItem().is(CRBItems.LINKED_RED_BUTTON.get());

        if (context == mainHand) {
            return controllerInMainHand;
        }
        if (context == offHand) {
            return !controllerInMainHand && minecraft.player.getOffhandItem().is(CRBItems.LINKED_RED_BUTTON.get());
        }
        return context == ItemDisplayContext.GUI
                && (stack == minecraft.player.getMainHandItem() || stack == minecraft.player.getOffhandItem());
    }

    private static void renderButton(
        PartialItemModelRenderer renderer,
        PoseStack poseStack,
        int light,
        float partialTicks) {
        poseStack.pushPose();
        poseStack.translate(0, -0.75f / 16f * BUTTON_PROGRESS.getValue(partialTicks), 0);
        renderer.renderSolid(BUTTON.get(), light);
        poseStack.popPose();
    }

    private static void renderSafetyCover(
        PartialItemModelRenderer renderer,
        PoseStack poseStack,
        int light,
        float partialTicks) {
        float coverAngle = COVER_PROGRESS.getValue(partialTicks) * -110f;
        // The hinge inside Blockbench safety_cover.json for "secure" is defined at:
        // origin: [6.5, 2.0, 9.0]
        // To rotate it correctly relative to its model position, we translate
        // the hinge to the local coordinate system origin, rotate it, and translate back.
        // We subtract 0.5f from the coordinate axes because Minecraft item models are centered on 0.5.
        float hx = 6.5f / 16f - 0.5f;
        float hy = 2.5f / 16f - 0.5f;
        float hz = 9.0f / 16f - 0.5f;

        poseStack.pushPose();
        // Translate pivot to center of rotation
        poseStack.translate(hx, hy, hz);
        TransformStack.of(poseStack).rotateZDegrees(-coverAngle);
        // Undo pivot translation
        poseStack.translate(-hx, -hy, -hz);
        // Use translucent rendering block sheet for texture transparency support
        // renderer.render(SAFETY_COVER.get(), light);
        renderer.render(SAFETY_COVER.get(), light);
        poseStack.popPose();
    }
}
