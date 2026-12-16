package com.corne.trims;

import java.util.UUID;

/** Local bookkeeping only. Never a serialized Minecraft component. */
public interface StackId {
    UUID clienttrims$id();
    void clienttrims$id(UUID id);
}
