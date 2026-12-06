package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.menu.SourceEndpointMenu;
import com.bandybus.topolib.forge.v1_19_2.client.TopolibEndpointScreen119;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * 1.19.2 端点界面适配：1.19.2 的 Topolib 提供独立的
 * {@link TopolibEndpointScreen119}（无 EndpointMenu），这里直接把
 * 方块菜单位置交给该界面；过滤/连接/状态由 Topolib 界面负责。
 */
public final class SourceEndpointScreen extends AbstractContainerScreen<SourceEndpointMenu> {

    private final SourceEndpointMenu menu;

    public SourceEndpointScreen(SourceEndpointMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.menu = menu;
    }

    @Override
    protected void init() {
        Minecraft.getInstance().setScreen(new TopolibEndpointScreen119(menu.pos()));
    }

    @Override
    protected void renderBg(PoseStack stack, float partialTick, int mouseX, int mouseY) {
        // 真正的界面由 TopolibEndpointScreen119 渲染。
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
