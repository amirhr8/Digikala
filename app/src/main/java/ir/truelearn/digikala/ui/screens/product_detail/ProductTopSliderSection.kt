package ir.truelearn.digikala.ui.screens.product_detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import com.google.accompanist.pager.rememberPagerState
import ir.truelearn.digikala.data.model.product_detail.SliderImage
import ir.truelearn.digikala.ui.components.productImagePainter
import ir.truelearn.digikala.ui.theme.LocalShape
import ir.truelearn.digikala.ui.theme.LocalSpacing
import kotlinx.coroutines.delay

@OptIn(ExperimentalPagerApi::class)
@Composable
fun ProductTopSliderSection(
    sliderList: List<SliderImage>
) {


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            val images = sliderList.mapNotNull { it?.image?.takeIf(String::isNotBlank) }
            if (images.isEmpty()) {
                Image(
                    painter = productImagePainter(null),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                )
                return@Column
            }
            val pagerState = rememberPagerState()
            Box() {

                HorizontalPager(
                    count = images.size,
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                ) { index ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Image(
                            painter = productImagePainter(images.getOrNull(index)), contentDescription = "", modifier = Modifier
                                .padding(LocalSpacing.current.small)
                                .clip(LocalShape.current.medium)
                                .fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )

                    }
                }

                HorizontalPagerIndicator(
                    pagerState = pagerState,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(LocalSpacing.current.semiLarge),
                    activeColor = Color.Black,
                    inactiveColor = Color.LightGray,
                    indicatorWidth = LocalSpacing.current.small,
                    indicatorHeight = LocalSpacing.current.small,
                    indicatorShape = CircleShape
                )
            }


            LaunchedEffect(pagerState.currentPage, images.size) {
                delay(6000)
                var newPosition = pagerState.currentPage + 1
                if (newPosition >= images.size) newPosition = 0
                pagerState.scrollToPage(newPosition)
            }


        }
    }

}