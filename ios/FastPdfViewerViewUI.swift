//
//  FastPdfViewerViewUI.swift
//  FastPdfViewer
//
//  Created by Thong Luong on 19/10/25.
//

import Foundation
import UIKit
import PDFKit

@objc public class FastPdfViewerViewUI: UIView {

  private var pdfView: PDFView?
  private var pageLabel: UILabel?

  @objc public override init(frame: CGRect) {
    super.init(frame: frame)
    backgroundColor = .lightGray
  }

  required init?(coder: NSCoder) {
    super.init(coder: coder)
  }

  // MARK: - Load PDF from URI (local or remote)
  @objc public func loadPdf(from uri: NSString?) {
    guard let uri = uri as String? else { return }

    // Remove old views
    pdfView?.removeFromSuperview()
    pageLabel?.removeFromSuperview()

    // Create PDFView
    let pdfView = PDFView(frame: bounds)
    self.pdfView = pdfView
    pdfView.autoScales = true
    pdfView.backgroundColor = .white
    pdfView.displayDirection = .vertical
    pdfView.usePageViewController(true, withViewOptions: nil)
    addSubview(pdfView)

    pdfView.translatesAutoresizingMaskIntoConstraints = false
    NSLayoutConstraint.activate([
      pdfView.leadingAnchor.constraint(equalTo: leadingAnchor),
      pdfView.trailingAnchor.constraint(equalTo: trailingAnchor),
      pdfView.topAnchor.constraint(equalTo: topAnchor),
      pdfView.bottomAnchor.constraint(equalTo: bottomAnchor)
    ])

    // Add page label
    setupPageLabel()

    if uri.lowercased().hasPrefix("http") {
      // Remote PDF
      loadRemotePdf(urlString: uri, into: pdfView)
    } else {
      // Local PDF
      let fileURL = URL(fileURLWithPath: uri)
      pdfView.document = PDFDocument(url: fileURL)
      updatePageLabel()
      observePageChanges()
    }
  }

  private func loadRemotePdf(urlString: String, into pdfView: PDFView) {
    guard let url = URL(string: urlString) else { return }
    let session = URLSession.shared
    let task = session.dataTask(with: url) { [weak self] data, _, error in
      guard let self = self, let data = data, error == nil else { return }
      DispatchQueue.main.async {
        if let document = PDFDocument(data: data) {
          pdfView.document = document
          self.updatePageLabel()
          self.observePageChanges()
        } else {
          self.showErrorLabel("Failed to open PDF")
        }
      }
    }
    task.resume()
  }

  private func showErrorLabel(_ text: String) {
    let label = UILabel()
    label.text = text
    label.textColor = .red
    label.textAlignment = .center
    label.frame = bounds
    addSubview(label)
  }

  // MARK: - Page Label
  private func setupPageLabel() {
    let label = UILabel()
    label.textColor = .darkGray
    label.font = .systemFont(ofSize: 14, weight: .medium)
    label.textAlignment = .center
    label.backgroundColor = UIColor(white: 0.95, alpha: 0.9)
    label.layer.cornerRadius = 10
    label.layer.masksToBounds = true
    addSubview(label)
    self.pageLabel = label

    label.translatesAutoresizingMaskIntoConstraints = false
    NSLayoutConstraint.activate([
      label.bottomAnchor.constraint(equalTo: safeAreaLayoutGuide.bottomAnchor, constant: -10),
      label.centerXAnchor.constraint(equalTo: centerXAnchor),
      label.heightAnchor.constraint(equalToConstant: 28),
      label.widthAnchor.constraint(greaterThanOrEqualToConstant: 90)
    ])
  }

  private func observePageChanges() {
    guard let pdfView = pdfView else { return }
    NotificationCenter.default.addObserver(
      self,
      selector: #selector(pageChanged),
      name: Notification.Name.PDFViewPageChanged,
      object: pdfView
    )
  }

  @objc private func pageChanged() {
    updatePageLabel()
  }

  private func updatePageLabel() {
    guard let pdfView = pdfView,
          let document = pdfView.document,
          let currentPage = pdfView.currentPage,
          let currentPageIndex = document.index(for: currentPage) as Int? else { return }

    let current = currentPageIndex + 1
    let total = document.pageCount
    pageLabel?.text = "Page \(current) / \(total)"
  }

  // MARK: - Background Color
  @objc public func updateBackgroundColor(_ hex: NSString?) {
    guard let hex = hex as String? else { return }
    backgroundColor = UIColor(hex: hex)
  }

  deinit {
    NotificationCenter.default.removeObserver(self)
  }
}

// MARK: - UIColor extension
private extension UIColor {
  convenience init?(hex: String) {
    var cString = hex.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
    if cString.hasPrefix("#") { cString.removeFirst() }
    guard cString.count == 6 else { return nil }
    var rgbValue: UInt64 = 0
    Scanner(string: cString).scanHexInt64(&rgbValue)
    self.init(
      red: CGFloat((rgbValue & 0xFF0000) >> 16) / 255.0,
      green: CGFloat((rgbValue & 0x00FF00) >> 8) / 255.0,
      blue: CGFloat(rgbValue & 0x0000FF) / 255.0,
      alpha: 1.0
    )
  }
}
