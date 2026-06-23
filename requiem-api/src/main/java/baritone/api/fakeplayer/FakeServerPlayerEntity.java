/*
 * Requiem
 * Copyright (C) 2017-2024 Ladysnake
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; If not, see <https://www.gnu.org/licenses>.
 */
package baritone.api.fakeplayer;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ClientInformation;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.UUID;

/**
 * TEMPORARY STUB for the Requiem 1.21.1 port.
 *
 * <p>Automatone (the Baritone fork that normally provides this class plus possessed-mob
 * pathfinding) has no 1.21.1 build. This minimal fake player exists only so that requiem-api
 * compiles and loads. The full automatone behaviour (pathfinding, networking side effects,
 * inventory helpers) is intentionally deferred to a later phase of the port.
 */
public class FakeServerPlayerEntity extends ServerPlayerEntity {

    public FakeServerPlayerEntity(EntityType<? extends PlayerEntity> type, ServerWorld world) {
        this(type, world, new GameProfile(UUID.randomUUID(), "FakePlayer"));
    }

    public FakeServerPlayerEntity(EntityType<? extends PlayerEntity> type, ServerWorld world, GameProfile profile) {
        super(world.getServer(), world, profile, ClientInformation.defaults());
    }
}
