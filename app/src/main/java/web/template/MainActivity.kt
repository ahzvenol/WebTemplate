package web.template

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import fi.iki.elonen.NanoHTTPD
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

        geckoView.setSession(geckoSession)
        setContentView(geckoView)

        geckoSession.loadUri("http://localhost:$serverPort")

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
