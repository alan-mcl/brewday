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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

public class CombineAutoWireTest
{
	@Test
	public void newCombineUsesTwoDistinctUnconsumedWortVolumes()
	{
		Recipe recipe = new Recipe("combine");
		Split split = split("left", "right");
		List<ProcessStep> steps = new ArrayList<>();
		steps.add(split);
		recipe.setSteps(steps);
		recipe.getVolumes().addVolume("left", new Volume(Volume.Type.WORT));
		recipe.getVolumes().addVolume("right", new Volume(Volume.Type.WORT));

		Combine combine = new Combine(recipe);

		assertNotEquals(combine.getInputVolume(), combine.getInputVolume2());
		List<String> inputs = new ArrayList<>();
		inputs.add(combine.getInputVolume());
		inputs.add(combine.getInputVolume2());
		assertEquals(true, inputs.contains("left"));
		assertEquals(true, inputs.contains("right"));
	}

	@Test
	public void newCombineDoesNotReuseTheOnlyWortAsSecondInput()
	{
		Recipe recipe = new Recipe("combine");
		List<ProcessStep> steps = new ArrayList<>();
		steps.add(split("only", "consumed"));
		recipe.setSteps(steps);
		recipe.getVolumes().addVolume("only", new Volume(Volume.Type.WORT));

		Combine combine = new Combine(recipe);

		if (combine.getInputVolume() != null && combine.getInputVolume2() != null)
		{
			assertNotEquals(combine.getInputVolume(), combine.getInputVolume2());
		}
		else
		{
			assertNull(combine.getInputVolume2());
		}
	}

	private static Split split(String output1, String output2)
	{
		Split split = new Split();
		split.setName("split");
		split.setInputVolume("source");
		split.setOutputVolume(output1);
		split.setOutputVolume2(output2);
		return split;
	}
}
