package dev.talhabayhan.lexi.core.domain.platform

import kotlin.test.Test
import kotlin.test.assertEquals

class AppLinksTest {
    @Test
    fun `English links keep the root site URLs`() {
        assertEquals("https://talhabayhn.github.io/lexi/privacy/", AppLinks.privacyPolicy("en"))
        assertEquals("https://talhabayhn.github.io/lexi/terms/", AppLinks.termsOfService("en"))
        assertEquals("https://talhabayhn.github.io/lexi/support/", AppLinks.support("en"))
        assertEquals("https://talhabayhn.github.io/lexi/", AppLinks.landing("en"))
    }

    @Test
    fun `Turkish links point to the tr site`() {
        assertEquals("https://talhabayhn.github.io/lexi/tr/privacy/", AppLinks.privacyPolicy("tr"))
        assertEquals("https://talhabayhn.github.io/lexi/tr/terms/", AppLinks.termsOfService("tr"))
        assertEquals("https://talhabayhn.github.io/lexi/tr/support/", AppLinks.support("tr"))
        assertEquals("https://talhabayhn.github.io/lexi/tr/", AppLinks.landing("tr"))
    }

    @Test
    fun `a language without a localized site gets the English links`() {
        assertEquals("https://talhabayhn.github.io/lexi/privacy/", AppLinks.privacyPolicy("de"))
        assertEquals("https://talhabayhn.github.io/lexi/", AppLinks.landing(""))
    }

    @Test
    fun `the language code is matched case-insensitively`() {
        assertEquals("https://talhabayhn.github.io/lexi/tr/", AppLinks.landing("TR"))
    }
}
