package com.wayshot.app.data.gl

object Shaders {

    val VERTEX_SHADER = """
        #version 300 es
        layout (location = 0) in vec4 aPosition;
        layout (location = 1) in vec2 aTexCoord;

        out vec2 vTexCoord;

        void main() {
            gl_Position = aPosition;
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    val FRAGMENT_SHADER = """
        #version 300 es
        precision highp float;

        in vec2 vTexCoord;
        out vec4 fragColor;

        uniform sampler2D uTexture;
        uniform vec2 uTexelSize;

        // Basic Adjustments
        uniform float uBrightness;   // b / 250.0
        uniform float uContrast;     // 1.0 + c / 100.0
        uniform float uSaturation;   // 1.0 + s / 100.0
        uniform float uWarmth;       // w / 500.0
        uniform float uHighlights;   // h / 300.0
        uniform float uShadows;      // s / 300.0
        uniform float uSharpen;      // 0.0 to 1.0

        // Preset Filter
        uniform int uHasPreset;
        uniform float uPresetIntensity;
        uniform float uPresetSaturation;
        uniform float uPresetContrast;
        uniform float uPresetWarmth;
        uniform float uPresetFade;
        uniform vec3 uPresetShadowTint;
        uniform vec3 uPresetHighlightTint;
        uniform float uPresetGrain;

        // Effects
        uniform float uGrainIntensity;
        uniform float uChromaIntensity;
        uniform float uVhsIntensity;

        // Border
        uniform int uBorderType;     // 0: None, 1: Polaroid, 2: Film Strip, 3: White, 4: Black
        uniform float uBorderWidth;

        // Interactive Before / After Split Slider (-1.0 = disabled, 0.0..1.0 = split position)
        uniform float uSplitX;

        // Rec.709 sRGB Luma
        float getLuma(vec3 color) {
            return dot(color, vec3(0.2126, 0.7152, 0.0722));
        }

        // Pseudo-random noise
        float rand(vec2 co) {
            return fract(sin(dot(co.xy, vec2(12.9898, 78.233))) * 43758.5453);
        }

        void main() {
            vec2 uv = vTexCoord;

            // 1. Chroma / Prism effect (radial RGB separation)
            vec4 baseColor;
            if (uChromaIntensity > 0.001) {
                vec2 dir = uv - 0.5;
                float dist = length(dir);
                float offset = uChromaIntensity * 0.015 * dist;
                float r = texture(uTexture, uv + dir * offset).r;
                float g = texture(uTexture, uv).g;
                float b = texture(uTexture, uv - dir * offset).b;
                baseColor = vec4(r, g, b, 1.0);
            } else {
                baseColor = texture(uTexture, uv);
            }

            // Sharpen
            vec3 col = baseColor.rgb;
            if (uSharpen > 0.001) {
                vec3 n = texture(uTexture, uv + vec2(0.0, -uTexelSize.y)).rgb;
                vec3 s = texture(uTexture, uv + vec2(0.0, uTexelSize.y)).rgb;
                vec3 e = texture(uTexture, uv + vec2(uTexelSize.x, 0.0)).rgb;
                vec3 w = texture(uTexture, uv + vec2(-uTexelSize.x, 0.0)).rgb;
                vec3 edge = 4.0 * col - n - s - e - w;
                col = clamp(col + edge * (uSharpen * 0.5), 0.0, 1.0);
            }

            // 2. Adjustments toán học khớp prototype web
            float luma = getLuma(col);

            // Brightness: + b / 250.0
            col += uBrightness;

            // Contrast: quanh 0.5
            col = (col - 0.5) * uContrast + 0.5;

            // Warmth: ± w / 500.0 ở kênh R và B
            col.r += uWarmth;
            col.b -= uWarmth;

            // Shadows/Highlights: (1-L)^2 và L^2 với hệ số / 300.0
            float shadowCoeff = (1.0 - luma) * (1.0 - luma);
            float highlightCoeff = luma * luma;
            col += uShadows * shadowCoeff + uHighlights * highlightCoeff;

            // Saturation: quanh luma
            luma = getLuma(col);
            col = mix(vec3(luma), col, uSaturation);
            col = clamp(col, 0.0, 1.0);

            vec3 adjustedCol = col;

            // 3. Preset Filter (nếu được kích hoạt)
            if (uHasPreset == 1) {
                vec3 pCol = adjustedCol;
                float pLuma = getLuma(pCol);

                // Preset Saturation
                pCol = mix(vec3(pLuma), pCol, 1.0 + uPresetSaturation / 100.0);

                // Preset Contrast
                pCol = (pCol - 0.5) * (1.0 + uPresetContrast / 100.0) + 0.5;

                // Preset Warmth
                pCol.r += uPresetWarmth / 500.0;
                pCol.b -= uPresetWarmth / 500.0;

                // Preset Fade: nâng đen
                pCol = pCol * (1.0 - uPresetFade) + uPresetFade;

                // Preset Tint theo độ sáng
                float sWeight = (1.0 - pLuma) * (1.0 - pLuma);
                float hWeight = pLuma * pLuma;
                pCol += uPresetShadowTint * sWeight + uPresetHighlightTint * hWeight;

                pCol = clamp(pCol, 0.0, 1.0);

                // Interpolate lerp theo intensity
                col = mix(adjustedCol, pCol, uPresetIntensity);
            }

            // 4. Effects (Film Grain, VHS)
            float totalGrain = uGrainIntensity + (uHasPreset == 1 ? uPresetGrain * 0.01 * uPresetIntensity : 0.0);
            if (totalGrain > 0.001) {
                float noise = (rand(uv * 123.45) - 0.5) * totalGrain * 0.35;
                col = clamp(col + noise, 0.0, 1.0);
            }

            if (uVhsIntensity > 0.001) {
                float scanline = sin(uv.y * 700.0) * 0.04 * uVhsIntensity;
                col = clamp(col - scanline, 0.0, 1.0);
            }

            // 5. Border & Frame
            if (uBorderType == 1) { // Polaroid
                float topBorder = uBorderWidth * 0.6;
                float sideBorder = uBorderWidth * 0.6;
                float bottomBorder = uBorderWidth * 2.2;
                if (uv.x < sideBorder || uv.x > (1.0 - sideBorder) ||
                    uv.y < topBorder || uv.y > (1.0 - bottomBorder)) {
                    col = vec3(0.96, 0.95, 0.93); // Kem Polaroid
                }
            } else if (uBorderType == 2) { // Film Strip
                float side = uBorderWidth * 1.0;
                if (uv.x < side || uv.x > (1.0 - side)) {
                    col = vec3(0.08, 0.08, 0.09);
                    // Lỗ đục film
                    float sp = mod(uv.y * 14.0, 1.0);
                    if (sp > 0.3 && sp < 0.7) {
                        if ((uv.x > side * 0.25 && uv.x < side * 0.75) ||
                            (uv.x > (1.0 - side * 0.75) && uv.x < (1.0 - side * 0.25))) {
                            col = vec3(0.92);
                        }
                    }
                }
            } else if (uBorderType == 3) { // Minimal White
                if (uv.x < uBorderWidth || uv.x > (1.0 - uBorderWidth) ||
                    uv.y < uBorderWidth || uv.y > (1.0 - uBorderWidth)) {
                    col = vec3(1.0);
                }
            } else if (uBorderType == 4) { // Minimal Black
                if (uv.x < uBorderWidth || uv.x > (1.0 - uBorderWidth) ||
                    uv.y < uBorderWidth || uv.y > (1.0 - uBorderWidth)) {
                    col = vec3(0.0);
                }
            }

            // 6. Interactive Before / After Split (Right side is raw original Before)
            if (uSplitX >= 0.0 && uv.x > uSplitX) {
                col = texture(uTexture, uv).rgb;
            }

            fragColor = vec4(col, 1.0);
        }
    """.trimIndent()
}
