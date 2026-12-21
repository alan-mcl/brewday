/*
 * This file is part of Brewday.
 *
 * Brewday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package mclachlan.brewday.batch;

import java.time.LocalDate;
import java.util.List;
import mclachlan.brewday.Brewday;
import mclachlan.brewday.db.Database;
import mclachlan.brewday.math.DensityUnit;
import mclachlan.brewday.math.Quantity;
import mclachlan.brewday.process.Volume;
import mclachlan.brewday.recipe.Recipe;
import mclachlan.brewday.util.StringUtils;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BatchAbvMeasurementTest
{
	@BeforeClass
	public static void loadDb()
	{
		Database.getInstance().loadAll();
	}

	@Test
	public void measuredOgAndFgProduceMeasuredAbvInAnalysis()
	{
		Recipe recipe = null;
		for (Recipe candidate : Database.getInstance().getRecipes().values())
		{
			boolean ferment = false;
			boolean packaged = false;
			for (var step : candidate.getSteps())
			{
				ferment |= step instanceof mclachlan.brewday.process.Ferment;
				packaged |= step instanceof mclachlan.brewday.process.PackageStep;
			}
			if (ferment && packaged)
			{
				recipe = candidate;
				break;
			}
		}
		Assume.assumeTrue(recipe != null);

		Batch batch = Brewday.getInstance().createNewBatch(recipe.getName(), LocalDate.now());
		List<BatchVolumeEstimate> rows = Brewday.getInstance().getBatchVolumeEstimates(batch);

		boolean setOg = false;
		boolean setFg = false;
		for (BatchVolumeEstimate row : rows)
		{
			if (!BatchVolumeEstimate.MEASUREMENTS_DENSITY.equals(row.getMetricKey()) || !row.isKey())
			{
				continue;
			}
			if (row.getType() == Volume.Type.WORT && !setOg)
			{
				row.setMeasured(new DensityUnit(1.060, Quantity.Unit.SPECIFIC_GRAVITY, false));
				setOg = true;
			}
			else if (row.getType() == Volume.Type.BEER)
			{
				row.setMeasured(new DensityUnit(1.010, Quantity.Unit.SPECIFIC_GRAVITY, false));
				setFg = true;
			}
		}
		Assume.assumeTrue(setOg && setFg);

		List<String> analysis = Brewday.getInstance().getBatchAnalysis(batch);
		String unknown = StringUtils.getUiString("quantity.unknown");
		boolean sawAbv = false;
		for (String line : analysis)
		{
			if (line.startsWith("ABV:"))
			{
				sawAbv = true;
				assertFalse("measured ABV should be reported after OG and FG are measured: " + line,
					line.trim().endsWith(unknown));
			}
		}
		assertTrue(sawAbv);
	}
}
