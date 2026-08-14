package com.github.alexmodguy.alexscaves.server.entity.util;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.message.UpdateMagneticEntityMessage;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public final class MagneticEntityCapability {

    public static final Capability<MagneticEntityData> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
    });
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "magnetic_entity");

    private MagneticEntityCapability() {
    }

    public static @Nullable MagneticEntityData get(Entity entity) {
        return entity.getCapability(CAPABILITY).orElse(null);
    }

    public static void sync(Entity entity, MagneticEntityData data) {
        if (!entity.level().isClientSide) {
            AlexsCaves.NETWORK_WRAPPER.send(
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                    createMessage(entity, data)
            );
        }
    }

    public static void syncTo(ServerPlayer player, Entity entity) {
        MagneticEntityData data = get(entity);
        if (data != null && data.isActive()) {
            AlexsCaves.sendNonLocal(createMessage(entity, data), player);
        }
    }

    public static void apply(Entity entity, float deltaX, float deltaY, float deltaZ, Direction direction) {
        if (entity instanceof MagneticEntityAccessor magnetic) {
            magnetic.applyMagneticSync(deltaX, deltaY, deltaZ, direction);
        }
    }

    private static UpdateMagneticEntityMessage createMessage(Entity entity, MagneticEntityData data) {
        return new UpdateMagneticEntityMessage(
                entity.getId(),
                data.getDeltaX(),
                data.getDeltaY(),
                data.getDeltaZ(),
                data.getAttachmentDirection()
        );
    }

    private static final class Provider implements net.minecraftforge.common.capabilities.ICapabilityProvider {

        private final LazyOptional<MagneticEntityData> optional = LazyOptional.of(MagneticEntityData::new);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            return capability == CAPABILITY ? optional.cast() : LazyOptional.empty();
        }

        private void invalidate() {
            optional.invalidate();
        }
    }

    @Mod.EventBusSubscriber(modid = AlexsCaves.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {

        private ModEvents() {
        }

        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.register(MagneticEntityData.class);
        }
    }

    @Mod.EventBusSubscriber(modid = AlexsCaves.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {

        private ForgeEvents() {
        }

        @SubscribeEvent
        public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            Provider provider = new Provider();
            event.addCapability(ID, provider);
            event.addListener(provider::invalidate);
        }

        @SubscribeEvent
        public static void applyPendingClientState(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide) {
                UpdateMagneticEntityMessage.applyPending(event.getEntity());
            }
        }
    }
}
