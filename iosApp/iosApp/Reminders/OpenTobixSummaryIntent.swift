import AlarmKit
import AppIntents
import ComposeApp
import Foundation

struct OpenTobixSummaryIntent: LiveActivityIntent {
    static let title: LocalizedStringResource = "Ver resumen de Tobix"
    static let openAppWhenRun = true

    @Parameter(title: "Resumen") var summaryId: String
    @Parameter(title: "Alarma") var alarmId: String

    init() {}

    init(summaryId: String, alarmId: String) {
        self.summaryId = summaryId
        self.alarmId = alarmId
    }

    @MainActor
    func perform() async throws -> some IntentResult {
        if let id = UUID(uuidString: alarmId) {
            try? AlarmManager.shared.stop(id: id)
        }
        IosAlarmBridgeRegistry.shared.install(bridge: TobixAlarmBridge.shared)
        IosApplicationKt.initializeIosApplication()
        IosAlarmBridgeRegistry.shared.openSummary(summaryId: summaryId)
        return .result()
    }
}
