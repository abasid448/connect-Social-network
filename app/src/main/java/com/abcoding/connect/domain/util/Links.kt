package com.abcoding.connect.domain.util

import java.net.URI
import java.net.URISyntaxException

private val WebSchemes = setOf("http", "https")
private const val DEFAULT_SCHEME = "https://"

/**
 * A profile link as typed — "github.com/someone" — made into a web URL, or null if it
 * isn't one. Blank is null too: the link is simply not set.
 *
 * Plain [URI] rather than `android.util.Patterns`, which is null in JVM tests.
 */
fun normalizeWebLink(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
    val withScheme = if ("://" in trimmed) trimmed else DEFAULT_SCHEME + trimmed
    val uri = try {
        URI(withScheme)
    } catch (e: URISyntaxException) {
        return null
    }
    val host = uri.host ?: return null
    if (uri.scheme?.lowercase() !in WebSchemes || '.' !in host) return null
    return withScheme
}
