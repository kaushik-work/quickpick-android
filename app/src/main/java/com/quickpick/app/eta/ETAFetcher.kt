package com.quickpick.app.eta

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.quickpick.app.data.ETAResult
import com.quickpick.app.data.Platform
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ETAFetcher @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val activeWebViews = mutableListOf<WebView>()

    @SuppressLint("SetJavaScriptEnabled")
    fun fetch(
        platform: Platform,
        lat: Double,
        lng: Double,
        onResult: (ETAResult) -> Unit,
    ) {
        mainHandler.post {
            val webView = WebView(context)
            activeWebViews.add(webView)

            webView.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                userAgentString = "Mozilla/5.0 (Linux; Android 13; SM-S918B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                blockNetworkImage = true
                loadsImagesAutomatically = false
            }

            webView.addJavascriptInterface(object {
                @JavascriptInterface
                fun reportETA(minutes: Int) {
                    mainHandler.post {
                        if (activeWebViews.contains(webView)) {
                            activeWebViews.remove(webView)
                            webView.destroy()
                            onResult(ETAResult(platform.id, "$minutes min", true))
                        }
                    }
                }

                @JavascriptInterface
                fun reportUnavailable() {
                    mainHandler.post {
                        if (activeWebViews.contains(webView)) {
                            activeWebViews.remove(webView)
                            webView.destroy()
                            onResult(ETAResult(platform.id, null, false))
                        }
                    }
                }
            }, "QuickPick")

            webView.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest,
                ): WebResourceResponse? {
                    val url = request.url.toString()
                    if (url.contains(".png") || url.contains(".jpg") || url.contains(".gif") ||
                        url.contains(".woff") || url.contains(".mp4") || url.contains(".webp") ||
                        url.contains("analytics") || url.contains("tracking") || url.contains("ads")
                    ) {
                        return WebResourceResponse("text/plain", "utf-8", null)
                    }
                    return null
                }

                override fun onPageFinished(view: WebView, url: String) {
                    // 1. Inject fake geolocation so the React app picks up our location
                    val locationScript = buildLocationScript(lat, lng)
                    view.evaluateJavascript(locationScript, null)

                    // 2. Start MutationObserver-based scraping — watches DOM as React renders
                    mainHandler.postDelayed({
                        view.evaluateJavascript(buildObserverScript(platform.id), null)
                    }, 1500)
                }
            }

            // Hard timeout — 25s
            mainHandler.postDelayed({
                if (activeWebViews.contains(webView)) {
                    activeWebViews.remove(webView)
                    webView.destroy()
                    onResult(ETAResult(platform.id, null, false))
                }
            }, 25000)

            webView.loadUrl(platform.url)
        }
    }

    fun destroy() {
        mainHandler.post {
            activeWebViews.forEach { it.destroy() }
            activeWebViews.clear()
        }
    }

    private fun buildLocationScript(lat: Double, lng: Double): String = """
        (function() {
            var pos = {
                coords: {
                    latitude: $lat, longitude: $lng,
                    accuracy: 10, altitude: null, altitudeAccuracy: null,
                    heading: null, speed: null
                },
                timestamp: Date.now()
            };
            navigator.geolocation.getCurrentPosition = function(s, e, o) { s(pos); };
            navigator.geolocation.watchPosition = function(s, e, o) { s(pos); return 1; };
        })();
    """.trimIndent()

    /**
     * Injects a MutationObserver that watches the entire DOM for ETA text as React renders.
     * Platform-specific patterns extracted from the visible text, not CSS class names
     * (class names change on every deploy for Tailwind/CSS-modules apps).
     */
    private fun buildObserverScript(platformId: String): String {
        val extractFn = """
            function extractMinutes(text) {
                if (!text) return -1;
                // Match: "8 min", "8 mins", "8 minutes", "in 8 min", "8-10 min" (take lower)
                var m = text.match(/(\d+)(?:\s*[-–]\s*\d+)?\s*min/i);
                if (m) {
                    var n = parseInt(m[1]);
                    if (n > 0 && n < 120) return n;
                }
                return -1;
            }
            function isUnavailable(text) {
                if (!text) return false;
                var t = text.toLowerCase();
                return t.includes('unserviceable') || t.includes('not available') ||
                       t.includes('unavailable') || t.includes('not serviceable') ||
                       t.includes('store closed') || t.includes('closed') ||
                       t.includes('not delivering') || t.includes('do not deliver');
            }
        """.trimIndent()

        // Each platform has a priority selector list — we check them in order.
        // Fallback is always full body text scan.
        val platformScan = when (platformId) {
            "zepto" -> """
                // Zepto shows ETA in a top banner: "Delivery in X mins" or "X mins"
                var targets = [
                    document.querySelector('[class*="delivery"]'),
                    document.querySelector('[class*="eta"]'),
                    document.querySelector('[class*="time"]'),
                    document.querySelector('header'),
                    document.querySelector('nav'),
                ];
                for (var i = 0; i < targets.length; i++) {
                    if (!targets[i]) continue;
                    var n = extractMinutes(targets[i].innerText || '');
                    if (n > 0) return n;
                }
                return extractMinutes(document.body.innerText || '');
            """.trimIndent()

            "blinkit" -> """
                // Blinkit shows "Delivery in X mins" in the sticky header
                var targets = [
                    document.querySelector('[class*="Header"]'),
                    document.querySelector('[class*="header"]'),
                    document.querySelector('[class*="delivery"]'),
                    document.querySelector('[class*="eta"]'),
                    document.querySelector('header'),
                ];
                for (var i = 0; i < targets.length; i++) {
                    if (!targets[i]) continue;
                    var n = extractMinutes(targets[i].innerText || '');
                    if (n > 0) return n;
                }
                return extractMinutes(document.body.innerText || '');
            """.trimIndent()

            "bigbasket" -> """
                // BigBasket BB Instant shows "Delivers in ⚡ 14 mins" (emoji/newline between text and number)
                var targets = [
                    document.querySelector('[class*="delivery"]'),
                    document.querySelector('[class*="eta"]'),
                    document.querySelector('[class*="promise"]'),
                    document.querySelector('[class*="instant"]'),
                    document.querySelector('header'),
                ];
                for (var i = 0; i < targets.length; i++) {
                    if (!targets[i]) continue;
                    var n = extractMinutes(targets[i].innerText || '');
                    if (n > 0) return n;
                }
                var body = document.body ? (document.body.innerText || '') : '';
                // "Delivers in ⚡ 14 mins" — emoji and newline may sit between "in" and the number
                var m = body.match(/delivers?\s+in[\s\S]{0,20}?(\d+)\s*mins?/i);
                if (m) return parseInt(m[1]);
                return extractMinutes(body);
            """.trimIndent()

            else -> "return -1;"
        }

        return """
            (function() {
                var reported = false;

                $extractFn

                function scanAndReport() {
                    if (reported) return;
                    var body = document.body ? (document.body.innerText || '') : '';
                    if (!body.trim()) return;

                    if (isUnavailable(body)) {
                        reported = true;
                        observer.disconnect();
                        QuickPick.reportUnavailable();
                        return;
                    }

                    var mins = (function() { $platformScan })();
                    if (mins > 0) {
                        reported = true;
                        observer.disconnect();
                        QuickPick.reportETA(mins);
                    }
                }

                // Watch entire DOM for React rendering new content
                var observer = new MutationObserver(function() { scanAndReport(); });
                observer.observe(document.documentElement, {
                    childList: true, subtree: true, characterData: true
                });

                // Also try immediately in case content is already rendered
                scanAndReport();

                // Stop observing after 20s regardless
                setTimeout(function() {
                    if (!reported) {
                        observer.disconnect();
                        QuickPick.reportUnavailable();
                    }
                }, 20000);
            })();
        """.trimIndent()
    }
}
