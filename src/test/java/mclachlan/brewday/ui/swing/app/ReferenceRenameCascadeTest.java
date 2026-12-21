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

package mclachlan.brewday.ui.swing.app;

import java.util.ArrayList;
import java.util.List;
import mclachlan.brewday.db.Database;
import mclachlan.brewday.ingredients.Fermentable;
import mclachlan.brewday.inventory.InventoryLineItem;
import mclachlan.brewday.math.Quantity;
import mclachlan.brewday.math.TimeUnit;
import mclachlan.brewday.math.WeightUnit;
import mclachlan.brewday.process.Mash;
import mclachlan.brewday.process.PackageStep;
import mclachlan.brewday.recipe.FermentableAddition;
import mclachlan.brewday.recipe.IngredientAddition;
import mclachlan.brewday.recipe.Recipe;
import org.junit.BeforeClass;
import org.junit.Test;

import static mclachlan.brewday.math.Quantity.Unit.KILOGRAMS;
import static mclachlan.brewday.math.Quantity.Unit.MINUTES;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ReferenceRenameCascadeTest
{
	@BeforeClass
	public static void loadDb()
	{
		Database.getInstance().loadAll();
	}

	@Test
	public void fermentableRenameUpdatesCopiedAdditionAndInventory()
	{
		Database db = Database.getInstance();
		String oldName = "ZZ Cascade Malt";
		String newName = "ZZ Cascade Malt Renamed";
		Fermentable stored = new Fermentable(newName);
		Fermentable copied = new Fermentable(oldName);
		db.getFermentables().put(newName, stored);

		FermentableAddition addition = new FermentableAddition(
			copied,
			new WeightUnit(1, KILOGRAMS),
			Quantity.Unit.KILOGRAMS,
			new TimeUnit(0, MINUTES));
		Mash mash = new Mash();
		List<IngredientAddition> additions = new ArrayList<>();
		additions.add(addition);
		mash.setIngredients(additions);

		Recipe recipe = new Recipe("ZZ Cascade Recipe");
		recipe.getSteps().add(mash);
		db.getRecipes().put(recipe.getName(), recipe);

		InventoryLineItem inventory = new InventoryLineItem(
			oldName,
			IngredientAddition.Type.FERMENTABLES,
			new WeightUnit(2, KILOGRAMS),
			Quantity.Unit.KILOGRAMS);
		db.getInventory().put(inventory.getName(), inventory);

		DirtyStateService dirty = new DirtyStateService();
		try
		{
			new ReferenceRenameCascade(dirty).onFermentableRenamed(oldName, newName);

			assertSame(stored, addition.getFermentable());
			assertEquals(newName, addition.getFermentable().getName());
			assertEquals(newName, inventory.getIngredient());
			assertTrue(db.getInventory().containsKey(InventoryLineItem.getUniqueId(newName, IngredientAddition.Type.FERMENTABLES)));
			assertFalse(db.getInventory().containsKey(InventoryLineItem.getUniqueId(oldName, IngredientAddition.Type.FERMENTABLES)));
			assertTrue(dirty.isDirty(recipe));
		}
		finally
		{
			db.getRecipes().remove(recipe.getName());
			db.getFermentables().remove(newName);
			db.getInventory().remove(InventoryLineItem.getUniqueId(newName, IngredientAddition.Type.FERMENTABLES));
			db.getInventory().remove(InventoryLineItem.getUniqueId(oldName, IngredientAddition.Type.FERMENTABLES));
		}
	}

	@Test
	public void styleRenameUpdatesPackageStep()
	{
		Database db = Database.getInstance();
		PackageStep packageStep = new PackageStep();
		packageStep.setStyleId("ZZ Old Style");
		Recipe template = new Recipe("ZZ Cascade Template");
		template.getSteps().add(packageStep);
		db.getProcessTemplates().put(template.getName(), template);
		try
		{
			new ReferenceRenameCascade(new DirtyStateService()).onStyleRenamed("ZZ Old Style", "ZZ New Style");
			assertEquals("ZZ New Style", packageStep.getStyleId());
		}
		finally
		{
			db.getProcessTemplates().remove(template.getName());
		}
	}
}
