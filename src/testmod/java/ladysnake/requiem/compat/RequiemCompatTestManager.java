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
 */
package ladysnake.requiem.compat;

import ladysnake.requiem.api.v1.annotation.CalledThroughReflection;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;

/**
 * Formerly: dynamic test registration for optional compat mods (Quilt-only mechanism).
 * Under Fabric GameTest, tests are registered via fabric.mod.json entrypoints.
 * {@link OriginsCompatTest} is now registered directly as an entrypoint and
 * skips gracefully when Origins is not loaded.
 */
@CalledThroughReflection
public class RequiemCompatTestManager implements FabricGameTest {
    // No @GameTest methods — OriginsCompatTest is now a direct entrypoint.
}

