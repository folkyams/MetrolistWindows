@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.album
import com.metrolist.shared.generated.resources.duration
import com.metrolist.shared.generated.resources.edit_playlist
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.generated.resources.title
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.model.previewAspectRatio
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongMetadataState
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.onSecondaryClick
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.adaptiveButtonShapes
import com.metrolist.shared.ui.theme.rememberArtworkSeedColor
import com.metrolist.shared.ui.theme.scaledCornerDp
import com.metrolist.shared.ui.theme.scaledRoundedCornerShape
import com.metrolist.shared.ui.theme.uiEnhanced
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

val SpotubeContentMaxWidth = 1280.dp
val SpotubeHorizontalPadding = 24.dp

@Composable
internal fun SpotubeHeroBackdropGradient(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val seedColor = rememberArtworkSeedColor(artworkUrl)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val targetTint = seedColor?.copy(alpha = if (isDark) 0.28f else 0.16f) ?: Color.Transparent
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = "spotubeHeroTint",
    )
    Box(modifier.fillMaxSize()) {
        if (animatedTint != Color.Transparent) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .background(
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        animatedTint,
                                        animatedTint.copy(alpha = animatedTint.alpha * 0.42f),
                                        Color.Transparent,
                                    ),
                            ),
                        ),
            )
        }
        content()
    }
}

@Composable
internal fun SpotubeCollectionHeroHeader(
    eyebrow: String,
    title: String,
    isCompactWidth: Boolean,
    artworkSize: Dp,
    artwork: @Composable (Modifier, Dp) -> Unit,
    subtitleContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    playlistId: String? = null,
    expandableTitle: Boolean = false,
    onEdit: (() -> Unit)? = null,
    titleModifier: Modifier = Modifier,
    actions: (@Composable () -> Unit)? = null,
) {
    val coverCorner = scaledCornerDp(uiEnhanced(8.dp, 16.dp))
    val coverShape = RoundedCornerShape(coverCorner)
    val heroArtwork: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.size(artworkSize),
            shape = coverShape,
            shadowElevation = 10.dp,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            artwork(Modifier.fillMaxSize(), coverCorner)
        }
    }
    val heroMetadata: @Composable ColumnScope.() -> Unit = {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (expandableTitle) {
                ExpandablePlaylistTitle(
                    title = title,
                    style =
                        MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    playlistId = playlistId,
                    modifier = Modifier.weight(1f, fill = false).then(titleModifier),
                )
            } else {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false).then(titleModifier),
                    style =
                        MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit, shapes = IconButtonDefaults.shapes()) {
                    Icon(
                        MetrolistIcons.Default.Edit,
                        contentDescription = stringResource(Res.string.edit_playlist),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        subtitleContent()
        if (actions != null) {
            Spacer(Modifier.height(16.dp))
            actions()
        }
    }

    if (isCompactWidth) {
        Column(
            modifier = modifier.fillMaxWidth().padding(horizontal = SpotubeHorizontalPadding, vertical = 12.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                heroArtwork()
            }
            Spacer(Modifier.height(16.dp))
            heroMetadata()
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth().padding(horizontal = SpotubeHorizontalPadding, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            heroArtwork()
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
                content = heroMetadata,
            )
        }
    }
}

@Composable
internal fun SpotubeHeaderActionRow(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPlayback) {
            Button(
                onClick = onPlayAll,
                modifier = Modifier.height(42.dp),
                shapes = adaptiveButtonShapes(),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Icon(MetrolistIcons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(playLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(
                onClick = onShuffle,
                modifier = Modifier.height(42.dp),
                shapes = adaptiveButtonShapes(),
                contentPadding = PaddingValues(horizontal = 18.dp),
            ) {
                Icon(MetrolistIcons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(shuffleLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }
        if (onFavorite != null) {
            val favoriteShapes = ToggleButtonDefaults.shapesFor(42.dp).withStaticCorners()
            ToggleButton(
                checked = isFavorite,
                onCheckedChange = { onFavorite() },
                modifier = Modifier.height(42.dp).width(46.dp).tvFocusHighlight(favoriteShapes.shape),
                shapes = favoriteShapes,
                contentPadding = PaddingValues(0.dp),
            ) {
                Icon(
                    if (isFavorite) MetrolistIcons.Filled.Favorite else MetrolistIcons.Default.FavoriteBorder,
                    stringResource(if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                    Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun SpotubeTrackTableHeader(
    showAlbumColumn: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = SpotubeHorizontalPadding)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "#",
                modifier = Modifier.width(40.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.title).uppercase(),
                modifier = Modifier.weight(if (showAlbumColumn) 1.45f else 1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showAlbumColumn) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(Res.string.album).uppercase(),
                    modifier = Modifier.weight(0.95f),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.width(64.dp), contentAlignment = Alignment.CenterEnd) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Watch,
                    contentDescription = stringResource(Res.string.duration),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(48.dp))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    }
}

@Composable
internal fun SpotubeTrackRow(
    song: SongItem,
    index: Int,
    onClick: () -> Unit,
    onShowMenu: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    isSelected: Boolean = false,
    isDownloaded: Boolean = false,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    showThumbnail: Boolean = true,
    showAlbumColumn: Boolean = false,
    showInlineAlbum: Boolean = false,
    clickableMetadata: Boolean = true,
    longClickEnabled: Boolean = true,
    enabled: Boolean = !song.isUnavailable,
) {
    val effectiveSong = SongMetadataState.displayed(song)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val hasArtwork = song.thumbnail != null && showThumbnail
    val colors = animateCurrentSongColors(isCurrent)
    val rowShape = scaledRoundedCornerShape(8.dp)
    val backgroundColor =
        when {
            isCurrent -> colors.container
            isSelected -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
            hovered -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
            else -> Color.Transparent
        }
    val contentColor = if (isCurrent) colors.content else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isCurrent) colors.subtitle else MaterialTheme.colorScheme.onSurfaceVariant
    val linkColor = if (isCurrent) colors.link else MaterialTheme.colorScheme.primary
    val artworkShape = animatedCurrentSongArtworkShape(isCurrent, scaledRoundedCornerShape(6.dp))
    val artworkRotation by rememberCurrentSongArtworkRotation(isCurrent, isPlaying)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .alpha(if (enabled) 1f else 0.38f)
                .clip(rowShape)
                .background(backgroundColor)
                .focusOutline(rowShape)
                .hoverable(interactionSource)
                .currentSongSemantics(isCurrent, isPlaying)
                .combinedClickable(
                    onClick = {
                        if (enabled) {
                            onClick()
                        } else if (song.isUnavailable) {
                            UnavailableSongTaps.tapped()
                        }
                    },
                    onLongClick = if (longClickEnabled) onLongClick ?: onShowMenu else null,
                ).onSecondaryClick(onShowMenu)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (isCurrent) {
                Icon(
                    imageVector = if (isPlaying) MetrolistIcons.Rounded.PlayArrow else MetrolistIcons.Default.Pause,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            } else if (hovered && enabled) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.width(8.dp))

        Row(
            modifier = Modifier.weight(if (showAlbumColumn) 1.45f else 1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasArtwork) {
                Box(
                    modifier =
                        Modifier
                            .squareArtworkSlot(40.dp, if (isCurrent) 1f else song.previewAspectRatio)
                            .graphicsLayer { rotationZ = artworkRotation }
                            .clip(artworkShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = -artworkRotation },
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            url = song.previewThumbnailUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                ListItemTitle(
                    text = effectiveSong.title,
                    isExplicit = effectiveSong.isExplicit,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = if (!effectiveSong.isPodcast && Settings.shared.multilineSongTitles) 2 else 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ItemStatusBadges(effectiveSong, isDownloaded, showExplicit = false)
                    ArtistSubtitle(
                        artists = effectiveSong.artists,
                        onArtistClick = onArtistClick,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f, fill = false),
                        clickable = clickableMetadata,
                        color = subtitleColor,
                        linkColor = linkColor,
                    )
                    if (!showAlbumColumn && showInlineAlbum && effectiveSong.album != null) {
                        Text(text = " • ", style = MaterialTheme.typography.bodySmall, color = subtitleColor)
                        MetadataLink(
                            text = effectiveSong.album.name,
                            id = effectiveSong.album.id,
                            onClick = onAlbumClick,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f, fill = false),
                            enabled = clickableMetadata,
                            color = subtitleColor,
                            linkColor = linkColor,
                        )
                    }
                }
                if (song.isPodcast) EpisodePlayedIndicator(song.id, song.duration)
            }
        }

        if (showAlbumColumn) {
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.weight(0.95f)) {
                effectiveSong.album?.let { albumInfo ->
                    MetadataLink(
                        text = albumInfo.name,
                        id = albumInfo.id,
                        onClick = onAlbumClick,
                        style = MaterialTheme.typography.bodySmall,
                        enabled = clickableMetadata,
                        color = subtitleColor,
                        linkColor = linkColor,
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))
        Text(
            text =
                effectiveSong.duration?.let { seconds ->
                    "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
                } ?: "",
            modifier = Modifier.width(64.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = subtitleColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
        )

        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (trailingContent != null) {
                trailingContent()
            } else {
                IconButton(modifier = Modifier.navigationPopupSource(), onClick = onShowMenu, shapes = IconButtonDefaults.shapes()) {
                    Icon(
                        MetrolistIcons.Default.MoreVert,
                        contentDescription = stringResource(Res.string.more_options),
                        tint = if (isCurrent) contentColor else LocalContentColor.current,
                    )
                }
            }
        }
    }
}
