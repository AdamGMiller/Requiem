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
package ladysnake.pandemonium.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ladysnake.requiem.Requiem;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PandemoniumConfig {
    public static final PossessConfig possession = new PossessConfig();

    public static class PossessConfig {
        public boolean allowPossessingAllMobs = false;
    }

    private static class Root {
        public PossessConfig possession = PandemoniumConfig.possession;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path configPath = FabricLoader.getInstance().getConfigDir().resolve("pandemonium.json");

    public static void load() {
        if (Files.exists(configPath)) {
            try (Reader in = Files.newBufferedReader(configPath)) {
                Root root = GSON.fromJson(in, Root.class);
                if (root != null && root.possession != null) {
                    possession.allowPossessingAllMobs = root.possession.allowPossessingAllMobs;
                }
            } catch (IOException | RuntimeException e) {
                Requiem.LOGGER.error("[Pandemonium] Failed to load config", e);
            }
        }
        PandemoniumConfig.save();
    }

    public static void save() {
        Root root = new Root();
        root.possession = possession;
        try (Writer out = Files.newBufferedWriter(configPath)) {
            GSON.toJson(root, out);
        } catch (IOException e) {
            Requiem.LOGGER.error("[Pandemonium] Failed to save config", e);
        }
    }
}
