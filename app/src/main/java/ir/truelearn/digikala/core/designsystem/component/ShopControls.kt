package ir.truelearn.digikala.core.designsystem.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.designsystem.theme.*

enum class ShopButtonKind { Primary, Secondary, Outlined, Text }

@Composable
fun ShopButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ShopButtonKind = ShopButtonKind.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val c = LocalShopColors.current
    val active = enabled && !loading
    val loadingLabel = stringResource(R.string.ds_loading)
    val size = modifier.heightIn(min = ShopDimensions.touch).then(
        if (loading) Modifier.semantics {
            stateDescription = loadingLabel
            liveRegion = LiveRegionMode.Polite
        } else Modifier,
    )
    val content: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = c.action, strokeWidth = ShopDimensions.border * 2)
            Spacer(Modifier.width(ShopSpace.xs))
        }
        Text(label)
    }
    val shape = MaterialTheme.shapes.small
    when (kind) {
        ShopButtonKind.Primary -> Button(
            onClick, size, active, shape,
            colors = ButtonDefaults.buttonColors(disabledContainerColor = c.disabledSurface, disabledContentColor = c.disabled),
            content = content,
        )
        ShopButtonKind.Secondary -> FilledTonalButton(onClick, size, active, shape, content = content)
        ShopButtonKind.Outlined -> OutlinedButton(onClick, size, active, shape, content = content)
        ShopButtonKind.Text -> TextButton(onClick, size, active, shape, content = content)
    }
}

@Composable
fun ShopIconButton(icon: ImageVector, label: String, onClick: () -> Unit, enabled: Boolean = true) {
    IconButton(onClick, Modifier.sizeIn(minWidth = ShopDimensions.touch, minHeight = ShopDimensions.touch), enabled) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(ShopDimensions.icon))
    }
}

@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimum: Int = 1,
    maximum: Int = Int.MAX_VALUE,
    displayQuantity: String = quantity.toString(),
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        ShopIconButton(Icons.Default.Remove, stringResource(R.string.ds_decrease), {
            if (quantity > minimum) onQuantityChange(quantity - 1)
        }, enabled = quantity > minimum)
        Text(displayQuantity, style = MaterialTheme.typography.labelLarge)
        ShopIconButton(Icons.Default.Add, stringResource(R.string.ds_increase), {
            if (quantity < maximum) onQuantityChange(quantity + 1)
        }, enabled = quantity < maximum)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSelectionChip(label: String, selected: Boolean, onSelect: () -> Unit, enabled: Boolean = true) {
    FilterChip(
        selected, onSelect, { Text(label) }, modifier = Modifier.heightIn(min = ShopDimensions.touch), enabled = enabled,
        shape = MaterialTheme.shapes.small,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopFilterChip(label: String, selected: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) =
    ShopSelectionChip(label, selected, { onChange(!selected) }, enabled)

enum class ShopSelectionKind { Radio, Checkbox, Switch }

@Composable
fun ShopSelection(label: String, selected: Boolean, onChange: (Boolean) -> Unit, kind: ShopSelectionKind, enabled: Boolean = true) {
    val interaction = when (kind) {
        ShopSelectionKind.Radio -> Modifier.selectable(selected, enabled, Role.RadioButton) { onChange(true) }
        ShopSelectionKind.Checkbox -> Modifier.toggleable(selected, enabled, Role.Checkbox, onValueChange = onChange)
        ShopSelectionKind.Switch -> Modifier.toggleable(selected, enabled, Role.Switch, onValueChange = onChange)
    }
    Row(
        modifier = interaction.heightIn(min = ShopDimensions.touch).padding(horizontal = ShopSpace.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ShopSpace.xs),
    ) {
        when (kind) {
            ShopSelectionKind.Radio -> RadioButton(selected, onClick = null, enabled = enabled)
            ShopSelectionKind.Checkbox -> Checkbox(selected, onCheckedChange = null, enabled = enabled)
            ShopSelectionKind.Switch -> Switch(selected, onCheckedChange = null, enabled = enabled)
        }
        Text(label, color = if (enabled) LocalShopColors.current.ink else LocalShopColors.current.disabled)
    }
}

enum class ShopFieldKind { Text, Password, Phone, Address, Identifier }

@Composable
fun ShopField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    kind: ShopFieldKind = ShopFieldKind.Text,
    enabled: Boolean = true,
    error: String? = null,
    readOnly: Boolean = false,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    passwordVisible: Boolean = false,
    onPasswordVisibilityChange: (() -> Unit)? = null,
) {
    val keyboard = when (kind) {
        ShopFieldKind.Password -> KeyboardType.Password
        ShopFieldKind.Phone -> KeyboardType.Phone
        ShopFieldKind.Identifier -> KeyboardType.Email
        else -> KeyboardType.Text
    }
    val password = kind == ShopFieldKind.Password
    val credential = password || kind == ShopFieldKind.Identifier
    OutlinedTextField(
        value = value, onValueChange = onValueChange, modifier = modifier,
        enabled = enabled, readOnly = readOnly, label = { Text(label) }, singleLine = kind != ShopFieldKind.Address,
        minLines = if (kind == ShopFieldKind.Address) 2 else 1,
        textStyle = LocalTextStyle.current.let { if (credential) it.copy(textDirection = TextDirection.Ltr) else it },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboard, imeAction = imeAction, autoCorrectEnabled = if (credential) false else null,
        ),
        keyboardActions = keyboardActions,
        visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (password && onPasswordVisibilityChange != null) {
            {
                ShopIconButton(
                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    stringResource(if (passwordVisible) R.string.auth_hide_password else R.string.auth_show_password),
                    onPasswordVisibilityChange, enabled = enabled,
                )
            }
        } else null,
        isError = error != null,
        supportingText = error?.let { message ->
            { Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        },
        shape = MaterialTheme.shapes.small,
    )
}
