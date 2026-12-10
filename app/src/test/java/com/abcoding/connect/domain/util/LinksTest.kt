package com.abcoding.connect.domain.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LinksTest {

    @Test
    fun `blank is not a link`() {
        assertThat(normalizeWebLink("")).isNull()
        assertThat(normalizeWebLink("   ")).isNull()
    }

    @Test
    fun `a link without a scheme gets https`() {
        assertThat(normalizeWebLink("github.com/abc")).isEqualTo("https://github.com/abc")
    }

    @Test
    fun `http and https links are kept as typed`() {
        assertThat(normalizeWebLink("http://x.io")).isEqualTo("http://x.io")
        assertThat(normalizeWebLink(" https://www.linkedin.com/in/abc ")).isEqualTo("https://www.linkedin.com/in/abc")
    }

    @Test
    fun `text that isn't a web link is rejected`() {
        assertThat(normalizeWebLink("not a url")).isNull()
        assertThat(normalizeWebLink("ftp://x.io")).isNull()
        assertThat(normalizeWebLink("https://nodot")).isNull()
    }
}
