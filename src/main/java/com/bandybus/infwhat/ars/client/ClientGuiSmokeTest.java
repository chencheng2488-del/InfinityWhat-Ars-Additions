package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.client.screen.FamiliarPactScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Client-only smoke test used by the porting acceptance run. */
public final class ClientGuiSmokeTest {

    private static boolean opened;
    private static boolean connectTried;
    private static int ticks;

    private ClientGuiSmokeTest() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientGuiSmokeTest::tick);
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null && !connectTried && minecraft.screen != null
                && Boolean.getBoolean("infwhat_ars.auto_connect")) {
            connectTried = true;
            ServerData data = new ServerData("PortTest", "127.0.0.1:25611", ServerData.Type.OTHER);
            ConnectScreen.startConnecting(minecraft.screen, minecraft,
                    new ServerAddress("127.0.0.1", 25611), data, false, null);
            return;
        }
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (!opened) {
            opened = true;
            FamiliarPactScreen.open();
            InfinityWhatArs.LOGGER.info("[SELFTEST] gui_open familiar_pact");
            return;
        }
        ticks++;
        if (ticks == 40) {
            minecraft.execute(() -> {
                Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(),
                        component -> {
                        });
                InfinityWhatArs.LOGGER.info("[SELFTEST] screenshot_saved");
            });
        }
    }
}
