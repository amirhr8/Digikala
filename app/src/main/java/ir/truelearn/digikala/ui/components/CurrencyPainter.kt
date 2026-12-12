package ir.truelearn.digikala.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import ir.truelearn.digikala.R
import ir.truelearn.digikala.core.session.LocalSession
import ir.truelearn.digikala.util.Constants

@Composable
internal fun localizedCurrencyPainter(): Painter =
    painterResource(if (LocalSession.current.language == Constants.ENGLISH_LANG) R.drawable.dollar else R.drawable.toman)
