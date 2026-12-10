package com.abcoding.connect.presentation.activitysceen.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.abcoding.connect.R
import com.abcoding.connect.domain.models.Activity
import com.abcoding.connect.domain.models.util.ActivityType
import com.abcoding.connect.domain.models.util.DateFormatUtil
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Constants

@Composable
fun ActivityItem(
    activity: Activity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.background),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpaceSmall),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fillerText = when (activity.type) {
                ActivityType.LikedPost, ActivityType.LikedComment -> stringResource(id = R.string.liked)
                ActivityType.CommentedOnPost -> stringResource(id = R.string.commented_on)
                ActivityType.FollowedUser -> stringResource(id = R.string.followed_you)
            }
            val actionText = when (activity.type) {
                ActivityType.LikedPost, ActivityType.CommentedOnPost -> stringResource(id = R.string.your_post)
                ActivityType.LikedComment -> stringResource(id = R.string.your_comment)
                ActivityType.FollowedUser -> ""
            }
            Text(
                text = buildAnnotatedString {
                    val boldStyle = SpanStyle(fontWeight = FontWeight.SemiBold)
                    withStyle(boldStyle) {
                        append(activity.username)
                    }
                    append(" $fillerText ")
                    withStyle(boldStyle) {
                        append(actionText)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(SpaceSmall))
            Text(
                text = DateFormatUtil.timestampToFormattedString(
                    timestamp = activity.timestamp,
                    pattern = Constants.ACTIVITY_DATE_PATTERN,
                ),
                textAlign = TextAlign.Right,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
