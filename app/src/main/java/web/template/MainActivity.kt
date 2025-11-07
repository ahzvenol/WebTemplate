package web.template

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import fi.iki.elonen.NanoHTTPD
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : AppCompatActivity() {

    private lateinit var geckoView: GeckoView
    private lateinit var geckoSession: GeckoSession
    private lateinit var geckoRuntime: GeckoRuntime
    private lateinit var assetServer: LocalAssetServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        assetServer = LocalAssetServer(this)
        assetServer.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        val serverPort = assetServer.listeningPort

        val runtimeSettings = GeckoRuntimeSettings.Builder()
        if (0 != (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE)) {
            runtimeSettings.aboutConfigEnabled(true)
            runtimeSettings.remoteDebuggingEnabled(true)
            runtimeSettings.consoleOutput(true)
        }

        geckoView = GeckoView(this)
        geckoRuntime = GeckoRuntime.create(this, runtimeSettings.build())
        geckoSession = GeckoSession()
        geckoSession.open(geckoRuntime)

        geckoSession.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onCloseRequest(session: GeckoSession) {
                finish()
            }
        }

        geckoSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny> {
                val uri = request.uri.toUri()
                if (uri.host != "localhost") {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                return GeckoResult.fromValue(AllowOrDeny.ALLOW)
            }
        }

        geckoView.setSession(geckoSession)
        setContentView(geckoView)

        geckoSession.loadUri("http://localhost:$serverPort")

    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) return true
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        geckoSession.setActive(false)
    }

    override fun onResume() {
        super.onResume()
        geckoSession.setActive(true)
    }

    override fun onDestroy() {
        super.onDestroy()
        geckoSession.close()
        geckoRuntime.shutdown()
        assetServer.stop()
    }

}
