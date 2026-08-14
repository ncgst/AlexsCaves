package com.github.alexmodguy.alexscaves.server.entity.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public interface MagneticEntityAccessor {

    float getMagneticDeltaX();

    float getMagneticDeltaY();

    float getMagneticDeltaZ();

    Direction getMagneticAttachmentFace();

    Direction getPrevMagneticAttachmentFace();

    float getAttachmentProgress(float partialTicks);

    void setMagneticDelta(float x, float y, float z);

    void setMagneticAttachmentFace(Direction dir);

    void applyMagneticSync(float x, float y, float z, Direction dir);

    boolean consumeMagneticDirectionChanged();

    void postMagnetJump();

    boolean canChangeDirection();

    void stepOnMagnetBlock(BlockPos pos);
}
