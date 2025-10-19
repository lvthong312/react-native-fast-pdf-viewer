package com.fastpdfviewer

import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp

@ReactModule(name = FastPdfViewerViewManager.NAME)
class FastPdfViewerViewManager : SimpleViewManager<FastPdfViewerView>() {

  override fun getName() = NAME

  override fun createViewInstance(context: ThemedReactContext): FastPdfViewerView {
    return FastPdfViewerView(context)
  }

  @ReactProp(name = "uri")
  fun setUri(view: FastPdfViewerView, uri: String?) {
    view.setUri(uri)
  }

  companion object {
    const val NAME = "FastPdfViewerView"
  }
}
