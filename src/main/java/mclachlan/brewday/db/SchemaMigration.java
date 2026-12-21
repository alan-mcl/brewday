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

import java.util.Map;
import mclachlan.brewday.BrewdayException;
import mclachlan.brewday.Settings;

/**
 * Ordered load-time migration of persisted database schema versions.
 * The version is stored in {@code settings.json} under {@link #SCHEMA_VERSION}.
 */
public final class SchemaMigration
{
	public static final String SCHEMA_VERSION = "schemaVersion";
	public static final int CURRENT_VERSION = 1;

	private SchemaMigration()
	{
	}

	/*-------------------------------------------------------------------------*/
	public static int readVersion(Map<String, ?> settings)
	{
		Object raw = settings.get(SCHEMA_VERSION);
		if (raw == null || String.valueOf(raw).isBlank())
		{
			return 0;
		}
		Double parsed = JsonScalars.asDouble(raw);
		if (parsed == null)
		{
			return 0;
		}
		return parsed.intValue();
	}

	/*-------------------------------------------------------------------------*/
	public static void rejectNewerVersion(int version)
	{
		if (version > CURRENT_VERSION)
		{
			throw new BrewdayException(
				"Database schema version " + version
					+ " is newer than the supported version " + CURRENT_VERSION);
		}
	}

	/*-------------------------------------------------------------------------*/
	/**
	 * Migrates settings from an unversioned database to schema version 1.
	 * Legacy singular bitterness and mash pH keys are copied to the plural keys
	 * when the plural keys are absent, then removed. Unused Google Drive and
	 * JavaFX theme keys are removed.
	 */
	public static void migrateSettingsToVersion1(Map<String, String> settings)
	{
		normaliseSettingValues(settings);
		Settings.migrateLegacyHopBitternessSettings(settings);
		Settings.migrateLegacyMashPhSettings(settings);
		settings.remove(Settings.HOP_BITTERNESS_FORMULA);
		settings.remove(Settings.MASH_PH_MODEL);
		settings.remove(Settings.GOOGLE_DRIVE_DIRECTORY_NAME);
		settings.remove(Settings.GOOGLE_DRIVE_DIRECTORY_ID);
		settings.remove(Settings.GOOGLE_DRIVE_AUTO_SYNC);
		settings.remove(Settings.UI_THEME);
		settings.put(SCHEMA_VERSION, String.valueOf(CURRENT_VERSION));
	}

	/*-------------------------------------------------------------------------*/
	@SuppressWarnings({"rawtypes", "unchecked"})
	public static void normaliseSettingValues(Map settings)
	{
		for (Object key : settings.keySet().toArray())
		{
			Object value = settings.get(key);
			if (value != null && !(value instanceof String))
			{
				settings.put(key, JsonScalars.asString(value));
			}
		}
	}
}
