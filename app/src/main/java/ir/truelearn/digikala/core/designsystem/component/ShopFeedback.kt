package ir.truelearn.digikala.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*

enum class FeedbackKind { Empty, Error, Offline, Configuration }

@Composable
fun ShopLoading(modifier: Modifier = Modifier, showLabel: Boolean = true) {
    val label = stringResource(R.string.ds_loading)
    Column(
        modifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
            if (!showLabel) contentDescription = label
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = ShopDimensions.border * 2)
        if (showLabel) Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ShopSkeleton(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.ds_loading)
    Column(
        modifier.semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        for (fraction in listOf(1f, 0.78f, 0.48f)) {
            Box(Modifier.fillMaxWidth(fraction).height(ShopSpace.md).clip(MaterialTheme.shapes.small).background(LocalShopColors.current.skeleton))
        }
    }
}

@Composable
fun ShopFeedback(
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    kind: FeedbackKind = FeedbackKind.Empty,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = LocalShopColors.current
    Column(
        modifier.fillMaxWidth().padding(ShopSpace.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        Icon(Icons.Default.Info, null, tint = if (kind == FeedbackKind.Error) c.error else c.info)
        Text(title, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        if (body != null) Text(body, textAlign = TextAlign.Center, color = c.muted)
        if (action != null && onAction != null) ShopButton(action, onAction, kind = ShopButtonKind.Outlined)
    }
}

@Composable
fun ShopSnackbar(message: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Snackbar(action = {
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }) { Text(message) }
}

@Composable
fun ShopConfirmation(title: String, message: String, confirm: String, cancel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = { ShopButton(confirm, onConfirm) },
        dismissButton = { ShopButton(cancel, onDismiss, kind = ShopButtonKind.Text) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopBottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = LocalShopColors.current.surface) { content() }
}
