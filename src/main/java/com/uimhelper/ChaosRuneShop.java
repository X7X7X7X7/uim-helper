package com.uimhelper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ChaosRuneShop
{
	VARROCK("Varrock"),
	PRIFDDINAS("Prifddinas");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
