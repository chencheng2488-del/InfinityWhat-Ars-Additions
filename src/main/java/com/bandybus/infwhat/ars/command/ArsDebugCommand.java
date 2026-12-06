package com.bandybus.infwhat.ars.command;

import com.bandybus.infwhat.ars.device.SourceNodeKind;
import com.bandybus.infwhat.ars.grid.SourceNetworkData;
import com.bandybus.infwhat.ars.grid.TopolibSetup;
import com.bandybus.infwhat.ars.grid.TopolibEventAudit;
import com.bandybus.topolib.api.NodePos;
import com.bandybus.topolib.api.NodeType;
import com.bandybus.topolib.api.TypeId;
import com.bandybus.topolib.core.Network;
import com.bandybus.topolib.core.Topology;
import com.bandybus.topolib.forge.v1_19_2.TopolibApi;
import com.bandybus.topolib.forge.v1_19_2.discovery.NodeBindings;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.hollingsworth.arsnouveau.common.capability.CapabilityRegistry;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 诊断命令：回答"这个方块在库里到底算不算节点、绑定成了什么、引擎认不认"。
 *
 * <p>适配出问题时，这三个答案能把问题定位到"绑定表 / 类型注册 / 引擎状态"其中一层，
 * 不用靠猜。</p>
 */
public final class ArsDebugCommand {

    private ArsDebugCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("infwhatars")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("debug")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(context -> debug(context.getSource(),
                                        BlockPosArgument.getLoadedBlockPos(context, "pos")))))
                .then(Commands.literal("info")
                        .executes(context -> info(context.getSource())))
                .then(Commands.literal("events")
                        .executes(context -> events(context.getSource())))
                .then(Commands.literal("ringtest")
                        .executes(context -> ringTest(context.getSource()))));
    }

    private static int debug(CommandSourceStack source, BlockPos pos) {
        ServerLevel level = source.getLevel();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        TypeId binding = NodeBindings.resolve(level, pos);
        SourceNodeKind kind = SourceNetworkData.kindAt(level, pos);
        line(source, "pos=" + pos
                + " block=" + level.getBlockState(pos).getBlock()
                + " be=" + (blockEntity == null ? "null" : blockEntity.getClass().getSimpleName()));
        line(source, "binding=" + binding + " kindAt=" + kind);

        Topology topology = TopolibSetup.topology(level);
        if (topology == null) {
            line(source, "topology=not ready");
            return 1;
        }
        NodePos node = TopolibSetup.nodePos(level, pos);
        boolean registered = topology.isRegistered(node);
        line(source, "node=" + node + " registered=" + registered);
        if (registered) {
            NodeType type = topology.typeAt(node);
            Network network = topology.networkAt(node);
            line(source, "type=" + (type == null ? "null" : type.id())
                    + " network=" + (network == null ? "null" : network.id())
                    + " buffer=" + (network == null ? 0L : network.buffer())
                    + '/' + (network == null ? 0L : network.capacity()));
            line(source, "settings=" + topology.settingsAt(node)
                    + " links=" + topology.linksFrom(node).size());
            line(source, "nodeBuffer=" + topology.nodeBuffer(node)
                    + '/' + topology.nodeBufferCapacity(node)
                    + " networkBuffer=" + (network == null ? 0L : network.buffer()));
        }
        line(source, "nodes=" + topology.nodeCount()
                + " networks=" + topology.networks().size()
                + " types=" + TopolibApi.nodeTypes().all().size());
        return 1;
    }

    private static int info(CommandSourceStack source) {
        Topology topology = TopolibSetup.topology(source.getLevel());
        line(source, "types=" + TopolibApi.nodeTypes().all().size());
        if (topology == null) {
            line(source, "topology=not ready");
            return 1;
        }
        line(source, "nodes=" + topology.nodeCount()
                + " networks=" + topology.networks().size());
        return 1;
    }


    /**
     * Curios/戒指自测：用 FakePlayer 装备戒指并直接调用 Curios 的 curioTick，
     * 报告魔力前后差值。用于确认 item capability、ring 槽 tag 与回复逻辑真的接上。
     */
    private static int ringTest(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        FakePlayer fake = FakePlayerFactory.getMinecraft(level);
        ItemStack stack = new ItemStack(ModItems.MANA_RING.get());
        boolean capability = CuriosApi.getCurio(stack).isPresent();
        line(source, "curios_capability=" + capability);

        var handler = CuriosApi.getCuriosInventory(fake).resolve().orElse(null);
        if (handler == null) {
            line(source, "curios_inventory=null");
            return 0;
        }
        handler.setEquippedCurio("ring", 0, stack);
        ItemStack equipped = handler.getStacksHandler("ring")
                .map(stacks -> stacks.getStacks().getStackInSlot(0))
                .orElse(ItemStack.EMPTY);
        line(source, "ring_slot=" + equipped.getItem() + " count=" + equipped.getCount());

        var mana = CapabilityRegistry.getMana(fake).resolve().orElse(null);
        if (mana == null) {
            line(source, "mana_capability=null");
            return 0;
        }
        if (mana.getMaxMana() <= 0) {
            mana.setMaxMana(1000);
        }
        double before = mana.getCurrentMana();
        ((ICurioItem) stack.getItem()).curioTick(
                new SlotContext("ring", fake, 0, false, true), stack);
        double after = mana.getCurrentMana();
        line(source, "mana_before=" + before + " mana_after=" + after
                + " delta=" + (after - before)
                + " configured=" + ArsAdditionConfig.manaRingEnabled()
                + " regen=" + ArsAdditionConfig.manaRingRegen());
        return 1;
    }
    private static int events(CommandSourceStack source) {
        line(source, TopolibEventAudit.summary());
        return 1;
    }

    private static void line(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal("[infwhat_ars] " + text), false);
    }
}
