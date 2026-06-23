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
package ladysnake.requiem.common.screen;

import ladysnake.requiem.Requiem;
import ladysnake.requiem.api.v1.block.ObeliskDescriptor;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketEncoder;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;

import java.util.LinkedHashSet;
import java.util.Set;

public final class RequiemScreenHandlers {
    private static final PacketCodec<RegistryByteBuf, RiftScreenHandlerFactory.OpeningData> RIFT_OPENING_DATA_CODEC = PacketCodec.create(
        (PacketEncoder<RegistryByteBuf, RiftScreenHandlerFactory.OpeningData>) RequiemScreenHandlers::writeRiftOpeningData,
        RequiemScreenHandlers::readRiftOpeningData
    );

    public static final ScreenHandlerType<RiftScreenHandler> RIFT_SCREEN_HANDLER = new ExtendedScreenHandlerType<RiftScreenHandler, RiftScreenHandlerFactory.OpeningData>(
        (syncId, inventory, data) -> new RiftScreenHandler(syncId, data.source(), data.knownObelisks()),
        RIFT_OPENING_DATA_CODEC
    );

    public static void init() {
        Registry.register(Registries.SCREEN_HANDLER_TYPE, Requiem.id("rift"), RIFT_SCREEN_HANDLER);
    }

    private static void writeRiftOpeningData(RegistryByteBuf buf, RiftScreenHandlerFactory.OpeningData data) {
        buf.encode(NbtOps.INSTANCE, ObeliskDescriptor.CODEC, data.source());
        buf.writeCollection(data.knownObelisks(), (b, o) -> b.encode(NbtOps.INSTANCE, ObeliskDescriptor.CODEC, o));
    }

    private static RiftScreenHandlerFactory.OpeningData readRiftOpeningData(RegistryByteBuf buf) {
        ObeliskDescriptor source = buf.decode(NbtOps.INSTANCE, ObeliskDescriptor.CODEC);
        Set<ObeliskDescriptor> obeliskPositions = buf.readCollection(LinkedHashSet::new, b -> b.decode(NbtOps.INSTANCE, ObeliskDescriptor.CODEC));
        return new RiftScreenHandlerFactory.OpeningData(source, obeliskPositions);
    }
}
