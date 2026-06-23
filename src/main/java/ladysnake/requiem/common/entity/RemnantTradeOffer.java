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
package ladysnake.requiem.common.entity;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradeableItem;

import java.util.List;
import java.util.Optional;

public class RemnantTradeOffer extends TradeOffer {
    public static final String DEMON_TRADE_KEY = "requiem:demon_trade";

    private final TradeOffer vanillaOffer, demonOffer;
    private final boolean exorcism;
    private boolean tempDisabled;
    boolean demonCustomer;

    /**
     * Wraps the vanilla {@link TradeOffer} {@link Codec} so that {@link RemnantTradeOffer}s round-trip
     * through NBT serialization. 1.21 moved trade serialization to codecs, which would otherwise drop
     * the demon/vanilla offer pair and downgrade mortician trades to plain offers on save/load.
     */
    public static Codec<TradeOffer> wrapCodec(Codec<TradeOffer> original) {
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<TradeOffer, T>> decode(DynamicOps<T> ops, T input) {
                NbtElement nbt = ops.convertTo(NbtOps.INSTANCE, input);
                if (nbt instanceof NbtCompound compound && compound.getBoolean(DEMON_TRADE_KEY)) {
                    return DataResult.success(Pair.of(fromNbt(compound), ops.empty()));
                }
                return original.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(TradeOffer offer, DynamicOps<T> ops, T prefix) {
                if (offer instanceof RemnantTradeOffer remnantOffer) {
                    return DataResult.success(NbtOps.INSTANCE.convertTo(ops, remnantOffer.toNbt()));
                }
                return original.encode(offer, ops, prefix);
            }
        };
    }

    /**
     * Wraps the vanilla {@link TradeOffer} {@link PacketCodec} so that {@link RemnantTradeOffer}s survive
     * being synced to the client (the client needs the {@link RemnantTradeOffer} subtype to display the
     * exorcism trade overlay). A leading boolean flags remnant offers on the wire.
     */
    public static PacketCodec<RegistryByteBuf, TradeOffer> wrapPacketCodec(PacketCodec<RegistryByteBuf, TradeOffer> original) {
        return new PacketCodec<>() {
            @Override
            public TradeOffer decode(RegistryByteBuf buf) {
                if (buf.readBoolean()) {
                    return fromNbt(buf.readNbtCompound());
                }
                return original.decode(buf);
            }

            @Override
            public void encode(RegistryByteBuf buf, TradeOffer offer) {
                if (offer instanceof RemnantTradeOffer remnantOffer) {
                    buf.writeBoolean(true);
                    buf.writeNbt(remnantOffer.toNbt());
                } else {
                    buf.writeBoolean(false);
                    original.encode(buf, offer);
                }
            }
        };
    }

    public static TradeOfferList toOfferList(List<TradeOffer> offers) {
        TradeOfferList list = new TradeOfferList();
        list.addAll(offers);
        return list;
    }

    public static RemnantTradeOffer fromNbt(NbtCompound compound) {
        TradeOffer vanillaOffer = tradeOfferFromNbt(compound.getCompound("vanilla_offer"));
        TradeOffer demonOffer = tradeOfferFromNbt(compound.getCompound("demon_offer"));
        boolean exorcism = compound.getBoolean("exorcism");
        RemnantTradeOffer offer = new RemnantTradeOffer(vanillaOffer, demonOffer, exorcism);
        // Need this specifically to sync trades in singleplayer
        if (compound.getBoolean("demon_customer")) offer.demonCustomer = true;
        if (compound.getBoolean("temp_disabled")) offer.tempDisabled = true;
        return offer;
    }

    public RemnantTradeOffer(TradeOffer vanillaOffer, TradeOffer demonOffer, boolean exorcism) {
        super(vanillaOffer.getFirstBuyItem(), vanillaOffer.getSecondBuyItem(), vanillaOffer.getSellItem(), vanillaOffer.getUses(), vanillaOffer.getMaxUses(), vanillaOffer.getMerchantExperience(), vanillaOffer.getPriceMultiplier(), vanillaOffer.getDemandBonus());
        this.vanillaOffer = vanillaOffer;
        this.demonOffer = demonOffer;
        this.exorcism = exorcism;
    }

    private static TradeOffer tradeOfferFromNbt(NbtCompound compound) {
        return TradeOffer.CODEC.parse(NbtOps.INSTANCE, compound).result().orElseThrow();
    }

    private static NbtCompound tradeOfferToNbt(TradeOffer offer) {
        NbtElement encoded = TradeOffer.CODEC.encodeStart(NbtOps.INSTANCE, offer).result().orElseThrow();
        return (NbtCompound) encoded;
    }

    private TradeOffer getDelegate() {
        return this.demonCustomer ? this.demonOffer : this.vanillaOffer;
    }

    public boolean isExorcism() {
        return this.demonCustomer && this.exorcism;
    }

    @Override
    public ItemStack getOriginalFirstBuyItem() {
        return getDelegate().getOriginalFirstBuyItem();
    }

    @Override
    public ItemStack getAdjustedFirstBuyItem() {
        return getDelegate().getAdjustedFirstBuyItem();
    }

    @Override
    public TradeableItem getFirstBuyItem() {
        return getDelegate().getFirstBuyItem();
    }

    @Override
    public Optional<TradeableItem> getSecondBuyItem() {
        return getDelegate().getSecondBuyItem();
    }

    @Override
    public ItemStack getSecondBuyItemAsStack() {
        return getDelegate().getSecondBuyItemAsStack();
    }

    @Override
    public ItemStack getSellItem() {
        return getDelegate().getSellItem();
    }

    @Override
    public void updateDemandBonus() {
        getDelegate().updateDemandBonus();
    }

    @Override
    public ItemStack copySellItem() {
        return getDelegate().copySellItem();
    }

    @Override
    public int getUses() {
        return getDelegate().getUses();
    }

    @Override
    public void resetUses() {
        getDelegate().resetUses();
    }

    @Override
    public int getMaxUses() {
        return getDelegate().getMaxUses();
    }

    @Override
    public void use() {
        getDelegate().use();
    }

    @Override
    public int getDemandBonus() {
        return getDelegate().getDemandBonus();
    }

    @Override
    public void increaseSpecialPrice(int increment) {
        getDelegate().increaseSpecialPrice(increment);
    }

    @Override
    public void clearSpecialPrice() {
        getDelegate().clearSpecialPrice();
    }

    @Override
    public int getSpecialPrice() {
        return getDelegate().getSpecialPrice();
    }

    @Override
    public void setSpecialPrice(int specialPrice) {
        getDelegate().setSpecialPrice(specialPrice);
    }

    @Override
    public float getPriceMultiplier() {
        return getDelegate().getPriceMultiplier();
    }

    @Override
    public int getMerchantExperience() {
        return getDelegate().getMerchantExperience();
    }

    @Override
    public boolean isDisabled() {
        return tempDisabled || getDelegate().isDisabled();
    }

    @Override
    public void disable() {
        getDelegate().disable();
    }

    @Override
    public boolean hasBeenUsed() {
        return getDelegate().hasBeenUsed();
    }

    @Override
    public boolean shouldRewardPlayerExperience() {
        return getDelegate().shouldRewardPlayerExperience();
    }

    public NbtCompound toNbt() {
        NbtCompound whole = new NbtCompound();
        whole.putBoolean(DEMON_TRADE_KEY, true);
        whole.put("demon_offer", tradeOfferToNbt(this.demonOffer));
        whole.put("vanilla_offer", tradeOfferToNbt(this.vanillaOffer));
        whole.putBoolean("exorcism", this.exorcism);
        if (this.demonCustomer) whole.putBoolean("demon_customer", true);
        if (this.tempDisabled) whole.putBoolean("temp_disabled", true);
        return whole;
    }

    @Override
    public boolean matchesBuyItems(ItemStack first, ItemStack second) {
        return getDelegate().matchesBuyItems(first, second);
    }

    @Override
    public boolean depleteBuyItems(ItemStack firstBuyStack, ItemStack secondBuyStack) {
        return getDelegate().depleteBuyItems(firstBuyStack, secondBuyStack);
    }

    @Override
    public TradeOffer copy() {
        RemnantTradeOffer copy = new RemnantTradeOffer(this.vanillaOffer.copy(), this.demonOffer.copy(), this.exorcism);
        copy.demonCustomer = this.demonCustomer;
        copy.tempDisabled = this.tempDisabled;
        return copy;
    }

    public void setRemnant(boolean demon) {
        demonCustomer = demon;
    }

    public void setTempDisabled(boolean tempDisabled) {
        this.tempDisabled = tempDisabled;
    }
}
