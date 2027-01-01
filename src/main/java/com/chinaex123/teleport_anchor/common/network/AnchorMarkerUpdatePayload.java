package com.chinaex123.teleport_anchor.common.network;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record AnchorMarkerUpdatePayload(boolean reset, List<AnchorUpdate> markers) implements CustomPacketPayload {
    public static final Type<AnchorMarkerUpdatePayload> TYPE = new Type<>(TeleportAnchor.id("markers"));
    public static final StreamCodec<FriendlyByteBuf, AnchorMarkerUpdatePayload> CODEC = StreamCodec.of(
            (buf, value) -> {
                buf.writeBoolean(value.reset);
                buf.writeCollection(value.markers, (output, marker) -> {
                    TANetwork.ADDRESS_CODEC.encode(output, marker.address());
                    output.writeEnum(marker.state());
                });
            },
            buf -> new AnchorMarkerUpdatePayload(buf.readBoolean(),
                    buf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, TANetwork.MAX_MARKERS_PER_PACKET),
                            input -> new AnchorUpdate(TANetwork.ADDRESS_CODEC.decode(input),
                                    input.readEnum(AnchorUpdate.State.class)))));

    @Override
    public Type<AnchorMarkerUpdatePayload> type() {
        return TYPE;
    }
}
