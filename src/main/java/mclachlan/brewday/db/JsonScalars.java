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

import mclachlan.brewday.BrewdayException;

/**
 * Coerces JSON scalar values that may be stored as either numbers, booleans,
 * or strings.
 */
public final class JsonScalars
{
	private JsonScalars()
	{
	}

	/*-------------------------------------------------------------------------*/
	public static String asString(Object value)
	{
		if (value == null)
		{
			return null;
		}
		if (value instanceof Double d && d == Math.rint(d) && !Double.isInfinite(d))
		{
			return String.valueOf(d.longValue());
		}
		return String.valueOf(value);
	}

	/*-------------------------------------------------------------------------*/
	public static Double asDouble(Object value)
	{
		if (value == null)
		{
			return null;
		}
		if (value instanceof Number number)
		{
			return number.doubleValue();
		}
		String text = String.valueOf(value).trim();
		if (text.isEmpty())
		{
			return null;
		}
		try
		{
			return Double.valueOf(text);
		}
		catch (NumberFormatException e)
		{
			throw new BrewdayException("Invalid numeric value [" + value + "]", e);
		}
	}

	/*-------------------------------------------------------------------------*/
	public static double asDouble(Object value, double defaultValue)
	{
		Double parsed = asDouble(value);
		return parsed == null ? defaultValue : parsed;
	}

	/*-------------------------------------------------------------------------*/
	public static Boolean asBoolean(Object value)
	{
		if (value == null)
		{
			return null;
		}
		if (value instanceof Boolean bool)
		{
			return bool;
		}
		String text = String.valueOf(value).trim();
		if (text.equalsIgnoreCase("true"))
		{
			return true;
		}
		if (text.equalsIgnoreCase("false"))
		{
			return false;
		}
		throw new BrewdayException("Invalid boolean value [" + value + "]");
	}

	/*-------------------------------------------------------------------------*/
	public static boolean asBoolean(Object value, boolean defaultValue)
	{
		Boolean parsed = asBoolean(value);
		return parsed == null ? defaultValue : parsed;
	}
}
