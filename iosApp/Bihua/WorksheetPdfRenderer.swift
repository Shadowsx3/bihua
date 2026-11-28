import UIKit

struct WorksheetPdfResult {
    let path: String
    let action: String
}

/// Draws the A4/Letter practice worksheet from the shared `WorksheetOptions`
/// JSON. The sheet layout follows the practice-sheet renderer: a quiet cover, generous
/// writing boxes, one guided model per template, and a page footer.
enum WorksheetPdfRenderer {
    private static let margin: CGFloat = 40
    private static let ink = UIColor(red: 0.141, green: 0.129, blue: 0.122, alpha: 1)
    private static let soft = UIColor(red: 0.435, green: 0.408, blue: 0.388, alpha: 1)
    private static let grid = UIColor(red: 0.851, green: 0.655, blue: 0.627, alpha: 1)
    private static let guide = UIColor(red: 0.894, green: 0.561, blue: 0.541, alpha: 1)
    private static let model = UIColor(red: 0.725, green: 0.690, blue: 0.667, alpha: 1)
    private static let paper = UIColor(red: 1.0, green: 0.992, blue: 0.973, alpha: 1)
    private static let modelTint = UIColor(red: 0.980, green: 0.800, blue: 0.082, alpha: 0.09)
    private static let traceTint = UIColor(red: 0.341, green: 0.875, blue: 0.627, alpha: 0.07)

    static func make(from path: String) -> WorksheetPdfResult? {
        guard
            let data = FileManager.default.contents(atPath: path),
            let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
            let options = root["options"] as? [String: Any]
        else { return nil }
        let action = root["action"] as? String ?? "share"
        let title = options["title"] as? String ?? "Bihua writing practice"
        let pageName = options["page"] as? String ?? "A4"
        let size = pageName == "LETTER"
            ? CGSize(width: 612, height: 792)
            : CGSize(width: 595, height: 842)
        let safe = title
            .replacingOccurrences(of: "[^A-Za-z0-9 _-]", with: "", options: .regularExpression)
            .trimmingCharacters(in: .whitespaces)
            .replacingOccurrences(of: " ", with: "-")
        let name = "Bihua-\(safe.isEmpty ? "Practice" : safe)-\(pageName).pdf"
        let target = FileManager.default.temporaryDirectory.appendingPathComponent(name)
        let renderer = UIGraphicsPDFRenderer(bounds: CGRect(origin: .zero, size: size))
        do {
            try renderer.writePDF(to: target) { context in
                var pageNumber = 1
                if (options["includeCover"] as? Bool) ?? true {
                    context.beginPage()
                    drawCover(context, options, size: size)
                    pageNumber += 1
                }
                let characters = options["characters"] as? [[String: Any]] ?? []
                let perPage = max(1, min(8, (options["charactersPerPage"] as? NSNumber)?.intValue ?? 6))
                var index = 0
                while index < characters.count {
                    context.beginPage()
                    let group = Array(characters[index..<min(index + perPage, characters.count)])
                    drawPractice(
                        context,
                        options,
                        characters: group,
                        pageNumber: pageNumber,
                        size: size
                    )
                    index += perPage
                    pageNumber += 1
                }
            }
            return WorksheetPdfResult(path: target.path, action: action)
        } catch {
            return nil
        }
    }

    // ---------------------------------------------------------------- cover

    private static func drawCover(
        _ context: UIGraphicsPDFRendererContext,
        _ options: [String: Any],
        size: CGSize
    ) {
        paintBackground(size)
        let pageW = size.width
        let pageH = size.height
        let title = options["title"] as? String ?? "Bihua writing practice"
        let subtitle = options["subtitle"] as? String ?? ""
        drawText("Bihua", x: margin, baseline: 92, size: 30, weight: .bold)
        drawText(fit(title, size: 20, weight: .bold, width: pageW - margin * 2), x: margin, baseline: 126, size: 20, weight: .bold)
        drawText(fit(subtitle, size: 12, width: pageW - margin * 2), x: margin, baseline: 150, size: 12, color: soft)
        line(from: CGPoint(x: margin, y: 172), to: CGPoint(x: pageW - margin, y: 172), color: grid)

        drawText("Name", x: margin, baseline: 224, size: 9, color: soft)
        let student = options["studentName"] as? String ?? ""
        if student.isEmpty {
            line(from: CGPoint(x: margin + 38, y: 224), to: CGPoint(x: 330, y: 224), color: soft, width: 0.8)
        } else {
            drawText(fit(student, size: 11, width: 280), x: margin + 38, baseline: 224, size: 11)
            line(from: CGPoint(x: margin + 38, y: 228), to: CGPoint(x: 330, y: 228), color: soft, width: 0.8)
        }
        drawText("Date", x: 355, baseline: 224, size: 9, color: soft)
        line(from: CGPoint(x: 392, y: 224), to: CGPoint(x: pageW - margin, y: 224), color: soft, width: 0.8)

        drawText("How to use this sheet", x: margin, baseline: 282, size: 13, weight: .bold)
        drawText("1. Look at the first box and follow the numbered strokes.", x: margin, baseline: 308, size: 11)
        drawText("2. Trace once, then write the character from memory.", x: margin, baseline: 328, size: 11)
        drawText("3. Compare the shape and the stroke order. Slow is smooth.", x: margin, baseline: 348, size: 11)

        let characters = options["characters"] as? [[String: Any]] ?? []
        let preview = characters.max { countStrokes($0) < countStrokes($1) } ?? characters.first
        if let preview {
            drawText("Preview", x: margin, baseline: 402, size: 9, color: soft)
            let box = CGRect(x: margin, y: 416, width: 150, height: 150)
            drawGrid(box, gridName: options["grid"] as? String ?? "MI_ZI")
            drawModel(preview, in: box, options: options, guided: true)
            let reading = preview["reading"] as? String ?? ""
            let meaning = preview["meaning"] as? String ?? ""
            drawText(
                fit([reading, meaning].filter { !$0.isEmpty }.joined(separator: " · "),
                    size: 13, weight: .bold, width: pageW - margin - (margin + 166)),
                x: margin + 166,
                baseline: 470,
                size: 13,
                weight: .bold
            )
            drawText(
                "\(characters.count) \(characters.count == 1 ? "character" : "characters") · " +
                    "\(templateLabel(options["template"] as? String)) · \(gridLabel(options["grid"] as? String))",
                x: margin + 166,
                baseline: 494,
                size: 9,
                color: soft
            )
        }

        if !characters.isEmpty {
            drawText("Characters on this sheet", x: margin, baseline: 616, size: 11, weight: .bold)
            let shown = Array(characters.prefix(18))
            let columnWidth = (pageW - margin * 2) / 3
            let rows = max(1, Int(ceil(Double(shown.count) / 3.0)))
            for (index, character) in shown.enumerated() {
                let column = index / rows
                let row = index % rows
                let x = margin + CGFloat(column) * columnWidth
                let y: CGFloat = 642 + CGFloat(row) * 19
                drawText(character["character"] as? String ?? "", x: x, baseline: y, size: 13, weight: .bold)
                let reading = [character["reading"] as? String ?? "", character["meaning"] as? String ?? ""]
                    .filter { !$0.isEmpty }
                    .joined(separator: " · ")
                drawText(
                    fit(reading, size: 8.5, width: columnWidth - 22),
                    x: x + 20,
                    baseline: y - 1,
                    size: 8.5,
                    color: soft
                )
            }
            if characters.count > shown.count {
                drawText("+\(characters.count - shown.count) more", x: margin, baseline: 642 + CGFloat(rows) * 19, size: 8.5, color: soft)
            }
        }
        drawText("Generated by Bihua. Practice at your own pace.", x: margin, baseline: pageH - 42, size: 9, color: soft)
    }

    // ---------------------------------------------------------------- practice

    private static func drawPractice(
        _ context: UIGraphicsPDFRendererContext,
        _ options: [String: Any],
        characters: [[String: Any]],
        pageNumber: Int,
        size: CGSize
    ) {
        paintBackground(size)
        let pageW = size.width
        let pageH = size.height
        let title = options["title"] as? String ?? "Bihua writing practice"
        let subtitle = options["subtitle"] as? String ?? ""
        drawText(fit(title, size: 16, weight: .bold, width: 320), x: margin, baseline: 52, size: 16, weight: .bold)
        drawText(fit(subtitle, size: 8.5, width: 320), x: margin, baseline: 70, size: 8.5, color: soft)
        drawText("Name", x: 390, baseline: 52, size: 8.5, color: soft)
        line(from: CGPoint(x: 418, y: 53), to: CGPoint(x: pageW - margin, y: 53), color: soft, width: 0.6)
        let template = options["template"] as? String ?? "TRACE"
        let label = templateLabel(template)
        drawText(label, x: pageW - margin - measure(label, size: 8.5), baseline: 70, size: 8.5, color: soft)
        line(from: CGPoint(x: margin, y: 82), to: CGPoint(x: pageW - margin, y: 82), color: grid, width: 0.8)

        let top: CGFloat = 98
        let bottom = pageH - 54
        let available = bottom - top
        let blockH = available / CGFloat(max(1, characters.count))
        let showReading = (options["showReading"] as? Bool) ?? true
        let showMeaning = (options["showMeaning"] as? Bool) ?? true
        let showStrokeCount = (options["showStrokeCount"] as? Bool) ?? false
        let showLevel = (options["showLevel"] as? Bool) ?? false
        let labelH: CGFloat = (showReading || showMeaning || showStrokeCount || showLevel) ? 22 : 4
        let gap: CGFloat = 8
        let cells = max(2, min(8, (options["cellsPerCharacter"] as? NSNumber)?.intValue ?? 6))
        let cellByWidth = (pageW - margin * 2 - gap * CGFloat(cells - 1)) / CGFloat(cells)
        let cellByHeight = blockH - labelH - 12
        let cell = max(30, min(cellByWidth, cellByHeight))

        for (index, entry) in characters.enumerated() {
            let y = top + CGFloat(index) * blockH
            if labelH > 4 {
                var parts: [String] = []
                if showReading, let reading = entry["reading"] as? String, !reading.isEmpty { parts.append(reading) }
                if showMeaning, let meaning = entry["meaning"] as? String, !meaning.isEmpty { parts.append(meaning) }
                if showStrokeCount, countStrokes(entry) > 0 {
                    parts.append("\(countStrokes(entry)) \(countStrokes(entry) == 1 ? "stroke" : "strokes")")
                }
                if showLevel, let level = entry["levelLabel"] as? String, !level.isEmpty { parts.append(level) }
                drawText(
                    fit(parts.joined(separator: "  ·  "), size: 10, weight: .bold, width: pageW - margin * 2),
                    x: margin,
                    baseline: y + 13,
                    size: 10,
                    weight: .bold
                )
            }
            let rowY = y + labelH + max(0, (blockH - labelH - cell) / 2)
            let guided = guidedModel(template: template, index: index)
            for cellIndex in 0..<cells {
                let box = CGRect(
                    x: margin + CGFloat(cellIndex) * (cell + gap),
                    y: rowY,
                    width: cell,
                    height: cell
                )
                let modelCells: Set<Int>
                let faintCells: Set<Int>
                switch template {
                case "MEMORY":
                    modelCells = []
                    faintCells = []
                case "TRACE_ALL":
                    modelCells = []
                    faintCells = Set(0..<cells)
                case "TRACE_TWICE":
                    modelCells = [0]
                    faintCells = [1, 2]
                case "COPY":
                    modelCells = [0]
                    faintCells = []
                case "ALTERNATE":
                    modelCells = guided ? [0] : []
                    faintCells = []
                default:
                    modelCells = [0]
                    faintCells = [1]
                }
                if modelCells.contains(cellIndex) {
                    fill(box, color: modelTint)
                } else if faintCells.contains(cellIndex) {
                    fill(box, color: traceTint)
                }
                drawGrid(box, gridName: options["grid"] as? String ?? "MI_ZI")
                if modelCells.contains(cellIndex) {
                    drawModel(entry, in: box, options: options, guided: true)
                } else if faintCells.contains(cellIndex) {
                    drawFaintModel(entry, in: box)
                } else if cellIndex == 0 && !guided {
                    drawText("from memory", x: box.minX + 4, baseline: box.minY + 9, size: 7, color: soft)
                }
            }
        }

        drawText("Bihua · writing practice", x: margin, baseline: pageH - 30, size: 8, color: soft)
        let pageLabel = "Page \(pageNumber)"
        drawText(pageLabel, x: pageW - margin - measure(pageLabel, size: 8), baseline: pageH - 30, size: 8, color: soft)
    }

    private static func guidedModel(template: String, index: Int) -> Bool {
        switch template {
        case "MEMORY": return false
        case "ALTERNATE": return index % 2 == 0
        default: return true
        }
    }

    // ---------------------------------------------------------------- glyphs

    private static func drawGrid(_ box: CGRect, gridName: String) {
        grid.setStroke()
        UIBezierPath(rect: box).stroke()
        if gridName == "BLANK" { return }
        let dashed = UIBezierPath()
        dashed.move(to: CGPoint(x: box.midX, y: box.minY))
        dashed.addLine(to: CGPoint(x: box.midX, y: box.maxY))
        dashed.move(to: CGPoint(x: box.minX, y: box.midY))
        dashed.addLine(to: CGPoint(x: box.maxX, y: box.midY))
        if gridName == "MI_ZI" {
            dashed.move(to: CGPoint(x: box.minX, y: box.minY))
            dashed.addLine(to: CGPoint(x: box.maxX, y: box.maxY))
            dashed.move(to: CGPoint(x: box.maxX, y: box.minY))
            dashed.addLine(to: CGPoint(x: box.minX, y: box.maxY))
        }
        dashed.lineWidth = 0.5
        dashed.setLineDash([3, 3], count: 2, phase: 0)
        dashed.stroke()
    }

    private static func drawModel(
        _ entry: [String: Any],
        in box: CGRect,
        options: [String: Any],
        guided: Bool
    ) {
        let character = entry["character"] as? String ?? ""
        let font = UIFont(name: "STKaiti", size: box.height * 0.72)
            ?? UIFont(name: "Kaiti SC", size: box.height * 0.72)
            ?? UIFont.systemFont(ofSize: box.height * 0.72)
        let attributes: [NSAttributedString.Key: Any] = [.font: font, .foregroundColor: ink]
        let textSize = (character as NSString).size(withAttributes: attributes)
        (character as NSString).draw(
            at: CGPoint(x: box.midX - textSize.width / 2, y: box.midY - textSize.height / 2),
            withAttributes: attributes
        )
        guard guided else { return }
        let strokes = entry["strokes"] as? [[String: Any]] ?? []
        guard !strokes.isEmpty else { return }
        let inset = box.height * 0.16
        let inner = box.insetBy(dx: inset, dy: inset)
        guide.withAlphaComponent(0.57).setStroke()
        for (index, stroke) in strokes.enumerated() {
            let points = stroke["points"] as? [[String: Any]] ?? []
            guard !points.isEmpty else { continue }
            let path = UIBezierPath()
            for (pointIndex, point) in points.enumerated() {
                let px = inner.minX + CGFloat(clampFloat(point["x"])) * inner.width
                let py = inner.minY + CGFloat(clampFloat(point["y"])) * inner.height
                if pointIndex == 0 {
                    path.move(to: CGPoint(x: px, y: py))
                } else {
                    path.addLine(to: CGPoint(x: px, y: py))
                }
            }
            path.lineWidth = max(0.8, box.height * 0.018)
            path.lineCapStyle = .round
            path.lineJoinStyle = .round
            path.stroke()
            if (options["showNumbers"] as? Bool) ?? true, let first = points.first {
                let px = inner.minX + CGFloat(clampFloat(first["x"])) * inner.width
                let py = inner.minY + CGFloat(clampFloat(first["y"])) * inner.height
                let radius = max(3.4, min(5.8, box.height * 0.032))
                UIColor.white.withAlphaComponent(0.96).setFill()
                UIBezierPath(ovalIn: CGRect(x: px - radius, y: py - radius, width: radius * 2, height: radius * 2)).fill()
                guide.withAlphaComponent(0.75).setStroke()
                let ring = UIBezierPath(ovalIn: CGRect(x: px - radius, y: py - radius, width: radius * 2, height: radius * 2))
                ring.lineWidth = 1
                ring.stroke()
                let numberSize = max(4.4, min(7.5, box.height * 0.045))
                drawText(
                    "\(index + 1)",
                    x: px - measure("\(index + 1)", size: numberSize, weight: .bold) / 2,
                    baseline: py + numberSize * 0.35,
                    size: numberSize,
                    weight: .bold,
                    color: guide
                )
            }
        }
    }

    private static func drawFaintModel(_ entry: [String: Any], in box: CGRect) {
        let character = entry["character"] as? String ?? ""
        let font = UIFont(name: "STKaiti", size: box.height * 0.72)
            ?? UIFont(name: "Kaiti SC", size: box.height * 0.72)
            ?? UIFont.systemFont(ofSize: box.height * 0.72)
        let attributes: [NSAttributedString.Key: Any] = [
            .font: font,
            .foregroundColor: model.withAlphaComponent(0.23),
        ]
        let size = (character as NSString).size(withAttributes: attributes)
        (character as NSString).draw(
            at: CGPoint(x: box.midX - size.width / 2, y: box.midY - size.height / 2),
            withAttributes: attributes
        )
    }

    // ---------------------------------------------------------------- helpers

    private static func countStrokes(_ entry: [String: Any]) -> Int {
        (entry["strokes"] as? [[String: Any]])?.count ?? 0
    }

    private static func clampFloat(_ value: Any?) -> Float {
        let number = (value as? NSNumber)?.floatValue ?? 0
        return max(0, min(1, number))
    }

    private static func templateLabel(_ name: String?) -> String {
        switch name {
        case "TRACE_TWICE": return "Trace twice"
        case "COPY": return "Model + copy"
        case "MEMORY": return "Write from memory"
        case "ALTERNATE": return "Alternate"
        case "TRACE_ALL": return "Trace only"
        default: return "Trace + write"
        }
    }

    private static func gridLabel(_ name: String?) -> String {
        switch name {
        case "TIAN_ZI": return "Tian zi ge"
        case "BLANK": return "Plain boxes"
        default: return "Mi zi ge"
        }
    }

    private static func paintBackground(_ size: CGSize) {
        paper.setFill()
        UIRectFill(CGRect(origin: .zero, size: size))
    }

    private static func drawText(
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

    private static func measure(_ value: String, size: CGFloat, weight: UIFont.Weight = .regular) -> CGFloat {
        let font = UIFont.systemFont(ofSize: size, weight: weight)
        return (value as NSString).size(withAttributes: [.font: font]).width
    }

    private static func fit(_ value: String, size: CGFloat, weight: UIFont.Weight = .regular, width: CGFloat) -> String {
        let font = UIFont.systemFont(ofSize: size, weight: weight)
        if measure(value, size: size, weight: weight) <= width { return value }
        var end = value.count
        while end > 1 && measure(String(value.prefix(end)) + "…", size: size, weight: weight) > width {
            end -= 1
        }
        return String(value.prefix(end)).trimmingCharacters(in: .whitespaces) + "…"
    }

    private static func line(from: CGPoint, to: CGPoint, color: UIColor, width: CGFloat = 0.8) {
        let path = UIBezierPath()
        path.move(to: from)
        path.addLine(to: to)
        color.setStroke()
        path.lineWidth = width
        path.stroke()
    }

    private static func fill(_ rect: CGRect, color: UIColor) {
        color.setFill()
        UIBezierPath(rect: rect).fill()
    }
}
