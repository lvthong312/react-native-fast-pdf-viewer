#import "FastPdfViewerView.h"

#import <react/renderer/components/FastPdfViewerViewSpec/ComponentDescriptors.h>
#import <react/renderer/components/FastPdfViewerViewSpec/EventEmitters.h>
#import <react/renderer/components/FastPdfViewerViewSpec/Props.h>
#import <react/renderer/components/FastPdfViewerViewSpec/RCTComponentViewHelpers.h>

#import "RCTFabricComponentsPlugins.h"
#import "FastPdfViewer-Swift.h"

using namespace facebook::react;

@interface FastPdfViewerView () <RCTFastPdfViewerViewViewProtocol>
@end

@implementation FastPdfViewerView {
  FastPdfViewerViewUI *_pdfView; // ✅ Swift UIView
}

+ (ComponentDescriptorProvider)componentDescriptorProvider {
  return concreteComponentDescriptorProvider<FastPdfViewerViewComponentDescriptor>();
}

- (instancetype)initWithFrame:(CGRect)frame {
  if (self = [super initWithFrame:frame]) {
    static const auto defaultProps = std::make_shared<const FastPdfViewerViewProps>();
    _props = defaultProps;

    // ✅ Dùng UIView Swift thay vì UIView thuần
    _pdfView = [FastPdfViewerViewUI new];
    self.contentView = _pdfView;
  }
  return self;
}


- (void)updateProps:(Props::Shared const &)props oldProps:(Props::Shared const &)oldProps {
  const auto &oldViewProps = *std::static_pointer_cast<FastPdfViewerViewProps const>(_props);
  const auto &newViewProps = *std::static_pointer_cast<FastPdfViewerViewProps const>(props);


  // ✅ Cập nhật PDF URI
  if (oldViewProps.uri != newViewProps.uri) {
    NSString *uriString = [[NSString alloc] initWithUTF8String:newViewProps.uri.c_str()];
    [_pdfView loadPdfFrom:uriString];
  }

  [super updateProps:props oldProps:oldProps];
}

Class<RCTComponentViewProtocol> FastPdfViewerViewCls(void) {
  return FastPdfViewerView.class;
}

@end
