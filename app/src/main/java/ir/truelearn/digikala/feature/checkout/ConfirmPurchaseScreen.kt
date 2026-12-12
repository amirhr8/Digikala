package ir.truelearn.digikala.feature.checkout

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.data.model.purchase.PaymentStage
import ir.truelearn.digikala.navigation.Screen
import ir.truelearn.digikala.ui.theme.digikalaRed
import ir.truelearn.digikala.ui.theme.roundedShape
import ir.truelearn.digikala.ui.theme.spacing
import ir.truelearn.digikala.util.Constants.ZARINPAL_PAYMENT_URL
import ir.truelearn.digikala.util.DigitHelper
import ir.truelearn.digikala.feature.checkout.PurchaseViewModel

@Composable
fun ConfirmPurchaseScreen(
    navController: NavController,
    orderId: String,
    orderPrice: String,
    purchaseViewModel: PurchaseViewModel,
    cartFingerprint: String,
    expectedAccount: String,
) {
    val context = LocalContext.current
    val payment by purchaseViewModel.payment.collectAsStateWithLifecycle()
    val browserAuthority by purchaseViewModel.browserAuthority.collectAsStateWithLifecycle()
    val stage = payment?.takeIf { it.orderId == orderId }?.stage
    val orderState = stringResource(when (stage) {
        PaymentStage.CONFIRMED -> R.string.purchase_is_ok
        PaymentStage.CANCELLED -> R.string.payment_cancelled
        PaymentStage.FAILED -> R.string.payment_unavailable
        PaymentStage.REVIEW_REQUIRED -> R.string.payment_review_required
        else -> R.string.waiting_for_purchase
    })

    LaunchedEffect(orderId, orderPrice) {
        purchaseViewModel.startPurchase(orderId, orderPrice.toLongOrNull() ?: -1, cartFingerprint, expectedAccount)
    }
    LaunchedEffect(browserAuthority, orderId) {
        val authority = browserAuthority ?: return@LaunchedEffect
        if (purchaseViewModel.payment.value?.orderId != orderId) return@LaunchedEffect
        purchaseViewModel.browserOpened()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ZARINPAL_PAYMENT_URL + authority))
                .addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            purchaseViewModel.abandon(orderId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                MaterialTheme.spacing.medium,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.final_price),
                style = MaterialTheme.typography.h5
            )

            Text(
                text = DigitHelper.digitByLocateAndSeparator(orderPrice),
                style = MaterialTheme.typography.h5
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.order_status),
                style = MaterialTheme.typography.h5
            )

            Text(
                text = orderState,
                style = MaterialTheme.typography.h5
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.order_code),
                style = MaterialTheme.typography.h5
            )

            Text(
                text = orderId,
                style = MaterialTheme.typography.h5
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        Button(
            onClick = {
                purchaseViewModel.abandon(orderId)
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) {
                        inclusive = true
                    }
                }
            },
            border = BorderStroke(width = 1.dp, color = MaterialTheme.colors.digikalaRed),
            shape = MaterialTheme.roundedShape.small,
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.White)
        ) {
            Text(
                modifier = Modifier
                    .padding(
                        MaterialTheme.spacing.small,
                    ),
                text = stringResource(id = R.string.return_to_home_page),
                color = MaterialTheme.colors.digikalaRed,
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold,
            )
        }

    }


}