// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "al-imarat-raqm-al-huwiyah-with-swift",
    platforms: [.macOS(.v10_15), .iOS(.v13), .tvOS(.v13), .watchOS(.v6)],
    products: [
        .library(name: "PublicProjectsAlImaratRaqmAlHuwiyah", targets: ["PublicProjectsAlImaratRaqmAlHuwiyah"]),
    ],
    targets: [
        .target(name: "PublicProjectsAlImaratRaqmAlHuwiyah"),
        .testTarget(name: "PublicProjectsAlImaratRaqmAlHuwiyahTests", dependencies: ["PublicProjectsAlImaratRaqmAlHuwiyah"]),
    ]
)
