/*
 * This file is part of Brewday.
 *
 * Brewday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package mclachlan.brewday.db;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;
import com.google.gson.JsonParser;
import mclachlan.brewday.Settings;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DatabaseAtomicWriteTest
{
	@Test
	public void saveAllWritesValidJsonAndLeavesNoTemporaryFiles() throws Exception
	{
		Path tempRoot = Files.createTempDirectory("brewday_atomic_write");
		try
		{
			Path dbPath = tempRoot.resolve("db");
			copyTree(Paths.get("test_data/test_db"), dbPath);

			Database db = new Database(dbPath.toAbsolutePath().toString());
			db.loadAll();
			db.getSettings().set(Settings.GIT_BACKEND_ENABLED, "false");
			db.saveAll();
			db.saveSettings();

			try (Stream<Path> files = Files.list(dbPath))
			{
				for (Path file : files.toList())
				{
					String name = file.getFileName().toString();
					assertTrue("temporary save file left behind: " + name, !name.endsWith(".tmp"));
					if (name.endsWith(".json"))
					{
						JsonParser.parseString(Files.readString(file));
					}
				}
			}

			Database reloaded = new Database(dbPath.toAbsolutePath().toString());
			reloaded.loadAll();
			assertEquals(db.getRecipes().size(), reloaded.getRecipes().size());
			assertEquals(db.getBatches().size(), reloaded.getBatches().size());
		}
		finally
		{
			deleteTree(tempRoot);
		}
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
