/*
 * This file is part of Baritone.
 *
 * Baritone is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Baritone is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Baritone.  If not, see <https://www.gnu.org/licenses/>.
 */
package baritone;

import baritone.api.fakeplayer.FakePlayers;
import baritone.command.defaults.ClickCommand;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketEncoder;
import net.minecraft.network.packet.payload.CustomPayload;
import net.minecraft.util.UuidUtil;

import java.util.UUID;

/**
 * Central registration of Automatone's custom network payloads (1.21 networking API).
 */
public final class AutomatoneNetworking {
    private AutomatoneNetworking() {}

    public record OpenClickScreenPayload(UUID uuid) implements CustomPayload {
        public static final CustomPayload.Id<OpenClickScreenPayload> ID = new CustomPayload.Id<>(ClickCommand.OPEN_CLICK_SCREEN);
        public static final PacketCodec<RegistryByteBuf, OpenClickScreenPayload> CODEC = PacketCodec.tuple(
            UuidUtil.PACKET_CODEC, OpenClickScreenPayload::uuid,
            OpenClickScreenPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record FakePlayerSpawnPayload(byte[] data) implements CustomPayload {
        public static final CustomPayload.Id<FakePlayerSpawnPayload> ID = new CustomPayload.Id<>(FakePlayers.SPAWN_PACKET_ID);
        public static final PacketCodec<RegistryByteBuf, FakePlayerSpawnPayload> CODEC = PacketCodec.create(
            (PacketEncoder<RegistryByteBuf, FakePlayerSpawnPayload>) (buf, value) -> buf.writeBytes(value.data),
            buf -> {
                byte[] b = new byte[buf.readableBytes()];
                buf.readBytes(b);
                return new FakePlayerSpawnPayload(b);
            }
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record FakePlayerProfilePayload(byte[] data) implements CustomPayload {
        public static final CustomPayload.Id<FakePlayerProfilePayload> ID = new CustomPayload.Id<>(FakePlayers.PROFILE_UPDATE_PACKET_ID);
        public static final PacketCodec<RegistryByteBuf, FakePlayerProfilePayload> CODEC = PacketCodec.create(
            (PacketEncoder<RegistryByteBuf, FakePlayerProfilePayload>) (buf, value) -> buf.writeBytes(value.data),
            buf -> {
                byte[] b = new byte[buf.readableBytes()];
                buf.readBytes(b);
                return new FakePlayerProfilePayload(b);
            }
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(OpenClickScreenPayload.ID, OpenClickScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FakePlayerSpawnPayload.ID, FakePlayerSpawnPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FakePlayerProfilePayload.ID, FakePlayerProfilePayload.CODEC);
    }
}
