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
package ladysnake.requiem.core;

import ladysnake.requiem.api.v1.entity.ability.AbilityType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.payload.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class RequiemCoreNetworking {
    // Client -> Server
    public static final Identifier USE_DIRECT_ABILITY = RequiemCore.id("direct_ability");
    public static final Identifier HUGGING_WALL = RequiemCore.id("hugging_wall");
    public static final Identifier CONSUME_RESURRECTION_ITEM = RequiemCore.id("consume_resurrection_item");

    public record DirectAbilityPayload(AbilityType type, int entityId) implements CustomPayload {
        public static final CustomPayload.Id<DirectAbilityPayload> ID = new CustomPayload.Id<>(USE_DIRECT_ABILITY);
        public static final PacketCodec<RegistryByteBuf, DirectAbilityPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, p -> p.type.ordinal(),
            PacketCodecs.VAR_INT, DirectAbilityPayload::entityId,
            (ordinal, id) -> new DirectAbilityPayload(AbilityType.values()[ordinal], id)
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record HuggingWallPayload(boolean hugging) implements CustomPayload {
        public static final CustomPayload.Id<HuggingWallPayload> ID = new CustomPayload.Id<>(HUGGING_WALL);
        public static final PacketCodec<RegistryByteBuf, HuggingWallPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, HuggingWallPayload::hugging,
            HuggingWallPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ConsumeResurrectionItemPayload(int userId, ItemStack stack) implements CustomPayload {
        public static final CustomPayload.Id<ConsumeResurrectionItemPayload> ID = new CustomPayload.Id<>(CONSUME_RESURRECTION_ITEM);
        public static final PacketCodec<RegistryByteBuf, ConsumeResurrectionItemPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ConsumeResurrectionItemPayload::userId,
            ItemStack.OPTIONAL_PACKET_CODEC, ConsumeResurrectionItemPayload::stack,
            ConsumeResurrectionItemPayload::new
        );

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(DirectAbilityPayload.ID, DirectAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(HuggingWallPayload.ID, HuggingWallPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ConsumeResurrectionItemPayload.ID, ConsumeResurrectionItemPayload.CODEC);
    }

    public static void sendAbilityUseMessage(AbilityType type, Entity entity) {
        ClientPlayNetworking.send(new DirectAbilityPayload(type, entity.getId()));
    }

    public static void sendHugWallMessage(boolean hugging) {
        ClientPlayNetworking.send(new HuggingWallPayload(hugging));
    }

    public static void sendItemConsumptionPacket(Entity user, ItemStack stack) {
        if (user.getWorld() instanceof ServerWorld) {
            ConsumeResurrectionItemPayload payload = new ConsumeResurrectionItemPayload(user.getId(), stack);
            for (ServerPlayerEntity player : PlayerLookup.tracking(user)) {
                ServerPlayNetworking.send(player, payload);
            }
            if (user instanceof ServerPlayerEntity player) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static void sendToAllTrackingIncluding(Entity tracked, Packet<?> packet) {
        for (ServerPlayerEntity player : PlayerLookup.tracking(tracked)) {
            player.networkHandler.send(packet);
        }
        if (tracked instanceof ServerPlayerEntity player) {
            player.networkHandler.send(packet);
        }
    }
}
