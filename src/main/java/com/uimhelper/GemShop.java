package com.uimhelper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum GemShop
{
	AL_KHARID("Al Kharid"),
	ALDARIN("Aldarin");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
