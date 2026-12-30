package com.amanm.unicon.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amanm.unicon.R
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.IconShape
import com.amanm.unicon.data.model.StarterStyle
import com.amanm.unicon.ui.UniconUiState
import com.amanm.unicon.ui.components.CircleIconButton
import com.amanm.unicon.ui.components.DetailTopBar
import com.amanm.unicon.ui.components.PrimaryActionButton
import com.amanm.unicon.ui.components.PrimaryPillButton
import com.amanm.unicon.ui.theme.LocalUniconColors
import com.amanm.unicon.ui.theme.PackShapes
import com.amanm.unicon.ui.theme.ScallopedShape
import com.amanm.unicon.ui.theme.UniconText
import com.amanm.unicon.ui.theme.uniconStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val WelcomeBg = Color(0xFF1E0A2B)
private val WelcomeHeroPill1 = Color(0xFF37194E)
private val WelcomeHeroBlob = Color(0xFF67249B)
private val WelcomeHeroPill2 = Color(0xFF2C1340)
private val WelcomeHeroStar = Color(0xFFDDA8FF)
private val WelcomeOnStar = Color(0xFF220538)
private val WelcomeOnSurface = Color(0xFFF6EAFF)
private val WelcomeOnSurfaceVariant = Color(0xFFCEB3E0)
private val WelcomeTitleChipBg = Color(0xFF4E2F66)
private val WelcomeKeyCircleBg = Color(0xFF37194E)

private val WelcomeTitleStyle = uniconStyle(
    size = 44f,
    weight = FontWeight.Bold,
    lineHeightPercent = 46f / 44f
)
private val WelcomeActionStyle = uniconStyle(
    size = 17f,
    weight = FontWeight.Bold,
    lineHeightPercent = 1.25f
)
private val WelcomeBodyStyle = UniconText.body16.copy(lineHeight = 23.sp)
private val WelcomeChipTextStyle = uniconStyle(
    size = 12f,
    weight = FontWeight.Medium,
    lineHeightPercent = 1.25f
)

/**
 * Screen 01 — Welcome. Expressive dark hero canvas with scalloped star emblem,
 * floating app tiles and the two-action thumb zone from the OpenPencil design.
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onConnectAiKey: () -> Unit
) {
    val description = stringResource(R.string.welcome_description)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WelcomeBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        WelcomeHero(
            modifier = Modifier
                .fillMaxWidth()
                .weight(476f)
        )
        WelcomeThumbZone(
            description = description,
            onGetStarted = onGetStarted,
            onConnectAiKey = onConnectAiKey,
            modifier = Modifier
                .fillMaxWidth()
                .weight(344f)
        )
    }
}

@Composable
private fun WelcomeHero(
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
    ) {
        val w = maxWidth
        val h = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
            fun sx(v: Float) = v / 412f * size.width
            fun sy(v: Float) = v / 476f * size.height

            // Deep Wave Pill 1
            drawRoundRect(
                color = WelcomeHeroPill1,
                topLeft = Offset(sx(-48f), sy(32f)),
                size = Size(sx(260f), sy(260f)),
                cornerRadius = CornerRadius(sx(130f), sy(130f))
            )
            // Lilac Blob
            drawRoundRect(
                color = WelcomeHeroBlob,
                topLeft = Offset(sx(180f), sy(14f)),
                size = Size(sx(268f), sy(268f)),
                cornerRadius = CornerRadius(sx(134f), sy(134f))
            )
            // Lower Wave Pill
            drawRoundRect(
                color = WelcomeHeroPill2,
                topLeft = Offset(sx(-24f), sy(248f)),
                size = Size(sx(460f), sy(210f)),
                cornerRadius = CornerRadius(sx(105f), sy(105f))
            )

            // Center Scallop Emblem: 10-point star with innerRadius 0.83
            val centerX = sx(116f + 90f)
            val centerY = sy(118f + 90f)
            val outerRx = sx(90f)
            val outerRy = sy(90f)
            val innerRx = outerRx * 0.83f
            val innerRy = outerRy * 0.83f
            val starPath = Path()
            val totalPoints = 20
            for (i in 0 until totalPoints) {
                val angle = -PI / 2.0 + (2.0 * PI * i) / totalPoints
                val isOuter = i % 2 == 0
                val rx = if (isOuter) outerRx else innerRx
                val ry = if (isOuter) outerRy else innerRy
                val x = centerX + (rx * cos(angle)).toFloat()
                val y = centerY + (ry * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(starPath, color = WelcomeHeroStar)
        }

        // auto_awesome inside the scalloped star
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = WelcomeOnStar,
            modifier = Modifier
                .offset(x = w * (168f / 412f), y = h * (170f / 476f))
                .size(w * (76f / 412f))
        )

        // Floating icon tiles
        WelcomeHeroTile(
            icon = Icons.Rounded.Call,
            background = Color(0xFFFFD426),
            tint = Color(0xFF2C2000),
            shape = CircleShape,
            modifier = Modifier
                .offset(x = w * (34f / 412f), y = h * (66f / 476f)),
            size = w * (74f / 412f)
        )
        WelcomeHeroTile(
            icon = Icons.Rounded.PhotoCamera,
            background = Color(0xFFFFE794),
            tint = Color(0xFF2C2000),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .offset(x = w * (306f / 412f), y = h * (76f / 476f)),
            size = w * (72f / 412f)
        )
        WelcomeHeroTile(
            icon = Icons.Rounded.MusicNote,
            background = Color(0xFFC6F4D6),
            tint = Color(0xFF0A361D),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .offset(x = w * (46f / 412f), y = h * (292f / 476f)),
            size = w * (72f / 412f)
        )
        WelcomeHeroTile(
            icon = Icons.Rounded.ChatBubble,
            background = Color(0xFFE6C2FF),
            tint = Color(0xFF210538),
            shape = CircleShape,
            modifier = Modifier
                .offset(x = w * (294f / 412f), y = h * (288f / 476f)),
            size = w * (76f / 412f)
        )

    }
}

@Composable
private fun WelcomeHeroTile(
    icon: ImageVector,
    background: Color,
    tint: Color,
    shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier,
    size: Dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(34.dp)
        )
    }
}

@Composable
private fun WelcomeThumbZone(
    description: String,
    onGetStarted: () -> Unit,
    onConnectAiKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openSource = stringResource(R.string.welcome_open_source)
    val title = stringResource(R.string.welcome_title)
    val openPacks = stringResource(R.string.welcome_open_packs)
    val keyDescription = stringResource(R.string.cd_open_ai_connection)

    Column(
        modifier = modifier.padding(
            start = 24.dp,
            end = 24.dp,
            top = 16.dp,
            bottom = 18.dp
        ),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = WelcomeTitleStyle,
                    color = WelcomeOnSurface
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WelcomeTitleChipBg)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = openSource,
                        style = WelcomeChipTextStyle,
                        color = WelcomeOnSurfaceVariant
                    )
                }
            }
            Text(
                text = description,
                style = WelcomeBodyStyle,
                color = WelcomeOnSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(WelcomeKeyCircleBg)
                    .clickable(onClick = onConnectAiKey)
                    .semantics { contentDescription = keyDescription },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = WelcomeOnSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
            }
            PrimaryPillButton(
                text = openPacks,
                onClick = onGetStarted,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                height = 64.dp,
                containerColor = WelcomeHeroStar,
                contentColor = WelcomeOnStar,
                textStyle = WelcomeActionStyle
            )
        }
    }
}

/**
 * Screen 02 — My Packs. Search bar, clustered pack cards with 28/8 corner
 * progression, preview icon tiles and the primary New Pack extended FAB.
 */
@Composable
fun MyPacksScreen(
    state: UniconUiState,
    onSearchChange: (String) -> Unit,
    onOpenPack: (String) -> Unit,
    onNewPack: () -> Unit,
    onOpenAiKey: () -> Unit,
    onOpenSettings: () -> Unit,
    onImportBackup: () -> Unit
) {
    val query = state.librarySearchQuery.trim()
    val filteredPacks = if (query.isEmpty()) {
        state.packs
    } else {
        state.packs.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.prompt.contains(query, ignoreCase = true)
        }
    }
    val searchPlaceholder = stringResource(R.string.my_packs_search_placeholder)
    val newPack = stringResource(R.string.my_packs_new_pack)
    val importDescription = stringResource(R.string.cd_import_pack_backup)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            MyPacksTopBar(
                onOpenAiKey = onOpenAiKey,
                onOpenSettings = onOpenSettings
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // M3 SearchBar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.librarySearchQuery.isEmpty()) {
                            Text(
                                text = searchPlaceholder,
                                style = UniconText.body15,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = state.librarySearchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = UniconText.body15.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.UploadFile,
                        contentDescription = importDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onImportBackup)
                    )
                }

                if (filteredPacks.isEmpty() && query.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.my_packs_no_results, query),
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = { onSearchChange("") }) {
                            Text(
                                text = stringResource(R.string.my_packs_clear_search),
                                style = UniconText.title16,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(
                            items = filteredPacks,
                            key = { _, pack -> pack.id }
                        ) { index, pack ->
                            PackLibraryCard(
                                pack = pack,
                                index = index,
                                count = filteredPacks.size,
                                onClick = { onOpenPack(pack.id) }
                            )
                        }
                    }
                }
            }
        }

        // ExtendedFAB at 236,796 (144x56) relative to the 412x892 frame.
        Button(
            onClick = onNewPack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 16.dp)
                .height(56.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = newPack,
                style = UniconText.title15
            )
        }
    }
}

@Composable
private fun MyPacksTopBar(
    onOpenAiKey: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val aiDescription = stringResource(R.string.cd_ai_connection)
    val settingsDescription = stringResource(R.string.cd_settings)
    val title = stringResource(R.string.my_packs_title)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = uniconStyle(
                    size = 24f,
                    weight = FontWeight.Bold,
                    lineHeightPercent = 1.25f
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CircleIconButton(
                icon = Icons.Rounded.Key,
                onClick = onOpenAiKey,
                contentDescription = aiDescription,
                size = 40.dp,
                iconSize = 20.dp
            )
            CircleIconButton(
                icon = Icons.Rounded.Settings,
                onClick = onOpenSettings,
                contentDescription = settingsDescription,
                size = 40.dp,
                iconSize = 20.dp
            )
        }
    }
}

@Composable
private fun PackLibraryCard(
    pack: IconPack,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val firstCard = index == 0
    val containerColor = if (firstCard) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (firstCard) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val variantColor = contentColor.copy(alpha = 0.78f)
    val isActive = !pack.activeLauncher.isNullOrBlank()
    val statusText = if (isActive) {
        stringResource(R.string.pack_status_active)
    } else {
        stringResource(R.string.pack_status_open)
    }
    val summary = when {
        isActive -> stringResource(R.string.pack_icons_active_on, pack.activeLauncher.orEmpty())
        pack.starterStyle == StarterStyle.MONOCHROME ->
            stringResource(R.string.pack_icons_monochrome)
        else -> stringResource(R.string.pack_icons_saved_locally)
    }
    val countText = pack.icons.size.toString()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(169.dp)
            .clickable(onClick = onClick),
        shape = PackShapes.forIndex(index, count),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = countText,
                            style = uniconStyle(
                                size = 28f,
                                weight = FontWeight.Bold,
                                lineHeightPercent = 34f / 28f
                            ),
                            color = contentColor
                        )
                        Text(
                            text = summary,
                            style = uniconStyle(
                                size = 13f,
                                weight = FontWeight.Normal,
                                lineHeightPercent = 16f / 13f,
                                display = false
                            ),
                            color = variantColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = pack.name,
                        style = uniconStyle(
                            size = 17f,
                            weight = FontWeight.Bold,
                            lineHeightPercent = 21f / 17f
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isActive) {
                                LocalUniconColors.current.successContainer
                            } else {
                                LocalUniconColors.current.surfaceHigh
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusText,
                        style = uniconStyle(
                            size = 12f,
                            weight = FontWeight.Medium,
                            lineHeightPercent = 1.25f,
                            display = false
                        ),
                        color = if (isActive) {
                            LocalUniconColors.current.success
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (slot in 0 until 4) {
                    PackPreviewTile(
                        pack = pack,
                        slot = slot,
                        icon = pack.icons.getOrNull(slot)
                    )
                }
            }
        }
    }
}

@Composable
private fun PackPreviewTile(
    pack: IconPack,
    slot: Int,
    icon: com.amanm.unicon.data.model.GeneratedIcon?
) {
    val imagePath = icon?.imagePath.orEmpty()
    val bitmap = remember(imagePath, icon?.isMissing) {
        if (!imagePath.isBlank() && icon?.isMissing != true) {
            runCatching { BitmapFactory.decodeFile(imagePath)?.asImageBitmap() }.getOrNull()
        } else {
            null
        }
    }

    if (bitmap != null) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(tileShape(pack.shape)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = icon?.appLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    // Design sample preview glyphs used when a pack has no rendered PNG yet.
    val sampleIcons = when {
        pack.name.equals("Minimal Mono", ignoreCase = true) ||
            pack.starterStyle == StarterStyle.MONOCHROME -> listOf(
                Icons.Rounded.Language,
                Icons.Rounded.Schedule,
                Icons.Rounded.Calculate,
                Icons.Rounded.Settings
            )
        pack.name.equals("Plum Dusk", ignoreCase = true) -> listOf(
            Icons.Rounded.ChatBubble,
            Icons.Rounded.Mail,
            Icons.Rounded.CalendarToday,
            Icons.Rounded.Folder
        )
        pack.name.equals("Aubergine Dusk", ignoreCase = true) -> listOf(
            Icons.Rounded.MusicNote,
            Icons.Rounded.PhotoLibrary,
            Icons.Rounded.Mail,
            Icons.Rounded.Language
        )
        else -> listOf(
            Icons.Rounded.Call,
            Icons.Rounded.PhotoCamera,
            Icons.Rounded.MusicNote,
            Icons.Rounded.Map
        )
    }
    val sampleBgs = when {
        pack.name.equals("Minimal Mono", ignoreCase = true) ||
            pack.starterStyle == StarterStyle.MONOCHROME -> List(4) { Color(0xFFE9D4F5) }
        pack.name.equals("Plum Dusk", ignoreCase = true) -> listOf(
            Color(0xFFE6C2FF),
            Color(0xFFFFD6E7),
            Color(0xFFFFE794),
            Color(0xFFC6F4D6)
        )
        pack.name.equals("Plum Lilac", ignoreCase = true) -> listOf(
            Color(0xFF1E0A2B),
            Color(0xFFFFD426),
            Color(0xFF12452B),
            Color(0xFF263B5C)
        )
        pack.name.equals("Aubergine Dusk", ignoreCase = true) -> listOf(
            Color(0xFF16452E),
            Color(0xFF542344),
            Color(0xFF572830),
            Color(0xFF263B5C)
        )
        else -> listOf(
            Color(0xFFFCF6FF),
            Color(0xFFFFE794),
            Color(0xFFC6F4D6),
            Color(0xFFD7E3FF)
        )
    }
    val sampleTints = when {
        pack.name.equals("Minimal Mono", ignoreCase = true) ||
            pack.starterStyle == StarterStyle.MONOCHROME -> List(4) { Color(0xFF1E0A2B) }
        pack.name.equals("Plum Dusk", ignoreCase = true) -> listOf(
            Color(0xFF210538),
            Color(0xFF310B1F),
            Color(0xFF2C2000),
            Color(0xFF0B3D20)
        )
        pack.name.equals("Plum Lilac", ignoreCase = true) -> listOf(
            Color(0xFFDDA8FF),
            Color(0xFF2C2000),
            Color(0xFF7CE2A6),
            Color(0xFFC4DCFF)
        )
        pack.name.equals("Aubergine Dusk", ignoreCase = true) -> listOf(
            Color(0xFF7CE2A6),
            Color(0xFFFFD6E7),
            Color(0xFFFFDAD6),
            Color(0xFFC4DCFF)
        )
        else -> listOf(
            Color(0xFF210538),
            Color(0xFF2C2000),
            Color(0xFF0B3D20),
            Color(0xFF0A165E)
        )
    }
    val sampleShapes = List(4) { tileShape(pack.shape) }
    val safeSlot = slot.coerceIn(0, 3)

    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(sampleShapes[safeSlot])
            .background(sampleBgs[safeSlot]),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = sampleIcons[safeSlot],
            contentDescription = icon?.appLabel,
            tint = sampleTints[safeSlot],
            modifier = Modifier.size(29.dp)
        )
    }
}

private fun tileShape(shape: IconShape): androidx.compose.ui.graphics.Shape = when (shape) {
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> RoundedCornerShape(18.dp)
    IconShape.CLOVER -> ScallopedShape(lobes = 4, depthFraction = 0.14f)
    IconShape.ROUNDED -> RoundedCornerShape(16.dp)
}

/**
 * Screen 23 — Empty Library / My packs. Detail top bar, expressive icon family
 * study, first-pack headline and restore/create actions.
 */
@Composable
fun EmptyLibraryScreen(
    state: UniconUiState,
    onCreateFirstPack: () -> Unit,
    onImportBackup: () -> Unit,
    onConnectAi: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val topTitle = stringResource(R.string.empty_library_top_title)
    val headline = stringResource(R.string.empty_library_headline)
    val description = stringResource(R.string.empty_library_description)
    val restoreTitle = stringResource(R.string.empty_library_restore_title)
    val restoreSubtitle = stringResource(R.string.empty_library_restore_subtitle)
    val createPack = stringResource(R.string.empty_library_create_pack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailTopBar(
            title = topTitle,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconFamilyStudy(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(214.dp)
                )

                Text(
                    text = headline,
                    style = UniconText.display44,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = UniconText.body20,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Restore from backup grouped row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable(onClick = onImportBackup)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.UploadFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = restoreTitle,
                            style = UniconText.title16,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = restoreSubtitle,
                            style = UniconText.body15,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            PrimaryActionButton(
                text = createPack,
                onClick = onCreateFirstPack,
                icon = Icons.Rounded.Add,
                height = 56.dp
            )
        }
    }
}

@Composable
private fun IconFamilyStudy(
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        val scale = maxWidth.value / 380f

        // Artwork 0 — photo camera, 144x144 at (22,16)
        StudyArtwork(
            icon = Icons.Rounded.PhotoCamera,
            background = MaterialTheme.colorScheme.tertiaryContainer,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = ScallopedShape(lobes = 10, depthFraction = 0.14f),
            iconSize = 68.dp * scale,
            rotation = 9f,
            modifier = Modifier
                .offset(x = 22.dp * scale, y = 16.dp)
                .size(144.dp * scale)
        )
        // Artwork 1 — call, 95x95 at (197,12)
        StudyArtwork(
            icon = Icons.Rounded.Call,
            background = MaterialTheme.colorScheme.primary,
            tint = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            iconSize = 45.dp * scale,
            rotation = -9f,
            modifier = Modifier
                .offset(x = 197.dp * scale, y = 12.dp)
                .size(95.dp * scale)
        )
        // Artwork 2 — chat, 100x100 at (244,98)
        StudyArtwork(
            icon = Icons.Rounded.ChatBubble,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            background = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(25.dp * scale),
            iconSize = 47.dp * scale,
            rotation = 12f,
            modifier = Modifier
                .offset(x = 244.dp * scale, y = 98.dp)
                .size(100.dp * scale)
        )
        // Artwork 3 — local florist, 62x62 at (119,137)
        StudyArtwork(
            icon = Icons.Rounded.LocalFlorist,
            background = MaterialTheme.colorScheme.onPrimary,
            tint = MaterialTheme.colorScheme.primary,
            shape = ScallopedShape(lobes = 8, depthFraction = 0.14f),
            iconSize = 29.dp * scale,
            rotation = -8f,
            modifier = Modifier
                .offset(x = 119.dp * scale, y = 137.dp)
                .size(62.dp * scale)
        )
    }
}

@Composable
private fun StudyArtwork(
    icon: ImageVector,
    background: Color,
    tint: Color,
    shape: androidx.compose.ui.graphics.Shape,
    iconSize: Dp,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
