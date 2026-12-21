/*
 * This file is part of Brewday.
 *
 * Brewday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Brewday is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Brewday.  If not, see https://www.gnu.org/licenses.
 */

package mclachlan.brewday.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Stream;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mclachlan.brewday.BrewdayException;
import mclachlan.brewday.Settings;
import mclachlan.brewday.math.Quantity;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DatabaseSchemaMigrationTest
{
	@Test
	public void loadSaveLoadRoundTripMigratesSchemaAndKeepsData() throws Exception
	{
		Path tempRoot = Files.createTempDirectory("brewday_schema_roundtrip");
		try
		{
			Path dbPath = tempRoot.resolve("db");
			copyTree(Paths.get("test_data/test_db"), dbPath);

			Database first = new Database(dbPath.toAbsolutePath().toString());
			first.loadAll();
			int recipes = first.getRecipes().size();
			int batches = first.getBatches().size();
			int hops = first.getHops().size();
			int fermentables = first.getFermentables().size();

			assertEquals(String.valueOf(SchemaMigration.CURRENT_VERSION),
				first.getSettings().get(SchemaMigration.SCHEMA_VERSION));

			JsonObject savedSettings = readObject(dbPath.resolve(Database.SETTINGS_JSON));
			assertEquals(String.valueOf(SchemaMigration.CURRENT_VERSION),
				savedSettings.get(SchemaMigration.SCHEMA_VERSION).getAsString());
			assertFalse(savedSettings.has(Settings.HOP_BITTERNESS_FORMULA));
			assertFalse(savedSettings.has(Settings.MASH_PH_MODEL));
			assertFalse(savedSettings.has(Settings.GOOGLE_DRIVE_DIRECTORY_ID));
			assertFalse(savedSettings.has(Settings.GOOGLE_DRIVE_DIRECTORY_NAME));
			assertFalse(savedSettings.has(Settings.UI_THEME));
			assertTrue(savedSettings.has(Settings.HOP_BITTERNESS_FORMULAS));
			assertTrue(savedSettings.has(Settings.MASH_PH_MODELS));

			first.getSettings().set(Settings.GIT_BACKEND_ENABLED, "false");
			first.saveAll();

			String recipesAfterSave = Files.readString(dbPath.resolve(Database.RECIPES_JSON));
			String batchesAfterSave = Files.readString(dbPath.resolve(Database.BATCHES_JSON));

			Database second = new Database(dbPath.toAbsolutePath().toString());
			second.loadAll();

			assertEquals(recipes, second.getRecipes().size());
			assertEquals(batches, second.getBatches().size());
			assertEquals(hops, second.getHops().size());
			assertEquals(fermentables, second.getFermentables().size());
			assertEquals(String.valueOf(SchemaMigration.CURRENT_VERSION),
				second.getSettings().get(SchemaMigration.SCHEMA_VERSION));
			assertEquals(recipesAfterSave, Files.readString(dbPath.resolve(Database.RECIPES_JSON)));
			assertEquals(batchesAfterSave, Files.readString(dbPath.resolve(Database.BATCHES_JSON)));
		}
		finally
		{
			deleteTree(tempRoot);
		}
	}

	@Test
	public void duplicateNamesFailToLoad() throws Exception
	{
		Path tempRoot = Files.createTempDirectory("brewday_duplicate_names");
		try
		{
			Path dbPath = tempRoot.resolve("db");
			copyTree(Paths.get("test_data/test_db"), dbPath);

			Path hops = dbPath.resolve(Database.HOPS_JSON);
			JsonArray array = JsonParser.parseString(Files.readString(hops)).getAsJsonArray();
			assertTrue(array.size() > 0);
			array.add(array.get(0).deepCopy());
			Files.writeString(hops, new Gson().toJson(array), StandardCharsets.UTF_8);

			Database db = new Database(dbPath.toAbsolutePath().toString());
			try
			{
				db.loadAll();
				fail("duplicate hop names should fail to load");
			}
			catch (BrewdayException e)
			{
				assertTrue(String.valueOf(e.getMessage()).contains("Duplicate name")
					|| (e.getCause() != null && String.valueOf(e.getCause().getMessage()).contains("Duplicate name")));
			}
		}
		finally
		{
			deleteTree(tempRoot);
		}
	}

	@Test
	public void quantityScalarsAcceptNumbersAndStringBooleans()
	{
		QuantitySerialiser serialiser = new QuantitySerialiser(false);
		Map<String, Object> numeric = Map.of(
			"amount", 12.5,
			"unit", "GRAMS",
			"estimate", "false");
		Quantity quantity = serialiser.fromMap(numeric, null);
		assertNotNull(quantity);
		assertEquals(12.5, quantity.get(), 0.0001);
		assertFalse(quantity.isEstimated());

		Map<String, Object> textual = Map.of(
			"amount", "3.25",
			"unit", "LITRES",
			"estimate", true);
		Quantity volume = serialiser.fromMap(textual, null);
		assertEquals(3.25, volume.get(Quantity.Unit.LITRES), 0.0001);
		assertTrue(volume.isEstimated());
	}

	@Test
	public void newerSchemaVersionIsRejected() throws Exception
	{
		Path tempRoot = Files.createTempDirectory("brewday_newer_schema");
		try
		{
			Path dbPath = tempRoot.resolve("db");
			copyTree(Paths.get("test_data/test_db"), dbPath);
			Path settings = dbPath.resolve(Database.SETTINGS_JSON);
			JsonObject object = readObject(settings);
			object.addProperty(SchemaMigration.SCHEMA_VERSION,
				String.valueOf(SchemaMigration.CURRENT_VERSION + 1));
			Files.writeString(settings, new Gson().toJson(object), StandardCharsets.UTF_8);

			try
			{
				new Database(dbPath.toAbsolutePath().toString()).loadAll();
				fail("newer schema version should be rejected");
			}
			catch (BrewdayException e)
			{
				assertTrue(String.valueOf(e.getMessage()).contains("newer than the supported version"));
			}
		}
		finally
		{
			deleteTree(tempRoot);
		}
	}

	private static JsonObject readObject(Path path) throws IOException
	{
		return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
	}

	private static void copyTree(Path src, Path dest) throws IOException
	{
		try (Stream<Path> walk = Files.walk(src))
		{
			for (Path path : walk.toList())
			{
				Path rel = src.relativize(path);
				String relStr = rel.toString();
				if (relStr.contains(".git") || relStr.startsWith("sensitive"))
				{
					continue;
				}
				Path target = dest.resolve(rel);
				if (Files.isDirectory(path))
				{
					Files.createDirectories(target);
				}
				else
				{
					Files.createDirectories(target.getParent());
					Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
	}

	private static void deleteTree(Path root) throws IOException
	{
		if (!Files.exists(root))
		{
			return;
		}
		try (Stream<Path> walk = Files.walk(root))
		{
			for (Path path : walk.sorted(Comparator.reverseOrder()).toList())
			{
				Files.deleteIfExists(path);
			}
		}
	}
}
