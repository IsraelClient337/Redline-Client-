package dev.redline.client;

import net.fabricmc.api.ClientModInitializer;

public final class RedlineClient implements ClientModInitializer {
    public static final String MOD_ID = "redlineclient";

    @Override
    public void onInitializeClient() {
        RedlineClientClient.initialize();
    }
}
