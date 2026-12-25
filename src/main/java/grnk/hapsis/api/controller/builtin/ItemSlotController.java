package grnk.hapsis.api.controller.builtin;

import grnk.hapsis.api.controller.IInteractionController;
import grnk.hapsis.api.interaction.InteractionContext;
import grnk.hapsis.api.state.IInteractionStateProvider;
import grnk.hapsis.api.state.InteractionState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Transfers one held item into an empty slot, or returns the stored item to an empty hand.
 * The block entity must implement {@link IInteractionStateProvider}.
 */
public final class ItemSlotController implements IInteractionController {
    /**
     * The slot's item-state key.
     */
    public static final String STACK_KEY = "item_stack";

    private final Predicate<ItemStack> accepts;

    /**
     * Creates a slot that accepts any item.
     */
    public ItemSlotController() {
        this(stack -> true);
    }

    /**
     * Creates a slot with a side-effect-free insertion filter. The filter receives a copy with a count of one.
     */
    public ItemSlotController(Predicate<ItemStack> accepts) {
        this.accepts = Objects.requireNonNull(accepts, "accepts");
    }

    @Override
    public boolean canInteract(InteractionContext context) {
        if (!(context.level().getBlockEntity(context.blockPos()) instanceof IInteractionStateProvider)) {
            return false;
        }

        var held = context.player().getItemInHand(context.hand());
        var stored = context.state().getItemStack(STACK_KEY);
        return held.isEmpty() ? !stored.isEmpty() : stored.isEmpty() && accepts.test(held.copyWithCount(1));
    }

    @Override
    public void onStart(InteractionContext context) {
        if (!(context.level() instanceof ServerLevel) || !canInteract(context)) {
            return;
        }

        var held = context.player().getItemInHand(context.hand());
        if (held.isEmpty()) {
            var stored = context.state().getItemStack(STACK_KEY);
            context.state().remove(STACK_KEY);
            context.player().setItemInHand(context.hand(), stored);
        } else {
            context.state().setItemStack(STACK_KEY, held.split(1));
        }
    }

    /**
     * Clears the slot and drops its previous content once. Call this on the server when removing an occupied block.
     */
    public static void dropContents(ServerLevel level, BlockPos pos, InteractionState state) {
        var stored = state.getItemStack(STACK_KEY);
        if (!stored.isEmpty()) {
            state.remove(STACK_KEY);
            var center = Vec3.atCenterOf(pos);
            Containers.dropItemStack(level, center.x, center.y, center.z, stored);
        }
    }
}
