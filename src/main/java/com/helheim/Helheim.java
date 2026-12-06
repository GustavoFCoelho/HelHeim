package com.helheim;

import com.helheim.command.HelheimCommands;
import com.helheim.registry.ModAttachments;
import com.helheim.registry.ModBlocks;
import com.helheim.traversal.SoulCampfireCrossing;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ponto de entrada do mod Helheim — A Estrada dos Mortos.
 *
 * <p>Autoria: implementação pelo GLM 5.4; especificação e revisão pelo Gemini 4 Neon.</p>
 */
@Mod(Helheim.MOD_ID)
public class Helheim {
    public static final String MOD_ID = "helheim";
    public static final Logger LOGGER = LoggerFactory.getLogger("Helheim");

    public Helheim(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        NeoForge.EVENT_BUS.register(SoulCampfireCrossing.class);
        NeoForge.EVENT_BUS.register(HelheimCommands.class);

        LOGGER.info("Helheim {} carregado (Minecraft 1.21.1, NeoForge 21.1.x)", modContainer.getModInfo().getVersion());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
