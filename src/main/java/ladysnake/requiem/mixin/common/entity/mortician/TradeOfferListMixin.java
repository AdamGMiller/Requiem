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
package ladysnake.requiem.mixin.common.entity.mortician;

import com.mojang.serialization.Codec;
import ladysnake.requiem.common.entity.RemnantTradeOffer;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rebuilds {@link TradeOfferList}'s codecs to be aware of {@link RemnantTradeOffer}.
 * <p>
 * 1.21 replaced the old {@code TradeOfferList(NbtCompound)} constructor (which Requiem used to hook to
 * restore demon trades on load) with {@link TradeOfferList#CODEC} / {@link TradeOfferList#PACKET_CODEC}.
 * The vanilla codecs only know about plain {@link TradeOffer}s, so without this mixin a mortician's demon
 * trades are silently downgraded to vanilla offers on save/load and on client sync.
 */
@Mixin(TradeOfferList.class)
public class TradeOfferListMixin {
    @Mutable
    @Shadow
    @Final
    public static Codec<TradeOfferList> CODEC;

    @Mutable
    @Shadow
    @Final
    public static PacketCodec<RegistryByteBuf, TradeOfferList> PACKET_CODEC;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void requiem$wrapTradeCodecs(CallbackInfo ci) {
        CODEC = RemnantTradeOffer.wrapCodec(TradeOffer.CODEC).listOf()
            .fieldOf("Recipes")
            .xmap(RemnantTradeOffer::toOfferList, list -> list)
            .codec();
        PACKET_CODEC = RemnantTradeOffer.wrapPacketCodec(TradeOffer.PACKET_CODEC)
            .apply(PacketCodecs.toCollection(size -> new TradeOfferList()));
    }
}
