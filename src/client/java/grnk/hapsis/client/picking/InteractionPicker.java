package grnk.hapsis.client.picking;

import grnk.hapsis.api.interaction.InteractionHit;
import grnk.hapsis.api.interaction.InteractionRaycaster;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class InteractionPicker {

    private static InteractionHit currentHit;

    private InteractionPicker() {
    }

    public static void update(Minecraft client) {
        currentHit = pick(client, client.hitResult).orElse(null);
    }

    public static Optional<InteractionHit> pick(Minecraft client, HitResult result) {
        if (client.player == null || client.level == null) {
            return Optional.empty();
        }

        if (!(result instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }

        Vec3 start = client.player.getEyePosition();

        Vec3 direction = client.player.getLookAngle();

        double reach = client.player.blockInteractionRange();

        Vec3 end = start.add(direction.scale(reach));

        return InteractionRaycaster.raycast(
                client.level,
                hit.getBlockPos(),
                start,
                end
        );
    }

    public static Optional<InteractionHit> getCurrentHit() {
        return Optional.ofNullable(currentHit);
    }
}
