package dev.sanmer.color.picker.ui.main

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.sanmer.color.picker.Const
import dev.sanmer.color.picker.R
import dev.sanmer.color.picker.ktx.alphaValue
import dev.sanmer.color.picker.ktx.blueValue
import dev.sanmer.color.picker.ktx.greenValue
import dev.sanmer.color.picker.ktx.hexValue
import dev.sanmer.color.picker.ktx.redValue
import dev.sanmer.color.picker.model.ColorValue
import dev.sanmer.color.picker.model.json.ColorJson
import dev.sanmer.color.picker.model.kt.ColorKt
import dev.sanmer.color.picker.model.ui.ColorCompat
import dev.sanmer.color.picker.ui.ktx.bottom
import dev.sanmer.color.picker.ui.ktx.surface
import dev.sanmer.color.picker.ui.main.MainViewModel.BottomSheet
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    when (val bs = viewModel.bottomSheet) {
        BottomSheet.None -> {}
        is BottomSheet.Color -> ColorBottomSheet(
            color = bs.color,
            onClose = { viewModel.bottomSheet = BottomSheet.None }
        )
    }

    Scaffold(
        topBar = {
            TopBar(scrollBehavior = scrollBehavior)
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ButtonsItem(
                colorValue = viewModel.colorValue,
                setColorValue = viewModel::colorValue::set,
                importJson = viewModel::importFromJson,
                exportJson = viewModel::exportToJson,
                exportKotlin = viewModel::exportToKotlin,
            )

            ColorsItem(
                lightColors = viewModel.lightColors.primary,
                darkColors = viewModel.darkColors.primary,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = emptyList(),
                darkColors = viewModel.darkColors.primaryFixed,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = viewModel.lightColors.secondary,
                darkColors = viewModel.darkColors.secondary,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = emptyList(),
                darkColors = viewModel.darkColors.secondaryFixed,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = viewModel.lightColors.tertiary,
                darkColors = viewModel.darkColors.tertiary,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = emptyList(),
                darkColors = viewModel.darkColors.tertiaryFixed,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = viewModel.lightColors.error,
                darkColors = viewModel.darkColors.error,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = viewModel.lightColors.surface,
                darkColors = viewModel.darkColors.surface,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )

            ColorsItem(
                lightColors = viewModel.lightColors.other,
                darkColors = viewModel.darkColors.other,
                onColor = { viewModel.bottomSheet = BottomSheet.Color(it) }
            )
        }
    }
}

@Composable
private fun ButtonsItem(
    colorValue: ColorValue,
    setColorValue: (ColorValue) -> Unit,
    importJson: (Context, Uri) -> Unit,
    exportJson: (Context, Uri) -> Unit,
    exportKotlin: (Context, Uri) -> Unit
) = FlowRow(
    modifier = Modifier
        .fillMaxWidth()
        .surface(
            shape = MaterialTheme.shapes.large,
            backgroundColor = MaterialTheme.colorScheme.surface,
            border = CardDefaults.outlinedCardBorder(false)
        )
        .padding(15.dp),
    horizontalArrangement = Arrangement.spacedBy(15.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
) {
    ColorValueButton(
        colorValue = colorValue,
        setColorValue = setColorValue
    )

    ImportButton(
        importJson = importJson
    )

    ExportButtons(
        exportJson = exportJson,
        exportKotlin = exportKotlin
    )
}

@Composable
private fun ColorValueButton(
    colorValue: ColorValue,
    setColorValue: (ColorValue) -> Unit
) = FlowRow(
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    verticalArrangement = Arrangement.spacedBy(2.dp)
) {
    ColorValue.entries.forEachIndexed { index, value ->
        OutlinedToggleButton(
            checked = colorValue == value,
            onCheckedChange = { setColorValue(value) },
            shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                ColorValue.entries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            },
            modifier = Modifier.semantics { role = Role.RadioButton }
        ) {
            Text(text = value.name)
        }
    }
}

@Composable
private fun ImportButton(
    importJson: (Context, Uri) -> Unit
) {
    val context = LocalContext.current
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> if (uri != null) importJson(context, uri) }
    )

    FilledTonalButton(
        onClick = { importJsonLauncher.launch(ColorJson.MIME_TYPE) },
        shapes = ButtonDefaults.shapes()
    ) {
        Icon(
            painter = painterResource(R.drawable.download_simple),
            contentDescription = null,
            modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize)
        )

        Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))

        Text(text = stringResource(R.string.home_import))
    }
}

@Composable
private fun ExportButtons(
    exportJson: (Context, Uri) -> Unit,
    exportKotlin: (Context, Uri) -> Unit
) {
    val context = LocalContext.current
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ColorJson.MIME_TYPE),
        onResult = { uri -> if (uri != null) exportJson(context, uri) }
    )
    val exportKotlinLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ColorKt.MIME_TYPE),
        onResult = { uri -> if (uri != null) exportKotlin(context, uri) }
    )

    val [expanded, setExpanded] = remember { mutableStateOf(false) }

    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.TonalLeadingButton(
                onClick = { exportJsonLauncher.launch(ColorJson.FILE_NAME) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.upload_simple),
                    contentDescription = null,
                    modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize)
                )

                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))

                Text(text = stringResource(R.string.home_export))
            }
        },
        trailingButton = {
            SplitButtonDefaults.TonalTrailingButton(
                checked = expanded,
                onCheckedChange = setExpanded
            ) {
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f
                )

                Icon(
                    painter = painterResource(R.drawable.caret_right),
                    contentDescription = null,
                    modifier = Modifier
                        .size(SplitButtonDefaults.TrailingIconSize)
                        .graphicsLayer {
                            rotationZ = rotation
                        }
                )
            }
        }
    )

    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        FilledTonalButton(
            onClick = { exportKotlinLauncher.launch(ColorKt.FILE_NAME) },
            shapes = ButtonDefaults.shapes()
        ) {
            Icon(
                painter = painterResource(R.drawable.code),
                contentDescription = null,
                modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize)
            )

            Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))

            Text(text = "Kotlin")
        }
    }
}

@Composable
private fun ColorsItem(
    lightColors: List<ColorCompat>,
    darkColors: List<ColorCompat>,
    onColor: (ColorCompat) -> Unit
) = Row(
    modifier = Modifier
        .clip(MaterialTheme.shapes.large)
        .fillMaxWidth()
) {
    if (lightColors.isNotEmpty()) Column(
        modifier = Modifier.weight(1f)
    ) {
        lightColors.forEach {
            ColorItem(it) {
                onColor(it)
            }
        }
    }

    Column(
        modifier = Modifier.weight(1f)
    ) {
        darkColors.forEach {
            ColorItem(it) {
                onColor(it)
            }
        }
    }
}

@Composable
private fun ColorItem(
    color: ColorCompat,
    onClick: () -> Unit
) = Box(
    modifier = Modifier
        .clickable(onClick = onClick)
        .background(color.containerColor)
        .fillMaxWidth()
        .height(65.dp)
        .padding(15.dp),
    contentAlignment = Alignment.TopStart
) {
    Text(
        text = color.name,
        color = color.contentColor,
        style = MaterialTheme.typography.bodyMedium
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ColorBottomSheet(
    color: ColorCompat,
    onClose: () -> Unit
) = ModalBottomSheet(
    onDismissRequest = onClose,
    sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    ),
    shape = MaterialTheme.shapes.extraLarge.bottom(0.dp),
    dragHandle = null
) {
    Text(
        text = color.name,
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(vertical = 30.dp)
    )

    val colors = ListItemDefaults.colors(
        containerColor = color.containerColor,
        contentColor = color.contentColor
    )

    ValueItem(
        shapes = ListItemDefaults.segmentedShapes(0, 2),
        colors = colors,
        icon = R.drawable.palette,
        value = with(color.containerColor) {
            "(${redValue}, ${greenValue}, ${blueValue}, ${alphaValue})"
        },
        modifier = Modifier.padding(
            start = 15.dp,
            end = 15.dp,
            bottom = ListItemDefaults.SegmentedGap
        )
    )

    ValueItem(
        shapes = ListItemDefaults.segmentedShapes(1, 2),
        colors = colors,
        icon = R.drawable.hash,
        value = color.containerColor.hexValue,
        modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
    )
}

@Composable
private fun ValueItem(
    shapes: ListItemShapes,
    colors: ListItemColors,
    @DrawableRes icon: Int,
    value: String,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    SegmentedListItem(
        onClick = {
            scope.launch {
                clipboard.setClipEntry(
                    ClipData.newPlainText("", value).toClipEntry()
                )
            }
        },
        shapes = shapes,
        modifier = modifier,
        colors = colors,
        leadingContent = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.contentColor
            )
        },
        content = {
            Text(
                text = value,
                fontFamily = FontFamily.Monospace
            )
        }
    )
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior
) = TopAppBar(
    title = { Text(text = stringResource(R.string.app_name)) },
    actions = {
        val context = LocalContext.current
        IconButton(
            onClick = {
                context.startActivity(
                    Intent.parseUri(Const.GITHUB_URL, Intent.URI_INTENT_SCHEME)
                )
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.brand_github),
                contentDescription = null
            )
        }
    },
    scrollBehavior = scrollBehavior
)