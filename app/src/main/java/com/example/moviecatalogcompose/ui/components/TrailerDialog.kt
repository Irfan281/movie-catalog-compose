package com.example.moviecatalogcompose.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.moviecatalogcompose.domain.model.Video

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
fun TrailerDialog(
    video: Video,
    onDismiss: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var webView: WebView? by remember { mutableStateOf(null) }
    val context = LocalContext.current
    
    // Handle back button to dismiss dialog
    BackHandler {
        webView?.loadUrl("about:blank")
        webView?.destroy()
        onDismiss()
    }
    
    // Cleanup when dialog is disposed
    DisposableEffect(Unit) {
        onDispose {
            webView?.loadUrl("about:blank")
            webView?.stopLoading()
            webView?.destroy()
        }
    }
    
    // Open YouTube app/website directly
    fun openYouTubeDirectly() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.youtubeUrl)).apply {
            setPackage("com.google.android.youtube")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(video.youtubeUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(browserIntent)
        }
    }
    
    Dialog(
        onDismissRequest = {
            webView?.loadUrl("about:blank")
            webView?.destroy()
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            decorFitsSystemWindows = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black
            )
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = video.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.CenterStart),
                        maxLines = 1
                    )
                    
                    IconButton(
                        onClick = {
                            webView?.loadUrl("about:blank")
                            webView?.destroy()
                            onDismiss()
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
                
                // Content area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    if (hasError) {
                        ErrorFallback(
                            onOpenYouTube = { 
                                openYouTubeDirectly()
                                onDismiss()
                            }
                        )
                    } else {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        mediaPlaybackRequiresUserGesture = false
                                        cacheMode = WebSettings.LOAD_NO_CACHE
                                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        
                                        // Standard Android WebView user agent
                                        userAgentString = WebSettings.getDefaultUserAgent(ctx)
                                        
                                        allowFileAccess = true
                                        allowContentAccess = true
                                        javaScriptCanOpenWindowsAutomatically = true
                                    }
                                    
                                    // Add JS interface for error detection
                                    addJavascriptInterface(object {
                                        @JavascriptInterface
                                        fun onPlayerError(errorCode: String) {
                                            // 150, 151, 152 are embedding/age restriction errors
                                            if (errorCode in listOf("150", "151", "152")) {
                                                post {
                                                    hasError = true
                                                    isLoading = false
                                                }
                                            }
                                        }
                                        
                                        @JavascriptInterface
                                        fun onPlayerReady() {
                                            post { isLoading = false }
                                        }
                                    }, "AndroidInterface")
                                    
                                    webChromeClient = WebChromeClient()
                                    
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val url = request?.url?.toString() ?: return false
                                            
                                            // Open YouTube links externally
                                            if (url.contains("youtube.com") || url.contains("youtu.be")) {
                                                openYouTubeDirectly()
                                                return true
                                            }
                                            return false
                                        }
                                        
                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            // Inject JS to detect player errors
                                            view?.evaluateJavascript(
                                                """
                                                var checkPlayer = setInterval(function() {
                                                    if (window.player && window.player.getPlayerState) {
                                                        clearInterval(checkPlayer);
                                                        AndroidInterface.onPlayerReady();
                                                    }
                                                }, 500);
                                                
                                                // Timeout fallback
                                                setTimeout(function() {
                                                    clearInterval(checkPlayer);
                                                }, 10000);
                                                """, null
                                            )
                                        }
                                        
                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            super.onReceivedError(view, request, error)
                                            if (request?.isForMainFrame == true) {
                                                hasError = true
                                                isLoading = false
                                            }
                                        }
                                    }
                                    
                                    // Load with YouTube IFrame API for better error handling
                                    val htmlContent = createYouTubeIframeApiHtml(video.key)
                                    loadDataWithBaseURL(
                                        "https://www.youtube.com",
                                        htmlContent,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    
                                    webView = this
                                }
                            },
                            update = { /* No update needed */ }
                        )
                        
                        // Loading indicator
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                
                // Always show Open in YouTube button for reliability
                Button(
                    onClick = { 
                        openYouTubeDirectly()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(text = "Open in YouTube App")
                }
            }
        }
    }
}

@Composable
private fun ErrorFallback(
    onOpenYouTube: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Red
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Video unavailable for playback",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "This trailer has embedding restrictions",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onOpenYouTube,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
            Text(text = "Watch on YouTube")
        }
    }
}

private fun createYouTubeIframeApiHtml(videoKey: String): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <style>
                * { margin: 0; padding: 0; box-sizing: border-box; }
                html, body { 
                    width: 100%; 
                    height: 100%; 
                    background-color: #000; 
                    overflow: hidden;
                }
                #player {
                    width: 100%;
                    height: 100%;
                }
                #error-message {
                    display: none;
                    color: white;
                    text-align: center;
                    padding: 20px;
                    font-family: Arial, sans-serif;
                }
            </style>
        </head>
        <body>
            <div id="player"></div>
            <div id="error-message">Video unavailable</div>
            
            <script>
                var tag = document.createElement('script');
                tag.src = "https://www.youtube.com/iframe_api";
                var firstScriptTag = document.getElementsByTagName('script')[0];
                firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
                
                var player;
                function onYouTubeIframeAPIReady() {
                    player = new YT.Player('player', {
                        videoId: '$videoKey',
                        playerVars: {
                            'autoplay': 1,
                            'rel': 0,
                            'modestbranding': 1,
                            'playsinline': 1,
                            'iv_load_policy': 3,
                            'fs': 1,
                            'enablejsapi': 1,
                            'origin': 'https://www.youtube.com'
                        },
                        events: {
                            'onReady': onPlayerReady,
                            'onError': onPlayerError,
                            'onStateChange': onPlayerStateChange
                        }
                    });
                }
                
                function onPlayerReady(event) {
                    if (window.AndroidInterface) {
                        AndroidInterface.onPlayerReady();
                    }
                }
                
                function onPlayerError(event) {
                    console.log('YouTube Player Error: ' + event.data);
                    if (window.AndroidInterface) {
                        AndroidInterface.onPlayerError(event.data.toString());
                    }
                    document.getElementById('player').style.display = 'none';
                    document.getElementById('error-message').style.display = 'block';
                }
                
                function onPlayerStateChange(event) {
                    // Player state change handler
                }
            </script>
        </body>
        </html>
    """.trimIndent()
}
