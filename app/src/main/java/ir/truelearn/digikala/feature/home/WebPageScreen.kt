package ir.truelearn.digikala.feature.home

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import ir.truelearn.digikala.R
import ir.truelearn.digikala.ui.components.OurLoading
import java.net.URI

private val storefrontHosts = setOf(
    "digikala.com", "www.digikala.com", "digikalajet.com", "www.digikalajet.com",
    "digistyle.com", "www.digistyle.com", "mydigipay.com", "www.mydigipay.com",
    "pindo.ir", "www.pindo.ir", "truelearn.ir", "www.truelearn.ir", "cafebazaar.ir",
)

internal fun isTrustedStorefrontUrl(url: String): Boolean {
    val uri = runCatching { URI(url) }.getOrNull() ?: return false
    return uri.scheme == "https" && uri.host in storefrontHosts &&
        uri.userInfo == null && (uri.port == -1 || uri.port == 443)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPageScreen(navController: NavController, url: String) {
    if (!isTrustedStorefrontUrl(url)) {
        Text(stringResource(R.string.page_unavailable))
        return
    }

    var isLoading by remember(url) { mutableStateOf(true) }
    key(url) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    // Storefront pages depend on JavaScript. Keep it confined to trusted HTTPS navigation.
                    settings.javaScriptEnabled = URI(url).host !in setOf("truelearn.ir", "www.truelearn.ir")
                    settings.userAgentString = System.getProperty("http.agent")
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                            request.isForMainFrame && !isTrustedStorefrontUrl(request.url.toString())

                        @Suppress("OVERRIDE_DEPRECATION")
                        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean =
                            !isTrustedStorefrontUrl(url)

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            if (!isTrustedStorefrontUrl(url)) {
                                view.stopLoading()
                                isLoading = false
                            } else {
                                isLoading = true
                            }
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            isLoading = false
                        }
                    }
                    loadUrl(url)
                }
            },
            onRelease = { it.destroy() },
            update = {},
        )
    }

    if (isLoading) OurLoading(modifier = Modifier.fillMaxSize())
}
