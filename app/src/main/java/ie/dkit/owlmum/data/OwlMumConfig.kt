package ie.dkit.owlmum.data

/**
 * Where the app gets its data. The mock feed is the JSON in /mock-api of this repo,
 * served by GitHub. It uses the same format the OwlMum Raspberry Pi produces, so the
 * parent can switch to the real device in Settings.
 */
object OwlMumConfig {
    const val BASE_URL = "https://raw.githubusercontent.com/"
    const val DEFAULT_FEED_URL =
        "https://raw.githubusercontent.com/ms-Maryna/owlmum-parent/main/mock-api/readings.json"
    const val TIPS_URL =
        "https://raw.githubusercontent.com/ms-Maryna/owlmum-parent/main/mock-api/tips.json"
}
