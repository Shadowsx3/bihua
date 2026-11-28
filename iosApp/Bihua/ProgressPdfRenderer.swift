import UIKit

/// Draws the three-page Progress report from the JSON the shared Kotlin layer
/// writes. Every number comes from the same course-scoped progress inputs as the
/// on-screen report; this file only lays them out.
enum ProgressPdfRenderer {
    private static let W: CGFloat = 595
    private static let H: CGFloat = 842
    private static let M: CGFloat = 40
    private static var right: CGFloat { W - M }

    private static let ink = rgb(0x24, 0x21, 0x1F)
    private static let soft = rgb(0x6F, 0x68, 0x63)
    private static let paper = rgb(0xFF, 0xFD, 0xF8)
    private static let line = rgb(0xE4, 0xDA, 0xCB)
    private static let mint = rgb(0x4F, 0xBF, 0x8B)
    private static let mintSoft = rgb(0xE3, 0xF5, 0xEA)
    private static let sky = rgb(0x2F, 0x9C, 0xC4)
    private static let skySoft = rgb(0xE1, 0xF1, 0xF7)
    private static let gold = rgb(0xE8, 0xB6, 0x2C)
    private static let goldSoft = rgb(0xFB, 0xF1, 0xCF)
    private static let coral = rgb(0xE0, 0x70, 0x4A)
    private static let coralSoft = rgb(0xFB, 0xE7, 0xDE)
    private static let lilac = rgb(0x7B, 0x62, 0xB0)
    private static let lilacSoft = rgb(0xEE, 0xE8, 0xF8)
    private static let rose = rgb(0xB8, 0x4A, 0x63)
    private static let roseSoft = rgb(0xF8, 0xE4, 0xE9)

    static func make(from path: String) -> String? {
        guard
            let data = FileManager.default.contents(atPath: path),
            let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any]
        else { return nil }

        let generated = displayDate(root["generatedOn"] as? String ?? "")
        let safeDate = generated.replacingOccurrences(of: ",", with: "")
            .replacingOccurrences(of: " ", with: "-")
        let target = FileManager.default.temporaryDirectory
            .appendingPathComponent("Bihua-Progress-\(safeDate).pdf")
        let renderer = UIGraphicsPDFRenderer(bounds: CGRect(x: 0, y: 0, width: W, height: H))
        do {
            try renderer.writePDF(to: target) { context in
                begin(context)
                drawSummary(context, root)
                footer(context, root, page: 1, of: 3)

                begin(context)
                drawDetail(context, root)
                footer(context, root, page: 2, of: 3)

                begin(context)
                drawCharacters(context, root)
                footer(context, root, page: 3, of: 3)
            }
            return target.path
        } catch {
            return nil
        }
    }

    // ---------------------------------------------------------------- pages

    private static func drawSummary(_ context: UIGraphicsPDFRendererContext, _ root: [String: Any]) {
        let summary = root["summary"] as? [String: Any] ?? [:]
        header(context, root, section: "Progress report")
        text("Progress summary.", x: M, baseline: 128, size: 25, weight: .bold)
        let range = root["rangeLabel"] as? String ?? "All time"
        let course = root["course"] as? String ?? "Course"
        text("\(range) · \(course)", x: M, baseline: 148, size: 11, color: soft)

        let reviews = int(summary["reviews"])
        let introduced = int(summary["newCharacters"])
        let studyDays = int(summary["studyDays"])
        let practice = summary["practiceTimeLabel"] as? String ?? "—"

        card(CGRect(x: M, y: 168, width: right - M, height: 90), fill: ink, radius: 18)
        let values = ["REVIEWS": formatCount(reviews),
                      "NEW CHARACTERS": formatCount(introduced),
                      "STUDY DAYS": "\(studyDays)",
                      "PRACTICE TIME": practice]
        let captions = ["REVIEWS", "NEW CHARACTERS", "STUDY DAYS", "PRACTICE TIME"]
        for (index, caption) in captions.enumerated() {
            let x = M + 20 + CGFloat(index) * 121
            text(values[caption] ?? "0", x: x, baseline: 212, size: 22, weight: .bold, color: .white)
            text(caption, x: x, baseline: 230, size: 8, color: rgb(0xCB, 0xD5, 0xC7))
        }

        let top: CGFloat = 276
        let gap: CGFloat = 12
        let width = (right - M - gap * 2) / 3
        drawQuality(CGRect(x: M, y: top, width: width, height: 142), summary)
        drawCoverage(
            CGRect(x: M + width + gap, y: top, width: width, height: 142),
            summary
        )
        drawMomentum(
            CGRect(x: M + (width + gap) * 2, y: top, width: width, height: 142),
            summary
        )

        drawGrowth(CGRect(x: M, y: 432, width: right - M, height: 178), root)

        let change = CGRect(x: M, y: 624, width: right - M, height: 168)
        card(change, fill: mintSoft, radius: 14, stroke: rgb(0xC9, 0xE6, 0xD6))
        text("What changed", x: change.minX + 16, baseline: change.minY + 24, size: 13, weight: .bold)
        let strongest = summary["strongestDay"] as? String
        let coverageStart = float(summary["coverageStart"])
        let coverageEnd = float(summary["coverageEnd"])
        let totalCharacters = int(summary["totalCharacters"])
        let touched = int(summary["touched"])
        let passRate = float(summary["passRate"])
        let averageInterval = float(summary["averageInterval"])
        var bullets: [String] = [
            "You completed \(formatCount(reviews)) \(plural(reviews, "review")) across " +
                "\(formatCount(touched)) \(plural(touched, "character")).",
            "\(formatCount(introduced)) new \(plural(introduced, "character")) joined the course.",
            "Course coverage moved \(coveragePercent(coverageStart)) -> \(coveragePercent(coverageEnd)) " +
                "(\(formatCount(totalCharacters)) characters in this course).",
            "You studied on \(studyDays) of \(int(summary["studyDaysTotal"])) days" +
                (strongest.map { "; strongest day: \($0)." } ?? "."),
            "Review quality: \(percent(passRate)) passing" +
                (averageInterval > 0 ? "; \(Int(averageInterval.rounded())) day average interval." : "."),
        ]
        if bullets.count > 5 { bullets = Array(bullets.prefix(5)) }
        let body = UIFont.systemFont(ofSize: 9.3)
        for (index, line) in bullets.enumerated() {
            let y = change.minY + 46 + CGFloat(index) * 22
            fillCircle(CGRect(x: M + 20, y: y - 5, width: 5, height: 5), color: mint)
            text(fit(line, font: body, width: right - M - 42), x: M + 32, baseline: y, size: 9.3, color: soft)
        }
    }

    private static func drawDetail(_ context: UIGraphicsPDFRendererContext, _ root: [String: Any]) {
        header(context, root, section: "The detail")
        text("Where the work went.", x: M, baseline: 126, size: 23, weight: .bold)
        text(
            "Levels, memory, review types, and the shape of this range.",
            x: M,
            baseline: 145,
            size: 10,
            color: soft
        )

        let levels = root["levels"] as? [[String: Any]] ?? []
        let rows = max(1, (min(levels.count, 12) + 3) / 4)
        let levelHeight = 48 + CGFloat(rows) * 54 + CGFloat(max(0, rows - 1)) * 7 + 8
        drawLevels(CGRect(x: M, y: 164, width: right - M, height: levelHeight), root)
        var y = 164 + levelHeight + 12

        drawMemory(CGRect(x: M, y: y, width: right - M, height: 94), root)
        y += 106
        drawTasks(CGRect(x: M, y: y, width: right - M, height: 120), root)
        y += 132
        let bucketCount = (root["buckets"] as? [[String: Any]])?.count ?? 0
        let periodRows = max(1, min(12, bucketCount))
        let periodHeight = min(790 - y, max(90, 72 + CGFloat(periodRows) * 18))
        drawPeriods(CGRect(x: M, y: y, width: right - M, height: periodHeight), root)
    }

    private static func drawCharacters(_ context: UIGraphicsPDFRendererContext, _ root: [String: Any]) {
        header(context, root, section: "Characters")
        text("The characters behind the numbers.", x: M, baseline: 126, size: 23, weight: .bold)
        let summary = root["summary"] as? [String: Any] ?? [:]
        let touched = int(summary["touched"])
        let introduced = int(summary["newCharacters"])
        text(
            "\(formatCount(touched)) touched in this range · " +
                "\(formatCount(introduced)) new \(plural(introduced, "character")) · " +
                "\(formatCount(int(summary["known"]))) known now.",
            x: M,
            baseline: 145,
            size: 10,
            color: soft
        )

        let entries = root["characters"] as? [[String: Any]] ?? []
        let shown = Array(entries.prefix(20))
        let columns = shown.count <= 6 ? 3 : 4
        let cellH: CGFloat = shown.count <= 6 ? 52 : (shown.count <= 12 ? 42 : 30)
        let rows = max(1, (shown.count + columns - 1) / columns)
        let gridHeight = 50 + CGFloat(rows) * cellH
        let grid = CGRect(x: M, y: 166, width: right - M, height: gridHeight)
        card(grid, fill: paper, radius: 14, stroke: line)
        text("Characters in this range", x: grid.minX + 16, baseline: grid.minY + 22, size: 11, weight: .bold)
        let more = entries.count - shown.count
        let headerNote = more > 0 ? "\(more) more in the app" : "Character and pronunciation"
        text(
            headerNote,
            x: grid.maxX - 16 - measured(headerNote, font: UIFont.systemFont(ofSize: 7.5)),
            baseline: grid.minY + 22,
            size: 7.5,
            color: soft
        )
        if shown.isEmpty {
            text(
                "No characters were introduced or reviewed in this range yet.",
                x: grid.minX + 16,
                baseline: grid.minY + 54,
                size: 9,
                color: soft
            )
        } else {
            let cellW = (grid.width - 32) / CGFloat(columns)
            for (index, entry) in shown.enumerated() {
                let column = index % columns
                let row = index / columns
                let x = grid.minX + 16 + CGFloat(column) * cellW
                let y = grid.minY + 44 + CGFloat(row) * cellH
                text(
                    entry["character"] as? String ?? "",
                    x: x,
                    baseline: y + 18,
                    size: cellH > 44 ? 18 : 15,
                    weight: .bold
                )
                fillCircle(
                    CGRect(x: x + 21, y: y + 8, width: 4.5, height: 4.5),
                    color: statusColor(entry["status"] as? String ?? "")
                )
                text(
                    fit(entry["reading"] as? String ?? "", font: UIFont.systemFont(ofSize: 7.2), width: cellW - 30),
                    x: x + 29,
                    baseline: y + 14,
                    size: 7.2,
                    color: soft
                )
            }
        }

        let focusTop = grid.maxY + 12
        let mistakes = root["mistakes"] as? [[String: Any]] ?? []
        let confusions = root["confusions"] as? [[String: Any]] ?? []
        let focusEntries = max(mistakes.count, confusions.count)
        let focusHeight: CGFloat = focusEntries <= 1 ? 86 : (focusEntries <= 2 ? 96 : (focusEntries <= 4 ? 106 : 112))
        let half = (right - M - 14) / 2
        drawFocus(
            CGRect(x: M, y: focusTop, width: half, height: focusHeight),
            title: "Recent mistakes",
            entries: mistakes,
            tint: coralSoft
        )
        drawFocus(
            CGRect(x: M + half + 14, y: focusTop, width: half, height: focusHeight),
            title: "Characters you mix up",
            entries: confusions,
            tint: lilacSoft
        )

        let focusBottom = focusTop + focusHeight
        let nextTop = focusBottom + 12
        let next = CGRect(x: M, y: nextTop, width: right - M, height: 138)
        card(next, fill: mintSoft, radius: 14, stroke: rgb(0xC9, 0xE6, 0xD6))
        text("Next focus", x: next.minX + 16, baseline: next.minY + 22, size: 12, weight: .bold)
        let stats: [(String, String)] = [
            ("Reviews", formatCount(int(summary["reviews"]))),
            ("New", formatCount(introduced)),
            ("Days", "\(int(summary["studyDays"]))"),
            ("Pass", percent(float(summary["passRate"]))),
            ("Time", summary["practiceTimeLabel"] as? String ?? "—"),
        ]
        let statY = next.minY + 52
        let statWidth = (next.width - 32) / 5
        for (index, stat) in stats.enumerated() {
            let x = next.minX + 16 + CGFloat(index) * statWidth
            text(stat.1, x: x, baseline: statY, size: 13, weight: .bold)
            text(stat.0, x: x, baseline: statY + 12, size: 6.6, color: soft)
        }
        let revisit = (mistakes + confusions)
            .compactMap { $0["character"] as? String }
            .reduce(into: [String]()) { list, value in
                if !list.contains(value) { list.append(value) }
            }
            .prefix(3)
        let lines = [
            "Keep the queue moving: \(formatCount(int(summary["reviews"]))) reviews across " +
                "\(formatCount(touched)) characters.",
            revisit.isEmpty
                ? "No repeated mistakes or mix-ups in this range."
                : "Revisit \(revisit.joined(separator: ", ")) next.",
            "You introduced \(formatCount(introduced)) new \(plural(introduced, "character")); " +
                "a short session keeps the next reviews close.",
        ]
        for (index, line) in lines.enumerated() {
            let y = statY + 34 + CGFloat(index) * 18
            fillCircle(CGRect(x: next.minX + 20, y: y - 5, width: 4.5, height: 4.5), color: mint)
            text(fit(line, font: UIFont.systemFont(ofSize: 8.6), width: next.width - 44),
                 x: next.minX + 32, baseline: y, size: 8.6, color: soft)
        }

        let logTop = next.maxY + 12
        if 790 - logTop >= 90 {
            drawStudyLog(CGRect(x: M, y: logTop, width: right - M, height: 790 - logTop), root)
        }
    }

    // ---------------------------------------------------------------- cards

    private static func drawQuality(_ rect: CGRect, _ summary: [String: Any]) {
        card(rect, fill: skySoft, radius: 14)
        let x = rect.minX + 14
        text("Review quality", x: x, baseline: rect.minY + 22, size: 11, weight: .bold)
        let total = int(summary["gradeTotal"])
        if total == 0 {
            text("No grades yet.", x: x, baseline: rect.minY + 48, size: 9, color: soft)
            return
        }
        text("\(percent(float(summary["passRate"]))) passed", x: x, baseline: rect.minY + 44, size: 18, weight: .bold)
        text("\(formatCount(total)) \(plural(total, "review"))", x: x, baseline: rect.minY + 58, size: 8, color: soft)
        let bar = CGRect(x: x, y: rect.minY + 68, width: rect.width - 28, height: 12)
        let pieces: [(Int, UIColor)] = [
            (int(summary["again"]), coral),
            (int(summary["hard"]), gold),
            (int(summary["good"]), mint),
            (int(summary["easy"]), sky),
        ]
        var cursor = bar.minX
        for (count, color) in pieces {
            let width = bar.width * CGFloat(count) / CGFloat(total)
            fill(CGRect(x: cursor, y: bar.minY, width: width, height: bar.height), color: color)
            cursor += width
        }
        let rows: [(String, UIColor)] = [
            ("Again \(int(summary["again"]))", coral),
            ("Hard \(int(summary["hard"]))", gold),
            ("Good \(int(summary["good"]))", mint),
            ("Easy \(int(summary["easy"]))", sky),
        ]
        for (index, row) in rows.enumerated() {
            let lx = x + CGFloat(index % 2) * (rect.width / 2 - 6)
            let ly = rect.minY + 102 + CGFloat(index / 2) * 17
            fillCircle(CGRect(x: lx, y: ly - 6, width: 6, height: 6), color: row.1)
            text(row.0, x: lx + 10, baseline: ly, size: 7.4, color: soft)
        }
    }

    private static func drawCoverage(_ rect: CGRect, _ summary: [String: Any]) {
        card(rect, fill: mintSoft, radius: 14)
        let x = rect.minX + 14
        text("Course coverage", x: x, baseline: rect.minY + 22, size: 11, weight: .bold)
        let end = float(summary["coverageEnd"])
        let start = float(summary["coverageStart"])
        text(coveragePercent(end), x: x, baseline: rect.minY + 58, size: 27, weight: .bold)
        text(
            "\(formatCount(int(summary["introducedEnd"]))) of " +
                "\(formatCount(int(summary["totalCharacters"]))) introduced",
            x: x,
            baseline: rect.minY + 74,
            size: 8,
            color: soft
        )
        let bar = CGRect(x: x, y: rect.minY + 88, width: rect.width - 28, height: 12)
        card(bar, fill: rgb(0xD4, 0xE7, 0xD9), radius: 6)
        let endWidth = max(0, min(bar.width, bar.width * CGFloat(end)))
        let startX = bar.minX + max(0, min(endWidth, bar.width * CGFloat(start)))
        fill(CGRect(x: bar.minX, y: bar.minY, width: endWidth, height: bar.height), color: mint)
        fill(CGRect(x: startX, y: bar.minY, width: 2, height: bar.height), color: ink)
        text(
            "\(coveragePercent(start)) -> \(coveragePercent(end)) this range",
            x: x,
            baseline: rect.minY + 118,
            size: 7.8,
            color: soft
        )
        text(
            "\(formatCount(int(summary["known"]))) known · \(formatCount(int(summary["active"]))) active",
            x: x,
            baseline: rect.minY + 132,
            size: 7.8,
            color: soft
        )
    }

    private static func drawMomentum(_ rect: CGRect, _ summary: [String: Any]) {
        card(rect, fill: goldSoft, radius: 14)
        let x = rect.minX + 14
        let rightEdge = rect.maxX - 14
        text("Momentum", x: x, baseline: rect.minY + 22, size: 11, weight: .bold)
        let streak = int(summary["streakDays"])
        text("\(streak) day\(streak == 1 ? "" : "s")", x: x, baseline: rect.minY + 52, size: 22, weight: .bold)
        text("current streak", x: x, baseline: rect.minY + 66, size: 8, color: soft)
        strokeLine(from: CGPoint(x: x, y: rect.minY + 78), to: CGPoint(x: rightEdge, y: rect.minY + 78), color: line, width: 0.6)
        let interval = float(summary["averageInterval"])
        let intervalText = interval > 0 ? "\(Int(interval.rounded())) d" : "—"
        text("Average interval", x: x, baseline: rect.minY + 96, size: 7.4, color: soft)
        text(intervalText, x: rightEdge - measured(intervalText, font: UIFont.boldSystemFont(ofSize: 9)), baseline: rect.minY + 96, size: 9, weight: .bold)
        let pace = summary["paceLabel"] as? String ?? "—"
        text("Writing pace", x: x, baseline: rect.minY + 114, size: 7.4, color: soft)
        text(pace, x: rightEdge - measured(pace, font: UIFont.boldSystemFont(ofSize: 9)), baseline: rect.minY + 114, size: 9, weight: .bold)
        let trend = (summary["paceTrend"] as? NSNumber)?.intValue
        let note: String
        if let trend {
            note = trend >= 0 ? "\(trend)% faster than before" : "\(-trend)% slower than before"
        } else if (summary["practiceTimeLabel"] as? String ?? "—") != "—" {
            note = "\(summary["practiceTimeLabel"] as? String ?? "") across the range"
        } else {
            note = "No timed practice yet"
        }
        text(fit(note, font: UIFont.systemFont(ofSize: 7.2), width: rect.width - 28),
             x: x, baseline: rect.minY + 134, size: 7.2, color: soft)
    }

    private static func drawGrowth(_ rect: CGRect, _ root: [String: Any]) {
        card(rect, fill: paper, radius: 14, stroke: line)
        text("Activity and growth", x: rect.minX + 16, baseline: rect.minY + 22, size: 12, weight: .bold)
        text(
            "Reviews, new characters, and the cumulative course coverage.",
            x: rect.minX + 16,
            baseline: rect.minY + 36,
            size: 8,
            color: soft
        )
        let divider = rect.minX + rect.width * 0.5
        strokeLine(
            from: CGPoint(x: divider, y: rect.minY + 48),
            to: CGPoint(x: divider, y: rect.maxY - 16),
            color: line,
            width: 0.6
        )
        let left = CGRect(x: rect.minX + 16, y: rect.minY + 52, width: divider - 16 - (rect.minX + 16), height: rect.height - 70)
        let rightRect = CGRect(x: divider + 16, y: rect.minY + 52, width: rect.maxX - 16 - (divider + 16), height: rect.height - 70)
        drawBars(left, root)
        drawCumulative(rightRect, root)
    }

    private static func drawBars(_ rect: CGRect, _ root: [String: Any]) {
        text("Reviews and new", x: rect.minX, baseline: rect.minY + 8, size: 8.5, weight: .bold)
        fillCircle(CGRect(x: rect.minX, y: rect.minY + 14, width: 6, height: 6), color: mint)
        text("Reviews", x: rect.minX + 10, baseline: rect.minY + 20, size: 7, color: soft)
        fillCircle(CGRect(x: rect.minX + 62, y: rect.minY + 14, width: 6, height: 6), color: gold)
        text("New", x: rect.minX + 72, baseline: rect.minY + 20, size: 7, color: soft)

        let buckets = root["buckets"] as? [[String: Any]] ?? []
        if buckets.isEmpty {
            text("No activity in this range yet.", x: rect.minX, baseline: rect.minY + 44, size: 8, color: soft)
            return
        }
        let chartTop = rect.minY + 28
        let baseline = rect.maxY
        let peak = max(1, buckets.map { max(int($0["reviews"]), int($0["learned"])) }.max() ?? 0)
        for step in 0...2 {
            let y = chartTop + (baseline - chartTop) * CGFloat(step) / 2
            strokeLine(from: CGPoint(x: rect.minX, y: y), to: CGPoint(x: rect.maxX, y: y), color: line, width: 0.5)
        }
        let slot = rect.width / CGFloat(buckets.count)
        for (index, bucket) in buckets.enumerated() {
            let x = rect.minX + CGFloat(index) * slot + slot * 0.18
            let barWidth = max(1, slot * 0.62)
            let reviewH = (baseline - chartTop) * CGFloat(int(bucket["reviews"])) / CGFloat(peak)
            let newH = (baseline - chartTop) * CGFloat(int(bucket["learned"])) / CGFloat(peak)
            fill(CGRect(x: x, y: baseline - reviewH, width: barWidth / 2, height: reviewH), color: mint)
            fill(CGRect(x: x + barWidth / 2, y: baseline - newH, width: barWidth / 2, height: newH), color: gold)
        }
        let labelIndices = Array(Set([0, buckets.count / 2, buckets.count - 1])).sorted()
        for index in labelIndices {
            let label = buckets[index]["label"] as? String ?? ""
            let font = UIFont.systemFont(ofSize: 6.4)
            let width = measured(label, font: font)
            text(label, x: rect.minX + CGFloat(index) * slot + slot / 2 - width / 2, baseline: baseline + 10, size: 6.4, color: soft)
        }
        text("peak \(peak)", x: rect.minX, baseline: chartTop + 8, size: 6.2, color: soft)
    }

    private static func drawCumulative(_ rect: CGRect, _ root: [String: Any]) {
        text("Characters introduced", x: rect.minX, baseline: rect.minY + 8, size: 8.5, weight: .bold)
        let values = (root["cumulative"] as? [NSNumber])?.map { $0.intValue } ?? []
        let summary = root["summary"] as? [String: Any] ?? [:]
        let total = max(1, int(summary["totalCharacters"]))
        let start = values.first ?? 0
        let end = values.last ?? 0
        text(
            "\(formatCount(start)) -> \(formatCount(end)) · " +
                "\(coveragePercent(Float(start) / Float(total))) -> \(coveragePercent(Float(end) / Float(total)))",
            x: rect.minX,
            baseline: rect.minY + 21,
            size: 7,
            color: soft
        )
        guard values.count >= 2 else {
            text("Not enough history yet.", x: rect.minX, baseline: rect.minY + 48, size: 8, color: soft)
            return
        }
        let chartTop = rect.minY + 32
        let chartBottom = rect.maxY
        let lowValue = values.min() ?? 0
        let highValue = values.max() ?? 0
        let low = highValue - lowValue < 1 ? highValue - 1 : lowValue
        let high = highValue - lowValue < 1 ? highValue + 1 : highValue
        let path = UIBezierPath()
        let area = UIBezierPath()
        area.move(to: CGPoint(x: rect.minX, y: chartBottom))
        for (index, value) in values.enumerated() {
            let x = rect.minX + rect.width * CGFloat(index) / CGFloat(values.count - 1)
            let y = chartBottom - CGFloat(value - low) / CGFloat(high - low) * (chartBottom - chartTop)
            if index == 0 {
                path.move(to: CGPoint(x: x, y: y))
                area.addLine(to: CGPoint(x: x, y: y))
            } else {
                path.addLine(to: CGPoint(x: x, y: y))
                area.addLine(to: CGPoint(x: x, y: y))
            }
        }
        area.addLine(to: CGPoint(x: rect.maxX, y: chartBottom))
        area.close()
        mint.withAlphaComponent(0.12).setFill()
        area.fill()
        mint.setStroke()
        path.lineWidth = 2
        path.lineCapStyle = .round
        path.lineJoinStyle = .round
        path.stroke()
        let endY = chartBottom - CGFloat((values.last ?? 0) - low) / CGFloat(high - low) * (chartBottom - chartTop)
        fillCircle(CGRect(x: rect.maxX - 3, y: endY - 3, width: 6, height: 6), color: mint)
        let startY = chartBottom - CGFloat((values.first ?? 0) - low) / CGFloat(high - low) * (chartBottom - chartTop)
        fillCircle(CGRect(x: rect.minX - 2.5, y: startY - 2.5, width: 5, height: 5), color: mint)
        text(formatCount(high), x: rect.minX, baseline: chartTop + 4, size: 6, color: soft)
        text(formatCount(low), x: rect.minX, baseline: chartTop + 14, size: 6, color: soft)
    }

    private static func drawLevels(_ rect: CGRect, _ root: [String: Any]) {
        card(rect, fill: rgb(0xF8, 0xF3, 0xE7), radius: 14, stroke: line)
        text("Level progress", x: rect.minX + 16, baseline: rect.minY + 22, size: 12, weight: .bold)
        text(
            "Started characters inside each course level. Started is not mastery.",
            x: rect.minX + 16,
            baseline: rect.minY + 36,
            size: 7.8,
            color: soft
        )
        let levels = root["levels"] as? [[String: Any]] ?? []
        let summary = root["summary"] as? [String: Any] ?? [:]
        let total = max(1, int(summary["totalCharacters"]))
        let overall = Float(int(summary["introducedEnd"])) / Float(total)
        let pill = "\(coveragePercent(overall)) started"
        text(pill, x: rect.maxX - 16 - measured(pill, font: UIFont.boldSystemFont(ofSize: 8)), baseline: rect.minY + 22, size: 8, weight: .bold)
        if levels.isEmpty {
            text("No level data yet.", x: rect.minX + 16, baseline: rect.minY + 64, size: 9, color: soft)
            return
        }
        let columns = 4
        let gap: CGFloat = 7
        let boxW = (rect.width - 32 - gap * 3) / 4
        let boxH: CGFloat = 54
        let softs = [mintSoft, skySoft, goldSoft, lilacSoft]
        let accents = [mint, sky, gold, lilac]
        for (index, level) in levels.prefix(12).enumerated() {
            let column = index % columns
            let row = index / columns
            let x = rect.minX + 16 + CGFloat(column) * (boxW + gap)
            let y = rect.minY + 48 + CGFloat(row) * (boxH + gap)
            let box = CGRect(x: x, y: y, width: boxW, height: boxH)
            let tone = index % softs.count
            card(box, fill: softs[tone], radius: 10)
            text(
                fit((level["label"] as? String ?? "").uppercased(), font: UIFont.systemFont(ofSize: 6.6), width: boxW - 42),
                x: x + 8,
                baseline: y + 14,
                size: 6.6,
                color: soft
            )
            text("\(int(level["known"]))", x: x + 8, baseline: y + 34, size: 15, weight: .bold)
            text("of \(int(level["total"]))", x: x + 8, baseline: y + 46, size: 6.4, color: soft)
            let ring = CGRect(x: x + boxW - 37, y: y + 10, width: 26, height: 26)
            let ringPath = UIBezierPath(ovalIn: ring)
            rgb(0xE0, 0xD6, 0xC6).setStroke()
            ringPath.lineWidth = 1.2
            ringPath.stroke()
            let fraction = CGFloat(float(level["coverage"]))
            let arc = UIBezierPath(
                arcCenter: CGPoint(x: ring.midX, y: ring.midY),
                radius: ring.width / 2,
                startAngle: -.pi / 2,
                endAngle: -.pi / 2 + .pi * 2 * fraction,
                clockwise: true
            )
            accents[tone].setStroke()
            arc.lineWidth = 3
            arc.lineCapStyle = .round
            arc.stroke()
            let pct = coveragePercent(Float(fraction))
            text(pct, x: ring.midX - measured(pct, font: UIFont.boldSystemFont(ofSize: 5.8)) / 2, baseline: ring.midY + 2, size: 5.8, weight: .bold)
        }
        if levels.count > 12 {
            text("+\(levels.count - 12) more levels", x: rect.minX + 16, baseline: rect.maxY - 8, size: 6.5, color: soft)
        }
    }

    private static func drawMemory(_ rect: CGRect, _ root: [String: Any]) {
        card(rect, fill: lilacSoft, radius: 14)
        text("Memory", x: rect.minX + 16, baseline: rect.minY + 22, size: 11, weight: .bold)
        let buckets = root["memory"] as? [[String: Any]] ?? []
        if buckets.isEmpty {
            text("No memory data yet.", x: rect.minX + 16, baseline: rect.minY + 48, size: 9, color: soft)
            return
        }
        let width = (rect.width - 28) / CGFloat(buckets.count)
        for (index, bucket) in buckets.enumerated() {
            let x = rect.minX + 16 + CGFloat(index) * width
            text("\(int(bucket["count"]))", x: x, baseline: rect.minY + 56, size: 18, weight: .bold)
            text(bucket["label"] as? String ?? "", x: x, baseline: rect.minY + 72, size: 8, color: soft)
            if let recall = bucket["recall"] as? NSNumber {
                text(percent(recall.floatValue), x: x, baseline: rect.minY + 86, size: 7, color: soft)
            }
        }
    }

    private static func drawTasks(_ rect: CGRect, _ root: [String: Any]) {
        card(rect, fill: skySoft, radius: 14)
        text("Review types", x: rect.minX + 16, baseline: rect.minY + 22, size: 11, weight: .bold)
        let tasks = root["tasks"] as? [[String: Any]] ?? []
        for (index, task) in tasks.enumerated() {
            let y = rect.minY + 48 + CGFloat(index) * 27
            let label = task["label"] as? String ?? ""
            text(label, x: rect.minX + 16, baseline: y, size: 8.8, weight: .bold)
            let reviews = int(task["reviews"])
            if reviews == 0 {
                text("No reviews in this range", x: rect.minX + 124, baseline: y, size: 8, color: soft)
            } else {
                text("\(reviews) reviews", x: rect.minX + 124, baseline: y, size: 8, color: soft)
                let grade = float(task["averageGrade"])
                let gradeText = grade <= 0 ? "—" : String(format: "%.1f / 4", grade)
                text(
                    "\(percent(float(task["passRate"]))) pass · \(gradeText) avg",
                    x: rect.maxX - 16 - 126,
                    baseline: y,
                    size: 8,
                    color: soft
                )
            }
        }
    }

    private static func drawPeriods(_ rect: CGRect, _ root: [String: Any]) {
        guard rect.height > 60 else { return }
        card(rect, fill: paper, radius: 14, stroke: line)
        text("The shape of the range", x: rect.minX + 16, baseline: rect.minY + 22, size: 11, weight: .bold)
        let all = root["buckets"] as? [[String: Any]] ?? []
        let maxRows = max(1, min(12, Int((rect.height - 64) / 18)))
        let buckets = Array(all.suffix(maxRows))
        if buckets.isEmpty {
            text("No days in this range yet.", x: rect.minX + 16, baseline: rect.minY + 50, size: 9, color: soft)
            return
        }
        if all.count > buckets.count {
            let note = "most recent \(buckets.count) periods"
            text(note, x: rect.maxX - 16 - measured(note, font: UIFont.systemFont(ofSize: 6.5)), baseline: rect.minY + 22, size: 6.5, color: soft)
        }
        let rowY = rect.minY + 46
        for (index, label) in ["PERIOD", "REVIEWS", "NEW", "DAYS"].enumerated() {
            let x = [rect.minX + 16, rect.minX + 236, rect.minX + 330, rect.minX + 410][index]
            text(label, x: x, baseline: rowY, size: 7.5, color: soft)
        }
        strokeLine(
            from: CGPoint(x: rect.minX + 16, y: rowY + 6),
            to: CGPoint(x: rect.maxX - 16, y: rowY + 6),
            color: line,
            width: 0.6
        )
        for (index, bucket) in buckets.enumerated() {
            let y = rowY + 20 + CGFloat(index) * 18
            if index % 2 == 0 {
                fill(
                    CGRect(x: rect.minX + 12, y: y - 12, width: rect.width - 24, height: 18),
                    color: rgb(0xFA, 0xF5, 0xE9)
                )
            }
            text(bucket["label"] as? String ?? "", x: rect.minX + 16, baseline: y, size: 8.6)
            text("\(int(bucket["reviews"]))", x: rect.minX + 236, baseline: y, size: 8.6)
            text("\(int(bucket["learned"]))", x: rect.minX + 330, baseline: y, size: 8.6)
            text("\(int(bucket["studyDays"]))", x: rect.minX + 410, baseline: y, size: 8.6)
        }
    }

    private static func drawFocus(_ rect: CGRect, title: String, entries: [[String: Any]], tint: UIColor) {
        card(rect, fill: tint, radius: 14)
        text(title, x: rect.minX + 16, baseline: rect.minY + 24, size: 10.5, weight: .bold)
        if entries.isEmpty {
            text("None in this range.", x: rect.minX + 16, baseline: rect.minY + 48, size: 8.6, color: soft)
            return
        }
        let half = (rect.width - 32) / 2
        for (index, entry) in entries.prefix(6).enumerated() {
            let column = index % 2
            let row = index / 2
            let x = rect.minX + 16 + CGFloat(column) * half
            let y = rect.minY + 50 + CGFloat(row) * 24
            text(entry["character"] as? String ?? "", x: x, baseline: y, size: 12, weight: .bold)
            text(
                fit(entry["reading"] as? String ?? "", font: UIFont.systemFont(ofSize: 7), width: half - 22),
                x: x + 18,
                baseline: y,
                size: 7,
                color: soft
            )
        }
        if entries.count > 6 {
            text("+\(entries.count - 6) more", x: rect.minX + 16, baseline: rect.maxY - 10, size: 6.5, color: soft)
        }
    }

    private static func drawStudyLog(_ rect: CGRect, _ root: [String: Any]) {
        card(rect, fill: paper, radius: 14, stroke: line)
        text("Study log", x: rect.minX + 16, baseline: rect.minY + 22, size: 11, weight: .bold)
        let log = root["studyLog"] as? [[String: Any]] ?? []
        if log.isEmpty {
            text("No active days in this range yet.", x: rect.minX + 16, baseline: rect.minY + 48, size: 8.5, color: soft)
            return
        }
        let maxRows = max(1, Int((rect.height - 58) / 18))
        let rows = Array(log.suffix(maxRows))
        let note = "most recent \(rows.count) active days"
        text(note, x: rect.maxX - 16 - measured(note, font: UIFont.systemFont(ofSize: 6.8)), baseline: rect.minY + 22, size: 6.8, color: soft)
        let rowY = rect.minY + 44
        text("DATE", x: rect.minX + 16, baseline: rowY, size: 6.8, color: soft)
        text("REVIEWS", x: rect.minX + 250, baseline: rowY, size: 6.8, color: soft)
        text("NEW", x: rect.minX + 360, baseline: rowY, size: 6.8, color: soft)
        strokeLine(
            from: CGPoint(x: rect.minX + 16, y: rowY + 5),
            to: CGPoint(x: rect.maxX - 16, y: rowY + 5),
            color: line,
            width: 0.5
        )
        for (index, day) in rows.enumerated() {
            let y = rowY + 22 + CGFloat(index) * 18
            if index % 2 == 0 {
                fill(
                    CGRect(x: rect.minX + 12, y: y - 11, width: rect.width - 24, height: 17),
                    color: rgb(0xFA, 0xF5, 0xE9)
                )
            }
            text(day["dateLabel"] as? String ?? "", x: rect.minX + 16, baseline: y, size: 8.2)
            text("\(int(day["reviewed"]))", x: rect.minX + 250, baseline: y, size: 8.2)
            text("\(int(day["learned"]))", x: rect.minX + 360, baseline: y, size: 8.2)
        }
    }

    // ---------------------------------------------------------------- chrome

    private static func header(_ context: UIGraphicsPDFRendererContext, _ root: [String: Any], section: String) {
        text("Bihua", x: M, baseline: 58, size: 20, weight: .bold)
        text(section, x: M, baseline: 74, size: 8, color: soft)
        let range = fit(root["rangeLabel"] as? String ?? "", font: UIFont.boldSystemFont(ofSize: 11), width: 230)
        text(range, x: right - measured(range, font: UIFont.boldSystemFont(ofSize: 11)), baseline: 52, size: 11, weight: .bold)
        let lineText = "\(root["profileName"] as? String ?? "Bihua learner") · " +
            "\(root["course"] as? String ?? "") · \(displayDate(root["generatedOn"] as? String ?? ""))"
        let font = UIFont.systemFont(ofSize: 8)
        text(lineText, x: right - measured(lineText, font: font), baseline: 68, size: 8, color: soft)
        strokeLine(from: CGPoint(x: M, y: 86), to: CGPoint(x: right, y: 86), color: line, width: 0.8)
    }

    private static func footer(_ context: UIGraphicsPDFRendererContext, _ root: [String: Any], page: Int, of: Int) {
        strokeLine(from: CGPoint(x: M, y: H - 42), to: CGPoint(x: right, y: H - 42), color: line, width: 0.6)
        text(
            "Generated by Bihua · \(displayDate(root["generatedOn"] as? String ?? "")) · private to you",
            x: M,
            baseline: H - 26,
            size: 7,
            color: soft
        )
        let pageText = "\(page) / \(of)"
        text(pageText, x: right - measured(pageText, font: UIFont.systemFont(ofSize: 7)), baseline: H - 26, size: 7, color: soft)
    }

    private static func begin(_ context: UIGraphicsPDFRendererContext) {
        context.beginPage()
        paper.setFill()
        UIRectFill(CGRect(x: 0, y: 0, width: W, height: H))
    }

    // ---------------------------------------------------------------- helpers

    private static func text(
        _ value: String,
        x: CGFloat,
        baseline: CGFloat,
        size: CGFloat,
        weight: UIFont.Weight = .regular,
        color: UIColor = ink
    ) {
        let font = UIFont.systemFont(ofSize: size, weight: weight)
        (value as NSString).draw(
            at: CGPoint(x: x, y: baseline - font.ascender),
            withAttributes: [.font: font, .foregroundColor: color]
        )
    }

    private static func measured(_ value: String, font: UIFont) -> CGFloat {
        (value as NSString).size(withAttributes: [.font: font]).width
    }

    private static func fit(_ value: String, font: UIFont, width: CGFloat) -> String {
        if measured(value, font: font) <= width { return value }
        var end = value.count
        while end > 1 && measured(String(value.prefix(end)) + "…", font: font) > width {
            end -= 1
        }
        return String(value.prefix(end)).trimmingCharacters(in: .whitespaces) + "…"
    }

    private static func card(_ rect: CGRect, fill color: UIColor, radius: CGFloat, stroke: UIColor? = nil) {
        let path = UIBezierPath(roundedRect: rect, cornerRadius: radius)
        color.setFill()
        path.fill()
        if let stroke {
            stroke.setStroke()
            path.lineWidth = 0.8
            path.stroke()
        }
    }

    private static func fill(_ rect: CGRect, color: UIColor) {
        color.setFill()
        UIBezierPath(rect: rect).fill()
    }

    private static func fillCircle(_ rect: CGRect, color: UIColor) {
        color.setFill()
        UIBezierPath(ovalIn: rect).fill()
    }

    private static func strokeLine(from: CGPoint, to: CGPoint, color: UIColor, width: CGFloat) {
        let path = UIBezierPath()
        path.move(to: from)
        path.addLine(to: to)
        color.setStroke()
        path.lineWidth = width
        path.stroke()
    }

    private static func rgb(_ r: Int, _ g: Int, _ b: Int) -> UIColor {
        UIColor(red: CGFloat(r) / 255, green: CGFloat(g) / 255, blue: CGFloat(b) / 255, alpha: 1)
    }

    private static func int(_ value: Any?) -> Int {
        if let number = value as? NSNumber { return number.intValue }
        if let value = value as? Int { return value }
        return 0
    }

    private static func float(_ value: Any?) -> Float {
        if let number = value as? NSNumber { return number.floatValue }
        return 0
    }

    private static func formatCount(_ value: Int) -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        formatter.locale = Locale(identifier: "en_US")
        return formatter.string(from: NSNumber(value: value)) ?? "\(value)"
    }

    private static func plural(_ count: Int, _ singular: String) -> String {
        count == 1 ? singular : singular + "s"
    }

    private static func percent(_ value: Float) -> String {
        guard value.isFinite else { return "0%" }
        return "\(Int((value * 100).rounded()))%"
    }

    private static func coveragePercent(_ value: Float) -> String {
        guard value.isFinite, value > 0 else { return "0.0%" }
        let pct = value * 100
        return pct < 10 ? String(format: "%.1f%%", pct) : "\(Int(pct.rounded()))%"
    }

    private static func statusColor(_ status: String) -> UIColor {
        switch status {
        case "KNOWN": return mint
        case "REVIEW": return sky
        case "LEARNING": return gold
        case "LEECH": return coral
        default: return rgb(0xB9, 0xAF, 0xA2)
        }
    }

    private static func displayDate(_ iso: String) -> String {
        let input = DateFormatter()
        input.locale = Locale(identifier: "en_US_POSIX")
        input.dateFormat = "yyyy-MM-dd"
        guard let date = input.date(from: iso) else { return iso }
        let output = DateFormatter()
        output.locale = Locale(identifier: "en_US")
        output.dateFormat = "MMM d, yyyy"
        return output.string(from: date)
    }
}
