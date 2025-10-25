// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "NfcTools",
    platforms: [.iOS(.v14)],
    products: [
        .library(
            name: "NfcTools",
            targets: ["NfcToolsPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "7.0.0")
    ],
    targets: [
        .target(
            name: "NfcToolsPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/NfcToolsPlugin"),
        .testTarget(
            name: "NfcToolsPluginTests",
            dependencies: ["NfcToolsPlugin"],
            path: "ios/Tests/NfcToolsPluginTests")
    ]
)