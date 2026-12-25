package grnk.hapsis.internal.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record InteractionPayload(
        long sessionId,
        int action,
        BlockPos pos,
        String partId,
        double dx,
        double dy,
        double scroll
) implements CustomPacketPayload {

    public static final int START = 0;
    public static final int UPDATE = 1;
    public static final int END = 2;
    public static final int CANCEL = 3;

    public static final Type<InteractionPayload> TYPE =
            new Type<>(
                    Identifier.fromNamespaceAndPath(
                            "hapsis", "interaction"
                    )
            );

    public static final StreamCodec<
            RegistryFriendlyByteBuf, InteractionPayload
            > CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeLong(payload.sessionId());
                buffer.writeVarInt(payload.action());
                buffer.writeBlockPos(payload.pos());
                buffer.writeUtf(payload.partId(), 128);
                buffer.writeDouble(payload.dx());
                buffer.writeDouble(payload.dy());
                buffer.writeDouble(payload.scroll());
            },
            buffer -> new InteractionPayload(
                    buffer.readLong(),
                    buffer.readVarInt(),
                    buffer.readBlockPos(),
                    buffer.readUtf(128),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}