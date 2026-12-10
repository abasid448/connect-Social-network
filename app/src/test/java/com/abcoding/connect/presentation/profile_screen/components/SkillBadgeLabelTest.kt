package com.abcoding.connect.presentation.profile_screen.components

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SkillBadgeLabelTest {

    @Test
    fun `a short name fits whole`() {
        assertThat(skillBadgeLabel("C")).isEqualTo("C")
        assertThat(skillBadgeLabel("C++")).isEqualTo("C++")
        assertThat(skillBadgeLabel("Dart")).isEqualTo("Dart")
    }

    @Test
    fun `a longer name is shortened to its capitals, or else its first two letters`() {
        assertThat(skillBadgeLabel("TypeScript")).isEqualTo("TS")
        assertThat(skillBadgeLabel("Python")).isEqualTo("Py")
        assertThat(skillBadgeLabel("Assembly")).isEqualTo("As")
    }
}
