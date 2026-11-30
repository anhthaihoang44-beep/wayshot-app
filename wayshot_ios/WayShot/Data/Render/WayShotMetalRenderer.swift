import MetalKit
import SwiftUI
import simd

/// Memory layout strictly matching `Uniforms` in WayShotShaders.metal (4-byte scalars only).
public struct MetalUniforms {
    public var brightness: Float = 0.0
    public var contrast: Float = 1.0
    public var saturation: Float = 1.0
    public var warmth: Float = 0.0
    public var highlights: Float = 0.0
    public var shadows: Float = 0.0
    public var sharpen: Float = 0.0

    public var hasPreset: Int32 = 0
    public var presetIntensity: Float = 1.0
    public var presetSaturation: Float = 0.0
    public var presetContrast: Float = 0.0
    public var presetWarmth: Float = 0.0
    public var presetFade: Float = 0.0
    public var presetShadowTintR: Float = 0.0
    public var presetShadowTintG: Float = 0.0
    public var presetShadowTintB: Float = 0.0
    public var presetHighlightTintR: Float = 0.0
    public var presetHighlightTintG: Float = 0.0
    public var presetHighlightTintB: Float = 0.0
    public var presetGrain: Float = 0.0

    public var grainIntensity: Float = 0.0
    public var dustIntensity: Float = 0.0
    public var leaksIntensity: Float = 0.0
    public var glowIntensity: Float = 0.0
    public var chromaIntensity: Float = 0.0
    public var vhsIntensity: Float = 0.0

    public var hasCurves: Int32 = 0
    public var hasHsl: Int32 = 0

    public var borderType: Int32 = 0
    public var borderWidth: Float = 0.0
    public var splitX: Float = -1.0
    public var isComparingOriginal: Int32 = 0
    public var texelSizeX: Float = 1.0 / 1080.0
    public var texelSizeY: Float = 1.0 / 1440.0

    public var cropOffsetX: Float = 0.0
    public var cropOffsetY: Float = 0.0
    public var cropScaleX: Float = 1.0
    public var cropScaleY: Float = 1.0
    public var rotationQuarterTurns: Int32 = 0
    public var flipH: Int32 = 0
    public var flipV: Int32 = 0

    public init() {}
}

public final class WayShotMetalRenderer: NSObject, MTKViewDelegate {

    public let device: MTLDevice
    private let commandQueue: MTLCommandQueue?
    private let pipelineState: MTLRenderPipelineState?
    private let samplerState: MTLSamplerState?

    private var currentTexture: MTLTexture?
    private var curvesTexture: MTLTexture?
    private weak var lastSourceImage: UIImage?
    private var lastCurves: Curves?

    public var state: EditState = EditState()
    public var preset: Preset? = nil
    public var isComparingOriginal: Bool = false
    public var splitPosition: Float = -1.0

    private var vertexBuffer: MTLBuffer?
    private var texCoordBuffer: MTLBuffer?

    public init?(device: MTLDevice) {
        self.device = device
        self.commandQueue = device.makeCommandQueue()
        self.pipelineState = Self.makeRenderPipeline(device: device)
        self.samplerState = Self.makeSamplerState(device: device)
        super.init()

        if let quads = Self.makeQuadBuffers(device: device) {
            self.vertexBuffer = quads.vertex
            self.texCoordBuffer = quads.texCoord
        }
        self.curvesTexture = Self.makeCurvesTexture(device: device, curves: Curves())
    }

    public func setSourceImageIfNeeded(_ image: UIImage) {
        guard lastSourceImage !== image else { return }
        lastSourceImage = image
        currentTexture = Self.makeTexture(from: image, device: device)
    }

    public func mtkView(_ view: MTKView, drawableSizeWillChange size: CGSize) {}

    public func draw(in view: MTKView) {
        guard let drawable = view.currentDrawable,
              let renderPassDesc = view.currentRenderPassDescriptor,
              let pipelineState = pipelineState,
              let samplerState = samplerState,
              let texture = currentTexture,
              let commandBuffer = commandQueue?.makeCommandBuffer() else {
            return
        }

        if lastCurves != state.curves {
            lastCurves = state.curves
            if let curvesTex = curvesTexture {
                Self.updateCurvesTexture(curvesTex, curves: state.curves)
            }
        }

        guard let encoder = commandBuffer.makeRenderCommandEncoder(descriptor: renderPassDesc) else {
            return
        }

        let sourceSize = CGSize(width: texture.width, height: texture.height)
        var uniforms = Self.buildUniforms(
            state: state,
            preset: preset,
            isComparingOriginal: isComparingOriginal,
            splitPosition: splitPosition,
            sourceSize: sourceSize
        )
        var hslArray = Self.buildHslBuffer(hsl: state.hsl)

        encoder.setRenderPipelineState(pipelineState)
        encoder.setVertexBuffer(vertexBuffer, offset: 0, index: 0)
        encoder.setVertexBuffer(texCoordBuffer, offset: 0, index: 1)
        encoder.setFragmentTexture(texture, index: 0)
        encoder.setFragmentTexture(curvesTexture, index: 1)
        encoder.setFragmentSamplerState(samplerState, index: 0)
        encoder.setFragmentBytes(&uniforms, length: MemoryLayout<MetalUniforms>.stride, index: 0)
        encoder.setFragmentBytes(&hslArray, length: hslArray.count * MemoryLayout<SIMD4<Float>>.stride, index: 1)

        encoder.drawPrimitives(type: .triangleStrip, vertexStart: 0, vertexCount: 4)
        encoder.endEncoding()

        commandBuffer.present(drawable)
        commandBuffer.commit()
    }

    // MARK: - Shared GPU Helpers (Preview & Headless Export)

    public static func makeRenderPipeline(device: MTLDevice) -> MTLRenderPipelineState? {
        guard let library = device.makeDefaultLibrary(),
              let vertexFunc = library.makeFunction(name: "vertexShader"),
              let fragmentFunc = library.makeFunction(name: "fragmentShader") else {
            return nil
        }

        let descriptor = MTLRenderPipelineDescriptor()
        descriptor.vertexFunction = vertexFunc
        descriptor.fragmentFunction = fragmentFunc
        descriptor.colorAttachments[0].pixelFormat = .bgra8Unorm

        return try? device.makeRenderPipelineState(descriptor: descriptor)
    }

    public static func makeSamplerState(device: MTLDevice) -> MTLSamplerState? {
        let descriptor = MTLSamplerDescriptor()
        descriptor.minFilter = .linear
        descriptor.magFilter = .linear
        descriptor.sAddressMode = .clampToEdge
        descriptor.tAddressMode = .clampToEdge
        return device.makeSamplerState(descriptor: descriptor)
    }

    public static func makeQuadBuffers(device: MTLDevice) -> (vertex: MTLBuffer, texCoord: MTLBuffer)? {
        let vertices: [Float] = [
            -1.0, -1.0,
             1.0, -1.0,
            -1.0,  1.0,
             1.0,  1.0
        ]
        let texCoords: [Float] = [
            0.0, 1.0,
            1.0, 1.0,
            0.0, 0.0,
            1.0, 0.0
        ]
        guard let vBuf = device.makeBuffer(bytes: vertices, length: vertices.count * MemoryLayout<Float>.stride, options: []),
              let tBuf = device.makeBuffer(bytes: texCoords, length: texCoords.count * MemoryLayout<Float>.stride, options: []) else {
            return nil
        }
        return (vBuf, tBuf)
    }

    public static func makeTexture(from image: UIImage, device: MTLDevice) -> MTLTexture? {
        let normalized = ImageIOHelper.normalizedUpOrientation(image)
        guard let cgImage = normalized.cgImage else { return nil }

        let width = cgImage.width
        let height = cgImage.height
        guard width > 0, height > 0 else { return nil }

        // Render into canonical 8-bit BGRA sRGB memory so Display P3 / 16-bit / HEIC images always upload cleanly
        let bytesPerRow = width * 4
        var pixelData = [UInt8](repeating: 0, count: bytesPerRow * height)
        guard let colorSpace = CGColorSpace(name: CGColorSpace.sRGB),
              let context = CGContext(
                  data: &pixelData,
                  width: width,
                  height: height,
                  bitsPerComponent: 8,
                  bytesPerRow: bytesPerRow,
                  space: colorSpace,
                  bitmapInfo: CGImageAlphaInfo.premultipliedFirst.rawValue | CGBitmapInfo.byteOrder32Little.rawValue
              ) else {
            return nil
        }

        context.draw(cgImage, in: CGRect(x: 0, y: 0, width: width, height: height))

        let desc = MTLTextureDescriptor.texture2DDescriptor(
            pixelFormat: .bgra8Unorm,
            width: width,
            height: height,
            mipmapped: false
        )
        desc.usage = [.shaderRead]
        guard let texture = device.makeTexture(descriptor: desc) else { return nil }
        texture.replace(
            region: MTLRegionMake2D(0, 0, width, height),
            mipmapLevel: 0,
            withBytes: pixelData,
            bytesPerRow: bytesPerRow
        )
        return texture
    }

    public static func makeCurvesTexture(device: MTLDevice, curves: Curves) -> MTLTexture? {
        let desc = MTLTextureDescriptor.texture2DDescriptor(
            pixelFormat: .rgba8Unorm,
            width: 256,
            height: 1,
            mipmapped: false
        )
        desc.usage = [.shaderRead]
        guard let texture = device.makeTexture(descriptor: desc) else { return nil }
        updateCurvesTexture(texture, curves: curves)
        return texture
    }

    public static func updateCurvesTexture(_ texture: MTLTexture, curves: Curves) {
        let lut = buildCurvesLUTData(curves: curves)
        texture.replace(
            region: MTLRegionMake2D(0, 0, 256, 1),
            mipmapLevel: 0,
            withBytes: lut,
            bytesPerRow: 256 * 4
        )
    }

    public static func buildCurvesLUTData(curves: Curves) -> [UInt8] {
        var data = [UInt8](repeating: 255, count: 256 * 4)
        for i in 0..<256 {
            let x = Float(i) / 255.0
            let master = WayShotCoreImagePipeline.evaluateCurve(points: curves.rgb, value: x)
            let r = WayShotCoreImagePipeline.evaluateCurve(points: curves.red, value: master)
            let g = WayShotCoreImagePipeline.evaluateCurve(points: curves.green, value: master)
            let b = WayShotCoreImagePipeline.evaluateCurve(points: curves.blue, value: master)

            let offset = i * 4
            data[offset] = UInt8(max(0, min(255, Int(round(r * 255.0)))))
            data[offset + 1] = UInt8(max(0, min(255, Int(round(g * 255.0)))))
            data[offset + 2] = UInt8(max(0, min(255, Int(round(b * 255.0)))))
            data[offset + 3] = 255
        }
        return data
    }

    public static func buildHslBuffer(hsl: HslAdjustment) -> [SIMD4<Float>] {
        return HslBand.allCases.map { band in
            let ch = hsl.bands[band] ?? HslChannel()
            return SIMD4<Float>(ch.hue, ch.saturation, ch.luminance, 0.0)
        }
    }

    public static func cropLayout(for sourceSize: CGSize, crop: CropTransform) -> (
        outputSize: CGSize,
        offsetX: Float,
        offsetY: Float,
        scaleX: Float,
        scaleY: Float,
        quarterTurns: Int32
    ) {
        let turns = ((crop.rotationDegrees / 90) % 4 + 4) % 4
        let effW = (turns % 2 == 1) ? sourceSize.height : sourceSize.width
        let effH = (turns % 2 == 1) ? sourceSize.width : sourceSize.height
        guard effW > 0, effH > 0 else {
            return (sourceSize, 0, 0, 1, 1, Int32(turns))
        }

        guard let targetRatio = crop.aspectRatio.ratio, targetRatio > 0 else {
            return (CGSize(width: effW, height: effH), 0, 0, 1, 1, Int32(turns))
        }

        let effRatio = Float(effW / effH)
        var scaleX: Float = 1.0
        var scaleY: Float = 1.0
        if effRatio > targetRatio {
            scaleX = targetRatio / effRatio
        } else if effRatio < targetRatio {
            scaleY = effRatio / targetRatio
        }
        let offsetX = (1.0 - scaleX) * 0.5
        let offsetY = (1.0 - scaleY) * 0.5
        let outW = max(1.0, round(effW * CGFloat(scaleX)))
        let outH = max(1.0, round(effH * CGFloat(scaleY)))
        return (CGSize(width: outW, height: outH), offsetX, offsetY, scaleX, scaleY, Int32(turns))
    }

    public static func buildUniforms(
        state: EditState,
        preset: Preset?,
        isComparingOriginal: Bool,
        splitPosition: Float,
        sourceSize: CGSize
    ) -> MetalUniforms {
        var uniforms = MetalUniforms()
        let adj = state.adjustments
        uniforms.brightness = adj.brightness / 250.0
        uniforms.contrast = 1.0 + adj.contrast / 100.0
        uniforms.saturation = 1.0 + adj.saturation / 100.0
        uniforms.warmth = adj.warmth / 500.0
        uniforms.highlights = adj.highlights / 300.0
        uniforms.shadows = adj.shadows / 300.0
        uniforms.sharpen = adj.sharpen / 100.0

        if let p = preset, state.presetIntensity > 0.001 {
            uniforms.hasPreset = 1
            uniforms.presetIntensity = state.presetIntensity
            uniforms.presetSaturation = p.saturation
            uniforms.presetContrast = p.contrast
            uniforms.presetWarmth = p.warmth
            uniforms.presetFade = p.fade
            uniforms.presetShadowTintR = p.shadowTint.indices.contains(0) ? p.shadowTint[0] : 0
            uniforms.presetShadowTintG = p.shadowTint.indices.contains(1) ? p.shadowTint[1] : 0
            uniforms.presetShadowTintB = p.shadowTint.indices.contains(2) ? p.shadowTint[2] : 0
            uniforms.presetHighlightTintR = p.highlightTint.indices.contains(0) ? p.highlightTint[0] : 0
            uniforms.presetHighlightTintG = p.highlightTint.indices.contains(1) ? p.highlightTint[1] : 0
            uniforms.presetHighlightTintB = p.highlightTint.indices.contains(2) ? p.highlightTint[2] : 0
            uniforms.presetGrain = p.grain
        } else {
            uniforms.hasPreset = 0
        }

        uniforms.grainIntensity = state.effects.grain / 100.0
        uniforms.dustIntensity = state.effects.dust / 100.0
        uniforms.leaksIntensity = state.effects.leaks / 100.0
        uniforms.glowIntensity = state.effects.glow / 100.0
        uniforms.chromaIntensity = state.effects.chroma / 100.0
        uniforms.vhsIntensity = state.effects.vhs / 100.0

        uniforms.hasCurves = state.curves.isLinear() ? 0 : 1
        uniforms.hasHsl = state.hsl.isDefault() ? 0 : 1

        switch state.border.type {
        case .none: uniforms.borderType = 0
        case .polaroid: uniforms.borderType = 1
        case .filmStrip: uniforms.borderType = 2
        case .minimalWhite: uniforms.borderType = 3
        case .minimalBlack: uniforms.borderType = 4
        }
        uniforms.borderWidth = state.border.widthPercent
        uniforms.splitX = splitPosition
        uniforms.isComparingOriginal = isComparingOriginal ? 1 : 0
        uniforms.texelSizeX = sourceSize.width > 0 ? Float(1.0 / sourceSize.width) : (1.0 / 1080.0)
        uniforms.texelSizeY = sourceSize.height > 0 ? Float(1.0 / sourceSize.height) : (1.0 / 1440.0)

        let layout = cropLayout(for: sourceSize, crop: state.crop)
        uniforms.cropOffsetX = layout.offsetX
        uniforms.cropOffsetY = layout.offsetY
        uniforms.cropScaleX = layout.scaleX
        uniforms.cropScaleY = layout.scaleY
        uniforms.rotationQuarterTurns = layout.quarterTurns
        uniforms.flipH = state.crop.flipHorizontal ? 1 : 0
        uniforms.flipV = state.crop.flipVertical ? 1 : 0

        return uniforms
    }

    public static func renderOffscreen(
        image: UIImage,
        state: EditState,
        preset: Preset?
    ) -> UIImage? {
        guard let device = MTLCreateSystemDefaultDevice(),
              let queue = device.makeCommandQueue(),
              let pipeline = makeRenderPipeline(device: device),
              let sampler = makeSamplerState(device: device),
              let quads = makeQuadBuffers(device: device),
              let srcTex = makeTexture(from: image, device: device),
              let curvesTex = makeCurvesTexture(device: device, curves: state.curves) else {
            return nil
        }

        let srcSize = CGSize(width: srcTex.width, height: srcTex.height)
        let layout = cropLayout(for: srcSize, crop: state.crop)
        let outW = max(1, Int(layout.outputSize.width))
        let outH = max(1, Int(layout.outputSize.height))

        let outDesc = MTLTextureDescriptor.texture2DDescriptor(
            pixelFormat: .bgra8Unorm,
            width: outW,
            height: outH,
            mipmapped: false
        )
        outDesc.usage = [.renderTarget, .shaderRead]
        guard let outTex = device.makeTexture(descriptor: outDesc) else { return nil }

        let passDesc = MTLRenderPassDescriptor()
        passDesc.colorAttachments[0].texture = outTex
        passDesc.colorAttachments[0].loadAction = .clear
        passDesc.colorAttachments[0].storeAction = .store
        passDesc.colorAttachments[0].clearColor = MTLClearColor(red: 0, green: 0, blue: 0, alpha: 1)

        guard let cmdBuf = queue.makeCommandBuffer(),
              let encoder = cmdBuf.makeRenderCommandEncoder(descriptor: passDesc) else {
            return nil
        }

        var uniforms = buildUniforms(
            state: state,
            preset: preset,
            isComparingOriginal: false,
            splitPosition: -1.0,
            sourceSize: srcSize
        )
        var hslArray = buildHslBuffer(hsl: state.hsl)

        encoder.setRenderPipelineState(pipeline)
        encoder.setVertexBuffer(quads.vertex, offset: 0, index: 0)
        encoder.setVertexBuffer(quads.texCoord, offset: 0, index: 1)
        encoder.setFragmentTexture(srcTex, index: 0)
        encoder.setFragmentTexture(curvesTex, index: 1)
        encoder.setFragmentSamplerState(sampler, index: 0)
        encoder.setFragmentBytes(&uniforms, length: MemoryLayout<MetalUniforms>.stride, index: 0)
        encoder.setFragmentBytes(&hslArray, length: hslArray.count * MemoryLayout<SIMD4<Float>>.stride, index: 1)
        encoder.drawPrimitives(type: .triangleStrip, vertexStart: 0, vertexCount: 4)
        encoder.endEncoding()

        cmdBuf.commit()
        cmdBuf.waitUntilCompleted()

        let bytesPerRow = outW * 4
        var outBytes = [UInt8](repeating: 0, count: bytesPerRow * outH)
        outTex.getBytes(&outBytes, bytesPerRow: bytesPerRow, from: MTLRegionMake2D(0, 0, outW, outH), mipmapLevel: 0)

        let data = Data(outBytes)
        guard let provider = CGDataProvider(data: data as CFData),
              let colorSpace = CGColorSpace(name: CGColorSpace.sRGB),
              let cgImage = CGImage(
                  width: outW,
                  height: outH,
                  bitsPerComponent: 8,
                  bitsPerPixel: 32,
                  bytesPerRow: bytesPerRow,
                  space: colorSpace,
                  bitmapInfo: CGBitmapInfo(rawValue: CGImageAlphaInfo.noneSkipFirst.rawValue | CGBitmapInfo.byteOrder32Little.rawValue),
                  provider: provider,
                  decode: nil,
                  shouldInterpolate: true,
                  intent: .defaultIntent
              ) else {
            return nil
        }

        return UIImage(cgImage: cgImage, scale: 1.0, orientation: .up)
    }
}

public struct MetalPreviewView: UIViewRepresentable {
    public let sourceImage: UIImage
    public let editState: EditState
    public let preset: Preset?
    public let isComparingOriginal: Bool
    public let splitPosition: Float

    public init(
        sourceImage: UIImage,
        editState: EditState,
        preset: Preset?,
        isComparingOriginal: Bool,
        splitPosition: Float
    ) {
        self.sourceImage = sourceImage
        self.editState = editState
        self.preset = preset
        self.isComparingOriginal = isComparingOriginal
        self.splitPosition = splitPosition
    }

    public func makeCoordinator() -> Coordinator {
        Coordinator()
    }

    public func makeUIView(context: Context) -> MTKView {
        let mtkView = MTKView()
        if let device = MTLCreateSystemDefaultDevice(),
           let renderer = WayShotMetalRenderer(device: device) {
            mtkView.device = device
            mtkView.colorPixelFormat = .bgra8Unorm
            mtkView.clearColor = MTLClearColor(red: 0, green: 0, blue: 0, alpha: 1)
            mtkView.isPaused = true
            mtkView.enableSetNeedsDisplay = true
            mtkView.framebufferOnly = false
            mtkView.delegate = renderer
            context.coordinator.renderer = renderer

            renderer.setSourceImageIfNeeded(sourceImage)
            renderer.state = editState
            renderer.preset = preset
            renderer.isComparingOriginal = isComparingOriginal
            renderer.splitPosition = splitPosition
            mtkView.setNeedsDisplay()
        }
        return mtkView
    }

    public func updateUIView(_ mtkView: MTKView, context: Context) {
        guard let renderer = context.coordinator.renderer else { return }
        renderer.setSourceImageIfNeeded(sourceImage)
        renderer.state = editState
        renderer.preset = preset
        renderer.isComparingOriginal = isComparingOriginal
        renderer.splitPosition = splitPosition
        mtkView.setNeedsDisplay()
    }

    public final class Coordinator {
        public var renderer: WayShotMetalRenderer?
    }
}
