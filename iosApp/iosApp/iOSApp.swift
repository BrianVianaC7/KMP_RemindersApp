import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        IosAlarmBridgeRegistry.shared.install(bridge: TobixAlarmBridge.shared)
        IosApplicationKt.initializeIosApplication()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}