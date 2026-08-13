package com.festival;

import com.festival.block.FestivalBlocks;
import com.festival.entity.SpeakerBlockEntity;
import com.festival.entity.DJDeckBlockEntity;
import com.festival.item.FestivalItems;
import com.festival.network.FestivalNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FestivalMod implements ModInitializer {
    public static final String MOD_ID = "festival";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[FestivalMod] Initialisation du mod Festival Music...");
        FestivalBlocks.register();
        SpeakerBlockEntity.register();
        DJDeckBlockEntity.register();
        FestivalItems.register();
        FestivalNetwork.registerServerPackets();
        LOGGER.info("[FestivalMod] Mod Festival Music chargé avec succès !");
    }
}
