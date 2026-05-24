package com.afquintana.splitview.presentation.split

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.afquintana.splitview.R
import com.afquintana.splitview.domain.model.LaunchableApp
import com.afquintana.splitview.presentation.components.BaseScreen
import com.afquintana.splitview.presentation.components.ErrorState
import com.afquintana.splitview.presentation.components.LoadingState
import com.afquintana.splitview.presentation.components.PrimaryActionButton
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SplitViewRoute(
    viewModel: SplitViewViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SplitViewScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SplitViewScreen(
    uiState: SplitViewUiState,
    onEvent: (SplitViewEvent) -> Unit,
) {
    var pickerPane by remember { mutableStateOf<SplitPane?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.launchMessage
    val messageText = message?.let { stringResource(it.resId) }

    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(message = messageText)
            onEvent(SplitViewEvent.ClearMessage)
        }
    }

    BaseScreen {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Header()
                when {
                    uiState.isLoading -> LoadingState(modifier = Modifier.weight(1f))
                    uiState.error != null -> ErrorState(
                        message = stringResource(uiState.error.resId),
                        onRetry = { onEvent(SplitViewEvent.RefreshApps) },
                        modifier = Modifier.weight(1f),
                    )
                    else -> {
                        SplitWorkspace(
                            state = uiState,
                            onSelectPane = { pickerPane = it },
                            onRatioChange = { onEvent(SplitViewEvent.UpdateSplitRatio(it)) },
                            modifier = Modifier.weight(1f),
                        )
                        PrimaryActionButton(
                            text = stringResource(R.string.launch_split_view),
                            onClick = { onEvent(SplitViewEvent.LaunchSplitView) },
                            enabled = uiState.canLaunch,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    val activePane = pickerPane
    if (activePane != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerPane = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            AppPickerSheet(
                pane = activePane,
                apps = uiState.apps,
                onSelect = { app ->
                    onEvent(SplitViewEvent.SelectApp(activePane, app))
                    pickerPane = null
                },
                onClose = { pickerPane = null },
            )
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SplitWorkspace(
    state: SplitViewUiState,
    onSelectPane: (SplitPane) -> Unit,
    onRatioChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 700.dp
        var containerSize by remember { mutableStateOf(IntSize.Zero) }
        val ratioPercent = (state.splitRatio * 100).roundToInt()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.split_ratio, ratioPercent),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .onSizeChanged { containerSize = it },
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    AppPane(
                        title = stringResource(R.string.primary_pane),
                        app = state.selectedPrimaryApp,
                        actionText = stringResource(R.string.select_first_app),
                        pane = SplitPane.Primary,
                        onClick = onSelectPane,
                        modifier = Modifier.weight(state.splitRatio),
                    )
                    DraggableDivider(
                        isWide = true,
                        onDragRatio = { delta ->
                            val width = max(containerSize.width, 1)
                            onRatioChange(state.splitRatio + delta / width)
                        },
                    )
                    AppPane(
                        title = stringResource(R.string.secondary_pane),
                        app = state.selectedSecondaryApp,
                        actionText = stringResource(R.string.select_second_app),
                        pane = SplitPane.Secondary,
                        onClick = onSelectPane,
                        modifier = Modifier.weight(1f - state.splitRatio),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .onSizeChanged { containerSize = it },
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    AppPane(
                        title = stringResource(R.string.primary_pane),
                        app = state.selectedPrimaryApp,
                        actionText = stringResource(R.string.select_first_app),
                        pane = SplitPane.Primary,
                        onClick = onSelectPane,
                        modifier = Modifier.weight(state.splitRatio),
                    )
                    DraggableDivider(
                        isWide = false,
                        onDragRatio = { delta ->
                            val height = max(containerSize.height, 1)
                            onRatioChange(state.splitRatio + delta / height)
                        },
                    )
                    AppPane(
                        title = stringResource(R.string.secondary_pane),
                        app = state.selectedSecondaryApp,
                        actionText = stringResource(R.string.select_second_app),
                        pane = SplitPane.Secondary,
                        onClick = onSelectPane,
                        modifier = Modifier.weight(1f - state.splitRatio),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppPane(
    title: String,
    app: LaunchableApp?,
    actionText: String,
    pane: SplitPane,
    onClick: (SplitPane) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp)
            .clickable(
                role = Role.Button,
                onClick = { onClick(pane) },
            ),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = app?.label ?: stringResource(R.string.no_app_selected),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app?.packageName ?: stringResource(R.string.tap_to_choose),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(onClick = { onClick(pane) }) {
                Text(text = actionText)
            }
        }
    }
}

@Composable
private fun DraggableDivider(
    isWide: Boolean,
    onDragRatio: (Float) -> Unit,
) {
    val description = stringResource(R.string.move_divider)
    Box(
        modifier = Modifier
            .then(
                if (isWide) Modifier
                    .fillMaxHeight()
                    .width(24.dp)
                else Modifier
                    .fillMaxWidth()
                    .height(24.dp),
            )
            .semantics { contentDescription = description }
            .pointerInput(isWide) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragRatio(if (isWide) dragAmount.x else dragAmount.y)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (isWide) {
            VerticalDivider(
                modifier = Modifier.width(4.dp),
                thickness = 4.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            HorizontalDivider(
                modifier = Modifier.height(4.dp),
                thickness = 4.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun AppPickerSheet(
    pane: SplitPane,
    apps: List<LaunchableApp>,
    onSelect: (LaunchableApp) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val filteredApps = remember(apps, query) {
        if (query.isBlank()) {
            apps
        } else {
            apps.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }
    val title = when (pane) {
        SplitPane.Primary -> stringResource(R.string.choose_primary_app)
        SplitPane.Secondary -> stringResource(R.string.choose_secondary_app)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(onClick = onClose) {
                Text(text = stringResource(R.string.close))
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.search_apps)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        )
        if (filteredApps.isEmpty()) {
            Text(
                text = stringResource(R.string.no_matching_apps),
                modifier = Modifier.padding(vertical = 24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = filteredApps,
                    key = { it.packageName },
                ) { app ->
                    AppPickerItem(
                        app = app,
                        onClick = { onSelect(app) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppPickerItem(
    app: LaunchableApp,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppInitial(label = app.label)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AppInitial(label: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.firstOrNull()?.uppercase() ?: stringResource(R.string.app_initial_fallback),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
