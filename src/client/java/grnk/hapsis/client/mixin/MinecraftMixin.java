package grnk.hapsis.client.mixin;

import grnk.hapsis.client.interaction.InteractionManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(
            method = "startUseItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hapsis$onUseItem(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;

        if (InteractionManager.handleUse(client)) {
            ci.cancel();
        }
    }
}