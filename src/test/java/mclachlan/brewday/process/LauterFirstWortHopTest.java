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
import mclachlan.brewday.db.Database;
import mclachlan.brewday.equipment.EquipmentProfile;
import mclachlan.brewday.ingredients.Hop;
import mclachlan.brewday.math.Quantity;
import mclachlan.brewday.math.TimeUnit;
import mclachlan.brewday.math.WeightUnit;
import mclachlan.brewday.recipe.HopAddition;
import mclachlan.brewday.recipe.IngredientAddition;
import mclachlan.brewday.recipe.Recipe;
import org.junit.BeforeClass;
import org.junit.Test;

import static mclachlan.brewday.math.Quantity.Unit.GRAMS;
import static mclachlan.brewday.math.Quantity.Unit.MINUTES;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;

public class LauterFirstWortHopTest
{
	@BeforeClass
	public static void loadDb()
	{
		Database.getInstance().loadAll();
	}

	@Test
	public void cloneCopiesFirstWortHopAdditionsAndOutputNames()
	{
		Lauter lauter = lauterWithHop(20);
		lauter.setOutputLauteredMashVolume("renamed mash");
		lauter.setOutputFirstRunnings("renamed runnings");

		Lauter clone = (Lauter)lauter.clone(lauter.getName());

		assertEquals(1, clone.getHopAdditions().size());
		assertNotSame(lauter.getHopAdditions().get(0), clone.getHopAdditions().get(0));
		assertEquals(20, clone.getHopAdditions().get(0).getTime().get(MINUTES), 0.001);
		assertEquals("renamed mash", clone.getOutputLauteredMashVolume());
		assertEquals("renamed runnings", clone.getOutputFirstRunnings());

		Recipe copy = new Recipe(recipeWith(lauter));
		Lauter copied = (Lauter)copy.getSteps().get(0);
		assertEquals(1, copied.getHopAdditions().size());
	}

	@Test
	public void applyDoesNotRewriteFirstWortHopTime()
	{
		Lauter lauter = lauterWithHop(15);
		Recipe recipe = recipeWith(lauter);
		recipe.setEquipmentProfile(Database.getInstance().getEquipmentProfiles().keySet().iterator().next());
		recipe.run();

		HopAddition hop = lauter.getHopAdditions().get(0);
		assertEquals(15, hop.getTime().get(MINUTES), 0.001);
		assertFalse(Database.getInstance().getEquipmentProfiles().isEmpty());
	}

	private static Lauter lauterWithHop(double minutes)
	{
		Lauter lauter = new Lauter("Lauter", "", "mash", "lautered mash", "first runnings");
		Hop hop = Database.getInstance().getHops().values().iterator().next();
		HopAddition addition = new HopAddition(
			hop,
			new WeightUnit(30, GRAMS),
			Quantity.Unit.GRAMS,
			new TimeUnit(minutes, MINUTES));
		List<IngredientAddition> additions = new ArrayList<>();
		additions.add(addition);
		lauter.setIngredients(additions);
		return lauter;
	}

	private static Recipe recipeWith(Lauter lauter)
	{
		Recipe recipe = new Recipe("lauter test");
		List<ProcessStep> steps = new ArrayList<>();
		steps.add(lauter);
		recipe.setSteps(steps);
		EquipmentProfile profile = Database.getInstance().getEquipmentProfiles().values().iterator().next();
		recipe.setEquipmentProfile(profile.getName());
		return recipe;
	}
}
