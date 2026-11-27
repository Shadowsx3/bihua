import Foundation
import CoreGraphics
import ImageIO
import UniformTypeIdentifiers

func load(_ path: String) -> (CGImage, Int, Int) {
    let url = URL(fileURLWithPath: path) as CFURL
    guard let src = CGImageSourceCreateWithURL(url, nil),
          let img = CGImageSourceCreateImageAtIndex(src, 0, nil) else {
        fatalError("cannot load \(path)")
    }
    return (img, img.width, img.height)
}

func process(_ path: String) {
    let (img, w, h) = load(path)
    let bytesPerRow = w * 4
    var data = [UInt8](repeating: 0, count: bytesPerRow * h)
    let cs = CGColorSpaceCreateDeviceRGB()
    guard let ctx = CGContext(data: &data, width: w, height: h, bitsPerComponent: 8,
                              bytesPerRow: bytesPerRow, space: cs,
                              bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue) else {
        fatalError("ctx")
    }
    ctx.draw(img, in: CGRect(x: 0, y: 0, width: w, height: h))

    func isBackground(_ x: Int, _ y: Int) -> Bool {
        let i = y * bytesPerRow + x * 4
        let r = Int(data[i]), g = Int(data[i+1]), b = Int(data[i+2]), a = Int(data[i+3])
        if a < 8 { return true }
        // white paper corners and the cream icon tile
        return r >= 238 && g >= 232 && b >= 205
    }
    var seen = [Bool](repeating: false, count: w * h)
    var queue = [(Int, Int)]()
    func push(_ x: Int, _ y: Int) {
        guard x >= 0, y >= 0, x < w, y < h else { return }
        let k = y * w + x
        if seen[k] { return }
        if !isBackground(x, y) { return }
        seen[k] = true
        queue.append((x, y))
    }
    for x in 0..<w { push(x, 0); push(x, h-1) }
    for y in 0..<h { push(0, y); push(w-1, y) }
    var head = 0
    while head < queue.count {
        let (x, y) = queue[head]; head += 1
        push(x-1, y); push(x+1, y); push(x, y-1); push(x, y+1)
    }
    for (x, y) in queue {
        let i = y * bytesPerRow + x * 4
        data[i] = 0; data[i+1] = 0; data[i+2] = 0; data[i+3] = 0
    }
    guard let out = ctx.makeImage() else { fatalError("out") }
    let url = URL(fileURLWithPath: path) as CFURL
    guard let dest = CGImageDestinationCreateWithURL(url, UTType.png.identifier as CFString, 1, nil) else {
        fatalError("dest")
    }
    CGImageDestinationAddImage(dest, out, nil)
    guard CGImageDestinationFinalize(dest) else { fatalError("write") }
    print("cleared \(path) background pixels=\(queue.count)")
}

for name in ["LaunchMark.png", "LaunchMark@2x.png", "LaunchMark@3x.png"] {
    process("iosApp/Bihua/Assets.xcassets/LaunchMark.imageset/\(name)")
}
