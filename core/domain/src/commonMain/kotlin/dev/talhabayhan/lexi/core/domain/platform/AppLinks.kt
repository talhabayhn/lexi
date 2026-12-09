package dev.talhabayhan.lexi.core.domain.platform

/**
 * External web links (docs/RELEASE.md §8): legal and support pages and the landing page. The site serves English at
 * the root and a localized copy under `/<code>/` for the languages in [LOCALIZED_SITES]; callers pass the UI language
 * code ([dev.talhabayhan.lexi.core.domain.settings.AppLanguage.languageCode]) and any other language gets English.
 */
public object AppLinks {
    private const val SITE: String = "https://talhabayhn.github.io/lexi/"

    /** Language codes with their own copy of the site. */
    private val LOCALIZED_SITES: Set<String> = setOf("tr")

    public const val PRIVACY_POLICY: String = SITE + "privacy/"
    public const val TERMS_OF_SERVICE: String = SITE + "terms/"
    public const val SUPPORT: String = SITE + "support/"
    public const val LANDING: String = SITE

    private fun page(language: String, path: String): String {
        val code = language.lowercase()
        return if (code in LOCALIZED_SITES) "$SITE$code/$path" else SITE + path
    }

    public fun privacyPolicy(language: String): String = page(language, "privacy/")

    public fun termsOfService(language: String): String = page(language, "terms/")

    public fun support(language: String): String = page(language, "support/")

    /** The landing page that offers both stores; the link on the share card and in the share text. */
    public fun landing(language: String): String = page(language, "")
}
