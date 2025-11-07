package web.template

import android.content.Context
import android.webkit.MimeTypeMap
import fi.iki.elonen.NanoHTTPD
import java.io.IOException

class LocalAssetServer(private val context: Context) : NanoHTTPD(0) {
    override fun serve(session: IHTTPSession): Response {
        var assetPath = session.uri.substring(1)
        if (assetPath.isEmpty()) assetPath = "index.html"

        return try {
            val mimeType =
                if (assetPath.endsWith("js", true)) "text/javascript"
                else {
                    val ext = MimeTypeMap.getFileExtensionFromUrl(assetPath)
                    MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "text/plain"
                }
            newChunkedResponse(Response.Status.OK, mimeType, context.assets.open(assetPath))
        } catch (_: IOException) {
            newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "File not found")
        }
    }
}
