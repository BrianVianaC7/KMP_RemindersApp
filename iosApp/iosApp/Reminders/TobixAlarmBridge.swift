import AlarmKit
import AppIntents
import ComposeApp
import CryptoKit
import Foundation
import SwiftUI

struct TobixAlarmMetadata: AlarmMetadata {
    let summaryId: String
}

final class TobixAlarmBridge: IosAlarmBridge {
    static let shared = TobixAlarmBridge()

    func getPermission(completion: @escaping (String) -> Void) {
        Task { @MainActor in
            switch AlarmManager.shared.authorizationState {
            case .authorized: completion("granted")
            case .notDetermined: completion("notRequested")
            case .denied: completion("denied")
            @unknown default: completion("denied")
            }
        }
    }

    func requestPermission(completion: @escaping () -> Void) {
        Task { @MainActor in
            _ = try? await AlarmManager.shared.requestAuthorization()
            completion()
        }
    }

    func show(summaryId: String, title: String, completion: @escaping (String) -> Void) {
        Task { @MainActor in
            do {
                guard AlarmManager.shared.authorizationState == .authorized else {
                    completion("denied")
                    return
                }
                let id = Self.alarmId(for: summaryId)
                // Reuse the same native identifier after a process interruption.
                if try AlarmManager.shared.alarms.contains(where: { $0.id == id }) {
                    completion("ok")
                    return
                }
                let openButton = AlarmButton(text: "Ver resumen", textColor: .white, systemImageName: "arrow.up.right")
                let alert: AlarmPresentation.Alert
                if #available(iOS 26.1, *) {
                    alert = AlarmPresentation.Alert(
                        title: LocalizedStringResource(stringLiteral: title),
                        secondaryButton: openButton,
                        secondaryButtonBehavior: .custom
                    )
                } else {
                    alert = AlarmPresentation.Alert(
                        title: LocalizedStringResource(stringLiteral: title),
                        stopButton: AlarmButton(text: "Detener", textColor: .white, systemImageName: "stop.fill"),
                        secondaryButton: openButton,
                        secondaryButtonBehavior: .custom
                    )
                }
                let attributes = AlarmAttributes(
                    presentation: AlarmPresentation(alert: alert),
                    metadata: TobixAlarmMetadata(summaryId: summaryId),
                    tintColor: Color(red: 32 / 255.0, green: 60 / 255.0, blue: 50 / 255.0)
                )
                let configuration = AlarmManager.AlarmConfiguration.alarm(
                    schedule: .fixed(Date().addingTimeInterval(1)),
                    attributes: attributes,
                    secondaryIntent: OpenTobixSummaryIntent(summaryId: summaryId, alarmId: id.uuidString),
                    sound: .named("tobix_reminder.wav")
                )
                _ = try await AlarmManager.shared.schedule(id: id, configuration: configuration)
                completion("ok")
            } catch {
                completion("error")
            }
        }
    }

    func cancelAll() {
        Task { @MainActor in
            guard let alarms = try? AlarmManager.shared.alarms else { return }
            for alarm in alarms { try? AlarmManager.shared.cancel(id: alarm.id) }
        }
    }

    func dismiss(summaryId: String) {
        Task { @MainActor in
            try? AlarmManager.shared.cancel(id: Self.alarmId(for: summaryId))
        }
    }

    static func alarmId(for summaryId: String) -> UUID {
        let bytes = Array(SHA256.hash(data: Data(("tobix-summary:" + summaryId).utf8)))
        return UUID(uuid: (
            bytes[0], bytes[1], bytes[2], bytes[3], bytes[4], bytes[5], bytes[6], bytes[7],
            bytes[8], bytes[9], bytes[10], bytes[11], bytes[12], bytes[13], bytes[14], bytes[15]
        ))
    }
}
