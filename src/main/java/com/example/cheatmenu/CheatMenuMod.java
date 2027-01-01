package com.example.cheatmenu;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(CheatMenuMod.MODID)
public class CheatMenuMod {
    public static final String MODID = "cheatmenu";

    public CheatMenuMod(IEventBus modBus) {
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToServer(CheatPayload.TYPE, CheatPayload.CODEC, CheatHandler::handle));
        NeoForge.EVENT_BUS.addListener(CheatHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(CheatHandler::onLogout);
    }
}
