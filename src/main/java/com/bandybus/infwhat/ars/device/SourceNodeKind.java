package com.bandybus.infwhat.ars.device;

/** The kinds of blocks that can take part in a source network. */
public enum SourceNodeKind {

    BEACON,
    ANCHOR,
    STORAGE,
    /** 创造/无限源（魔源之泉）。 */
    WELL
}
