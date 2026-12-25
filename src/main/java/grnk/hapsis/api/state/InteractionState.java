package grnk.hapsis.api.state;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Typed state for a single part at a single block position. Supported values are booleans,
 * doubles, and item stacks. Keep data access on the owning level's thread.
 */
public final class InteractionState {

    private final Map<String, Object> values = new HashMap<>();
    private final Set<String> transientKeys = new HashSet<>();

    private final Runnable onChanged;

    public InteractionState() {
        this(() -> {});
    }

    /**
     * Creates an empty state with a callback that is invoked by explicit mutators.
     */
    public InteractionState(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    /**
     * Reads a double, or returns the default if the key is missing or stores another type.
     */
    public double getDouble(String key, double defaultValue) {
        return values.get(key) instanceof Double value
                ? value : defaultValue;
    }

    /**
     * Stores a double as a persistent value. Choose a finite value for controls and transforms.
     */
    public void setDouble(String key, double value) {
        set(key, value);
    }

    /**
     * Reads a boolean, or returns the default if the key is missing or stores another type.
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        return values.get(key) instanceof Boolean value
                ? value : defaultValue;
    }

    /**
     * Stores a boolean as a persistent value.
     */
    public void setBoolean(String key, boolean value) {
        set(key, value);
    }

    /**
     * Returns a defensive copy of the stored item stack, or {@link ItemStack#EMPTY} if absent.
     */
    public ItemStack getItemStack(String key) {
        return values.get(key) instanceof ItemStack stack ? stack.copy() : ItemStack.EMPTY;
    }

    /**
     * Stores a copy of the stack, including its components. Passing an empty stack removes the key.
     */
    public void setItemStack(String key, ItemStack stack) {
        if (stack.isEmpty()) {
            remove(key);
        } else {
            set(key, stack.copy());
        }
    }

    /**
     * Stores a boolean that can be synchronized to clients but is skipped during disk serialization.
     */
    public void setTransientBoolean(String key, boolean value) {
        transientKeys.add(key);
        values.put(key, value);
        onChanged.run();
    }

    private void set(String key, Object value) {
        transientKeys.remove(key);
        values.put(key, value);
        onChanged.run();
    }

    /**
     * Checks whether the key has a stored value of any supported type.
     */
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    /**
     * Removes the key and its persistence flag.
     */
    public void remove(String key) {
        transientKeys.remove(key);
        values.remove(key);
        onChanged.run();
    }

    /**
     * Removes all values from this part.
     */
    public void clear() {
        transientKeys.clear();
        values.clear();
        onChanged.run();
    }

    /**
     * Writes the persistent values to the supplied output.
     */
    public void save(ValueOutput output) {
        var list = output.childrenList("values");

        values.forEach((key, value) -> {
            if (transientKeys.contains(key)) return;

            var entry = list.addChild();

            entry.putString("key", key);

            if (value instanceof Double number) {
                entry.putString("type", "double");
                entry.putDouble("value", number);
            } else if (value instanceof Boolean bool) {
                entry.putString("type", "boolean");
                entry.putBoolean("value", bool);
            } else if (value instanceof ItemStack stack) {
                entry.putString("type", "item_stack");
                entry.store("value", ItemStack.CODEC, stack);
            }
        });
    }

    /**
     * Replaces the state with saved data without invoking the change callback.
     */
    public void load(ValueInput input) {
        values.clear();
        transientKeys.clear();

        for (var entry : input.childrenListOrEmpty("values")) {
            String key = entry.getStringOr("key", "");

            switch (entry.getStringOr("type", "")) {
                case "double" -> values.put(
                        key, entry.getDoubleOr("value", 0)
                );

                case "boolean" -> values.put(
                        key, entry.getBooleanOr("value", false)
                );

                case "item_stack" -> entry.read("value", ItemStack.CODEC)
                        .filter(stack -> !stack.isEmpty())
                        .ifPresent(stack -> values.put(key, stack));
            }
        }
    }

    /**
     * Returns an unmodifiable map of all values, including transient ones, with copies of item stacks.
     */
    public Map<String, Object> snapshot() {
        var snapshot = new HashMap<String, Object>();
        values.forEach((key, value) -> snapshot.put(key, copyValue(value)));
        return Map.copyOf(snapshot);
    }

    /**
     * Compares values, including item counts and components, with a previous snapshot.
     */
    public boolean matchesSnapshot(Map<String, Object> snapshot) {
        return values.size() == snapshot.size() && values.entrySet().stream().allMatch(entry -> {
            Object value = entry.getValue();
            Object previous = snapshot.get(entry.getKey());
            if (value instanceof ItemStack stack && previous instanceof ItemStack previousStack) {
                return ItemStack.matches(stack, previousStack);
            }
            return Objects.equals(value, previous);
        });
    }

    /**
     * Replaces local values with a snapshot without invoking the change callback.
     * This is used for client replication. Set persistent or transient values explicitly on the server.
     */
    public void applySnapshot(Map<String, Object> snapshot) {
        values.clear();
        transientKeys.clear();

        snapshot.forEach((key, value) -> values.put(key, copyValue(value)));
    }

    private static Object copyValue(Object value) {
        return value instanceof ItemStack stack ? stack.copy() : value;
    }
}
