import { codegenNativeComponent, type ViewProps } from 'react-native';

interface NativeProps extends ViewProps {
  uri?: string;
}

export default codegenNativeComponent<NativeProps>('FastPdfViewerView');
