package pl.winter.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.winter.Emote;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> extends BipedEntityModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;

    private PlayerModelMixin(ModelPart root) { super(root); }

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void winter$emote(T entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        if (Emote.active == null || entity != MinecraftClient.getInstance().player) return;
        float t = Emote.time();
        float s = (float) Math.sin(t * 10);
        switch (Emote.active) {
            case WAVE -> { rightArm.pitch = 0; rightArm.roll = 2.5f + s * 0.4f; }
            case LOSER -> { rightArm.pitch = -2.3f; rightArm.yaw = -0.7f; leftLeg.roll = -Math.abs(s) * 0.7f; }
            case DAB -> {
                rightArm.pitch = -1.6f; rightArm.yaw = -0.9f;
                leftArm.pitch = 0; leftArm.roll = -2.0f; head.pitch = 0.5f; head.yaw = 0.5f;
            }
            case TPOSE -> { rightArm.pitch = 0; leftArm.pitch = 0; rightArm.roll = 1.57f; leftArm.roll = -1.57f; }
            case ZOMBIE -> { rightArm.pitch = -1.57f + s * 0.1f; leftArm.pitch = -1.57f - s * 0.1f; }
            case CLAP -> {
                rightArm.pitch = -1.4f; leftArm.pitch = -1.4f;
                rightArm.yaw = -0.4f - s * 0.3f; leftArm.yaw = 0.4f + s * 0.3f;
            }
            case CHEER -> { rightArm.pitch = -2.9f + s * 0.3f; leftArm.pitch = -2.9f - s * 0.3f; }
            case DANCE -> {
                rightArm.pitch = -1.5f + s; leftArm.pitch = -1.5f - s;
                rightLeg.pitch = s * 0.5f; leftLeg.pitch = -s * 0.5f; head.roll = s * 0.2f;
            }
        }
        hat.copyTransform(head);
        rightSleeve.copyTransform(rightArm);
        leftSleeve.copyTransform(leftArm);
        ((PlayerEntityModel<T>) (Object) this).leftPants.copyTransform(leftLeg);
        ((PlayerEntityModel<T>) (Object) this).rightPants.copyTransform(rightLeg);
    }
}
