package com.bandybus.infwhat.ars;

import com.bandybus.infwhat.ars.block.ModBlocks;
import com.bandybus.infwhat.ars.grid.TopolibSetup;
import com.bandybus.infwhat.ars.block.entity.ModBlockEntities;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.item.ModItems;
import com.bandybus.infwhat.ars.menu.ModMenus;
import com.bandybus.infwhat.ars.network.ModNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Optional Ars Nouveau add-on for Infinity What.
 *
 * <p>The add-on only loads when both Infinity What and Ars Nouveau are installed. The core mod
 * stays completely unaware of Ars Nouveau; this project talks to Ars through its public API.
 */
@Mod(InfinityWhatArs.MOD_ID)
public class InfinityWhatArs {

    public static final String MOD_ID = "infwhat_ars";
    public static final Logger LOGGER = LoggerFactory.getLogger("InfinityWhatArs");

    public InfinityWhatArs(IEventBus modEventBus, ModContainer modContainer) {
        
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        com.bandybus.infwhat.ars.loot.UpgradeTemplateLootModifier.register(modEventBus);
        ModNetwork.register(modEventBus);
        // 魔源网络交给 Topolib：注册节点类型、规则、别名、方块绑定与容器适配器
        TopolibSetup.register();
        ArsAdditionConfig.register(modContainer);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent event) ->
                        com.bandybus.infwhat.ars.command.ArsDebugCommand.register(event.getDispatcher()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.bandybus.infwhat.ars.grid.TopolibEventAudit::onServerStarted);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                com.bandybus.infwhat.ars.grid.TopolibEventAudit::onServerStopping);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()
                && Boolean.getBoolean("infwhat_ars.gui_test")) {
            com.bandybus.infwhat.ars.client.ClientGuiSmokeTest.register();
        }
        LOGGER.info("Infinity What: Ars Nouveau Additions loaded");
    }
}
