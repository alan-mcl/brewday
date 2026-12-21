package mclachlan.brewday.ui.swing.app;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import mclachlan.brewday.batch.Batch;
import mclachlan.brewday.db.Database;
import mclachlan.brewday.ingredients.Fermentable;
import mclachlan.brewday.ingredients.Hop;
import mclachlan.brewday.ingredients.Misc;
import mclachlan.brewday.ingredients.Water;
import mclachlan.brewday.ingredients.Yeast;
import mclachlan.brewday.inventory.InventoryLineItem;
import mclachlan.brewday.process.PackageStep;
import mclachlan.brewday.process.ProcessStep;
import mclachlan.brewday.process.Volume;
import mclachlan.brewday.process.Volumes;
import mclachlan.brewday.recipe.FermentableAddition;
import mclachlan.brewday.recipe.HopAddition;
import mclachlan.brewday.recipe.IngredientAddition;
import mclachlan.brewday.recipe.MiscAddition;
import mclachlan.brewday.recipe.Recipe;
import mclachlan.brewday.recipe.WaterAddition;
import mclachlan.brewday.recipe.YeastAddition;
import mclachlan.brewday.recipe.YeastCulture;
import mclachlan.brewday.ui.swing.screens.FermentablesScreen;
import mclachlan.brewday.ui.swing.screens.HopsScreen;
import mclachlan.brewday.ui.swing.screens.MiscsScreen;
import mclachlan.brewday.ui.swing.screens.StylesScreen;
import mclachlan.brewday.ui.swing.screens.WaterScreen;
import mclachlan.brewday.ui.swing.screens.YeastScreen;

/**
 * Updates saved references when a reference-database ingredient or style is renamed.
 * Ingredient additions usually share the reference object, but imported or copied
 * additions can hold a separate object with the old name. Inventory stores names.
 */
public class ReferenceRenameCascade implements
	FermentablesScreen.RenameHook,
	HopsScreen.RenameHook,
	YeastScreen.RenameHook,
	MiscsScreen.RenameHook,
	WaterScreen.RenameHook,
	StylesScreen.RenameHook
{
	private final DirtyStateService dirtyState;

	public ReferenceRenameCascade(DirtyStateService dirtyState)
	{
		this.dirtyState = dirtyState;
	}

	@Override
	public void onFermentableRenamed(String oldName, String newName)
	{
		renameIngredient(IngredientAddition.Type.FERMENTABLES, oldName, newName);
	}

	@Override
	public void onHopRenamed(String oldName, String newName)
	{
		renameIngredient(IngredientAddition.Type.HOPS, oldName, newName);
	}

	@Override
	public void onYeastRenamed(String oldName, String newName)
	{
		renameIngredient(IngredientAddition.Type.YEAST, oldName, newName);
		renameIngredient(IngredientAddition.Type.YEAST_CULTURE, oldName, newName);
	}

	@Override
	public void onMiscRenamed(String oldName, String newName)
	{
		renameIngredient(IngredientAddition.Type.MISC, oldName, newName);
	}

	@Override
	public void onWaterRenamed(String oldName, String newName)
	{
		renameIngredient(IngredientAddition.Type.WATER, oldName, newName);
	}

	@Override
	public void onStyleRenamed(String oldName, String newName)
	{
		Database db = Database.getInstance();
		for (Recipe recipe : allRecipes(db))
		{
			boolean changed = false;
			for (ProcessStep step : recipe.getSteps())
			{
				if (step instanceof PackageStep packageStep
					&& sameName(packageStep.getStyleId(), oldName))
				{
					packageStep.setStyleId(newName);
					changed = true;
				}
			}
			if (changed)
			{
				markRecipeDirty(db, recipe);
			}
		}
	}

	/*-------------------------------------------------------------------------*/
	private void renameIngredient(IngredientAddition.Type type, String oldName, String newName)
	{
		Database db = Database.getInstance();
		for (Recipe recipe : allRecipes(db))
		{
			boolean changed = false;
			for (ProcessStep step : recipe.getSteps())
			{
				changed |= relink(step.getIngredientAdditions(), type, oldName, newName, db);
			}
			if (recipe.getVolumes() != null)
			{
				changed |= relinkVolumes(recipe.getVolumes(), type, oldName, newName, db);
			}
			if (changed)
			{
				markRecipeDirty(db, recipe);
			}
		}

		for (Batch batch : db.getBatches().values())
		{
			if (batch.getActualVolumes() != null
				&& relinkVolumes(batch.getActualVolumes(), type, oldName, newName, db))
			{
				dirtyState.markDirty(batch, "batches");
			}
		}

		renameInventory(type, oldName, newName);
	}

	/*-------------------------------------------------------------------------*/
	private boolean relinkVolumes(
		Volumes volumes,
		IngredientAddition.Type type,
		String oldName,
		String newName,
		Database db)
	{
		boolean changed = false;
		for (Volume volume : volumes.getVolumes().values())
		{
			changed |= relink(volume.getIngredientAdditions(), type, oldName, newName, db);
		}
		return changed;
	}

	/*-------------------------------------------------------------------------*/
	private boolean relink(
		List<IngredientAddition> additions,
		IngredientAddition.Type type,
		String oldName,
		String newName,
		Database db)
	{
		boolean changed = false;
		for (IngredientAddition addition : additions)
		{
			if (addition.getType() != type)
			{
				continue;
			}
			switch (type)
			{
				case FERMENTABLES ->
				{
					FermentableAddition fa = (FermentableAddition)addition;
					Fermentable replacement = db.getFermentables().get(newName);
					if (fa.getFermentable() != null && replacement != null
						&& fa.getFermentable() != replacement
						&& sameName(fa.getFermentable().getName(), oldName))
					{
						fa.setFermentable(replacement);
						changed = true;
					}
					else if (fa.getFermentable() != null && fa.getFermentable() == replacement)
					{
						changed = true;
					}
				}
				case HOPS ->
				{
					HopAddition ha = (HopAddition)addition;
					Hop replacement = db.getHops().get(newName);
					if (ha.getHop() != null && replacement != null
						&& ha.getHop() != replacement
						&& sameName(ha.getHop().getName(), oldName))
					{
						ha.setHop(replacement);
						changed = true;
					}
					else if (ha.getHop() != null && ha.getHop() == replacement)
					{
						changed = true;
					}
				}
				case WATER ->
				{
					WaterAddition wa = (WaterAddition)addition;
					Water replacement = db.getWaters().get(newName);
					if (wa.getWater() != null && replacement != null
						&& wa.getWater() != replacement
						&& sameName(wa.getWater().getName(), oldName))
					{
						wa.setWater(replacement);
						changed = true;
					}
					else if (wa.getWater() != null && wa.getWater() == replacement)
					{
						changed = true;
					}
				}
				case YEAST ->
				{
					YeastAddition ya = (YeastAddition)addition;
					Yeast replacement = db.getYeasts().get(newName);
					if (ya.getYeast() != null && replacement != null
						&& ya.getYeast() != replacement
						&& sameName(ya.getYeast().getName(), oldName))
					{
						ya.setYeast(replacement);
						changed = true;
					}
					else if (ya.getYeast() != null && ya.getYeast() == replacement)
					{
						changed = true;
					}
				}
				case YEAST_CULTURE ->
				{
					YeastCulture culture = (YeastCulture)addition;
					Yeast replacement = db.getYeasts().get(newName);
					if (culture.getYeast() != null && replacement != null
						&& culture.getYeast() != replacement
						&& sameName(culture.getYeast().getName(), oldName))
					{
						culture.setYeast(replacement);
						changed = true;
					}
					else if (culture.getYeast() != null && culture.getYeast() == replacement)
					{
						changed = true;
					}
				}
				case MISC ->
				{
					MiscAddition ma = (MiscAddition)addition;
					Misc replacement = db.getMiscs().get(newName);
					if (ma.getMisc() != null && replacement != null
						&& ma.getMisc() != replacement
						&& sameName(ma.getMisc().getName(), oldName))
					{
						ma.setMisc(replacement);
						changed = true;
					}
					else if (ma.getMisc() != null && ma.getMisc() == replacement)
					{
						changed = true;
					}
				}
			}
		}
		return changed;
	}

	/*-------------------------------------------------------------------------*/
	private void renameInventory(IngredientAddition.Type type, String oldName, String newName)
	{
		Map<String, InventoryLineItem> inventory = Database.getInstance().getInventory();
		String oldId = InventoryLineItem.getUniqueId(oldName, type);
		InventoryLineItem item = inventory.get(oldId);
		if (item == null)
		{
			for (InventoryLineItem candidate : inventory.values())
			{
				if (candidate.getType() == type && sameName(candidate.getIngredient(), oldName))
				{
					item = candidate;
					oldId = candidate.getName();
					break;
				}
			}
		}
		if (item == null)
		{
			return;
		}
		String newId = InventoryLineItem.getUniqueId(newName, type);
		if (inventory.containsKey(newId) && inventory.get(newId) != item)
		{
			return;
		}
		inventory.remove(oldId);
		item.setIngredient(newName);
		inventory.put(item.getName(), item);
		dirtyState.markDirty(item, "inventory");
	}

	/*-------------------------------------------------------------------------*/
	private Collection<Recipe> allRecipes(Database db)
	{
		List<Recipe> result = new ArrayList<>(db.getRecipes().values());
		result.addAll(db.getProcessTemplates().values());
		return result;
	}

	/*-------------------------------------------------------------------------*/
	private void markRecipeDirty(Database db, Recipe recipe)
	{
		if (db.getProcessTemplates().containsValue(recipe))
		{
			dirtyState.markDirty(recipe, "processTemplates");
		}
		else
		{
			dirtyState.markDirty(recipe, "recipes");
		}
	}

	/*-------------------------------------------------------------------------*/
	private static boolean sameName(String left, String right)
	{
		return left != null && right != null && left.equalsIgnoreCase(right);
	}
}
