package com.adrium.opt;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class AdriumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AdriumConfigManager.load();
        IrisSodiumBridge.applyTuning();

        ClientTickEvents.END_CLIENT_TICK.register(IrisSodiumBridge::onClientTick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                IrisSodiumBridge.onWorldJoinOrLeave(client, true));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                IrisSodiumBridge.onWorldJoinOrLeave(client, false));
    }
}
