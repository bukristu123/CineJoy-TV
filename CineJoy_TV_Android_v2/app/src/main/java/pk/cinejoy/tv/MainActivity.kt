package pk.cinejoy.tv

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var root: FrameLayout
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val startUrl = "https://cinejoy.pk/"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()

        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            isFocusable = true
            isFocusableInTouchMode = true

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)
                useWideViewPort = true
                loadWithOverviewMode = true
                javaScriptCanOpenWindowsAutomatically = true
                setSupportMultipleWindows(false)
                userAgentString = "$userAgentString CineJoyTV/2.0"
            }

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView, request: WebResourceRequest
                ): Boolean = false

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    installTvNavigation()
                    view.requestFocus()
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    if (customView != null) {
                        callback.onCustomViewHidden()
                        return
                    }
                    customView = view
                    customViewCallback = callback
                    root.addView(view, FrameLayout.LayoutParams(-1, -1))
                    webView.visibility = View.GONE
                    hideSystemUi()
                }

                override fun onHideCustomView() {
                    customView ?: return
                    root.removeView(customView)
                    customView = null
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                    webView.visibility = View.VISIBLE
                    webView.requestFocus()
                    hideSystemUi()
                }
            }
        }

        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        webView.loadUrl(startUrl)
    }

    private fun installTvNavigation() {
        val js = """
            (function() {
              if (window.__cinejoyTvNavInstalled) return;
              window.__cinejoyTvNavInstalled = true;

              const STYLE_ID = 'cinejoy-tv-focus-style';
              if (!document.getElementById(STYLE_ID)) {
                const s = document.createElement('style');
                s.id = STYLE_ID;
                s.textContent = `
                  :focus { outline: none !important; }
                  .cinejoy-tv-focus {
                    outline: 4px solid rgba(255,255,255,.98) !important;
                    outline-offset: 5px !important;
                    transform: scale(1.035) !important;
                    transition: transform .08s ease, outline .08s ease !important;
                    z-index: 999999 !important;
                  }
                  video:focus, iframe:focus { outline: 4px solid white !important; }
                `;
                document.head.appendChild(s);
              }

              function candidates() {
                return Array.from(document.querySelectorAll(
                  'a,button,[role="button"],input,select,textarea,video,[tabindex]'
                )).filter(el => {
                  const r = el.getBoundingClientRect();
                  const st = getComputedStyle(el);
                  return r.width > 4 && r.height > 4 &&
                         st.display !== 'none' &&
                         st.visibility !== 'hidden' &&
                         el.getAttribute('aria-hidden') !== 'true' &&
                         el.tabIndex !== -1;
                });
              }

              function focusable(el) {
                if (!el) return;
                document.querySelectorAll('.cinejoy-tv-focus')
                  .forEach(x => x.classList.remove('cinejoy-tv-focus'));
                el.classList.add('cinejoy-tv-focus');
                try { el.focus({preventScroll:true}); } catch(e) { el.focus(); }
                el.scrollIntoView({behavior:'smooth', block:'nearest', inline:'nearest'});
              }

              function current() {
                const a = document.activeElement;
                if (a && a !== document.body) return a;
                const x = document.querySelector('.cinejoy-tv-focus');
                return x || null;
              }

              function move(dir) {
                const list = candidates();
                if (!list.length) return false;
                const cur = current();
                if (!cur || !cur.getBoundingClientRect) {
                  focusable(list[0]);
                  return true;
                }

                const cr = cur.getBoundingClientRect();
                const cx = cr.left + cr.width/2, cy = cr.top + cr.height/2;
                let best = null, bestScore = Infinity;

                for (const el of list) {
                  if (el === cur) continue;
                  const r = el.getBoundingClientRect();
                  const x = r.left + r.width/2, y = r.top + r.height/2;
                  const dx = x-cx, dy = y-cy;
                  let primary, secondary;
                  if (dir === 'right') { if (dx <= 2) continue; primary=dx; secondary=Math.abs(dy); }
                  if (dir === 'left')  { if (dx >= -2) continue; primary=-dx; secondary=Math.abs(dy); }
                  if (dir === 'down')  { if (dy <= 2) continue; primary=dy; secondary=Math.abs(dx); }
                  if (dir === 'up')    { if (dy >= -2) continue; primary=-dy; secondary=Math.abs(dx); }

                  const score = primary*primary + secondary*secondary*0.45;
                  if (score < bestScore) { bestScore=score; best=el; }
                }
                if (best) { focusable(best); return true; }
                return false;
              }

              document.addEventListener('keydown', function(e) {
                const k = e.key;
                if (['ArrowLeft','ArrowRight','ArrowUp','ArrowDown'].includes(k)) {
                  e.preventDefault(); e.stopPropagation();
                  move(k === 'ArrowLeft' ? 'left' : k === 'ArrowRight' ? 'right' :
                       k === 'ArrowUp' ? 'up' : 'down');
                } else if (k === 'Enter') {
                  const el = current();
                  if (el && el !== document.body) {
                    e.preventDefault();
                    el.click();
                  }
                }
              }, true);

              window.addEventListener('load', () => {
                setTimeout(() => {
                  const list = candidates();
                  if (list.length && !current()) focusable(list[0]);
                }, 500);
              });
            })();
        """.trimIndent()

        webView.evaluateJavascript("javascript:$js", null)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER -> {
                    // WebView/JS handles TV navigation.
                    if (webView.hasFocus()) return webView.dispatchKeyEvent(event)
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (customView != null) {
            webView.webChromeClient?.onHideCustomView()
            return
        }
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    private fun hideSystemUi() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }
}