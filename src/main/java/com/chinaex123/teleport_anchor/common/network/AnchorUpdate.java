package com.chinaex123.teleport_anchor.common.network;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorMarker;

public record AnchorUpdate(AnchorAddress address, State state) {
    public enum State {INACTIVE, ACTIVE, REMOVED}

    public static AnchorUpdate present(AnchorMarker marker) {
        return new AnchorUpdate(marker.address(), marker.active() ? State.ACTIVE : State.INACTIVE);
    }
}
