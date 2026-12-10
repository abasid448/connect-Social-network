package com.abcoding.connect.domain.models

/** A skill as the server's `SkillDto`. A blank [imageUrl] means it has no logo. */
data class Skill(
    val name: String,
    val imageUrl: String,
)
