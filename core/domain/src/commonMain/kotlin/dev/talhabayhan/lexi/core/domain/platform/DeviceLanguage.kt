package dev.talhabayhan.lexi.core.domain.platform

/**
 * The language the player uses the phone in, as a BCP 47 tag (`tr-TR`, `en-US`); bound per platform. Android reads the
 * default locale, which follows the app's UI language when one is chosen; iOS reads the preferred languages.
 */
public fun interface DeviceLanguage {
    public fun tag(): String
}
