package com.abcoding.connect.presentation.profile_screen.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Skill
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.SpaceExtraSmall
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.abcoding.connect.presentation.ui.theme.SkillPillBorder
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.toPx

/** Longest skill name a logo-sized badge shows whole. */
private const val SKILL_BADGE_MAX_CHARS = 4

/** Letters a skill badge keeps from a long name with fewer than two capitals. */
private const val SKILL_BADGE_PREFIX_CHARS = 2

/**
 * What a skill without a logo shows in its badge: a short name whole ("C++", "Dart"),
 * else its capitals ("TypeScript" → "TS"), else its first letters ("Python" → "Py").
 */
internal fun skillBadgeLabel(name: String): String {
    val capitals = name.filter { it.isUpperCase() }
    return when {
        name.length <= SKILL_BADGE_MAX_CHARS -> name
        capitals.length >= 2 -> capitals
        else -> name.take(SKILL_BADGE_PREFIX_CHARS)
    }
}

/**
 * The photo across the top of a profile: its top skills on the left — a logo where one
 * is bundled, a badge with a short name otherwise — and its links on the right.
 */
@Composable
fun BannerSection(
    bannerUrl: String?,
    skills: List<Skill>,
    links: List<ProfileLink>,
    onLinkClick: (ProfileLink) -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    iconSize: Dp = 35.dp,
    /**
     * How much of the banner's top sits behind the status bar. A scrim this tall, plus
     * as much again to fade out, keeps the status-bar icons readable over the photo.
     */
    topInset: Dp = 0.dp,
    leftIconModifier: Modifier = Modifier,
    rightIconModifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
    ) {
        val bannerDescription = stringResource(id = R.string.banner_image)
        if (bannerUrl != null) {
            RemoteImage(
                url = bannerUrl,
                contentDescription = bannerDescription,
                modifier = imageModifier.fillMaxSize(),
            )
        } else {
            // What the server gives a profile that hasn't set one: its default banner.
            Image(
                painter = painterResource(id = R.drawable.background),
                contentDescription = bannerDescription,
                contentScale = ContentScale.Crop,
                modifier = imageModifier.fillMaxSize()
            )
        }
        val scrim = ConnectTheme.colors.mediaScrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    // A zero-length gradient would paint the scrim over the whole banner,
                    // and the inset can still be zero on the first frame.
                    if (topInset > 0.dp) {
                        Modifier.background(
                            brush = Brush.verticalGradient(
                                colors = listOf(scrim, Color.Transparent),
                                endY = topInset.toPx() * 2f
                            )
                        )
                    } else Modifier
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, scrim),
                        startY = constraints.maxHeight - iconSize.toPx() * 2f
                    )
                )
        )
        // Sized as the row was before skills came from the profile: each logo as tall as
        // the row inside its padding and as wide as it is tall, a gap of SpaceMedium
        // between. Three fit beside the picture. Fixed 35dp slots did not: the third ran
        // in under it.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceMedium),
            modifier = leftIconModifier
                .height(iconSize)
                .align(Alignment.BottomStart)
                .padding(SpaceSmall)
                .padding(start = SpaceSmall)
        ) {
            skills.forEach { skill ->
                if (skill.imageUrl.isNotBlank()) {
                    RemoteImage(
                        url = skill.imageUrl,
                        contentDescription = skill.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                    )
                } else {
                    // A badge as tall as a logo with a short name, not the whole name:
                    // "TypeScript" in full would not leave room for the rest.
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(SkillPillBorder, ConnectTheme.colors.onMedia, CircleShape)
                            .padding(horizontal = SpaceExtraSmall)
                            .clearAndSetSemantics { contentDescription = skill.name }
                    ) {
                        Text(
                            text = skillBadgeLabel(skill.name),
                            style = MaterialTheme.typography.labelSmall,
                            color = ConnectTheme.colors.onMedia,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Row(
            modifier = rightIconModifier
                .height(iconSize)
                .align(Alignment.BottomEnd)
                .padding(SpaceSmall)
        ) {
            links.forEach { link ->
                IconButton(
                    onClick = { onLinkClick(link) },
                    modifier = Modifier.size(iconSize)
                ) {
                    Image(
                        painter = painterResource(id = link.kind.icon),
                        contentDescription = stringResource(link.kind.label),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
