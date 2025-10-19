package com.fastpdfviewer // Updated package name to match the error path

import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.setPadding
import java.io.File
import java.util.concurrent.Executors

// The FastPdfViewerView is a custom Android View designed to mimic the behavior
// of the iOS FastPdfViewerViewUI, handling PDF display and remote loading.
// In a real Android app, a dedicated PDF library (like AndroidPdfViewer or PdfRenderer)
// would replace the WebView for better performance and page control.
class FastPdfViewerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    // A WebView is used here as a simple component to display the PDF URI,
    // although a real-world implementation would use a native PDF renderer.
    private var pdfWebView: WebView? = null
    private var pageLabel: TextView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    init {
        // Equivalent to iOS UIView backgroundColor
        setBackgroundColor(Color.LTGRAY)
        // Set layout parameters for the FrameLayout itself
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    /**
     * Sets the PDF URI (local file path or remote URL) and loads the document.
     * Renamed from loadPdf to setUri to match React Native View Manager expectations.
     * @param uri The file path or HTTP/HTTPS URL of the PDF.
     */
    fun setUri(uri: String?) {
        uri ?: return

        // 1. Remove old views (equivalent to removeFromSuperview)
        pdfWebView?.let { removeView(it) }
        pageLabel?.let { removeView(it) }

        // 2. Create and configure WebView (equivalent to PDFView)
        val webView = WebView(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                builtInZoomControls = true
                displayZoomControls = false
            }
            // Set a client to handle page loading events
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    // Simplified page update: In a real PDF library, this would show actual page count
                    updatePageLabel("Loaded")
                }

                override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                    super.onReceivedError(view, errorCode, description, failingUrl)
                    showErrorLabel("Failed to load PDF: $description")
                }
            }
        }
        this.pdfWebView = webView
        addView(webView)

        // 3. Add page label
        setupPageLabel()

        if (uri.startsWith("http", true)) {
            // Remote PDF
            loadRemotePdf(urlString = uri)
        } else {
            // Local PDF: Use Google Docs Viewer to display local file content (requires external viewer access)
            // A much better solution is using a dedicated PDF library.
            val file = File(uri)
            if (file.exists()) {
                webView.loadUrl("file://${file.absolutePath}")
                updatePageLabel("Local File: ${file.name}")
            } else {
                showErrorLabel("Local file not found at path: $uri")
            }
        }
    }

    /**
     * Handles remote PDF loading by utilizing the Google Docs viewer URL scheme.
     * For a more robust solution, the PDF would be downloaded and displayed via PdfRenderer.
     */
    private fun loadRemotePdf(urlString: String) {
        // Using Google Docs Viewer for remote URLs as a simple display mechanism in WebView.
        val docsViewerUrl = "https://docs.google.com/gview?embedded=true&url=$urlString"
        pdfWebView?.loadUrl(docsViewerUrl)
    }

    private fun showErrorLabel(text: String) {
        // Remove existing views first
        pdfWebView?.let { removeView(it) }
        pageLabel?.let { removeView(it) }

        val label = TextView(context).apply {
            this.text = text
            setTextColor(Color.RED)
            textSize = 16f
            gravity = Gravity.CENTER
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        }
        addView(label)
    }

    // MARK: - Page Label Setup

    private fun setupPageLabel() {
        val label = TextView(context).apply {
            setTextColor(Color.DKGRAY)
            textSize = 14f
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            // setBackgroundColor(Color.parseColor("#E5E5E5")) // Light gray background
            alpha = 0.9f
            setPadding(8.dpToPx(), 4.dpToPx(), 8.dpToPx(), 4.dpToPx()) // Padding
            // Note: Android views use setters for corner radius, often via XML or custom Drawables.
            // Simplified styling here.
            gravity = Gravity.CENTER
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL // Equivalent to bottomAnchor and centerXAnchor
            ).apply {
                bottomMargin = 24.dpToPx() // Equivalent to constant -10 from safeAreaLayoutGuide
            }
        }
        this.pageLabel = label
        addView(label)
    }

    // Simplified page update. With a native PDF library, this would show "Page X / Y".
    private fun updatePageLabel(status: String) {
        // In a real app with a dedicated PDF library, we would get currentPage and totalPageCount.
        // For WebView, we just show a status.
        mainHandler.post {
            pageLabel?.text = "Status: $status"
        }
    }


    /**
     * Updates the background color using a hex string.
     * @param hex The hex string (e.g., "#FF0000" or "FF0000").
     */
    fun updateBackgroundColor(hex: String?) {
        hex ?: return
        try {
            val color = Color.parseColor(hex.startsWith("#").let { if (it) hex else "#$hex" })
            setBackgroundColor(color)
        } catch (e: IllegalArgumentException) {
            println("Invalid hex color format: $hex")
        }
    }

    // Extension function to convert DP to Pixels, common in Android UI
    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}


// package com.fastpdfviewer

// import android.content.Context
// import android.graphics.*
// import android.graphics.pdf.PdfRenderer
// import android.os.AsyncTask
// import android.os.ParcelFileDescriptor
// import android.util.AttributeSet
// import android.util.Log
// import android.view.View
// import java.io.File
// import java.io.FileOutputStream
// import java.net.HttpURLConnection
// import java.net.URL

// class FastPdfViewerView @JvmOverloads constructor(
//     context: Context,
//     attrs: AttributeSet? = null
// ) : View(context, attrs) {

//     private var renderer: PdfRenderer? = null
//     private var currentPage: PdfRenderer.Page? = null
//     private var bitmap: Bitmap? = null
//     private var pdfFile: File? = null

//     fun setUri(uri: String?) {
//         if (uri == null) return
//         Log.d("FastPdf", "Loading PDF from: $uri")

//         if (uri.startsWith("http")) {
//             // Tải về trước khi render
//             DownloadPdfTask(context) { file ->
//                 if (file != null) {
//                     openRenderer(file)
//                     showPage(0)
//                 } else {
//                     Log.e("FastPdf", "Failed to download remote PDF")
//                 }
//             }.execute(uri)
//         } else {
//             // File local
//             val file = File(uri.replace("file://", ""))
//             openRenderer(file)
//             showPage(0)
//         }
//     }

//     private fun openRenderer(file: File) {
//         try {
//             val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
//             renderer = PdfRenderer(descriptor)
//         } catch (e: Exception) {
//             Log.e("FastPdf", "Error opening renderer: ${e.message}")
//         }
//     }

//     private fun showPage(index: Int) {
//         renderer?.let { pdf ->
//             currentPage?.close()
//             if (index < 0 || index >= pdf.pageCount) return

//             currentPage = pdf.openPage(index)
//             val page = currentPage!!

//             val width = (page.width * resources.displayMetrics.density).toInt()
//             val height = (page.height * resources.displayMetrics.density).toInt()

//             bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
//             page.render(bitmap!!, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

//             invalidate()
//         }
//     }

//     override fun onDraw(canvas: Canvas) {
//         super.onDraw(canvas)
//         bitmap?.let {
//             val dest = Rect(0, 0, width, height)
//             canvas.drawBitmap(it, null, dest, null)
//         }
//     }

//     fun closeRenderer() {
//         currentPage?.close()
//         renderer?.close()
//     }

//     // MARK: - Download PDF helper
//     private class DownloadPdfTask(
//         val context: Context,
//         val callback: (File?) -> Unit
//     ) : AsyncTask<String, Void, File?>() {
//         override fun doInBackground(vararg params: String?): File? {
//             val urlString = params.firstOrNull() ?: return null
//             try {
//                 val url = URL(urlString)
//                 val connection = url.openConnection() as HttpURLConnection
//                 connection.connect()

//                 if (connection.responseCode != HttpURLConnection.HTTP_OK) {
//                     Log.e("FastPdf", "HTTP error: ${connection.responseCode}")
//                     return null
//                 }

//                 val file = File(context.cacheDir, "downloaded.pdf")
//                 connection.inputStream.use { input ->
//                     FileOutputStream(file).use { output ->
//                         input.copyTo(output)
//                     }
//                 }
//                 return file
//             } catch (e: Exception) {
//                 Log.e("FastPdf", "Download failed: ${e.message}")
//                 return null
//             }
//         }

//         override fun onPostExecute(result: File?) {
//             callback(result)
//         }
//     }
// }
