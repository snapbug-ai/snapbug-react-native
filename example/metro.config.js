const path = require('path');
const {getDefaultConfig, mergeConfig} = require('@react-native/metro-config');

const snapbugReactNativePath = path.resolve(__dirname, '../../SnapbugReactNative');

const config = {
  watchFolders: [snapbugReactNativePath],
  resolver: {
    nodeModulesPaths: [
      path.resolve(__dirname, 'node_modules'),
    ],
    // Ensure snapbug-react-native resolves to the local package
    extraNodeModules: {
      'snapbug-react-native': snapbugReactNativePath,
    },
  },
};

module.exports = mergeConfig(getDefaultConfig(__dirname), config);
