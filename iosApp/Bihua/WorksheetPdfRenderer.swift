import UIKit

/// Draws a calm tracing worksheet from the JSON the shared layer writes.
enum WorksheetPdfRenderer {
    static func make(from path: String) -> String? {
        guard
            let data = FileManager.default.contents(atPath: path),
            let root = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
            let title = root["title"] as? String,
            let subtitle = root["subtitle"] as? String,
            let characters = root["characters"] as? [[String: String]]
        else { return nil }

        let page = CGRect(x: 0, y: 0, width: 612, height: 792)
        let renderer = UIGraphicsPDFRenderer(bounds: page)
        let target = FileManager.default.temporaryDirectory
            .appendingPathComponent("Bihua-Worksheet-\(UUID().uuidString.prefix(8)).pdf")
        do {
            try renderer.writePDF(to: target) { context in
                let margin: CGFloat = 46
                let ink = UIColor(red: 0.12, green: 0.17, blue: 0.14, alpha: 1)
                let soft = UIColor(red: 0.30, green: 0.37, blue: 0.32, alpha: 1)
                let grid = UIColor(red: 0.76, green: 0.71, blue: 0.64, alpha: 0.55)
                var index = 0

                while index < characters.count {
                    context.beginPage()
                    var y = margin
                    (title as NSString).draw(
                        in: CGRect(x: margin, y: y, width: page.width - margin * 2, height: 30),
                        withAttributes: [.font: UIFont.systemFont(ofSize: 22, weight: .bold), .foregroundColor: ink]
                    )
                    y += 28
                    (subtitle as NSString).draw(
                        in: CGRect(x: margin, y: y, width: page.width - margin * 2, height: 18),
                        withAttributes: [.font: UIFont.systemFont(ofSize: 11), .foregroundColor: soft]
                    )
                    y += 28

                    let perPage = 6
                    for _ in 0..<perPage where index < characters.count {
                        let entry = characters[index]
                        let character = entry["character"] ?? ""
                        let reading = entry["reading"] ?? ""
                        let meaning = entry["meaning"] ?? ""
                        let cell = CGRect(x: margin, y: y, width: page.width - margin * 2, height: 100)
                        UIColor(white: 0.99, alpha: 1).setFill()
                        UIBezierPath(roundedRect: cell, cornerRadius: 12).fill()
                        UIColor(red: 0.96, green: 0.94, blue: 0.88, alpha: 1).setStroke()
                        UIBezierPath(roundedRect: cell, cornerRadius: 12).stroke()

                        (character as NSString).draw(
                            in: CGRect(x: cell.minX + 12, y: cell.minY + 8, width: 70, height: 70),
                            withAttributes: [.font: UIFont.systemFont(ofSize: 52), .foregroundColor: ink]
                        )
                        ("\(reading) · \(meaning)" as NSString).draw(
                            in: CGRect(x: cell.minX + 86, y: cell.minY + 24, width: 150, height: 52),
                            withAttributes: [.font: UIFont.systemFont(ofSize: 10), .foregroundColor: soft]
                        )

                        // Three practice boxes: a faint copy, then two empty.
                        for box in 0..<3 {
                            let size: CGFloat = 62
                            let x = cell.maxX - 10 - CGFloat(3 - box) * (size + 8)
                            let boxRect = CGRect(x: x, y: cell.minY + 18, width: size, height: size)
                            UIColor(white: 1, alpha: 1).setFill()
                            UIBezierPath(rect: boxRect).fill()
                            grid.setStroke()
                            UIBezierPath(rect: boxRect).stroke()
                            let guide = UIColor(red: 0.55, green: 0.55, blue: 0.52, alpha: 0.28)
                            guide.setStroke()
                            let path = UIBezierPath()
                            path.move(to: CGPoint(x: boxRect.midX, y: boxRect.minY))
                            path.addLine(to: CGPoint(x: boxRect.midX, y: boxRect.maxY))
                            path.move(to: CGPoint(x: boxRect.minX, y: boxRect.midY))
                            path.addLine(to: CGPoint(x: boxRect.maxX, y: boxRect.midY))
                            path.stroke()
                            if box == 0 {
                                (character as NSString).draw(
                                    in: boxRect.insetBy(dx: 9, dy: 2),
                                    withAttributes: [.font: UIFont.systemFont(ofSize: 42), .foregroundColor: guide]
                                )
                            }
                        }
                        y += 112
                        index += 1
                    }

                    ("Write it from memory. The guide fades; the hand remembers." as NSString).draw(
                        in: CGRect(x: margin, y: page.height - 36, width: page.width - margin * 2, height: 18),
                        withAttributes: [.font: UIFont.systemFont(ofSize: 9), .foregroundColor: soft]
                    )
                }
            }
            return target.path
        } catch {
            return nil
        }
    }
}
