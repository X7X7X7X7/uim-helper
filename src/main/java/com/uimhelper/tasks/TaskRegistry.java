package com.uimhelper.tasks;

import com.uimhelper.task.UimTask;
import java.util.List;

/** The list of routes shown in the sidebar. Add new tasks here. */
public final class TaskRegistry
{
	private TaskRegistry()
	{
	}

	public static List<UimTask> create(RouteSettings settings)
	{
		return List.of(
			SapphireLanternTask.create(settings.getGemShop()),
			IceGlovesTask.create(),
			SalveAmuletTask.create(),
			AvasAccumulatorTask.create(),
			DramenStaffTask.create(),
			SlayerRingTask.create(),
			RingOfRecoilTask.create(settings.getGemShop(), settings.getCosmicRuneShop()),
			BraceletOfSlaughterTask.create(settings.getCosmicRuneShop()),
			SunlightCrossbowTask.create(settings.getMoonlightBolts()),
			PurgingStaffTask.create(),
			ScorchingBowTask.create(),
			EnchantedBoltsTask.create(EnchantedBolts.SAPPHIRE, settings),
			EnchantedBoltsTask.create(EnchantedBolts.RUBY, settings),
			EnchantedBoltsTask.create(EnchantedBolts.DIAMOND, settings),
			FurPouchTask.create(FurPouchTask.Size.SMALL),
			FurPouchTask.create(FurPouchTask.Size.MEDIUM),
			FurPouchTask.create(FurPouchTask.Size.LARGE));
	}
}
