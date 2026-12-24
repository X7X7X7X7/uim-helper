package com.uimhelper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum CosmicRuneShop
{
	ALI_MORRISANE("Al Kharid (Ali)"),
	TAL_TEKLAN("Tal Teklan");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
