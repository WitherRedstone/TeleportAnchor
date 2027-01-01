package com.chinaex123.teleport_anchor.common.network;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record AnchorReorderPayload(int containerId, int fromRow, int targetIndex) implements CustomPacketPayload {
    public static final Type<AnchorReorderPayload> TYPE = new Type<>(TeleportAnchor.id("reorder"));
    public static final StreamCodec<FriendlyByteBuf, AnchorReorderPayload> CODEC = StreamCodec.of(
            (buf, value) -> {
                buf.writeVarInt(value.containerId());
                buf.writeVarInt(value.fromRow());
                buf.writeVarInt(value.targetIndex());
            },
            buf -> new AnchorReorderPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    @Override
    public Type<AnchorReorderPayload> type() {
        return TYPE;
    }
}
