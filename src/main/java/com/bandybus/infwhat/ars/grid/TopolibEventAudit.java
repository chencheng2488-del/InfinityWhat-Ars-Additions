package com.bandybus.infwhat.ars.grid;

import com.bandybus.topolib.api.EventBus;
import com.bandybus.topolib.api.LinkChangedEvent;
import com.bandybus.topolib.api.NetworkChangedEvent;
import com.bandybus.topolib.api.SettlementEvent;
import com.bandybus.topolib.core.Topology;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Ars 作为 Topolib 事件 API 的第一个真实消费者。
 *
 * <p>只做只读审计：记录结算、网络变化和连接变化，供 {@code /arsdebug topolib events}
 * 查看。它证明事件 API 能在真实模组生命周期里订阅/退订，而不是只在单测里。</p>
 */
public final class TopolibEventAudit {

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger("TopolibEventAudit");

    private static EventBus.Subscription settlement;
    private static EventBus.Subscription networks;
    private static EventBus.Subscription links;
    private static final AtomicLong SETTLEMENTS = new AtomicLong();
    private static final AtomicLong NETWORK_EVENTS = new AtomicLong();
    private static final AtomicLong LINK_EVENTS = new AtomicLong();
    private static volatile long lastMoved;
    private static volatile long lastLost;
    private static volatile long lastCreated;

    private TopolibEventAudit() {
    }

    public static void install(MinecraftServer server) {
        uninstall();
        if (server == null) {
            return;
        }
        Topology topology = TopolibSetup.topology(server.overworld());
        if (topology == null) {
            LOGGER.warn("Topolib 未就绪，事件审计未安装");
            return;
        }
        settlement = topology.events().subscribe(SettlementEvent.class, event -> {
            SETTLEMENTS.incrementAndGet();
            lastMoved = event.moved();
            lastLost = event.lost();
            lastCreated = event.created();
        });
        networks = topology.events().subscribe(NetworkChangedEvent.class,
                event -> NETWORK_EVENTS.incrementAndGet());
        links = topology.events().subscribe(LinkChangedEvent.class,
                event -> LINK_EVENTS.incrementAndGet());
        LOGGER.info("Topolib 事件审计已安装");
    }

    public static void uninstall() {
        if (settlement != null) {
            settlement.close();
            settlement = null;
        }
        if (networks != null) {
            networks.close();
            networks = null;
        }
        if (links != null) {
            links.close();
            links = null;
        }
    }

    public static String summary() {
        return "events settlements=" + SETTLEMENTS.get()
                + " networks=" + NETWORK_EVENTS.get()
                + " links=" + LINK_EVENTS.get()
                + " lastMoved=" + lastMoved
                + " lastLost=" + lastLost
                + " lastCreated=" + lastCreated;
    }

    public static void onServerStarted(ServerStartedEvent event) {
        install(event.getServer());
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        uninstall();
    }
}
