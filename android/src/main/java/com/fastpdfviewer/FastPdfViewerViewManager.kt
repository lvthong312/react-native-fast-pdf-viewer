package com.fastpdfviewer

import android.graphics.Color
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.FastPdfViewerViewManagerInterface
import com.facebook.react.viewmanagers.FastPdfViewerViewManagerDelegate

@ReactModule(name = FastPdfViewerViewManager.NAME)
class FastPdfViewerViewManager : SimpleViewManager<FastPdfViewerView>(),
  FastPdfViewerViewManagerInterface<FastPdfViewerView> {
  private val mDelegate: ViewManagerDelegate<FastPdfViewerView>

  init {
    mDelegate = FastPdfViewerViewManagerDelegate(this)
  }

  override fun getDelegate(): ViewManagerDelegate<FastPdfViewerView>? {
    return mDelegate
  }

  override fun getName(): String {
    return NAME
  }

  public override fun createViewInstance(context: ThemedReactContext): FastPdfViewerView {
    return FastPdfViewerView(context)
  }

  @ReactProp(name = "color")
  override fun setColor(view: FastPdfViewerView?, color: String?) {
    view?.setBackgroundColor(Color.parseColor(color))
  }

  companion object {
    const val NAME = "FastPdfViewerView"
  }
}
