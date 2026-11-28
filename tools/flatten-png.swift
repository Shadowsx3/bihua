import Foundation
import CoreGraphics
import ImageIO
import UniformTypeIdentifiers

func flatten(_ path: String) {
    let url = URL(fileURLWithPath: path) as CFURL
    guard let src = CGImageSourceCreateWithURL(url, nil),
          let img = CGImageSourceCreateImageAtIndex(src, 0, nil) else { return }
    let w = img.width, h = img.height
    let cs = CGColorSpaceCreateDeviceRGB()
    // Use the image's own top-left pixel so any transparent corner blends in.
    var probe = [UInt8](repeating: 0, count: 4)
    if let ctx = CGContext(data: &probe, width: 1, height: 1, bitsPerComponent: 8,
                           bytesPerRow: 4, space: cs,
                           bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue) {
        ctx.draw(img, in: CGRect(x: 0, y: 0, width: 1, height: 1))
    }
    let r = CGFloat(probe[0]) / 255, g = CGFloat(probe[1]) / 255, b = CGFloat(probe[2]) / 255
    let bytesPerRow = w * 4
    var data = [UInt8](repeating: 0, count: bytesPerRow * h)
    guard let ctx = CGContext(data: &data, width: w, height: h, bitsPerComponent: 8,
                              bytesPerRow: bytesPerRow, space: cs,
                              bitmapInfo: CGImageAlphaInfo.noneSkipLast.rawValue) else { return }
    ctx.setFillColor(CGColor(red: r, green: g, blue: b, alpha: 1))
    ctx.fill(CGRect(x: 0, y: 0, width: w, height: h))
    ctx.draw(img, in: CGRect(x: 0, y: 0, width: w, height: h))
    guard let out = ctx.makeImage(),
          let dest = CGImageDestinationCreateWithURL(url, UTType.png.identifier as CFString, 1, nil) else { return }
    CGImageDestinationAddImage(dest, out, nil)
    _ = CGImageDestinationFinalize(dest)
    print("flattened \(path)")
}
for p in CommandLine.arguments.dropFirst() { flatten(p) }
