package ir.truelearn.digikala.feature.category

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import ir.truelearn.digikala.core.session.LocalSession
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import ir.truelearn.digikala.feature.home.SearchBarSection
import ir.truelearn.digikala.feature.category.CategoryViewModel

@Composable
fun CategoryScreen(navController: NavHostController, viewModel: CategoryViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalSession.current.language
    LaunchedEffect(language, viewModel) { viewModel.selectLanguage(language) }
    SwipeRefresh(state = rememberSwipeRefreshState(state.refreshing), onRefresh = viewModel::loadCategories) {
        LazyColumn(Modifier.fillMaxSize().padding(bottom = 60.dp)) {
            item("search") { SearchBarSection() }
            item("categories") { SubCategorySection(navController, state.groups) }
        }
    }
}
