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

package mclachlan.brewday.process;

import java.util.*;
import mclachlan.brewday.BrewdayException;
import mclachlan.brewday.Settings;
import mclachlan.brewday.util.StringUtils;
import mclachlan.brewday.ui.UiQuantityDisplay;
import mclachlan.brewday.equipment.EquipmentProfile;
import mclachlan.brewday.math.PercentageUnit;
import mclachlan.brewday.math.Quantity;
import mclachlan.brewday.math.VolumeUnit;
import mclachlan.brewday.recipe.Recipe;

/**
 * Splits the input volume in two. Can split by percentage or by absolute/remainder
 */
public class Split extends FluidVolumeProcessStep
{
	public enum Type
	{
		/** Split into a % and a remainder */
		PERCENTAGE,
		/** Split into a specified amount and a remainder */
		ABSOLUTE
	}

	private Type splitType;

	/** the proportion of the first volume, in the case of a PERCENTAGE split  */
	private PercentageUnit splitPercent;

	/** the absolute amount of the first volume, in the case of an ABSOLUTE split */
	private VolumeUnit splitVolume;

	/** Name of the output volume */
	private String outputVolume2;

	/*-------------------------------------------------------------------------*/
	public Split()
	{
	}

	/*-------------------------------------------------------------------------*/
	public Split(
		String name,
		String description,
		String inputVolume,
		String outputVolume,
		Type splitType,
		PercentageUnit splitPercent,
		VolumeUnit splitVolume,
		String outputVolume2)
	{
		super(name, description, ProcessStep.Type.SPLIT,  inputVolume, outputVolume);
		this.splitType = splitType;
		this.splitPercent = splitPercent;
		this.splitVolume = splitVolume;
		this.outputVolume2 = outputVolume2;
	}

	/*-------------------------------------------------------------------------*/
	public Split(Recipe recipe)
	{
		super(recipe.getUniqueStepName(ProcessStep.Type.SPLIT), StringUtils.getProcessString("split.desc"),
			ProcessStep.Type.SPLIT, null, null);

		setInputVolume(recipe.getVolumes().getVolumeByType(Volume.Type.WORT, recipe));
		setOutputVolume(StringUtils.getProcessString("split.output.1", getName()));

		this.outputVolume2 = StringUtils.getProcessString("split.output.2", getName());

		// default to a 50/50 split
		this.splitType = Type.PERCENTAGE;
		this.splitPercent = new PercentageUnit(0.5D);
	}

	/*-------------------------------------------------------------------------*/
	public Split(Split other)
	{
		super(other.getName(), other.getDescription(), ProcessStep.Type.SPLIT, other.getInputVolume(), other.getOutputVolume());

		this.splitType = other.splitType;
		this.splitPercent = other.splitPercent;
		this.splitVolume = other.splitVolume;
		this.outputVolume2 = other.outputVolume2;
	}

	/*-------------------------------------------------------------------------*/

	@Override
	public void dryRun(Recipe recipe, ProcessLog log)
	{
		super.dryRun(recipe, log);
		recipe.getVolumes().addVolume(outputVolume2, recipe.getVolumes().getVolume(getInputVolume()));
	}

	/*-------------------------------------------------------------------------*/
	@Override
	public void apply(Volumes volumes,  EquipmentProfile equipmentProfile, ProcessLog log)
	{
		//
		// Require the source volume to exist before splitting into two downstream streams.
		//
		if (!validateInputVolumes(volumes, log))
		{
			return;
		}

		Volume inputVolume = volumes.getVolume(this.getInputVolume());

		//
		// Partition the input into two outputs—by percentage (partigyle-style split) or by a fixed
		// volume taken from the first stream with the remainder on the second.
		//
		VolumeUnit volume1Out;
		VolumeUnit volume2Out;
		switch (this.splitType)
		{
			case PERCENTAGE:
				volume1Out = new VolumeUnit(inputVolume.getVolume().get() * splitPercent.get());
				volume2Out = new VolumeUnit(inputVolume.getVolume().get() * (1-splitPercent.get()));
				break;
			case ABSOLUTE:
				volume1Out = new VolumeUnit(this.splitVolume);
				volume2Out = new VolumeUnit(inputVolume.getVolume().get() - this.splitVolume.get());
				break;
			default:
				throw new BrewdayException("invalid "+ splitType);
		}

		Volume v1 = new Volume(getOutputVolume(), inputVolume);
		v1.setVolume(volume1Out);

		Volume v2 = new Volume(getOutputVolume2(), inputVolume);
		v2.setVolume(volume2Out);

		//
		// Gravity, colour, temperature, and hop-acid inventory divide in proportion to each new
		// volume so both streams remain consistent with the parent wort or beer.
		//
		HopAcidVolumes.applySplit(
			inputVolume,
			inputVolume.getVolume(),
			volume1Out,
			v1,
			volume2Out,
			v2);

		//
		// Reconcile reported IBU on both branches after the proportional split.
		//
		List<Settings.HopBitternessFormula> reportedFormulas =
			Settings.parseReportedFormulas(
				mclachlan.brewday.db.Database.getInstance().getSettings());
		BitternessVolumes.syncReportedDerived(v1, reportedFormulas);
		BitternessVolumes.syncReportedDerived(v2, reportedFormulas);

		//
		// Register both output volumes for independent boil, ferment, or combine steps later.
		//
		volumes.addOrUpdateVolume(getOutputVolume(), v1);
		volumes.addOrUpdateVolume(getOutputVolume2(), v2);
	}

	public Type getSplitType()
	{
		return splitType;
	}

	public void setSplitType(Type splitType)
	{
		this.splitType = splitType;
	}

	public VolumeUnit getSplitVolume()
	{
		return splitVolume;
	}

	public void setSplitVolume(VolumeUnit splitVolume)
	{
		this.splitVolume = splitVolume;
	}

	@Override
	public Map<String, String> describeProperties()
	{
		Map<String, String> result = new LinkedHashMap<>();
		result.put("splitType", String.valueOf(splitType));
		if (splitPercent != null)
		{
			result.put("splitPercent", splitPercent.get(Quantity.Unit.PERCENTAGE_DISPLAY) + "%");
		}
		if (splitVolume != null)
		{
			result.put("splitVolume", splitVolume.get(Quantity.Unit.LITRES) + "L");
		}
		result.put("inputVolume", String.valueOf(getInputVolume()));
		result.put("outputVolume", String.valueOf(getOutputVolume()));
		result.put("outputVolume2", String.valueOf(outputVolume2));
		return result;
	}

	@Override
	public String describe(Volumes v)
	{
		if (splitType == Type.ABSOLUTE)
		{
			if (splitVolume != null)
			{
				return StringUtils.getProcessString(
					"split.abs.step.desc",
					UiQuantityDisplay.describe(splitVolume));
			}
		}
		else if (splitPercent != null)
		{
			return StringUtils.getProcessString(
				"split.perc.step.desc",
				splitPercent.get(Quantity.Unit.PERCENTAGE_DISPLAY));
		}

		return StringUtils.getProcessString("split.step.name");
	}

	@Override
	public Collection<String> getOutputVolumes()
	{
		List<String> result = new ArrayList<>(super.getOutputVolumes());
		result.add(outputVolume2);
		return result;
	}

	public String getOutputVolume2()
	{
		return outputVolume2;
	}

	public void setOutputVolume2(String outputVolume2)
	{
		this.outputVolume2 = outputVolume2;
	}

	public PercentageUnit getSplitPercent()
	{
		return splitPercent;
	}

	public void setSplitPercent(PercentageUnit splitPercent)
	{
		this.splitPercent = splitPercent;
	}

	@Override
	public List<String> getInstructions()
	{
		List<String> result = new ArrayList<>();

		switch (this.splitType)
		{
			case PERCENTAGE:
				result.add(StringUtils.getDocString(
					"split.perc",
					this.getInputVolume(),
					this.splitPercent.get(Quantity.Unit.PERCENTAGE_DISPLAY),
					100-this.splitPercent.get(Quantity.Unit.PERCENTAGE_DISPLAY)));
				break;
			case ABSOLUTE:
				result.add(StringUtils.getDocString(
					"split.abs",
					this.getInputVolume(),
					UiQuantityDisplay.describe(this.splitVolume)));
				break;
			default:
				throw new BrewdayException("Invalid "+ splitType);
		}

		Volume outVol1 = getRecipe().getVolumes().getVolume(getOutputVolume());
		Volume outVol2 = getRecipe().getVolumes().getVolume(getOutputVolume2());

		result.add(StringUtils.getDocString(
			"split.output",
			outVol1.getName(),
			UiQuantityDisplay.describe(outVol1.getVolume())));

		result.add(StringUtils.getDocString(
			"split.output",
			outVol2.getName(),
			UiQuantityDisplay.describe(outVol2.getVolume())));

		return result;
	}

	@Override
	public ProcessStep clone(String newName)
	{
		return new Split(
			newName,
			this.getDescription(),
			this.getInputVolume(),
			StringUtils.getProcessString("split.output.1", newName),
			this.splitType,
			this.splitPercent,
			this.splitVolume,
			StringUtils.getProcessString("split.output.2", newName));
	}
}
