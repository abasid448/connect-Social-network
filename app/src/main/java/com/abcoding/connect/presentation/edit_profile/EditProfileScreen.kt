package com.abcoding.connect.presentation.edit_profile

import androidx.compose.foundation.Image
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.input.KeyboardType
import com.abcoding.connect.presentation.components.RemoteImage
import com.abcoding.connect.presentation.ui.theme.ConnectTheme
import com.abcoding.connect.presentation.ui.theme.EditBadgeSize
import com.abcoding.connect.presentation.ui.theme.IconSizeMedium
import com.abcoding.connect.presentation.ui.theme.SpaceSmall
import com.abcoding.connect.presentation.util.Constants
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abcoding.connect.R
import com.abcoding.connect.presentation.components.StandardTextField
import com.abcoding.connect.presentation.components.StandardToolbar
import com.abcoding.connect.presentation.edit_profile.components.Chip
import com.abcoding.connect.presentation.ui.theme.ProfilePictureSizeLarge
import com.abcoding.connect.presentation.ui.theme.SpaceLarge
import com.abcoding.connect.presentation.ui.theme.SpaceMedium
import com.google.accompanist.flowlayout.FlowRow
import com.google.accompanist.flowlayout.MainAxisAlignment

@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: EditProfileViewModel = hiltViewModel(),
    profilePictureSize: Dp = ProfilePictureSizeLarge
) {
    val pickBanner = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setBanner(uri.toString())
    }
    val pickProfilePicture = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setProfilePicture(uri.toString())
    }
    val imageOnly = PickVisualMediaRequest(PickVisualMedia.ImageOnly)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        StandardToolbar(
            navController = navController,
            showBackArrow = true,
            navActions = {
                IconButton(onClick = { if (viewModel.save()) navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(id = R.string.save_changes),
                    )
                }
            },
            title = {
                Text(text = stringResource(id = R.string.edit_your_profile))
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            BannerEditSection(
                bannerUrl = viewModel.bannerUrl,
                profilePictureUrl = viewModel.profilePictureUrl,
                profilePictureSize = profilePictureSize,
                onBannerClick = { pickBanner.launch(imageOnly) },
                onProfileImageClick = { pickProfilePicture.launch(imageOnly) },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpaceLarge)
            ) {
                Spacer(modifier = Modifier.height(SpaceMedium))
                StandardTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = viewModel.username,
                    hint = stringResource(id = R.string.username),
                    error = viewModel.usernameError.message(),
                    leadingIcon = Icons.Default.Person,
                    onValueChange = viewModel::onUsernameChange,
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
                StandardTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = viewModel.gitHub,
                    hint = stringResource(id = R.string.github_profile_url),
                    error = viewModel.gitHubError.message(),
                    maxLength = Constants.MAX_LINK_LENGTH,
                    keyboardType = KeyboardType.Uri,
                    leadingIcon = ImageVector.vectorResource(id = R.drawable.ic_github_icon_1),
                    onValueChange = viewModel::onGitHubChange,
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
                StandardTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = viewModel.instagram,
                    hint = stringResource(id =R.string.instagram_profile_url),
                    error = viewModel.instagramError.message(),
                    maxLength = Constants.MAX_LINK_LENGTH,
                    keyboardType = KeyboardType.Uri,
                    leadingIcon = ImageVector.vectorResource(id = R.drawable.ic_instagram_glyph_1),
                    onValueChange = viewModel::onInstagramChange,
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
                StandardTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = viewModel.linkedIn,
                    hint = stringResource(id = R.string.linked_in_profile_url),
                    error = viewModel.linkedInError.message(),
                    maxLength = Constants.MAX_LINK_LENGTH,
                    keyboardType = KeyboardType.Uri,
                    leadingIcon = ImageVector.vectorResource(id = R.drawable.ic_linkedin_icon_1),
                    onValueChange = viewModel::onLinkedInChange,
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
                StandardTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = viewModel.bio,
                    hint = stringResource(id = R.string.your_bio),
                    singleLine = false,
                    maxLines = Constants.BIO_MAX_LINES,
                    maxLength = Constants.MAX_BIO_LENGTH,
                    leadingIcon = Icons.Default.Description,
                    onValueChange = viewModel::onBioChange,
                )
                Spacer(modifier = Modifier.height(SpaceMedium))
                Text(
                    text = stringResource(id = R.string.select_top_3_skills),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(SpaceLarge))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    mainAxisAlignment = MainAxisAlignment.Center,
                    mainAxisSpacing = SpaceMedium,
                    crossAxisSpacing = SpaceMedium
                ) {
                    viewModel.skills.forEach { skill ->
                        val selected = skill.name in viewModel.selectedSkills
                        Chip(
                            text = skill.name,
                            selected = selected,
                            // Once three are picked, the rest fade: they can't be added
                            // until one is dropped.
                            modifier = Modifier.alpha(
                                if (selected || !viewModel.skillsFull) 1f else Constants.UNAVAILABLE_CHIP_ALPHA
                            ),
                        ) {
                            viewModel.toggleSkill(skill.name)
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun FieldError?.message(): String = when (this) {
    FieldError.Empty -> stringResource(R.string.this_field_cant_be_empty)
    FieldError.TooShort -> stringResource(R.string.input_too_short, Constants.MIN_USERNAME_LENGTH)
    FieldError.InvalidUrl -> stringResource(R.string.not_a_valid_url)
    null -> ""
}

/** The banner and the picture over it; each opens the photo picker, as its camera badge says. */
@Composable
fun BannerEditSection(
    bannerUrl: String?,
    profilePictureUrl: String,
    onBannerClick: () -> Unit,
    onProfileImageClick: () -> Unit,
    profilePictureSize: Dp = ProfilePictureSizeLarge,
) {
    val bannerHeight = (LocalConfiguration.current.screenWidthDp / 3f).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight + profilePictureSize / 2f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .clickable(onClick = onBannerClick)
        ) {
            val description = stringResource(R.string.change_banner)
            if (bannerUrl != null) {
                RemoteImage(url = bannerUrl, contentDescription = description, modifier = Modifier.fillMaxSize())
            } else {
                Image(
                    painter = painterResource(id = R.drawable.background),
                    contentDescription = description,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            CameraBadge(Modifier.align(Alignment.TopEnd).padding(SpaceSmall))
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(profilePictureSize)
                .clickable(onClick = onProfileImageClick)
        ) {
            RemoteImage(
                url = profilePictureUrl,
                contentDescription = stringResource(R.string.change_profile_picture),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape
                    ),
            )
            CameraBadge(Modifier.align(Alignment.BottomEnd))
        }
    }
}

/** Marks a picture as one that can be changed. */
@Composable
private fun CameraBadge(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(EditBadgeSize)
            .clip(CircleShape)
            .background(ConnectTheme.colors.mediaScrim)
    ) {
        Icon(
            imageVector = Icons.Outlined.PhotoCamera,
            contentDescription = null,
            tint = ConnectTheme.colors.onMedia,
            modifier = Modifier.size(IconSizeMedium),
        )
    }
}
