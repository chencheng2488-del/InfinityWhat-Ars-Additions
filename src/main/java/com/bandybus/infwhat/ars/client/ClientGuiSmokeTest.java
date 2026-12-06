package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.client.screen.FamiliarPactScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/** Client-only smoke test used by the porting acceptance run. */
public final class ClientGuiSmokeTest {

    private static boolean opened;
    private static boolean connectTried;
    private static int ticks;

    private ClientGuiSmokeTest() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(ClientGuiSmokeTest::tick);
    }

    private static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null && !connectTried && minecraft.screen != null) {
            connectTried = true;
            ServerData data = new ServerData("PortTest", "127.0.0.1:25601", false);
            ConnectScreen.startConnecting(minecraft.screen, minecraft,
                    new ServerAddress("127.0.0.1", 25601), data);
            return;
        }
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (!opened) {
            opened = true;
            FamiliarPactScreen screen = FamiliarPactScreen.open();
            screen.selectFirstSupported();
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
