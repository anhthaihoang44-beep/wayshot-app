#include <metal_stdlib>
using namespace metal;

struct VertexOutput {
    float4 position [[position]];
    float2 texCoords;
};

struct Uniforms {
    // Basic Adjustments (all 4-byte scalars for exact Swift/Metal struct alignment)
    float brightness;   // b / 250.0
    float contrast;     // 1.0 + c / 100.0
    float saturation;   // 1.0 + s / 100.0
    float warmth;       // w / 500.0
    float highlights;   // h / 300.0
    float shadows;      // s / 300.0
    float sharpen;      // 0.0 to 1.0

    // Preset Filter
    int hasPreset;
    float presetIntensity;
    float presetSaturation;
    float presetContrast;
    float presetWarmth;
    float presetFade;
    float presetShadowTintR;
    float presetShadowTintG;
    float presetShadowTintB;
    float presetHighlightTintR;
    float presetHighlightTintG;
    float presetHighlightTintB;
    float presetGrain;

    // Effects
    float grainIntensity;
    float dustIntensity;
    float leaksIntensity;
    float glowIntensity;
    float chromaIntensity;
    float vhsIntensity;

    // Curves & HSL toggles
    int hasCurves;
    int hasHsl;

    // Border
    int borderType;     // 0: None, 1: Polaroid, 2: Film Strip, 3: White, 4: Black
    float borderWidth;

    // Interactive Before / After Split Slider (-1.0 = disabled, 0.0..1.0 = split position)
    float splitX;
    int isComparingOriginal;

    // Texture texel size
    float texelSizeX;
    float texelSizeY;

    // Crop & Transform
    float cropOffsetX;
    float cropOffsetY;
    float cropScaleX;
    float cropScaleY;
    int rotationQuarterTurns; // 0, 1, 2, 3 (clockwise 90 deg steps)
    int flipH;
    int flipV;
};

vertex VertexOutput vertexShader(uint vertexID [[vertex_id]],
                                 constant float2 *positions [[buffer(0)]],
                                 constant float2 *texCoords [[buffer(1)]]) {
    VertexOutput out;
    out.position = float4(positions[vertexID], 0.0, 1.0);
    out.texCoords = texCoords[vertexID];
    return out;
}

static float getLuma(float3 color) {
    return dot(color, float3(0.2126, 0.7152, 0.0722));
}

static float randNoise(float2 co) {
    return fract(sin(dot(co.xy, float2(12.9898, 78.233))) * 43758.5453);
}

static float2 mapOutputUVToSourceUV(float2 uv, constant Uniforms &u) {
    float2 eff = float2(
        u.cropOffsetX + uv.x * u.cropScaleX,
        u.cropOffsetY + uv.y * u.cropScaleY
    );
    if (u.flipH == 1) eff.x = 1.0 - eff.x;
    if (u.flipV == 1) eff.y = 1.0 - eff.y;

    if (u.rotationQuarterTurns == 1) {
        return float2(eff.y, 1.0 - eff.x);
    } else if (u.rotationQuarterTurns == 2) {
        return float2(1.0 - eff.x, 1.0 - eff.y);
    } else if (u.rotationQuarterTurns == 3) {
        return float2(1.0 - eff.y, eff.x);
    }
    return eff;
}

static float3 rgbToHsl(float3 c) {
    float maxVal = max(c.r, max(c.g, c.b));
    float minVal = min(c.r, min(c.g, c.b));
    float delta = maxVal - minVal;
    float h = 0.0;
    float s = 0.0;
    float l = (maxVal + minVal) * 0.5;

    if (delta > 0.0001) {
        s = l > 0.5 ? delta / (2.0 - maxVal - minVal) : delta / (maxVal + minVal);
        if (maxVal == c.r) {
            h = ((c.g - c.b) / delta) + (c.g < c.b ? 6.0 : 0.0);
        } else if (maxVal == c.g) {
            h = ((c.b - c.r) / delta) + 2.0;
        } else {
            h = ((c.r - c.g) / delta) + 4.0;
        }
        h *= 60.0;
    }
    return float3(h, s, l);
}

static float hueToRgb(float p, float q, float t) {
    float tc = t;
    if (tc < 0.0) tc += 1.0;
    if (tc > 1.0) tc -= 1.0;
    if (tc < 1.0 / 6.0) return p + (q - p) * 6.0 * tc;
    if (tc < 0.5) return q;
    if (tc < 2.0 / 3.0) return p + (q - p) * (2.0 / 3.0 - tc) * 6.0;
    return p;
}

static float3 hslToRgb(float3 hsl) {
    float h = hsl.x;
    float s = hsl.y;
    float l = hsl.z;
    if (s < 0.0001) return float3(l);

    float q = l < 0.5 ? l * (1.0 + s) : l + s - l * s;
    float p = 2.0 * l - q;
    float hk = h / 360.0;
    return float3(
        hueToRgb(p, q, hk + 1.0 / 3.0),
        hueToRgb(p, q, hk),
        hueToRgb(p, q, hk - 1.0 / 3.0)
    );
}

static int bandIndexForHue(float hue) {
    float h = fmod(hue, 360.0);
    if (h < 0.0) h += 360.0;
    if (h >= 345.0 || h < 15.0) return 0; // red
    if (h < 45.0) return 1;               // orange
    if (h < 75.0) return 2;               // yellow
    if (h < 165.0) return 3;              // green
    if (h < 195.0) return 4;              // aqua
    if (h < 255.0) return 5;              // blue
    if (h < 285.0) return 6;              // purple
    return 7;                             // magenta
}

fragment float4 fragmentShader(VertexOutput in [[stage_in]],
                               texture2d<float, access::sample> uTexture [[texture(0)]],
                               texture2d<float, access::sample> uCurvesTexture [[texture(1)]],
                               sampler uSampler [[sampler(0)]],
                               constant Uniforms &u [[buffer(0)]],
                               constant float4 *hslBands [[buffer(1)]]) {
    float2 outUV = in.texCoords;
    float2 uv = mapOutputUVToSourceUV(outUV, u);

    if (u.isComparingOriginal == 1) {
        return float4(uTexture.sample(uSampler, uv).rgb, 1.0);
    }

    // 1. Chroma / Prism effect (radial RGB separation)
    float3 col;
    if (u.chromaIntensity > 0.001) {
        float2 dir = outUV - 0.5;
        float dist = length(dir);
        float offset = u.chromaIntensity * 0.018 * dist;
        float2 uvR = mapOutputUVToSourceUV(clamp(outUV + dir * offset, 0.0, 1.0), u);
        float2 uvB = mapOutputUVToSourceUV(clamp(outUV - dir * offset, 0.0, 1.0), u);
        float r = uTexture.sample(uSampler, uvR).r;
        float g = uTexture.sample(uSampler, uv).g;
        float b = uTexture.sample(uSampler, uvB).b;
        col = float3(r, g, b);
    } else {
        col = uTexture.sample(uSampler, uv).rgb;
    }

    // Soft Glow / Halation Diffusion (resolution-independent UV radius)
    if (u.glowIntensity > 0.001) {
        float2 spread = float2(0.0045, 0.0045);
        float3 blur = (
            uTexture.sample(uSampler, clamp(uv + float2(spread.x, 0.0), 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv - float2(spread.x, 0.0), 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv + float2(0.0, spread.y), 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv - float2(0.0, spread.y), 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv + spread, 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv - spread, 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv + float2(spread.x, -spread.y), 0.0, 1.0)).rgb +
            uTexture.sample(uSampler, clamp(uv + float2(-spread.x, spread.y), 0.0, 1.0)).rgb
        ) * 0.125;
        float brightMask = smoothstep(0.35, 1.0, getLuma(blur));
        float3 screenGlow = 1.0 - (1.0 - col) * (1.0 - blur * brightMask);
        col = mix(col, screenGlow, u.glowIntensity * 0.65);
    }

    // Sharpen
    if (u.sharpen > 0.001) {
        float2 t = float2(u.texelSizeX, u.texelSizeY);
        float3 n = uTexture.sample(uSampler, uv + float2(0.0, -t.y)).rgb;
        float3 s = uTexture.sample(uSampler, uv + float2(0.0, t.y)).rgb;
        float3 e = uTexture.sample(uSampler, uv + float2(t.x, 0.0)).rgb;
        float3 w = uTexture.sample(uSampler, uv + float2(-t.x, 0.0)).rgb;
        float3 edge = 4.0 * col - n - s - e - w;
        col = clamp(col + edge * (u.sharpen * 0.5), 0.0, 1.0);
    }

    // 2. Basic Adjustments
    float luma = getLuma(col);
    col += u.brightness;
    col = (col - 0.5) * u.contrast + 0.5;
    col.r += u.warmth;
    col.b -= u.warmth;

    float shadowCoeff = (1.0 - luma) * (1.0 - luma);
    float highlightCoeff = luma * luma;
    col += u.shadows * shadowCoeff + u.highlights * highlightCoeff;

    luma = getLuma(col);
    col = mix(float3(luma), col, u.saturation);
    col = clamp(col, 0.0, 1.0);

    // 3. Curves LUT
    if (u.hasCurves == 1) {
        col.r = uCurvesTexture.sample(uSampler, float2(col.r, 0.5)).r;
        col.g = uCurvesTexture.sample(uSampler, float2(col.g, 0.5)).g;
        col.b = uCurvesTexture.sample(uSampler, float2(col.b, 0.5)).b;
    }

    // 4. 8-Band HSL Fine Color Grading
    if (u.hasHsl == 1) {
        float3 hsl = rgbToHsl(col);
        int band = bandIndexForHue(hsl.x);
        float4 adjBand = hslBands[band];
        if (abs(adjBand.x) > 0.001 || abs(adjBand.y) > 0.001 || abs(adjBand.z) > 0.001) {
            float newH = fmod(hsl.x + adjBand.x, 360.0);
            if (newH < 0.0) newH += 360.0;
            float newS = clamp(hsl.y * (1.0 + adjBand.y / 100.0), 0.0, 1.0);
            float newL = clamp(hsl.z + adjBand.z / 200.0, 0.0, 1.0);
            col = hslToRgb(float3(newH, newS, newL));
        }
    }

    float3 adjustedCol = col;

    // 5. Preset Filter
    if (u.hasPreset == 1) {
        float3 pCol = adjustedCol;
        float pLuma = getLuma(pCol);

        pCol = mix(float3(pLuma), pCol, 1.0 + u.presetSaturation / 100.0);
        pCol = (pCol - 0.5) * (1.0 + u.presetContrast / 100.0) + 0.5;
        pCol.r += u.presetWarmth / 500.0;
        pCol.b -= u.presetWarmth / 500.0;
        pCol = pCol * (1.0 - u.presetFade) + u.presetFade;

        float sWeight = (1.0 - pLuma) * (1.0 - pLuma);
        float hWeight = pLuma * pLuma;
        float3 sTint = float3(u.presetShadowTintR, u.presetShadowTintG, u.presetShadowTintB);
        float3 hTint = float3(u.presetHighlightTintR, u.presetHighlightTintG, u.presetHighlightTintB);
        pCol += sTint * sWeight + hTint * hWeight;
        pCol = clamp(pCol, 0.0, 1.0);

        col = mix(adjustedCol, pCol, u.presetIntensity);
    }

    // 6. Effects: Film Grain, Dust & Scratches, Light Leaks, VHS
    float totalGrain = u.grainIntensity + (u.hasPreset == 1 ? u.presetGrain * 0.01 * u.presetIntensity : 0.0);
    if (totalGrain > 0.001) {
        float noise = (randNoise(outUV * 123.45) - 0.5) * totalGrain * 0.35;
        col = clamp(col + noise, 0.0, 1.0);
    }

    if (u.dustIntensity > 0.001) {
        float2 grid = floor(outUV * 360.0);
        float2 local = fract(outUV * 360.0) - 0.5;
        float cellRand = randNoise(grid);
        if (cellRand > 0.9965) {
            float radius = mix(0.15, 0.35, fract(cellRand * 137.0));
            float speck = 1.0 - smoothstep(radius * 0.5, radius, length(local));
            col = mix(col, float3(0.95, 0.94, 0.90), speck * u.dustIntensity * 0.85);
        }
        float scratchCoord = floor(outUV.x * 520.0);
        float scratchLocalX = abs(fract(outUV.x * 520.0) - 0.5);
        float scratchSeed = randNoise(float2(scratchCoord, 7.13));
        if (scratchSeed > 0.992 && scratchLocalX < 0.22) {
            float scratchMask = smoothstep(0.4, 0.95, sin(outUV.y * 14.0 + scratchSeed * 25.0));
            col = mix(col, float3(0.90), scratchMask * u.dustIntensity * 0.45);
        }
    }

    if (u.leaksIntensity > 0.001) {
        float leak1 = exp(-length(outUV - float2(0.08, 0.15)) * 2.6);
        float leak2 = exp(-length(outUV - float2(0.94, 0.82)) * 3.1);
        float3 warmLeak = float3(1.0, 0.42, 0.12) * leak1 + float3(0.98, 0.22, 0.48) * leak2 * 0.7;
        col = clamp(col + warmLeak * u.leaksIntensity * 0.55, 0.0, 1.0);
    }

    if (u.vhsIntensity > 0.001) {
        float scanline = sin(outUV.y * 700.0) * 0.04 * u.vhsIntensity;
        float chromaShift = u.vhsIntensity * 0.004;
        float rShift = uTexture.sample(uSampler, clamp(uv + float2(chromaShift, 0.0), 0.0, 1.0)).r;
        col.r = mix(col.r, rShift, u.vhsIntensity * 0.35);
        col = clamp(col - scanline, 0.0, 1.0);
    }

    // 7. Border & Frame (in cropped output coordinates)
    if (u.borderType == 1) { // Polaroid
        float topBorder = u.borderWidth * 0.6;
        float sideBorder = u.borderWidth * 0.6;
        float bottomBorder = u.borderWidth * 2.2;
        if (outUV.x < sideBorder || outUV.x > (1.0 - sideBorder) ||
            outUV.y < topBorder || outUV.y > (1.0 - bottomBorder)) {
            col = float3(0.96, 0.95, 0.93);
        }
    } else if (u.borderType == 2) { // Film Strip
        float side = u.borderWidth * 1.0;
        if (outUV.x < side || outUV.x > (1.0 - side)) {
            col = float3(0.08, 0.08, 0.09);
            float sp = fmod(outUV.y * 14.0, 1.0);
            if (sp > 0.3 && sp < 0.7) {
                if ((outUV.x > side * 0.25 && outUV.x < side * 0.75) ||
                    (outUV.x > (1.0 - side * 0.75) && outUV.x < (1.0 - side * 0.25))) {
                    col = float3(0.92);
                }
            }
        }
    } else if (u.borderType == 3) { // Minimal White
        if (outUV.x < u.borderWidth || outUV.x > (1.0 - u.borderWidth) ||
            outUV.y < u.borderWidth || outUV.y > (1.0 - u.borderWidth)) {
            col = float3(1.0);
        }
    } else if (u.borderType == 4) { // Minimal Black
        if (outUV.x < u.borderWidth || outUV.x > (1.0 - u.borderWidth) ||
            outUV.y < u.borderWidth || outUV.y > (1.0 - u.borderWidth)) {
            col = float3(0.0);
        }
    }

    // 8. Interactive Before / After Split (Right side is raw original Before)
    if (u.splitX >= 0.0 && outUV.x > u.splitX) {
        col = uTexture.sample(uSampler, uv).rgb;
    }

    return float4(col, 1.0);
}
