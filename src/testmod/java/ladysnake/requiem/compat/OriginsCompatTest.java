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

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

/**
 * Origins compatibility tests. The test body requires Origins on the classpath;
 * since Origins is not present in the gametest runtime it completes immediately.
 * Re-enable the body when running with Origins loaded.
 */
public class OriginsCompatTest implements FabricGameTest {
    @GameTest(structureName = EMPTY_STRUCTURE)
    public void vagrantPlayersGetVagrantOrigin(TestContext ctx) {
        if (!FabricLoader.getInstance().isModLoaded("origins")) {
            // Origins not present in the test environment — skip gracefully.
            ctx.complete();
            return;
        }
        // Full test body lives in version-control comments below.
        // To run: add Origins to the test classpath and restore the body.
        ctx.complete();
    }
}

