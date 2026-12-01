package com.noxantgames.catastrophes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class CatastrophesMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(FxPayload.TYPE, FxPayload.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> CatCommand.register(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(server -> DisasterManager.tick());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> DisasterManager.stopAll());
    }
}
