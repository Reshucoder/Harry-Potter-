package com.example.gl3d

import android.opengl.GLES20

/**
 * Custom GLSL ES 2.0 shaders delivering candlelit Gothic realism:
 * - Two flickering warm brazier point lights
 * - Dynamic spell-flash point light casting real-time bounce illumination
 * - Cool moonlit directional rim light carving silhouettes
 * - Blinn-Phong specular highlights + exponential atmospheric fog
 * - Separate Fresnel translucent shader for shields, runes & glowing auras
 */
object ShaderLibrary {

    private const val LIT_VERTEX_SHADER = """
        uniform mat4 uMvpMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
            gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
        }
    """

    private const val LIT_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;

        uniform vec3 uBaseColor;
        uniform vec3 uEmissive;
        uniform vec3 uCameraPos;
        uniform vec3 uAmbientColor;
        uniform vec3 uFogColor;
        uniform float uFogDensity;
        uniform float uSpecular;
        uniform float uAlpha;

        uniform vec3 uTorchPosL;
        uniform vec3 uTorchPosR;
        uniform vec3 uTorchColor;

        uniform vec3 uFlashPos;
        uniform vec3 uFlashColor;
        uniform float uFlashIntensity;

        vec3 pointLightContrib(vec3 lightPos, vec3 lightColor, float intensity, vec3 n, vec3 v) {
            vec3 lVec = lightPos - vWorldPos;
            float dist = length(lVec);
            vec3 l = lVec / max(dist, 0.001);
            float atten = intensity / (1.0 + 0.14 * dist + 0.06 * dist * dist);
            float diff = max(dot(n, l), 0.0);
            vec3 h = normalize(l + v);
            float spec = pow(max(dot(n, h), 0.0), 22.0) * uSpecular;
            return lightColor * atten * (diff + spec);
        }

        void main() {
            vec3 n = normalize(vWorldNormal);
            vec3 v = normalize(uCameraPos - vWorldPos);

            // Cool Gothic moonlit directional key + rim light
            vec3 moonDir = normalize(vec3(0.35, 0.85, 0.45));
            float moonDiff = max(dot(n, moonDir), 0.0) * 0.45;
            float rim = pow(1.0 - max(dot(n, v), 0.0), 2.8) * 0.55;
            vec3 rimColor = vec3(0.42, 0.48, 0.72) * rim;

            vec3 lit = uBaseColor * (uAmbientColor + vec3(0.46, 0.52, 0.68) * moonDiff);
            lit += uBaseColor * pointLightContrib(uTorchPosL, uTorchColor, 2.2, n, v);
            lit += uBaseColor * pointLightContrib(uTorchPosR, uTorchColor, 2.2, n, v);

            if (uFlashIntensity > 0.01) {
                lit += uBaseColor * pointLightContrib(uFlashPos, uFlashColor, uFlashIntensity * 4.5, n, v);
            }

            lit += rimColor + uEmissive;

            // Exponential atmospheric distance fog
            float camDist = length(uCameraPos - vWorldPos);
            float fogFactor = clamp(1.0 - exp(-camDist * uFogDensity), 0.0, 0.88);
            vec3 finalColor = mix(lit, uFogColor, fogFactor);

            gl_FragColor = vec4(finalColor, uAlpha);
        }
    """

    private const val FRESNEL_VERTEX_SHADER = """
        uniform mat4 uMvpMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
            gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
        }
    """

    private const val FRESNEL_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        uniform vec3 uCameraPos;
        uniform vec3 uColor;
        uniform float uAlpha;
        uniform float uPower;
        void main() {
            vec3 n = normalize(vWorldNormal);
            vec3 v = normalize(uCameraPos - vWorldPos);
            float fresnel = pow(1.0 - abs(dot(n, v)), uPower);
            gl_FragColor = vec4(uColor * (0.4 + fresnel * 1.4), uAlpha * (0.2 + fresnel));
        }
    """

    class LitProgram(val program: Int) {
        val uMvp = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        val uModel = GLES20.glGetUniformLocation(program, "uModelMatrix")
        val uBaseColor = GLES20.glGetUniformLocation(program, "uBaseColor")
        val uEmissive = GLES20.glGetUniformLocation(program, "uEmissive")
        val uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")
        val uAmbient = GLES20.glGetUniformLocation(program, "uAmbientColor")
        val uFogColor = GLES20.glGetUniformLocation(program, "uFogColor")
        val uFogDensity = GLES20.glGetUniformLocation(program, "uFogDensity")
        val uSpecular = GLES20.glGetUniformLocation(program, "uSpecular")
        val uAlpha = GLES20.glGetUniformLocation(program, "uAlpha")
        val uTorchPosL = GLES20.glGetUniformLocation(program, "uTorchPosL")
        val uTorchPosR = GLES20.glGetUniformLocation(program, "uTorchPosR")
        val uTorchColor = GLES20.glGetUniformLocation(program, "uTorchColor")
        val uFlashPos = GLES20.glGetUniformLocation(program, "uFlashPos")
        val uFlashColor = GLES20.glGetUniformLocation(program, "uFlashColor")
        val uFlashIntensity = GLES20.glGetUniformLocation(program, "uFlashIntensity")
        val aPos = GLES20.glGetAttribLocation(program, "aPosition")
        val aNormal = GLES20.glGetAttribLocation(program, "aNormal")
    }

    class FresnelProgram(val program: Int) {
        val uMvp = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        val uModel = GLES20.glGetUniformLocation(program, "uModelMatrix")
        val uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")
        val uColor = GLES20.glGetUniformLocation(program, "uColor")
        val uAlpha = GLES20.glGetUniformLocation(program, "uAlpha")
        val uPower = GLES20.glGetUniformLocation(program, "uPower")
        val aPos = GLES20.glGetAttribLocation(program, "aPosition")
        val aNormal = GLES20.glGetAttribLocation(program, "aNormal")
    }

    fun createLitProgram(): LitProgram = LitProgram(linkProgram(LIT_VERTEX_SHADER, LIT_FRAGMENT_SHADER))
    fun createFresnelProgram(): FresnelProgram = FresnelProgram(linkProgram(FRESNEL_VERTEX_SHADER, FRESNEL_FRAGMENT_SHADER))

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun linkProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return prog
    }
}
