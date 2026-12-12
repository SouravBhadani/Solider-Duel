package com.example

import android.annotation.SuppressLint
import android.app.Activity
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
    setContent {
      SoldiersDuelTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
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
            return !url.startsWith("file:///android_asset/")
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
