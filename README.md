# react-native-fast-pdf-viewer

Support For Fabic PDF

<p align="center">
  <img src="https://img.shields.io/npm/v/react-native-fast-pdf-viewer?color=green" alt="npm version" />
  <img src="https://img.shields.io/npm/dm/react-native-fast-pdf-viewer" alt="npm downloads" />
  <img src="https://img.shields.io/badge/react--native-0.70+-blue" alt="react-native" />
</p>

## Example

<img src="./example/example.png" width="300px" />

## Installation


```sh
npm install react-native-fast-pdf-viewer
```


## Usage


```js
import { View, StyleSheet } from 'react-native';
import { FastPdfViewer } from 'react-native-fast-pdf-viewer';

export default function App() {
  return (
    <View style={styles.container}>
      <FastPdfViewer uri="https://PDF_URI.pdf" style={styles.box} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  box: {
    width: '100%',
    height: '100%',
  },
});

```
