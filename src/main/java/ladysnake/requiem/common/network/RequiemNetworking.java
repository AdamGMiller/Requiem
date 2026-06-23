/*
 * Requiem
 * Copyright (C) 2017-2024 Ladysnake
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses>.
 *
 * Linking this mod statically or dynamically with other
 * modules is making a combined work based on this mod.
 * Thus, the terms and conditions of the GNU General Public License cover the whole combination.
 *
 * In addition, as a special exception, the copyright holders of
 * this mod give you permission to combine this mod
 * with free software programs or libraries that are released under the GNU LGPL
 * and with code included in the standard release of Minecraft under All Rights Reserved (or
 * modified versions of such code, with unchanged license).
 * You may copy and distribute such a system following the terms of the GNU GPL for this mod
 * and the licenses of the other code concerned.
 *
 * Note that people who make modified versions of this mod are not obligated to grant
 * this special exception for their modified versions; it is their choice whether to do so.
 * The GNU General Public License gives permission to release a modified version without this exception;
 * this exception also makes it possible to release a modified version which carries forward this exception.
 */
package ladysnake.requiem.common.network;

import io.netty.buffer.Unpooled;
import ladysnake.requiem.Requiem;
import ladysnake.requiem.api.v1.block.ObeliskDescriptor;
import ladysnake.requiem.api.v1.entity.ability.AbilityType;
import ladysnake.requiem.api.v1.remnant.RemnantType;
import ladysnake.requiem.api.v1.util.SubDataManager;
import ladysnake.requiem.api.v1.util.SubDataManagerHelper;
import ladysnake.requiem.common.block.obelisk.RunestoneBlockEntity;
import ladysnake.requiem.common.remnant.RemnantTypes;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketDecoder;
import net.minecraft.network.codec.PacketEncoder;
import net.minecraft.network.packet.payload.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class RequiemNetworking {
    // Server -> Client
    public static final Identifier ANCHOR_DAMAGE = Requiem.id("anchor_damage");
    public static final Identifier DATA_SYNC = Requiem.id("data_sync");
    public static final Identifier OPUS_USE = Requiem.id("opus_use");
    public static final Identifier ETHEREAL_ANIMATION = Requiem.id("ethereal_animation");
    public static final Identifier BODY_CURE = Requiem.id("body_cure");
    public static final Identifier OBELISK_POWER_UPDATE = Requiem.id("obelisk_power_update");
    public static final Identifier RIFT_WITNESSED = Requiem.id("rift_witnessed");

    // Client -> Server
    public static final Identifier ETHEREAL_FRACTURE = Requiem.id("ethereal_fracture");
    public static final Identifier OPEN_CRAFTING_MENU = Requiem.id("open_crafting");
    public static final Identifier USE_INDIRECT_ABILITY = Requiem.id("indirect_ability");
    public static final Identifier USE_RIFT = Requiem.id("use_rift");

    // === Server -> Client payloads ===

    public record AnchorDamagePayload(boolean dead) implements CustomPayload {
        public static final CustomPayload.Id<AnchorDamagePayload> ID = new CustomPayload.Id<>(ANCHOR_DAMAGE);
        public static final PacketCodec<RegistryByteBuf, AnchorDamagePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, AnchorDamagePayload::dead,
            AnchorDamagePayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record DataSyncPayload(byte[] data) implements CustomPayload {
        public static final CustomPayload.Id<DataSyncPayload> ID = new CustomPayload.Id<>(DATA_SYNC);
        public static final PacketCodec<RegistryByteBuf, DataSyncPayload> CODEC = PacketCodec.create(
            (PacketEncoder<RegistryByteBuf, DataSyncPayload>) (buf, value) -> buf.writeBytes(value.data),
            (PacketDecoder<RegistryByteBuf, DataSyncPayload>) buf -> {
                byte[] b = new byte[buf.readableBytes()];
                buf.readBytes(b);
                return new DataSyncPayload(b);
            }
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record OpusUsePayload(int remnantRawId, boolean showBook) implements CustomPayload {
        public static final CustomPayload.Id<OpusUsePayload> ID = new CustomPayload.Id<>(OPUS_USE);
        public static final PacketCodec<RegistryByteBuf, OpusUsePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, OpusUsePayload::remnantRawId,
            PacketCodecs.BOOL, OpusUsePayload::showBook,
            OpusUsePayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record EtherealAnimationPayload() implements CustomPayload {
        public static final CustomPayload.Id<EtherealAnimationPayload> ID = new CustomPayload.Id<>(ETHEREAL_ANIMATION);
        public static final PacketCodec<RegistryByteBuf, EtherealAnimationPayload> CODEC = PacketCodec.unit(new EtherealAnimationPayload());

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record BodyCurePayload(int entityId) implements CustomPayload {
        public static final CustomPayload.Id<BodyCurePayload> ID = new CustomPayload.Id<>(BODY_CURE);
        public static final PacketCodec<RegistryByteBuf, BodyCurePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, BodyCurePayload::entityId,
            BodyCurePayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ObeliskPowerUpdatePayload(BlockPos pos, int coreWidth, int coreHeight, float powerRate) implements CustomPayload {
        public static final CustomPayload.Id<ObeliskPowerUpdatePayload> ID = new CustomPayload.Id<>(OBELISK_POWER_UPDATE);
        public static final PacketCodec<RegistryByteBuf, ObeliskPowerUpdatePayload> CODEC = PacketCodec.tuple(
            BlockPos.PACKET_CODEC, ObeliskPowerUpdatePayload::pos,
            PacketCodecs.VAR_INT, ObeliskPowerUpdatePayload::coreWidth,
            PacketCodecs.VAR_INT, ObeliskPowerUpdatePayload::coreHeight,
            PacketCodecs.FLOAT, ObeliskPowerUpdatePayload::powerRate,
            ObeliskPowerUpdatePayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record RiftWitnessedPayload(Text name) implements CustomPayload {
        public static final CustomPayload.Id<RiftWitnessedPayload> ID = new CustomPayload.Id<>(RIFT_WITNESSED);
        public static final PacketCodec<RegistryByteBuf, RiftWitnessedPayload> CODEC = PacketCodec.tuple(
            TextCodecs.UNLIMITED_TEXT_PACKET_CODEC, RiftWitnessedPayload::name,
            RiftWitnessedPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    // === Client -> Server payloads ===

    public record EtherealFracturePayload() implements CustomPayload {
        public static final CustomPayload.Id<EtherealFracturePayload> ID = new CustomPayload.Id<>(ETHEREAL_FRACTURE);
        public static final PacketCodec<RegistryByteBuf, EtherealFracturePayload> CODEC = PacketCodec.unit(new EtherealFracturePayload());

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record OpenCraftingPayload() implements CustomPayload {
        public static final CustomPayload.Id<OpenCraftingPayload> ID = new CustomPayload.Id<>(OPEN_CRAFTING_MENU);
        public static final PacketCodec<RegistryByteBuf, OpenCraftingPayload> CODEC = PacketCodec.unit(new OpenCraftingPayload());

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record IndirectAbilityPayload(AbilityType type) implements CustomPayload {
        public static final CustomPayload.Id<IndirectAbilityPayload> ID = new CustomPayload.Id<>(USE_INDIRECT_ABILITY);
        public static final PacketCodec<RegistryByteBuf, IndirectAbilityPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, p -> p.type.ordinal(),
            ordinal -> new IndirectAbilityPayload(AbilityType.values()[ordinal])
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record UseRiftPayload(ObeliskDescriptor target) implements CustomPayload {
        public static final CustomPayload.Id<UseRiftPayload> ID = new CustomPayload.Id<>(USE_RIFT);
        public static final PacketCodec<RegistryByteBuf, UseRiftPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.fromCodec(ObeliskDescriptor.CODEC), UseRiftPayload::target,
            UseRiftPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(AnchorDamagePayload.ID, AnchorDamagePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DataSyncPayload.ID, DataSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpusUsePayload.ID, OpusUsePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EtherealAnimationPayload.ID, EtherealAnimationPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BodyCurePayload.ID, BodyCurePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ObeliskPowerUpdatePayload.ID, ObeliskPowerUpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RiftWitnessedPayload.ID, RiftWitnessedPayload.CODEC);

        PayloadTypeRegistry.playC2S().register(EtherealFracturePayload.ID, EtherealFracturePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(OpenCraftingPayload.ID, OpenCraftingPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(IndirectAbilityPayload.ID, IndirectAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(UseRiftPayload.ID, UseRiftPayload.CODEC);
    }

    // === Sending helpers ===

    public static void sendTo(ServerPlayerEntity player, CustomPayload payload) {
        if (player.networkHandler != null) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static OpusUsePayload createOpusUsePacket(RemnantType chosenType, boolean showBook) {
        return new OpusUsePayload(RemnantTypes.getRawId(chosenType), showBook);
    }

    public static DataSyncPayload createDataSyncMessage(SubDataManagerHelper helper) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        List<SubDataManager<?>> managers = helper.streamDataManagers().toList();
        buf.writeVarInt(managers.size());
        for (SubDataManager<?> manager : managers) {
            Requiem.LOGGER.info("[Requiem] Synchronizing data for {} ({})", manager.getFabricId(), manager);
            buf.writeIdentifier(manager.getFabricId());
            manager.toPacket(buf);
        }
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        return new DataSyncPayload(data);
    }

    public static void sendRiftUseMessage(ObeliskDescriptor target) {
        ClientPlayNetworking.send(new UseRiftPayload(target));
    }

    public static void sendIndirectAbilityUseMessage(AbilityType type) {
        ClientPlayNetworking.send(new IndirectAbilityPayload(type));
    }

    public static void sendSupercrafterMessage() {
        ClientPlayNetworking.send(new OpenCraftingPayload());
    }

    public static void sendFractureMessage() {
        ClientPlayNetworking.send(new EtherealFracturePayload());
    }

    public static void sendEtherealAnimationMessage(ServerPlayerEntity player) {
        sendTo(player, new EtherealAnimationPayload());
    }

    public static void sendBodyCureMessage(LivingEntity entity) {
        BodyCurePayload payload = new BodyCurePayload(entity.getId());
        for (ServerPlayerEntity player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, payload);
        }
        if (entity instanceof ServerPlayerEntity player) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendAnchorDamageMessage(ServerPlayerEntity player, boolean dead) {
        sendTo(player, new AnchorDamagePayload(dead));
    }

    public static void sendObeliskPowerUpdateMessage(RunestoneBlockEntity runestone) {
        ObeliskPowerUpdatePayload payload = new ObeliskPowerUpdatePayload(
            runestone.getPos(),
            runestone.getCoreWidth(),
            runestone.getCoreHeight(),
            runestone.getPowerRate()
        );
        for (ServerPlayerEntity player : PlayerLookup.tracking(runestone)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendRiftWitnessedMessage(ServerPlayerEntity player, Text obeliskName) {
        sendTo(player, new RiftWitnessedPayload(obeliskName));
    }
}
