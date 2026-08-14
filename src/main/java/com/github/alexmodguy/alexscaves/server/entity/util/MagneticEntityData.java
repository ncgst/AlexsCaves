package com.github.alexmodguy.alexscaves.server.entity.util;

import net.minecraft.core.Direction;

/**
 * Per-entity magnetic state.
 *
 * <p>This data deliberately lives outside vanilla's {@code SynchedEntityData}. Adding data
 * accessors to {@code Entity} shifts every subclass' metadata indices and breaks interoperability
 * with vanilla-aware packet implementations.</p>
 */
public class MagneticEntityData {

    private float deltaX;
    private float deltaY;
    private float deltaZ;
    private Direction attachmentDirection = Direction.DOWN;
    private boolean directionChanged;

    public float getDeltaX() {
        return deltaX;
    }

    public float getDeltaY() {
        return deltaY;
    }

    public float getDeltaZ() {
        return deltaZ;
    }

    public Direction getAttachmentDirection() {
        return attachmentDirection;
    }

    public boolean setDelta(float deltaX, float deltaY, float deltaZ) {
        if (Float.compare(this.deltaX, deltaX) == 0
                && Float.compare(this.deltaY, deltaY) == 0
                && Float.compare(this.deltaZ, deltaZ) == 0) {
            return false;
        }
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
        return true;
    }

    public boolean setAttachmentDirection(Direction attachmentDirection) {
        if (this.attachmentDirection == attachmentDirection) {
            return false;
        }
        this.attachmentDirection = attachmentDirection;
        this.directionChanged = true;
        return true;
    }

    public boolean consumeDirectionChanged() {
        boolean changed = directionChanged;
        directionChanged = false;
        return changed;
    }

    public boolean isActive() {
        return Float.compare(deltaX, 0.0F) != 0
                || Float.compare(deltaY, 0.0F) != 0
                || Float.compare(deltaZ, 0.0F) != 0
                || attachmentDirection != Direction.DOWN;
    }
}
