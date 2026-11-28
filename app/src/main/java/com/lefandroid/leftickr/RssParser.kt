package com.lefandroid.leftickr

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

data class NieuwsItem(val titel: String, val link: String)

suspend fun haalNieuwsOp(feedUrl: String): List<NieuwsItem> = withContext(Dispatchers.IO) {
    val resultaten = mutableListOf<NieuwsItem>()
    try {
        val tekst = URL(feedUrl).readText()
        val ruweItems = tekst.split("<item>").drop(1).take(15)
        for (blok in ruweItems) {
            val ruweTitel = blok.substringAfter("<title>", "").substringBefore("</title>", "")
                .replace("<![CDATA[", "").replace("]]>", "").trim()

            val schoneTitel = Html.fromHtml(ruweTitel, Html.FROM_HTML_MODE_LEGACY).toString().trim()

            val link = blok.substringAfter("<link>", "").substringBefore("</link>", "")
                .replace("<![CDATA[", "").replace("]]>", "").trim()

            if (schoneTitel.isNotEmpty() && link.startsWith("http")) {
                resultaten.add(NieuwsItem(schoneTitel, link))
            }
        }
        if (resultaten.isEmpty()) {
            resultaten.add(NieuwsItem("Geen items gevonden op $feedUrl", feedUrl))
        }
    } catch (e: Exception) {
        resultaten.add(NieuwsItem("Fout bij feed: ${e.localizedMessage}", feedUrl))
    }
    resultaten
}
