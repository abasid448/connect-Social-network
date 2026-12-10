package com.abcoding.connect.presentation.util

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abcoding.connect.R

/**
 * "2 hours ago", "Yesterday": Android's own wording, in the device's language. Under a
 * minute it says "Just now", where Android would say "0 minutes ago".
 */
@Composable
fun relativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String =
    if (now - timestamp < DateUtils.MINUTE_IN_MILLIS) {
        stringResource(R.string.just_now)
    } else {
        DateUtils.getRelativeTimeSpanString(timestamp, now, DateUtils.MINUTE_IN_MILLIS).toString()
    }
