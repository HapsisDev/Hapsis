package grnk.hapsis.mixin;

import grnk.hapsis.internal.network.InteractionStateSync;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerChunkSender.class)
abstract class PlayerChunkSenderMixin {
    @Inject(method = "sendChunk", at = @At("RETURN"))
    private static void hapsis$sendInitialState(
            ServerGamePacketListenerImpl listener,
            ServerLevel level,
            LevelChunk chunk,
            CallbackInfo ci
    ) {
        InteractionStateSync.sendInitial(listener.player, level, chunk);
    }
}
