package com.uimhelper.tasks;

import com.uimhelper.ChaosRuneShop;
import com.uimhelper.CosmicRuneShop;
import com.uimhelper.GemShop;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

/** Everything the player can change about the routes. */
@Value
@Builder(toBuilder = true)
public class RouteSettings
{
	@Builder.Default
	GemShop gemShop = GemShop.AL_KHARID;
	@Builder.Default
	CosmicRuneShop cosmicRuneShop = CosmicRuneShop.ALI_MORRISANE;
	@Builder.Default
	ChaosRuneShop chaosRuneShop = ChaosRuneShop.VARROCK;
	@Builder.Default
	int moonlightBolts = 120;
	/** Numbers typed into the sidebar, by {@link com.uimhelper.task.NumberInput} key. */
	@Builder.Default
	Map<String, Integer> inputs = Map.of();
}
