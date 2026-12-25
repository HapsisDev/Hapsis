package grnk.hapsis.internal.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public record InteractionStatePayload(
        String dimension,
        BlockPos pos,
        String blockId,
        String partId,
        Map<String, Object> values
) implements CustomPacketPayload {

    public static final int MAX_VALUES = 256;

    private static final int DOUBLE = 0;
    private static final int BOOLEAN = 1;
    private static final int ITEM_STACK = 2;

    public InteractionStatePayload {
        values = Map.copyOf(values);
    }

    public static final Type<InteractionStatePayload> TYPE =
            new Type<>(
                    Identifier.fromNamespaceAndPath(
                            "hapsis",
                            "interaction_state"
                    )
            );

    public static final StreamCodec<
            RegistryFriendlyByteBuf, InteractionStatePayload
            > CODEC = StreamCodec.of(
            InteractionStatePayload::encode,
            InteractionStatePayload::decode
    );

    private static void encode(
            RegistryFriendlyByteBuf buffer,
            InteractionStatePayload payload
    ) {
        buffer.writeUtf(payload.dimension());
        buffer.writeBlockPos(payload.pos());
        buffer.writeUtf(payload.blockId());
        buffer.writeUtf(payload.partId(), 128);

        buffer.writeVarInt(payload.values().size());

        payload.values().forEach((key, value) -> {
            buffer.writeUtf(key, 128);

            if (value instanceof Double number) {
                buffer.writeByte(DOUBLE);
                buffer.writeDouble(number);

            } else if (value instanceof Boolean bool) {
                buffer.writeByte(BOOLEAN);
                buffer.writeBoolean(bool);
            } else if (value instanceof ItemStack stack) {
                buffer.writeByte(ITEM_STACK);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);

            } else {
                throw new IllegalArgumentException(
                        "Unsupported state value type"
                );
            }
        });
    }

    private static InteractionStatePayload decode(
            RegistryFriendlyByteBuf buffer
    ) {
        String dimension = buffer.readUtf();
        BlockPos pos = buffer.readBlockPos();
        String blockId = buffer.readUtf();
        String partId = buffer.readUtf(128);

        int size = buffer.readVarInt();

        if (size < 0 || size > MAX_VALUES) {
            throw new IllegalArgumentException(
                    "Invalid interaction state size"
            );
        }

        Map<String, Object> values = new HashMap<>();

        for (int i = 0; i < size; i++) {
            String key = buffer.readUtf(128);

            int type = buffer.readByte();

            Object value = switch (type) {
                case DOUBLE -> buffer.readDouble();
                case BOOLEAN -> buffer.readBoolean();
                case ITEM_STACK -> ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);

                default -> throw new IllegalArgumentException(
                        "Unknown state value type: " + type
                );
            };

            values.put(key, value);
        }

        return new InteractionStatePayload(
                dimension,
                pos,
                blockId,
                partId,
                values
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
