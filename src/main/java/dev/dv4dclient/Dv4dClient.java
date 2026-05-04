package dev.dv4dclient;

import dev.dv4dclient.client.Client;
import net.fabricmc.api.ModInitializer;

public final class Dv4dClient implements ModInitializer {
	@Override
	public void onInitialize() {
		Client.createInstance();
	}
}