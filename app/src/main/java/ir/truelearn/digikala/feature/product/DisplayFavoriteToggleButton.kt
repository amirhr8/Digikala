package ir.truelearn.digikala.feature.product

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.IconToggleButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ir.truelearn.digikala.data.model.prfile.FavItem
import ir.truelearn.digikala.ui.theme.darkText
import ir.truelearn.digikala.feature.favorites.FavoriteListViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DisplayFavoriteToggleButton(
    item: FavItem,
    viewModel: FavoriteListViewModel = hiltViewModel()
) {

    val favorite = remember(item.id, viewModel) { viewModel.isFavoriteItemExist(item.id) }
    val checked by favorite.collectAsStateWithLifecycle(false)
    FavoriteToggle(checked) { selected ->
        if (selected) viewModel.addFavoriteItem(item) else viewModel.removeFavoriteItem(item)
    }
}

@Composable
private fun FavoriteToggle(checkedState: Boolean, onCheckedChange: (Boolean) -> Unit) {
    IconToggleButton(checked = checkedState, onCheckedChange = onCheckedChange) {
        val transition =
            updateTransition(checkedState, label = "icon transition")
        val tint by transition.animateColor(label = "iconColor") { isCheck ->
            if (isCheck) Color.Red else MaterialTheme.colors.darkText
        }
        Icon(
            imageVector = if (checkedState) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(27.dp)
        )
    }
}