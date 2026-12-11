package com.ahmet.isbulai

import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class JobListing(
    val title: String, val company: String, val excerpt: String,
    val employmentType: String, val location: String, val applicationLink: String,
    val publishedAt: Long, val salary: String, val matchScore: Int
)

object JobSearchService {
    fun search(role: String, skills: String, experience: String): List<JobListing> {
        // Do not combine the entire CV into one query: this makes relevant matches too restrictive.
        val profession = role.trim().ifBlank { "Makine mühendisi" }
        val queries = linkedSetOf(profession)
        val normalized = profession.lowercase(Locale("tr", "TR"))
        if (normalized.contains("makine") || normalized.contains("mechanical")) {
            queries.add("Mechanical Engineer")
            queries.add("Production Engineer")
            queries.add("Manufacturing Engineer")
        }
        val results = linkedMapOf<String, JobListing>()
        queries.forEach { query ->
            val params = "country=TR&page=1&sort=recent&q=" + Uri.encode(query)
            val connection = (URL("https://himalayas.app/jobs/api/search?$params").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 16000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "IsBulAI-Android/0.6")
            }
            try {
                if (connection.responseCode !in 200..299) error("İlan servisi HTTP ${connection.responseCode}")
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val array = json.optJSONArray("jobs") ?: return@forEach
                val terms = (listOf(profession) + skills.split(",", ";", " "))
                    .map { it.trim().lowercase(Locale("tr", "TR")) }
                    .filter { it.length >= 3 }.distinct()
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val title = item.optString("title").trim()
                    val company = item.optString("companyName").trim()
                    val link = item.optString("applicationLink").trim()
                    if (title.isBlank() || company.isBlank() || !link.startsWith("https://")) continue
                    val excerpt = item.optString("excerpt").ifBlank {
                        android.text.Html.fromHtml(item.optString("description"), android.text.Html.FROM_HTML_MODE_COMPACT).toString()
                    }.take(360)
                    val categories = item.optJSONArray("categories")?.toString().orEmpty()
                    val haystack = "$title $company $excerpt $categories".lowercase(Locale("tr", "TR"))
                    val score = if (terms.isEmpty()) 0 else
                        (terms.count { haystack.contains(it) } * 100 / terms.size).coerceIn(0, 100)
                    val min = item.optDouble("minSalary", Double.NaN)
                    val max = item.optDouble("maxSalary", Double.NaN)
                    val salary = if (min.isNaN() && max.isNaN()) "" else
                        "${item.optString("currency")} ${if (min.isNaN()) "" else min.toLong()}${if (!min.isNaN() && !max.isNaN()) " - " else ""}${if (max.isNaN()) "" else max.toLong()} / ${item.optString("salaryPeriod", "annual")}"
                    val restrictions = item.optJSONArray("locationRestrictions")
                    val location = if (restrictions == null || restrictions.length() == 0) "Dünya geneli (uzaktan)"
                        else (0 until restrictions.length()).joinToString { restrictions.optString(it) }
                    results.putIfAbsent(link, JobListing(
                        title, company, excerpt, item.optString("employmentType"), location,
                        link, item.optLong("pubDate"), salary, score
                    ))
                }
            } finally {
                connection.disconnect()
            }
        }
        return results.values.sortedByDescending { it.matchScore }.take(50)
    }
}
