package com.bandybus.infwhat.ars.client;

import com.bandybus.infwhat.ars.device.SourceDeviceState;
import com.bandybus.infwhat.ars.menu.SourceEndpointMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Applies a device state packet to the currently open endpoint menu. */
public final class ClientStateReceiver {

    private ClientStateReceiver() {
    }

    public static void receive(BlockPos pos, SourceDeviceState state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.containerMenu instanceof SourceEndpointMenu menu
                && menu.matches(pos)) {
            menu.applyState(state);
        }
    }
}
