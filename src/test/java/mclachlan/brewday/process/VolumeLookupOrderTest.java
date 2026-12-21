/*
 * This file is part of Brewday.
 *
 * Brewday is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package mclachlan.brewday.process;

import java.util.ArrayList;
import java.util.List;
import mclachlan.brewday.recipe.Recipe;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class VolumeLookupOrderTest
{
	@Test
	public void lookupDoesNotReorderRecipeSteps()
	{
		Recipe recipe = new Recipe("order");
		Boil later = new Boil();
		later.setName("later");
		later.setInputWortVolume("wort");
		later.setOutputWortVolume("boiled");

		Split earlier = new Split();
		earlier.setName("earlier");
		earlier.setInputVolume("source");
		earlier.setOutputVolume("wort");
		earlier.setOutputVolume2("other");

		List<ProcessStep> steps = new ArrayList<>();
		steps.add(later);
		steps.add(earlier);
		recipe.setSteps(steps);

		List<ProcessStep> before = recipe.getSteps();
		recipe.getVolumes().addVolume("wort", new Volume(Volume.Type.WORT));
		recipe.getVolumes().addVolume("boiled", new Volume(Volume.Type.WORT));

		recipe.getVolumes().getVolumeByType(Volume.Type.WORT, recipe);

		assertSame(before, recipe.getSteps());
		assertEquals("later", recipe.getSteps().get(0).getName());
		assertEquals("earlier", recipe.getSteps().get(1).getName());
	}
}
