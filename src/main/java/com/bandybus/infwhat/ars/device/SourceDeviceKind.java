package com.bandybus.infwhat.ars.device;

import net.minecraft.network.chat.Component;

/** Which endpoint a GUI belongs to; controls labels and which widgets are shown. */
public enum SourceDeviceKind {

    BEACON("block.infwhat_ars.source_beacon", true, false),
    ANCHOR("block.infwhat_ars.source_anchor", true, true);

    private final String titleKey;
    private final boolean showBuffer;
    private final boolean hasRange;

    SourceDeviceKind(String titleKey, boolean showBuffer, boolean hasRange) {
        this.titleKey = titleKey;
        this.showBuffer = showBuffer;
        this.hasRange = hasRange;
    }

    public Component title() {
        return Component.translatable(titleKey);
    }

    public Component rateLabel() {
        return Component.translatable("gui.infwhat_ars.rate");
    }

    public boolean showBuffer() {
        return showBuffer;
    }

    public boolean hasRange() {
        return hasRange;
    }
}
