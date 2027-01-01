package com.chinaex123.teleport_anchor.api;

import java.util.Objects;

public record AnchorMarker(AnchorAddress address, boolean active) {
    public AnchorMarker {
        Objects.requireNonNull(address, "address");
    }
}
