package grnk.hapsis.client.mixin;

import grnk.hapsis.client.input.InteractionInputHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.util.SmoothDouble;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Shadow @Final
    private Minecraft minecraft;

    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Shadow @Final
    private SmoothDouble smoothTurnX;

    @Shadow @Final
    private SmoothDouble smoothTurnY;

    @Inject(
            method = "turnPlayer",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hapsis$onMouseMovement(
            double timeDelta,
            CallbackInfo ci
    ) {
        boolean lockCamera =
                InteractionInputHandler.handleMouseMovement(
                        minecraft,
                        accumulatedDX,
                        accumulatedDY
                );

        if (lockCamera) {
            smoothTurnX.reset();
            smoothTurnY.reset();

            ci.cancel();
        }
    }

    @Inject(
            method = "onScroll",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hapsis$onScroll(
            long window,
            double horizontal,
            double vertical,
            CallbackInfo ci
    ) {
        if (window != minecraft.getWindow().handle()) {
            return;
        }

        if (InteractionInputHandler.handleScroll(
                minecraft, vertical
        )) {
            ci.cancel();
        }
    }
}