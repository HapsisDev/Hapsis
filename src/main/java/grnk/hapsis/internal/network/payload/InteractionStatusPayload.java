package grnk.hapsis.internal.network.payload;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record InteractionStatusPayload(
        long sessionId,
        int status
) implements CustomPacketPayload {

    public static final int ACCEPTED = 0;
    public static final int REJECTED = 1;
    public static final int CLOSED = 2;

    public static final Type<InteractionStatusPayload> TYPE =
            new Type<>(
                    Identifier.fromNamespaceAndPath(
                            "hapsis", "interaction_status"
                    )
            );

    public static final StreamCodec<
            RegistryFriendlyByteBuf, InteractionStatusPayload
            > CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeLong(payload.sessionId());
                buffer.writeVarInt(payload.status());
            },
            buffer -> new InteractionStatusPayload(
                    buffer.readLong(),
                    buffer.readVarInt()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}