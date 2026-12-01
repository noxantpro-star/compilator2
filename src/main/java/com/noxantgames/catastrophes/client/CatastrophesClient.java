package com.noxantgames.catastrophes.client;

import com.noxantgames.catastrophes.FxPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class CatastrophesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(FxPayload.TYPE, (payload, ctx) -> ClientFx.spawn(payload));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ClientFx::render);
        HudRenderCallback.EVENT.register(ClientFx::hud);
        ClientTickEvents.END_CLIENT_TICK.register(ClientFx::tick);
    }
}
