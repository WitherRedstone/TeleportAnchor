package com.chinaex123.teleport_anchor.common.network;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorAddress;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record AnchorTravelRequestPayload(AnchorAddress destination) implements CustomPacketPayload {
    public static final Type<AnchorTravelRequestPayload> TYPE = new Type<>(TeleportAnchor.id("travel"));
    public static final StreamCodec<FriendlyByteBuf, AnchorTravelRequestPayload> CODEC = StreamCodec.of(
            (buf, value) -> TANetwork.ADDRESS_CODEC.encode(buf, value.destination()),
            buf -> new AnchorTravelRequestPayload(TANetwork.ADDRESS_CODEC.decode(buf)));

    @Override
    public Type<AnchorTravelRequestPayload> type() {
        return TYPE;
    }
}
