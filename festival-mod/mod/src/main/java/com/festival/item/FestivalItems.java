package com.festival.item;

import com.festival.FestivalMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class FestivalItems {
    public static void register() {
        // Les BlockItems sont déjà enregistrés dans FestivalBlocks
        // Ce fichier est prêt pour des items supplémentaires (ex: "Stage Ticket", "VIP Pass", etc.)
        FestivalMod.LOGGER.info("[FestivalMod] Items enregistrés.");
    }
}
