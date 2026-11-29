import Foundation
import BihuaKit

#if !targetEnvironment(simulator)
import MLKitCommon
import MLKitDigitalInkRecognition

/// The on-device handwriting reader. ML Kit's digital-ink model is downloaded
/// once per script and then works offline. Recognition is evidence only: the
/// learner still chooses Again, Hard, Good, or Easy.
final class InkRecognitionService {
    static let shared = InkRecognitionService()

    private struct Point: Decodable {
        let x: Double
        let y: Double
    }

    private struct Request: Decodable {
        let id: Int?
        let mode: String
        let expected: String
        let strokes: [[Point]]
    }

    private struct Response: Encodable {
        var id: Int? = nil
        let available: Bool
        let candidates: [String]
        let error: String?
    }

    private var busy = false
    private var recognizers: [String: DigitalInkRecognizer] = [:]

    private init() {}

    /// Called once the shell exists. The Compose review screen shows its
    /// handwriting check only when this is true.
    func activate() {
        IosInkCheckKt.setInkRecognitionAvailable(available: true)
        IosInkModelsKt.setInkModelAvailable(available: true)
        reportKnownModels()
    }

    private static let modelTags = ["zh-Hans", "zh-Hant", "ja", "ko"]

    private func isDownloaded(tag: String) -> Bool {
        guard let identifier = try? DigitalInkRecognitionModelIdentifier.from(languageTag: tag) else {
            return false
        }
        return ModelManager.modelManager().isModelDownloaded(
            DigitalInkRecognitionModel(modelIdentifier: identifier)
        )
    }

    private func reportKnownModels() {
        for tag in Self.modelTags {
            report(tag, ready: isDownloaded(tag: tag), downloading: false, error: nil)
        }
    }

    private func report(_ tag: String, ready: Bool, downloading: Bool, error: String?) {
        DispatchQueue.main.async {
            IosInkModelsKt.deliverInkModelState(
                tag: tag,
                ready: ready,
                downloading: downloading,
                error: error
            )
        }
    }

    /// Called by the shared shell when a script needs its ink model. Real
    /// download with progress/failure reporting, no silent 60 s wait.
    func prepareModel(tag: String) {
        Task.detached(priority: .userInitiated) { [weak self] in
            guard let self else { return }
            guard
                let identifier = try? DigitalInkRecognitionModelIdentifier.from(languageTag: tag)
            else {
                self.report(tag, ready: false, downloading: false, error: "unsupported")
                return
            }
            let model = DigitalInkRecognitionModel(modelIdentifier: identifier)
            let manager = ModelManager.modelManager()
            if manager.isModelDownloaded(model) {
                self.report(tag, ready: true, downloading: false, error: nil)
                return
            }
            self.report(tag, ready: false, downloading: true, error: nil)
            _ = manager.download(
                model,
                conditions: ModelDownloadConditions(
                    allowsCellularAccess: true,
                    allowsBackgroundDownloading: false
                )
            )
            let ok = await self.waitForModel(model, manager: manager)
            self.report(
                tag,
                ready: ok,
                downloading: false,
                error: ok ? nil : "download"
            )
        }
    }

    func handle(path: String) {
        let requestId = (try? JSONDecoder().decode(
            Request.self,
            from: Data(contentsOf: URL(fileURLWithPath: path))
        ))?.id
        guard !busy else {
            // Answer the newer request immediately instead of dropping it and
            // letting the previous drawing's callback complete it.
            deliver(Response(
                id: requestId,
                available: true,
                candidates: [],
                error: "busy"
            ))
            return
        }
        busy = true
        Task.detached(priority: .userInitiated) { [weak self] in
            var response = await self?.recognize(path: path)
                ?? Response(id: requestId, available: true, candidates: [], error: "busy")
            response.id = requestId
            await MainActor.run {
                self?.deliver(response)
                self?.busy = false
            }
        }
    }

    private func deliver(_ response: Response) {
        if let data = try? JSONEncoder().encode(response),
           let text = String(data: data, encoding: .utf8) {
            IosInkCheckKt.deliverInkCheckResult(json: text)
        } else {
            IosInkCheckKt.deliverInkCheckResult(
                json: #"{"available":true,"candidates":[],"error":"encode"}"#
            )
        }
    }

    private func recognize(path: String) async -> Response {
        guard
            let data = FileManager.default.contents(atPath: path),
            let request = try? JSONDecoder().decode(Request.self, from: data)
        else {
            return Response(available: true, candidates: [], error: "unreadable")
        }
        let points = request.strokes.flatMap { $0 }
        guard !points.isEmpty else {
            return Response(available: true, candidates: [], error: nil)
        }

        let tag = languageTag(mode: request.mode, expected: request.expected)
        guard
            let identifier = try? DigitalInkRecognitionModelIdentifier.from(languageTag: tag)
        else {
            return Response(available: true, candidates: [], error: "unsupported")
        }
        let model = DigitalInkRecognitionModel(modelIdentifier: identifier)
        let manager = ModelManager.modelManager()
        if !manager.isModelDownloaded(model) {
            _ = manager.download(
                model,
                conditions: ModelDownloadConditions(
                    allowsCellularAccess: true,
                    allowsBackgroundDownloading: false
                )
            )
            guard await waitForModel(model, manager: manager) else {
                return Response(available: true, candidates: [], error: "download")
            }
        }

        let recognizer: DigitalInkRecognizer
        if let cached = recognizers[tag] {
            recognizer = cached
        } else {
            let options = DigitalInkRecognizerOptions(model: model)
            options.maxResultCount = 5
            recognizer = DigitalInkRecognizer.digitalInkRecognizer(options: options)
            recognizers[tag] = recognizer
        }

        // Draw from the ink's origin so the writing area and the points agree.
        let minX = points.map(\.x).min() ?? 0
        let minY = points.map(\.y).min() ?? 0
        let width = max((points.map(\.x).max() ?? minX) - minX, 1)
        let height = max((points.map(\.y).max() ?? minY) - minY, 1)
        let strokes = request.strokes.map { stroke in
            Stroke(points: stroke.map { point in
                StrokePoint(
                    x: Float(point.x - minX),
                    y: Float(point.y - minY),
                    t: 0
                )
            })
        }
        let ink = Ink(strokes: strokes)
        let context = DigitalInkRecognitionContext(
            preContext: "",
            writingArea: WritingArea(width: Float(width), height: Float(height))
        )

        return await withCheckedContinuation { continuation in
            recognizer.recognize(ink: ink, context: context) { result, error in
                if error != nil {
                    continuation.resume(returning: Response(
                        available: true,
                        candidates: [],
                        error: "recognize"
                    ))
                } else {
                    continuation.resume(returning: Response(
                        available: true,
                        candidates: result?.candidates.map(\.text) ?? [],
                        error: nil
                    ))
                }
            }
        }
    }

    private func waitForModel(
        _ model: DigitalInkRecognitionModel,
        manager: ModelManager
    ) async -> Bool {
        for _ in 0..<200 {
            if manager.isModelDownloaded(model) { return true }
            try? await Task.sleep(nanoseconds: 300_000_000)
        }
        return manager.isModelDownloaded(model)
    }

    /// Mirrors the shared model choice: Hangul uses Korean, kana Japanese,
    /// and Han follows the course (Korean Hanja reads as traditional Han).
    private func languageTag(mode: String, expected: String) -> String {
        if let scalar = expected.unicodeScalars.first {
            if (0xAC00...0xD7AF).contains(scalar.value)
                || (0x1100...0x11FF).contains(scalar.value) {
                return "ko"
            }
            if (0x3040...0x30FF).contains(scalar.value) {
                return "ja"
            }
        }
        switch mode {
        case "SIMPLIFIED": return "zh-Hans"
        case "TRADITIONAL", "KOREAN": return "zh-Hant"
        case "JAPANESE": return "ja"
        default: return "zh-Hans"
        }
    }
}
#endif
