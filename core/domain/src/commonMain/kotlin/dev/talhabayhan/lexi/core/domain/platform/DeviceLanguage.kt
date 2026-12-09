package dev.talhabayhan.lexi.core.domain.platform

/** The device's preferred language as a BCP 47 tag (`tr-TR`, `en-US`); bound per platform. */
public fun interface DeviceLanguage {
    public fun tag(): String
}
