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

import java.util.*;
import mclachlan.brewday.BrewdayException;
import mclachlan.brewday.db.v2.V2SerialiserMap;
import mclachlan.brewday.db.v2.V2Utils;
import mclachlan.brewday.math.*;
import mclachlan.brewday.process.*;
import mclachlan.brewday.recipe.IngredientAddition;

/**
 *
 */
public class StepSerialiser implements V2SerialiserMap<ProcessStep>
{
	private final IngredientAdditionSerialiser ingredientAdditionSerialiser = new IngredientAdditionSerialiser();

	/*-------------------------------------------------------------------------*/
	@Override
	public Map toMap(ProcessStep processStep, Database db)
	{
		Map result = new HashMap();

		result.put("name", processStep.getName());
		result.put("description", processStep.getDescription());
		result.put("type", processStep.getType().name());

		switch (processStep.getType())
		{
			case MASH:
				if (((Mash)processStep).getInputMashVolume() != null)
				{
					result.put("inputMashVolume", ((Mash)processStep).getInputMashVolume());
				}
				result.put("outputMashVolume", ((Mash)processStep).getOutputMashVolume());
				result.put("duration", ((Mash)processStep).getDuration().get(Quantity.Unit.MINUTES));
				if (((Mash)processStep).getRampTime() != null)
				{
					result.put("rampTime", ((Mash)processStep).getRampTime().get(Quantity.Unit.MINUTES));
				}
				result.put("grainTemp", ((Mash)processStep).getGrainTemp().get(Quantity.Unit.CELSIUS));
				break;
			case MASH_INFUSION:
				result.put("inputMashVolume", ((MashInfusion)processStep).getInputMashVolume());
				result.put("outputMashVolume", ((MashInfusion)processStep).getOutputMashVolume());
				result.put("rampTime", ((MashInfusion)processStep).getRampTime().get(Quantity.Unit.MINUTES));
				result.put("standTime", ((MashInfusion)processStep).getStandTime().get(Quantity.Unit.MINUTES));
				break;
			case LAUTER:
				result.put("inputMashVolume", ((Lauter)processStep).getInputMashVolume());
				result.put("outputLauteredMashVolume", ((Lauter)processStep).getOutputLauteredMashVolume());
				result.put("outputFirstRunnings", ((Lauter)processStep).getOutputFirstRunnings());
				break;
			case BATCH_SPARGE:
				result.put("mashVolume", ((BatchSparge)processStep).getMashVolume());
				result.put("wortVolume", ((BatchSparge)processStep).getWortVolume());
				result.put("outputCombinedWortVolume", ((BatchSparge)processStep).getOutputCombinedWortVolume());
				result.put("outputMashVolume", ((BatchSparge)processStep).getOutputMashVolume());
				result.put("outputSpargeRunnings", ((BatchSparge)processStep).getOutputSpargeRunnings());
				break;
			case FLY_SPARGE:
				result.put("inputMashVolume", ((FlySparge)processStep).getInputMashVolume());
				result.put("outputCollectedWort", ((FlySparge)processStep).getOutputCollectedWort());
				result.put("outputSpentGrain", ((FlySparge)processStep).getOutputSpentGrain());
				break;
			case BOIL:
				result.put("inputWortVolume", ((Boil)processStep).getInputWortVolume());
				result.put("outputWortVolume", ((Boil)processStep).getOutputWortVolume());
				result.put("outputTrubVolume", ((Boil)processStep).getOutputTrubVolume());
				result.put("duration", ((Boil)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("removeTrubAndChillerLoss", String.valueOf(((Boil)processStep).isRemoveTrubAndChillerLoss()));
				break;
			case DILUTE:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("removeTrubAndChillerLoss",
					String.valueOf(((Dilute)processStep).isRemoveTrubAndChillerLoss()));
				break;
			case COOL:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("targetTemp", ((Cool)processStep).getTargetTemp().get(Quantity.Unit.CELSIUS));
				result.put("removeTrubAndChillerLoss",
					String.valueOf(((Cool)processStep).isRemoveTrubAndChillerLoss()));
				break;
			case HEAT:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("targetTemp", ((Heat)processStep).getTargetTemp().get(Quantity.Unit.CELSIUS));
				result.put("rampTime", ((Heat)processStep).getRampTime().get(Quantity.Unit.MINUTES));
				result.put("standTime", ((Heat)processStep).getStandTime().get(Quantity.Unit.MINUTES));
				break;
			case FERMENT:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("startTemp", ((Ferment)processStep).getStartTemp().get(Quantity.Unit.CELSIUS));
				result.put("endTemp", ((Ferment)processStep).getEndTemp().get(Quantity.Unit.CELSIUS));
				result.put("duration", ((Ferment)processStep).getDuration().get(Quantity.Unit.DAYS));
				result.put("removeTrubAndChillerLoss", String.valueOf(((Ferment)processStep).isRemoveTrubAndChillerLoss()));
				result.put("fermentType", ((Ferment)processStep).getFermentType().name());
				break;
			case STEEP:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("duration", ((Steep)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("coolingCoefficient", ((Steep)processStep).getCoolingCoefficient());
				break;
			case HOP_STAND:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("duration", ((HopStand)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("removeTrubAndChillerLoss",
					String.valueOf(((HopStand)processStep).isRemoveTrubAndChillerLoss()));
				result.put("coolingCoefficient", ((HopStand)processStep).getCoolingCoefficient());
				break;
			case YEAST_REHYDRATE:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("duration", ((YeastRehydrate)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("coolingCoefficient", ((YeastRehydrate)processStep).getCoolingCoefficient());
				break;
			case STAND:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("duration", ((Stand)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("coolingCoefficient", ((Stand)processStep).getCoolingCoefficient());
				break;
			case SPLIT:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("splitType", ((Split)processStep).getSplitType());
				if (((Split)processStep).getSplitPercent() != null)
				{
					result.put("splitPercent", ((Split)processStep).getSplitPercent().get(Quantity.Unit.PERCENTAGE));
				}
				if (((Split)processStep).getSplitVolume() != null)
				{
					result.put("splitVolume", ((Split)processStep).getSplitVolume().get(Quantity.Unit.LITRES));
				}
				result.put("outputVolume2", ((Split)processStep).getOutputVolume2());
				break;
			case COMBINE:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("inputVolume2", ((Combine)processStep).getInputVolume2());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("pitchCombine", String.valueOf(((Combine)processStep).isPitchCombine()));
				break;
			case PACKAGE:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("packagingLoss", ((PackageStep)processStep).getPackagingLoss().get(Quantity.Unit.MILLILITRES));
				result.put("styleId", ((PackageStep)processStep).getStyleId());
				result.put("packagingType", ((PackageStep)processStep).getPackagingType().name());
				result.put("carbonationMethod", ((PackageStep)processStep).getCarbonationMethod().name());
				if (((PackageStep)processStep).getForcedCarbonation() != null)
				{
					result.put("forcedCarbonation", ((PackageStep)processStep).getForcedCarbonation().get());
				}
				if (((PackageStep)processStep).getSpeiseVolume() != null)
				{
					result.put("speiseVolume", ((PackageStep)processStep).getSpeiseVolume());
				}
				if (((PackageStep)processStep).getKrausenRecipeName() != null)
				{
					result.put("krausenRecipeName", ((PackageStep)processStep).getKrausenRecipeName());
				}
				if (((PackageStep)processStep).getKrausenVolumeName() != null)
				{
					result.put("krausenVolumeName", ((PackageStep)processStep).getKrausenVolumeName());
				}
				break;
			case FREEZE_CONCENTRATE:
				result.put("inputVolume", ((FluidVolumeProcessStep)processStep).getInputVolume());
				result.put("outputVolume", ((FluidVolumeProcessStep)processStep).getOutputVolume());
				result.put("duration", ((FreezeConcentrate)processStep).getDuration().get(Quantity.Unit.MINUTES));
				result.put("freezerTemperature",
					((FreezeConcentrate)processStep).getFreezerTemperature().get(Quantity.Unit.CELSIUS));
				if (((FreezeConcentrate)processStep).getWaterRemovalPercentOverride() != null)
				{
					result.put("waterRemovalPercentOverride",
						((FreezeConcentrate)processStep).getWaterRemovalPercentOverride());
				}
				result.put("processEfficiency", ((FreezeConcentrate)processStep).getProcessEfficiency());
				result.put("ethanolRetentionFactor", ((FreezeConcentrate)processStep).getEthanolRetentionFactor());
				result.put("extractRetentionFactor", ((FreezeConcentrate)processStep).getExtractRetentionFactor());
				result.put("ibuRetentionFactor", ((FreezeConcentrate)processStep).getIbuRetentionFactor());
				result.put("co2RetentionFactor", ((FreezeConcentrate)processStep).getCo2RetentionFactor());
				result.put("vesselGeometryFactor", ((FreezeConcentrate)processStep).getVesselGeometryFactor());
				break;
			default:
				throw new BrewdayException("Invalid process step: "+ processStep.getType());
		}

		result.put("ingredients",
			V2Utils.serialiseList(processStep.getIngredientAdditions(), ingredientAdditionSerialiser, db));

		return result;
	}

	/*-------------------------------------------------------------------------*/
	@Override
	public ProcessStep fromMap(Map map, Database db)
	{
		String name = (String)map.get("name");
		String desc = (String)map.get("description");
		ProcessStep.Type type = ProcessStep.Type.valueOf((String)map.get("type"));

		List<IngredientAddition> ingredientAdditions = V2Utils.deserialiseList(
			(List)map.get("ingredients"), ingredientAdditionSerialiser, db);

		ProcessStep step;

		switch (type)
		{
			case MASH:
				step = new Mash(
					name,
					desc,
					ingredientAdditions,
					(String)map.get("inputMashVolume"),
					(String)map.get("outputMashVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					new TemperatureUnit(JsonScalars.asDouble(map.get("grainTemp"))));
				if (map.get("rampTime") != null)
				{
					((Mash)step).setRampTime(
						new TimeUnit(JsonScalars.asDouble(map.get("rampTime")), Quantity.Unit.MINUTES));
				}
				break;

			case MASH_INFUSION:
				step = new MashInfusion(
					name,
					desc,
					(String)map.get("inputMashVolume"),
					(String)map.get("outputMashVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("rampTime")), Quantity.Unit.MINUTES),
					new TimeUnit(JsonScalars.asDouble(map.get("standTime")), Quantity.Unit.MINUTES));
				break;

			case LAUTER:
				step = new Lauter(
					name,
					desc,
					(String)map.get("inputMashVolume"),
					(String)map.get("outputLauteredMashVolume"),
					(String)map.get("outputFirstRunnings"));
				break;

			case BATCH_SPARGE:
				step = new BatchSparge(
					name,
					desc,
					(String)map.get("mashVolume"),
					(String)map.get("wortVolume"),
					(String)map.get("outputCombinedWortVolume"),
					(String)map.get("outputSpargeRunnings"),
					(String)map.get("outputMashVolume"),
					ingredientAdditions);
				break;

			case FLY_SPARGE:
				step = new FlySparge(
					name,
					desc,
					(String)map.get("inputMashVolume"),
					(String)map.get("outputCollectedWort"),
					(String)map.get("outputSpentGrain"),
					ingredientAdditions);
				break;

			case BOIL:
				step = new Boil(
					name,
					desc,
					(String)map.get("inputWortVolume"),
					(String)map.get("outputWortVolume"),
					(String)map.get("outputTrubVolume"),
					ingredientAdditions,
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					readRemoveTrubAndChillerLoss(map));
				break;

			case DILUTE:
				step = new Dilute(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					ingredientAdditions,
					readRemoveTrubAndChillerLoss(map));
				break;

			case COOL:
				step = new Cool(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TemperatureUnit(JsonScalars.asDouble(map.get("targetTemp"))),
					readRemoveTrubAndChillerLoss(map));
				break;

			case HEAT:
				step = new Heat(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TemperatureUnit(JsonScalars.asDouble(map.get("targetTemp"))),
					new TimeUnit(JsonScalars.asDouble(map.get("rampTime")), Quantity.Unit.MINUTES),
					new TimeUnit(JsonScalars.asDouble(map.get("standTime")), Quantity.Unit.MINUTES));
				break;

			case FERMENT:
			{
				TemperatureUnit[] fermentTemps = readFermentTemperatures(map);
				step = new Ferment(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					fermentTemps[0],
					fermentTemps[1],
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.DAYS, false),
					ingredientAdditions,
					readRemoveTrubAndChillerLoss(map),
					readFermentType(map));
				break;
			}

			case STEEP:
			{
				Steep steep = new Steep(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					ingredientAdditions);
				steep.setCoolingCoefficient(readCoolingCoefficient(map));
				step = steep;
				break;
			}

			case HOP_STAND:
			{
				HopStand hopStand = new HopStand(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					ingredientAdditions,
					readRemoveTrubAndChillerLoss(map));
				hopStand.setCoolingCoefficient(readCoolingCoefficient(map));
				step = hopStand;
				break;
			}

			case YEAST_REHYDRATE:
			{
				YeastRehydrate yeastRehydrate = new YeastRehydrate(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					ingredientAdditions);
				yeastRehydrate.setCoolingCoefficient(readCoolingCoefficient(map));
				step = yeastRehydrate;
				break;
			}

			case STAND:
				Stand stand = new Stand(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new TimeUnit(JsonScalars.asDouble(map.get("duration")), Quantity.Unit.MINUTES, false),
					ingredientAdditions);
				stand.setLegacyRemoveTrubAndChillerLoss(readRemoveTrubAndChillerLoss(map));
				stand.setCoolingCoefficient(readCoolingCoefficient(map));
				step = stand;
				break;

			case SPLIT:
				String st = (String)map.get("splitType");

				Split.Type splitType = st==null ? Split.Type.PERCENTAGE : Split.Type.valueOf(st);

				Double splitPercent = JsonScalars.asDouble(map.get("splitPercent"));
				Double splitVolume = JsonScalars.asDouble(map.get("splitVolume"));

				step = new Split(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					splitType,
					splitPercent == null ? null : new PercentageUnit(splitPercent),
					splitVolume == null ? null : new VolumeUnit(splitVolume, Quantity.Unit.LITRES),
					(String)map.get("outputVolume2"));
				break;

			case COMBINE:
				step = new Combine(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("inputVolume2"),
					(String)map.get("outputVolume"),
					readPitchCombine(map));
				break;

			case PACKAGE:

				Object obj = map.get("forcedCarbonation");
				CarbonationUnit forcedCarb = null;
				if (obj != null)
				{
					forcedCarb = new CarbonationUnit(JsonScalars.asDouble(obj));
				}

				String packagingTypeStr = (String)map.get("packagingType");
				PackageStep.PackagingType packagingType;
				PackageStep.CarbonationMethod carbonationMethod;
				Object carbMethodObj = map.get("carbonationMethod");
				if (carbMethodObj != null)
				{
					packagingType = PackageStep.PackagingType.valueOf(packagingTypeStr);
					carbonationMethod = PackageStep.CarbonationMethod.valueOf((String)carbMethodObj);
				}
				else
				{
					PackageStep.LegacyPackaging migrated =
						PackageStep.migrateLegacyPackaging(packagingTypeStr);
					packagingType = migrated.packagingType;
					carbonationMethod = migrated.carbonationMethod;
				}

				step = new PackageStep(
					name,
					desc,
					ingredientAdditions,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					new VolumeUnit(JsonScalars.asDouble(map.get("packagingLoss"))),
					(String)map.get("styleId"),
					packagingType,
					carbonationMethod,
					forcedCarb,
					(String)map.get("speiseVolume"),
					(String)map.get("krausenRecipeName"),
					(String)map.get("krausenVolumeName"));

				break;

			case FREEZE_CONCENTRATE:
				Double fcDuration = JsonScalars.asDouble(map.get("duration"));
				Double fcFreezerTemp = JsonScalars.asDouble(map.get("freezerTemperature"));
				Double fcWaterRemoval = JsonScalars.asDouble(map.get("waterRemovalPercentOverride"));
				Double fcProcessEfficiency = JsonScalars.asDouble(map.get("processEfficiency"));
				Double fcEthanolRetention = JsonScalars.asDouble(map.get("ethanolRetentionFactor"));
				Double fcExtractRetention = JsonScalars.asDouble(map.get("extractRetentionFactor"));
				Double fcIbuRetention = JsonScalars.asDouble(map.get("ibuRetentionFactor"));
				Double fcCo2Retention = JsonScalars.asDouble(map.get("co2RetentionFactor"));
				Double fcVesselGeometry = JsonScalars.asDouble(map.get("vesselGeometryFactor"));

				step = new FreezeConcentrate(
					name,
					desc,
					(String)map.get("inputVolume"),
					(String)map.get("outputVolume"),
					fcDuration == null
						? new TimeUnit(2, Quantity.Unit.HOURS, false)
						: new TimeUnit(fcDuration, Quantity.Unit.MINUTES, false),
					fcFreezerTemp == null ? new TemperatureUnit(-5) : new TemperatureUnit(fcFreezerTemp),
					fcWaterRemoval,
					fcProcessEfficiency == null ? 0.6 : fcProcessEfficiency,
					fcEthanolRetention == null ? 0.97 : fcEthanolRetention,
					fcExtractRetention == null ? 0.995 : fcExtractRetention,
					fcIbuRetention == null ? 0.98 : fcIbuRetention,
					fcCo2Retention == null ? 0.2 : fcCo2Retention,
					fcVesselGeometry == null ? 1.0 : fcVesselGeometry);
				break;

			default:
				throw new BrewdayException("Invalid process step: "+ type);
		}

		step.setIngredients(ingredientAdditions);

		return step;
	}

	/*-------------------------------------------------------------------------*/
	/**
	 * Reads ferment start/end temperatures from a persisted step map, migrating legacy {@code temp}.
	 *
	 * @return two-element array: [startTemp, endTemp]
	 */
	private static TemperatureUnit[] readFermentTemperatures(Map map)
	{
		TemperatureUnit startTemp = temperatureFromMap(map, "startTemp");
		TemperatureUnit endTemp = temperatureFromMap(map, "endTemp");
		TemperatureUnit legacyTemp = temperatureFromMap(map, "temp");

		if (startTemp == null && endTemp == null && legacyTemp != null)
		{
			return new TemperatureUnit[] { new TemperatureUnit(legacyTemp), new TemperatureUnit(legacyTemp) };
		}

		if (startTemp == null && endTemp != null)
		{
			startTemp = new TemperatureUnit(endTemp);
		}
		else if (endTemp == null && startTemp != null)
		{
			endTemp = new TemperatureUnit(startTemp);
		}
		else if (startTemp == null)
		{
			startTemp = new TemperatureUnit(20D);
			endTemp = new TemperatureUnit(20D);
		}

		return new TemperatureUnit[] { startTemp, endTemp };
	}

	/*-------------------------------------------------------------------------*/
	private static TemperatureUnit temperatureFromMap(Map map, String key)
	{
		Double value = JsonScalars.asDouble(map.get(key));
		return value == null ? null : new TemperatureUnit(value);
	}

	/*-------------------------------------------------------------------------*/
	private static boolean readRemoveTrubAndChillerLoss(Map map)
	{
		Object v = map.get("removeTrubAndChillerLoss");
		if (v instanceof Boolean)
		{
			return ((Boolean)v);
		}

		String s = (String)v;
		return s != null && Boolean.parseBoolean(s);
	}

	/*-------------------------------------------------------------------------*/
	private static double readCoolingCoefficient(Map map)
	{
		Object v = map.get("coolingCoefficient");
		if (v instanceof Double)
		{
			return (Double)v;
		}
		if (v instanceof Number)
		{
			return ((Number)v).doubleValue();
		}
		if (v instanceof String)
		{
			try
			{
				return Double.parseDouble((String)v);
			}
			catch (NumberFormatException ex)
			{
				return Equations.DEFAULT_STAND_COOLING_COEFFICIENT;
			}
		}
		return Equations.DEFAULT_STAND_COOLING_COEFFICIENT;
	}

	/*-------------------------------------------------------------------------*/
	private static boolean readPitchCombine(Map map)
	{
		Object v = map.get("pitchCombine");
		if (v instanceof Boolean)
		{
			return ((Boolean)v);
		}

		String s = (String)v;
		return s != null && Boolean.parseBoolean(s);
	}

	/*-------------------------------------------------------------------------*/
	private static Ferment.FermentType readFermentType(Map map)
	{
		String s = (String)map.get("fermentType");
		if (s == null || s.isEmpty())
		{
			return Ferment.FermentType.PRIMARY;
		}
		return Ferment.FermentType.valueOf(s);
	}
}
