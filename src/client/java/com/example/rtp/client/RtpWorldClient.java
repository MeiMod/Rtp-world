package com.example.rtp.client;

import net.fabricmc.api.ClientModInitializer;

public class RtpWorldClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Клиентская логика не нужна: команда работает на стороне сервера
	}
}
