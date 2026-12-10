package com.abcoding.connect.presentation.profile_screen.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abcoding.connect.R

/** The three links a profile can carry, each with its brand icon. */
enum class LinkKind(@DrawableRes val icon: Int, @StringRes val label: Int) {
    GitHub(R.drawable.ic_github_icon_1, R.string.github),
    Instagram(R.drawable.ic_instagram_glyph_1, R.string.instagram),
    LinkedIn(R.drawable.ic_linkedin_icon_1, R.string.linkedin),
}

/** A link on the banner; [url] is null when the profile hasn't set it. */
data class ProfileLink(val kind: LinkKind, val url: String?)
