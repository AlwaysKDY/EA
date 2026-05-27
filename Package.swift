// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "EAios",
    platforms: [
        .iOS(.v16),
        .macOS(.v13)
    ],
    products: [
        .executable(
            name: "EAApp",
            targets: ["EAApp"]
        ),
        .library(
            name: "EACore",
            targets: ["EACore"]
        )
    ],
    dependencies: [],
    targets: [
        .executableTarget(
            name: "EAApp",
            dependencies: ["EACore"],
            path: "Sources/EAApp"
        ),
        .target(
            name: "EACore",
            dependencies: [],
            path: "Sources/EACore"
        ),
        .testTarget(
            name: "EACoreTests",
            dependencies: ["EACore"],
            path: "Tests/EACoreTests"
        )
    ]
)
