package com.festival.block;
import com.festival.FestivalMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
public class FestivalBlocks {
    public static final SpeakerBlock SPEAKER = new SpeakerBlock(AbstractBlock.Settings.create().strength(2.0f,6.0f).requiresTool());
    public static final DJDeckBlock DJ_DECK = new DJDeckBlock(AbstractBlock.Settings.create().strength(1.5f,4.0f).requiresTool());
    public static final StageBlock STAGE = new StageBlock(AbstractBlock.Settings.create().strength(3.0f,8.0f).requiresTool());
    public static void register() {
        Registry.register(Registries.BLOCK, Identifier.of(FestivalMod.MOD_ID,"speaker"), SPEAKER);
        Registry.register(Registries.BLOCK, Identifier.of(FestivalMod.MOD_ID,"dj_deck"), DJ_DECK);
        Registry.register(Registries.BLOCK, Identifier.of(FestivalMod.MOD_ID,"stage"), STAGE);
        Registry.register(Registries.ITEM, Identifier.of(FestivalMod.MOD_ID,"speaker"), new BlockItem(SPEAKER, new Item.Settings()));
        Registry.register(Registries.ITEM, Identifier.of(FestivalMod.MOD_ID,"dj_deck"), new BlockItem(DJ_DECK, new Item.Settings()));
        Registry.register(Registries.ITEM, Identifier.of(FestivalMod.MOD_ID,"stage"), new BlockItem(STAGE, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> { e.add(SPEAKER); e.add(DJ_DECK); e.add(STAGE); });
        FestivalMod.LOGGER.info("[FestivalMod] Blocs enregistrés.");
    }
}
