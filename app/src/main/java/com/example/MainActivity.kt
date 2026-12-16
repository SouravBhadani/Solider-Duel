package com.example

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.SoldiersDuelTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    MobileAds.initialize(this) {}
    setContent {
      SoldiersDuelTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          bottomBar = { SoldiersBannerAd() },
        ) { innerPadding ->
          Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            GameWebView(modifier = Modifier.fillMaxSize())
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun GameWebView(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val backgroundColor = MaterialTheme.colorScheme.background.toArgb()
  val boardDescription = context.getString(R.string.game_board_description)

  val webView = remember {
    WebView(context).apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      setBackgroundColor(backgroundColor)
      isVerticalScrollBarEnabled = true
      isHorizontalScrollBarEnabled = false
      isScrollbarFadingEnabled = true
      scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
      overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
      isNestedScrollingEnabled = true
      isFocusable = true
      isFocusableInTouchMode = true

      setOnTouchListener { view, event ->
        when (event.actionMasked) {
          MotionEvent.ACTION_DOWN,
          MotionEvent.ACTION_MOVE -> {
            view.parent?.requestDisallowInterceptTouchEvent(true)
          }
          MotionEvent.ACTION_UP,
          MotionEvent.ACTION_CANCEL -> {
            view.parent?.requestDisallowInterceptTouchEvent(false)
          }
        }
        false
      }

      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = true
        useWideViewPort = true
        builtInZoomControls = false
        displayZoomControls = false
        mediaPlaybackRequiresUserGesture = false
        cacheMode = WebSettings.LOAD_DEFAULT
      }

      webViewClient =
        object : WebViewClient() {
          override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
          ): Boolean {
            val url = request?.url?.toString().orEmpty()
            if (url.startsWith("file:///android_asset/")) return false
            if (url.startsWith("https://games.skyr.space/")) {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            return true
          }
        }
      webChromeClient = WebChromeClient()
      loadUrl("file:///android_asset/index.html")
    }
  }

  DisposableEffect(lifecycleOwner, webView) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> webView.onResume()
        Lifecycle.Event.ON_PAUSE -> webView.onPause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      webView.destroy()
    }
  }

  BackHandler {
    if (webView.canGoBack()) {
      webView.goBack()
    } else {
      webView.evaluateJavascript(
        """
        (function() {
          var how = document.getElementById('howS');
          var game = document.getElementById('game');
          if (how && !how.classList.contains('hide')) {
            document.getElementById('howX').click();
            return 'handled';
          }
          if (game && !game.classList.contains('hide')) {
            if (typeof leave === 'function') leave();
            return 'handled';
          }
          return 'exit';
        })();
        """
          .trimIndent()
      ) { result ->
        if (result == "\"exit\"") {
          (context as? Activity)?.finish()
        }
      }
    }
  }

  AndroidView(
    factory = { webView },
    update = { it.setBackgroundColor(backgroundColor) },
    modifier =
      modifier
        .testTag("game_webview")
        .semantics { contentDescription = boardDescription },
  )
}


private const val SOLDIERS_TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
private const val SOLDIERS_BANNER_ID = "ca-app-pub-8111639853717428/8657471099"

@Composable
private fun SoldiersBannerAd() {
  val context = LocalContext.current
  val configuration = LocalConfiguration.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val adWidth = configuration.screenWidthDp

  val adView = remember(context, adWidth) {
    AdView(context).apply {
      setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth))
      adUnitId = if (BuildConfig.DEBUG) SOLDIERS_TEST_BANNER_ID else SOLDIERS_BANNER_ID
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
      loadAd(AdRequest.Builder().build())
    }
  }

  DisposableEffect(lifecycleOwner, adView) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> adView.resume()
        Lifecycle.Event.ON_PAUSE -> adView.pause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      adView.destroy()
    }
  }

  AndroidView(
    factory = { adView },
    modifier = Modifier.fillMaxWidth().wrapContentHeight(),
  )
}
