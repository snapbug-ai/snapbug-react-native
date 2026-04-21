require "json"
package = JSON.parse(File.read(File.join(__dir__, "package.json")))

Pod::Spec.new do |s|
  s.name         = "snapbug-react-native"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["repository"]["url"]
  s.license      = package["license"]
  s.author       = package["author"]
  s.source       = { :git => package["repository"]["url"], :tag => s.version }

  s.platforms    = { :ios => "15.0" }
  s.source_files = "ios/**/*.{h,m,mm,swift}"
  s.swift_version = "5.9"

  s.dependency "React-Core"

  # Vendored XCFramework from KMP SDK.
  # Build via: cd SnapbugAndroid && ./gradlew :debug-feedback:assembleXCFramework
  # Then copy build/XCFrameworks/release/SnapbugDebugFeedback.xcframework to ios/Frameworks/
  s.vendored_frameworks = "ios/Frameworks/SnapbugDebugFeedback.xcframework"
end
