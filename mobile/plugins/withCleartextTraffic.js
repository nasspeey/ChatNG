const { withAndroidManifest } = require("expo/config-plugins");

/**
 * Enables cleartext HTTP traffic in Android release builds so local/emulator
 * development URLs (e.g. http://10.0.2.2:3000) are not blocked by Android 9+.
 */
module.exports = function withCleartextTraffic(config) {
  return withAndroidManifest(config, (modConfig) => {
    const mainApplication = modConfig.modResults.manifest.application?.[0];
    if (mainApplication) {
      mainApplication.$["android:usesCleartextTraffic"] = "true";
    }
    return modConfig;
  });
};
