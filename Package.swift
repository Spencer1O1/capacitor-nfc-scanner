// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "NfcScanner",
    platforms: [.iOS(.v14)],
    products: [
        .library(
            name: "NfcScanner",
            targets: ["NfcScannerPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "7.0.0")
    ],
    targets: [
        .target(
            name: "NfcScannerPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/NfcScannerPlugin"),
        .testTarget(
            name: "NfcScannerPluginTests",
            dependencies: ["NfcScannerPlugin"],
            path: "ios/Tests/NfcScannerPluginTests")
    ]
)