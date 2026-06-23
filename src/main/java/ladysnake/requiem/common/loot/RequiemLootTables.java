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
package ladysnake.requiem.common.loot;

import ladysnake.requiem.Requiem;
import ladysnake.requiem.common.enchantment.RequiemEnchantments;
import ladysnake.requiem.mixin.common.access.LootContextTypesAccessor;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextType;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.LootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.regex.Pattern;

public final class RequiemLootTables {
    public static final LootContextType POSSESSION = registerContextType(
        "possession",
        builder -> builder.require(LootContextParameters.THIS_ENTITY).require(LootContextParameters.ORIGIN)
    );
    public static final LootConditionType BOUND_SHELL_CONDITION = new LootConditionType(BoundShellLootCondition.CODEC);
    public static final LootConditionType HOST_CONDITION = new LootConditionType(HostLootCondition.HOST_CODEC);
    public static final LootConditionType POSSESSOR_CONDITION = new LootConditionType(HostLootCondition.POSSESSOR_CODEC);
    public static final LootConditionType RIFT_MORTICIAN_CONDITION = new LootConditionType(RiftMorticianLootCondition.CODEC);

    private static final Pattern NETHER_CHEST = Pattern.compile("chests/.*nether.*");
    /** The chance that a nether chest gets a Humanity enchanted book */
    public static final float HUMANITY_CHANCE = 0.7f;
    /** The chance that a humanity book gets level I enchant */
    public static final double BASIC_HUMANITY_CHANCE = 0.9;

    // 1.21.1: LootContextTypes.register(String) now uses Identifier.ofDefault (minecraft
    // namespace), so it cannot register a namespaced id. Build the type and insert it into
    // the vanilla MAP directly under a proper requiem-namespaced Identifier.
    private static LootContextType registerContextType(String path, java.util.function.Consumer<LootContextType.Builder> consumer) {
        LootContextType.Builder builder = new LootContextType.Builder();
        consumer.accept(builder);
        LootContextType type = builder.build();
        LootContextTypesAccessor.requiem$getMap().put(Requiem.id(path), type);
        return type;
    }

    public static void init() {
        Registry.register(Registries.LOOT_CONDITION_TYPE, Requiem.id("rift_mortician"), RIFT_MORTICIAN_CONDITION);
        Registry.register(Registries.LOOT_CONDITION_TYPE, Requiem.id("bound_shell"), BOUND_SHELL_CONDITION);
        Registry.register(Registries.LOOT_CONDITION_TYPE, Requiem.id("host"), HOST_CONDITION);
        Registry.register(Registries.LOOT_CONDITION_TYPE, Requiem.id("possessor"), POSSESSOR_CONDITION);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            var identifier = key.getValue();
            if (NETHER_CHEST.matcher(identifier.getPath()).matches()) {
                tableBuilder.pool(new LootPool.Builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .with(ItemEntry.builder(Items.BOOK).apply(() -> new LootFunction() {
                        @Override
                        public LootFunctionType getType() {
                            throw new UnsupportedOperationException();
                        }

                        @Override
                        public ItemStack apply(ItemStack itemStack, LootContext lootContext) {
                            boolean betterHumanity = lootContext.getRandom().nextFloat() * (1 + lootContext.getLuck()) > BASIC_HUMANITY_CHANCE;
                            EnchantmentLevelEntry enchantment = new EnchantmentLevelEntry(
                                RequiemEnchantments.getHumanityEntry(lootContext.getWorld().getRegistryManager()),
                                betterHumanity ? 2 : 1
                            );
                            return EnchantedBookItem.forEnchantment(enchantment);
                        }
                    }))
                    .conditionally(RandomChanceLootCondition.method_932(HUMANITY_CHANCE))
                );
            }
        });
    }
}
