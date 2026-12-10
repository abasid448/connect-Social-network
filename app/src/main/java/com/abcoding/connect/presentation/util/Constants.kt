package com.abcoding.connect.presentation.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Constants {
    const val SPLASH_SCREEN_DURATION = 0L
    val iconSize: Dp = 30.dp

    const val MAX_POST_DESCRIPTION_LINES = 3

    const val MIN_USERNAME_LENGTH = 3
    const val MIN_PASSWORD_LENGTH = 3

    /** How many skills a profile shows on its banner. */
    const val MAX_TOP_SKILLS = 3

    /** How long one story photo stays up before the next. */
    const val STORY_ITEM_DURATION_MS = 5_000

    /** The server's own cap on a comment (`MAX_COMMENT_LENGTH`). */
    const val MAX_COMMENT_LENGTH = 2_000

    /** The server caps comments only; captions and messages take the same limit. */
    const val MAX_POST_DESCRIPTION_LENGTH = MAX_COMMENT_LENGTH
    const val MAX_MESSAGE_LENGTH = MAX_COMMENT_LENGTH

    /** Room for a full profile URL; the text field's own default (25) cuts most of them short. */
    const val MAX_LINK_LENGTH = 200
    const val MAX_BIO_LENGTH = 300
    const val BIO_MAX_LINES = 3
    const val POST_DESCRIPTION_MAX_LINES = 5
    const val COMPOSER_MAX_LINES = 4

    /** The Activity screen's timestamp, e.g. "Dec 08, 14:30". */
    const val ACTIVITY_DATE_PATTERN = "MMM dd, HH:mm"

    /** Lines of a shared post's caption shown inside a chat. */
    const val SHARED_POST_CAPTION_LINES = 2

    /** A story's progress track behind the part already shown, and its time stamp. */
    const val STORY_TRACK_ALPHA = 0.35f
    const val STORY_META_ALPHA = 0.75f

    /** Chips other than the selected ones fade to this once the top skills are full. */
    const val UNAVAILABLE_CHIP_ALPHA = 0.38f
}
