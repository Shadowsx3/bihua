#if DEBUG
import SwiftUI
import PDFKit

/// Debug-only smoke harness: builds realistic fixture data, runs the real PDF
/// renderers, then reads the files back with PDFKit. The UI test asserts these
/// labels, so page count and key-section regressions fail the build.
struct PdfSmokeView: View {
    @State private var lines: [String] = ["PDF SMOKE running"]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 8) {
                ForEach(lines, id: \.self) { line in
                    Text(line)
                        .font(.system(.body, design: .monospaced))
                        .accessibilityIdentifier(line)
                }
            }
            .padding(24)
        }
        .task { run() }
    }

    private func run() {
        let progress = makeProgressFixture()
        let worksheet = makeWorksheetFixture()
        var next: [String] = []

        let progressPath = FileManager.default.temporaryDirectory
            .appendingPathComponent("smoke-progress.json")
        let worksheetPath = FileManager.default.temporaryDirectory
            .appendingPathComponent("smoke-worksheet.json")
        do {
            try JSONSerialization.data(withJSONObject: progress).write(to: progressPath)
            try JSONSerialization.data(withJSONObject: worksheet).write(to: worksheetPath)
        } catch {
            lines = ["PDF SMOKE fixture=failed"]
            return
        }

        if let result = ProgressPdfRenderer.make(from: progressPath.path) {
            let document = PDFDocument(url: URL(fileURLWithPath: result))
            let pages = document?.pageCount ?? 0
            let text = document?.string ?? ""
            copyEvidence(result, named: "smoke-progress.pdf")
            next.append("PDF SMOKE progress pages=\(pages)")
            let keys = [
                "Progress summary.",
                "Review quality",
                "Course coverage",
                "Momentum",
                "Activity and growth",
                "Level progress",
                "Memory",
                "Review types",
                "Study log",
                "Recent mistakes",
                "Characters you mix up",
            ]
            let missing = keys.filter { !text.contains($0) }
            next.append(missing.isEmpty ? "PDF SMOKE progress text=ok" : "PDF SMOKE progress missing=\(missing.joined(separator: ","))")
        } else {
            next.append("PDF SMOKE progress=failed")
        }

        if let result = WorksheetPdfRenderer.make(from: worksheetPath.path) {
            let document = PDFDocument(url: URL(fileURLWithPath: result.path))
            let pages = document?.pageCount ?? 0
            let text = document?.string ?? ""
            copyEvidence(result.path, named: "smoke-worksheet.pdf")
            next.append("PDF SMOKE worksheet pages=\(pages)")
            let keys = [
                "Bihua smoke sheet",
                "Smoke learner",
                "Trace + write",
                "Mi zi ge",
                "Characters on this sheet",
                "Page 2",
            ]
            let missing = keys.filter { !text.contains($0) }
            next.append(missing.isEmpty ? "PDF SMOKE worksheet text=ok" : "PDF SMOKE worksheet missing=\(missing.joined(separator: ","))")
        } else {
            next.append("PDF SMOKE worksheet=failed")
        }
        lines = next
    }

    private func copyEvidence(_ path: String, named name: String) {
        let documents = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask).first
        guard let documents else { return }
        let target = documents.appendingPathComponent(name)
        try? FileManager.default.removeItem(at: target)
        try? FileManager.default.copyItem(at: URL(fileURLWithPath: path), to: target)
    }

    private func makeProgressFixture() -> [String: Any] {
        let characters: [[String: Any]] = Array(0..<18).map { index in
            let glyphs = ["爱", "学", "习", "写", "字", "书", "读", "听", "说", "看", "人", "大", "小", "上", "下", "中", "国", "文"]
            let readings = ["ài", "xué", "xí", "xiě", "zì", "shū", "dú", "tīng", "shuō", "kàn", "rén", "dà", "xiǎo", "shàng", "xià", "zhōng", "guó", "wén"]
            let meanings = ["love", "study", "practice", "write", "character", "book", "read", "listen", "speak", "see", "person", "big", "small", "up", "down", "middle", "country", "language"]
            let statuses = ["KNOWN", "REVIEW", "LEARNING", "LEECH", "NEW"]
            return [
                "character": glyphs[index % glyphs.count],
                "reading": readings[index % readings.count],
                "meaning": meanings[index % meanings.count],
                "status": statuses[index % statuses.count],
                "statusLabel": ["Known", "Review", "Learning", "Tricky", "New"][index % 5],
            ]
        }
        let days: [[String: Any]] = (0..<28).map { index in
            ["date": "2026-10-\(String(format: "%02d", index + 1))",
             "dateLabel": "Oct \(index + 1)",
             "reviewed": index % 5 == 0 ? 0 : (index * 3) % 14 + 1,
             "learned": index % 4 == 0 ? 2 : 0]
        }
        let buckets: [[String: Any]] = (0..<7).map { index in
            ["label": "Oct \(index * 4 + 1)", "reviews": (index * 7) % 19 + 2,
             "learned": index % 3 + 1, "studyDays": index % 4 + 1]
        }
        let levels: [[String: Any]] = [
            ["label": "HSK 1", "total": 150, "known": 86, "coverage": 0.57],
            ["label": "HSK 2", "total": 150, "known": 41, "coverage": 0.27],
            ["label": "HSK 3", "total": 300, "known": 12, "coverage": 0.04],
        ]
        let memory: [[String: Any]] = [
            ["label": "Shaky", "count": 4, "recall": 0.66],
            ["label": "Fair", "count": 7, "recall": 0.78],
            ["label": "Solid", "count": 9, "recall": 0.9],
            ["label": "Strong", "count": 3, "recall": 0.96],
        ]
        let tasks: [[String: Any]] = [
            ["label": "Writing", "reviews": 42, "passRate": 0.81, "averageGrade": 3.1],
            ["label": "Pronunciation", "reviews": 18, "passRate": 0.72, "averageGrade": 2.8],
            ["label": "Meaning", "reviews": 0, "passRate": 0, "averageGrade": 0],
        ]
        let mistakes = Array(characters.prefix(5))
        let confusions = Array(characters.dropFirst(3).prefix(4))
        return [
            "title": "Progress report",
            "course": "Simplified",
            "profileName": "Bihua learner",
            "rangeLabel": "Oct 1 – Oct 28",
            "generatedOn": "2026-10-28",
            "summary": [
                "reviews": 126,
                "newCharacters": 23,
                "studyDays": 17,
                "studyDaysTotal": 28,
                "practiceTimeLabel": "48m",
                "totalCharacters": 600,
                "introducedEnd": 158,
                "introducedStart": 135,
                "coverageStart": 0.225,
                "coverageEnd": 0.263,
                "known": 86,
                "active": 39,
                "touched": 18,
                "passRate": 0.79,
                "gradeTotal": 126,
                "again": 26,
                "hard": 18,
                "good": 61,
                "easy": 21,
                "averageInterval": 6.4,
                "streakDays": 5,
                "paceLabel": "1.8s per stroke",
                "paceTrend": 12,
                "strongestDay": "Oct 14",
            ],
            "days": days,
            "buckets": buckets,
            "cumulative": (0..<28).map { 135 + Int((23.0 * Double($0) / 27.0).rounded()) },
            "levels": levels,
            "memory": memory,
            "tasks": tasks,
            "mistakes": mistakes,
            "confusions": confusions,
            "characters": characters,
            "studyLog": Array(days.filter { ($0["reviewed"] as? Int ?? 0) > 0 }.suffix(10)),
            "empty": false,
        ]
    }

    private func makeWorksheetFixture() -> [String: Any] {
        let glyphs = ["爱", "学", "习", "写", "字", "书", "读", "听", "说", "看", "人", "大", "小", "上", "下"]
        let readings = ["ài", "xué", "xí", "xiě", "zì", "shū", "dú", "tīng", "shuō", "kàn", "rén", "dà", "xiǎo", "shàng", "xià"]
        let meanings = ["love", "study", "practice", "write", "character", "book", "read", "listen", "speak", "see", "person", "big", "small", "up", "down"]
        let characters: [[String: Any]] = glyphs.enumerated().map { index, glyph in
            [
                "character": glyph,
                "reading": readings[index],
                "meaning": meanings[index],
                "strokes": [],
                "levelLabel": index < 5 ? "HSK 1" : "HSK 2",
            ]
        }
        return [
            "action": "share",
            "options": [
                "title": "Bihua smoke sheet",
                "subtitle": "Simplified · A4 · write each character, then from memory.",
                "characters": characters,
                "template": "TRACE",
                "grid": "MI_ZI",
                "page": "A4",
                "cellsPerCharacter": 6,
                "charactersPerPage": 6,
                "showReading": true,
                "showMeaning": true,
                "showStrokeCount": true,
                "showLevel": true,
                "showNumbers": true,
                "includeCover": true,
                "studentName": "Smoke learner",
            ],
        ]
    }
}
#endif
