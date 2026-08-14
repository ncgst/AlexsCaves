package com.github.alexmodguy.alexscaves.server.message;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.MagneticEntityCapability;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class UpdateMagneticEntityMessage {

    private static final Map<Integer, UpdateMagneticEntityMessage> PENDING_CLIENT_UPDATES = new ConcurrentHashMap<>();

    private final int entityId;
    private final float deltaX;
    private final float deltaY;
    private final float deltaZ;
    private final Direction attachmentDirection;

    public UpdateMagneticEntityMessage(int entityId, float deltaX, float deltaY, float deltaZ, Direction attachmentDirection) {
        this.entityId = entityId;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
        this.attachmentDirection = attachmentDirection;
    }

    public static UpdateMagneticEntityMessage read(FriendlyByteBuf buffer) {
        return new UpdateMagneticEntityMessage(
                buffer.readVarInt(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                Direction.from3DDataValue(buffer.readUnsignedByte())
        );
    }

    public static void write(UpdateMagneticEntityMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeFloat(message.deltaX);
        buffer.writeFloat(message.deltaY);
        buffer.writeFloat(message.deltaZ);
        buffer.writeByte(message.attachmentDirection.get3DDataValue());
    }

    public static void handle(UpdateMagneticEntityMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide() != LogicalSide.CLIENT) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player == null) {
                return;
            }
            Entity entity = player.level().getEntity(message.entityId);
            if (entity == null) {
                PENDING_CLIENT_UPDATES.put(message.entityId, message);
            } else {
                message.apply(entity);
            }
        });
        context.setPacketHandled(true);
    }

    public static void applyPending(Entity entity) {
        UpdateMagneticEntityMessage message = PENDING_CLIENT_UPDATES.remove(entity.getId());
        if (message != null) {
            message.apply(entity);
        }
    }

    private void apply(Entity entity) {
        MagneticEntityCapability.apply(entity, deltaX, deltaY, deltaZ, attachmentDirection);
    }
}
