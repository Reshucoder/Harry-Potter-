package com.example.gl3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.domain.ArenaSceneState
import com.example.domain.CameraPreset
import com.example.domain.CharacterRigType
import com.example.domain.DuelAnimState
import com.example.domain.SceneDisplayMode
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full 360-degree native OpenGL ES Gothic 3D Scene Renderer.
 * Renders an enclosed vaulted cathedral hall (pointed curved arches, columns with torus capitals,
 * stained-glass rose window, rotating hanging brass astrolabe, 16 hovering 3D wax candles,
 * flickering braziers, glowing floor sigils), both sculptural articulated 3D duelists,
 * flying 3D spell projectiles, Fresnel shield domes, and spherical interactive 360° orbit camera.
 */
class AlderwyckSceneRenderer(
    private val stateRef: AtomicReference<ArenaSceneState>
) : GLSurfaceView.Renderer {

    private lateinit var litProg: ShaderLibrary.LitProgram
    private lateinit var fresnelProg: ShaderLibrary.FresnelProgram

    private lateinit var boxMesh: GlMesh
    private lateinit var pillarMesh: GlMesh
    private lateinit var robeSkirtMesh: GlMesh
    private lateinit var torsoMesh: GlMesh
    private lateinit var limbMesh: GlMesh
    private lateinit var wandMesh: GlMesh
    private lateinit var sphereMesh: GlMesh
    private lateinit var wingMesh: GlMesh
    private lateinit var diamondMesh: GlMesh
    private lateinit var discMesh: GlMesh
    private lateinit var ringMesh: GlMesh
    private lateinit var capeMesh: GlMesh
    private lateinit var torusMesh: GlMesh
    private lateinit var archMesh: GlMesh
    private lateinit var hatConeMesh: GlMesh
    private lateinit var candleStickMesh: GlMesh
    private lateinit var rigRenderer: CharacterRigRenderer

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var startTimeNs = System.nanoTime()

    private val embers = Array(32) { i ->
        floatArrayOf(
            ((i * 37) % 100 - 50) / 7.5f,
            ((i * 53) % 100) / 22f,
            ((i * 29) % 100 - 50) / 7.5f,
            0.35f + (i % 5) * 0.14f,
            (i % 7) * 0.9f
        )
    }

    private val floatingCandles = Array(14) { i ->
        val angle = (i / 14f) * Math.PI.toFloat() * 2f
        val rad = 3.2f + (i % 3) * 1.45f
        floatArrayOf(
            cos(angle) * rad,
            3.7f + (i % 4) * 0.52f,
            sin(angle) * rad - 0.5f,
            i * 1.3f
        )
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        litProg = ShaderLibrary.createLitProgram()
        fresnelProg = ShaderLibrary.createFresnelProgram()

        boxMesh = MeshBuilder.box(1f, 1f, 1f)
        pillarMesh = MeshBuilder.taperedCylinder(0.42f, 0.36f, 5.4f, 16)
        robeSkirtMesh = MeshBuilder.taperedCylinder(0.55f, 0.27f, 1.18f, 18)
        torsoMesh = MeshBuilder.taperedCylinder(0.28f, 0.37f, 0.72f, 16)
        limbMesh = MeshBuilder.taperedCylinder(0.095f, 0.115f, 0.48f, 12)
        wandMesh = MeshBuilder.taperedCylinder(0.015f, 0.036f, 0.80f, 10)
        sphereMesh = MeshBuilder.sphere(14, 18)
        wingMesh = MeshBuilder.wingMembrane()
        diamondMesh = MeshBuilder.diamond(0.5f, 1f)
        discMesh = MeshBuilder.disc(1f, 28)
        ringMesh = MeshBuilder.ring(0.84f, 1.0f, 36)
        capeMesh = MeshBuilder.curvedCape(0.35f, 0.76f, 1.50f, 210f, 18)
        torusMesh = MeshBuilder.torus(1.0f, 0.085f, 28, 12)
        archMesh = MeshBuilder.pointedGothicArch(4.5f, 3.0f, 0.42f, 0.56f, 10)
        hatConeMesh = MeshBuilder.taperedCylinder(0.28f, 0.02f, 0.68f, 14)
        candleStickMesh = MeshBuilder.taperedCylinder(0.05f, 0.045f, 0.42f, 8)

        rigRenderer = CharacterRigRenderer(
            box = boxMesh,
            robeSkirt = robeSkirtMesh,
            torsoCyl = torsoMesh,
            limbCyl = limbMesh,
            wandCyl = wandMesh,
            sphere = sphereMesh,
            wing = wingMesh,
            diamond = diamondMesh,
            shadowDisc = discMesh,
            cape = capeMesh,
            torus = torusMesh,
            hatCone = hatConeMesh
        )
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 50f, ratio, 0.25f, 55f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val state = stateRef.get()
        val t = (System.nanoTime() - startTimeNs) / 1_000_000_000f

        val fogR = state.arenaAmbientRgb[0] * 0.62f
        val fogG = state.arenaAmbientRgb[1] * 0.62f
        val fogB = state.arenaAmbientRgb[2] * 0.62f
        GLES20.glClearColor(fogR, fogG, fogB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val shakeX = if (state.cameraShake > 0.01f) sin(t * 68f) * state.cameraShake * 0.24f else 0f
        val shakeY = if (state.cameraShake > 0.01f) cos(t * 54f) * state.cameraShake * 0.16f else 0f

        // True spherical 360° interactive camera calculation
        val camX: Float
        val camY: Float
        val camZ: Float
        val lookX: Float
        val lookY: Float
        val lookZ: Float

        when (state.mode) {
            SceneDisplayMode.DUEL_ARENA -> {
                val baseYaw = when (state.cameraPreset) {
                    CameraPreset.OVER_SHOULDER -> state.orbitYawDeg + sin(t * 0.42f) * 4f
                    CameraPreset.SIDE_STAGE -> 76f + state.orbitYawDeg
                    CameraPreset.ORBIT_360 -> t * 18f + state.orbitYawDeg
                }
                val basePitch = (if (state.cameraPreset == CameraPreset.SIDE_STAGE) 16f else state.orbitPitchDeg)
                    .coerceIn(5f, 56f)
                val radius = (if (state.cameraPreset == CameraPreset.SIDE_STAGE) 8.4f else 7.4f) - state.cameraZoom * 1.15f +
                    (1f - state.introProgress) * 2.5f

                val yawRad = Math.toRadians(baseYaw.toDouble())
                val pitchRad = Math.toRadians(basePitch.toDouble())
                lookX = 0f
                lookY = 1.45f
                lookZ = -0.35f
                camX = lookX + (radius * cos(pitchRad) * sin(yawRad)).toFloat() + shakeX
                camY = lookY + (radius * sin(pitchRad)).toFloat() + 0.45f + shakeY
                camZ = lookZ + (radius * cos(pitchRad) * cos(yawRad)).toFloat()
            }
            SceneDisplayMode.GRIMOIRE_SHOWCASE -> {
                val yawRad = Math.toRadians((state.orbitYawDeg + t * 22f).toDouble())
                val pitchRad = Math.toRadians(state.orbitPitchDeg.coerceIn(4f, 48f).toDouble())
                val radius = 3.9f
                lookX = 0f; lookY = 1.32f; lookZ = 0f
                camX = (radius * cos(pitchRad) * sin(yawRad)).toFloat()
                camY = lookY + (radius * sin(pitchRad)).toFloat()
                camZ = (radius * cos(pitchRad) * cos(yawRad)).toFloat()
            }
            SceneDisplayMode.HALL_PREVIEW -> {
                val yawRad = Math.toRadians((state.orbitYawDeg + sin(t * 0.2f) * 14f).toDouble())
                val pitchRad = Math.toRadians(state.orbitPitchDeg.coerceIn(6f, 42f).toDouble())
                val radius = 5.4f
                lookX = 0f; lookY = 1.45f; lookZ = 0f
                camX = (radius * cos(pitchRad) * sin(yawRad)).toFloat()
                camY = lookY + (radius * sin(pitchRad)).toFloat()
                camZ = (radius * cos(pitchRad) * cos(yawRad)).toFloat()
            }
        }

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, lookX, lookY, lookZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // Flickering candle / brazier lights + dynamic spell-bounce flash
        val flicker = 0.90f + 0.10f * sin(t * 7.5f) + 0.06f * cos(t * 13.2f)
        GLES20.glUseProgram(litProg.program)
        GLES20.glUniform3f(litProg.uCameraPos, camX, camY, camZ)
        GLES20.glUniform3f(litProg.uAmbient, state.arenaAmbientRgb[0] + 0.16f, state.arenaAmbientRgb[1] + 0.14f, state.arenaAmbientRgb[2] + 0.20f)
        GLES20.glUniform3f(litProg.uFogColor, fogR, fogG, fogB)
        GLES20.glUniform1f(litProg.uFogDensity, 0.052f)
        GLES20.glUniform3f(litProg.uTorchPosL, -4.1f, 2.9f, -1.6f)
        GLES20.glUniform3f(litProg.uTorchPosR, 4.1f, 2.9f, -1.6f)
        GLES20.glUniform3f(litProg.uTorchColor, 1.0f * flicker, 0.64f * flicker, 0.28f * flicker)

        val leadProj = state.projectiles.firstOrNull()
        val flashZ = if (leadProj != null) {
            if (leadProj.fromPlayer) 2.8f - leadProj.progress * 5.6f else -2.8f + leadProj.progress * 5.6f
        } else 0f
        val flashPower = if (leadProj != null) 1.35f else state.flashIntensity
        val fRgb = if (leadProj != null) leadProj.spellId.rgb else state.flashRgb
        GLES20.glUniform3f(litProg.uFlashPos, 0f, 1.9f, flashZ)
        GLES20.glUniform3f(litProg.uFlashColor, fRgb[0], fRgb[1], fRgb[2])
        GLES20.glUniform1f(litProg.uFlashIntensity, flashPower)

        // 1. Enclosed 360° Gothic Cathedral Chamber
        drawCathedralChamber(t, flicker, compact = state.mode == SceneDisplayMode.GRIMOIRE_SHOWCASE)

        // 2. Sculptural Articulated 3D Animated Characters
        when (state.mode) {
            SceneDisplayMode.DUEL_ARENA -> {
                val oppHit = if (state.opponentAnim == DuelAnimState.HIT_RECOIL && state.opponentAnimTimeSec < 0.25f) {
                    (1f - state.opponentAnimTimeSec / 0.25f)
                } else 0f
                val oppCloak = if (state.opponentSlowed) {
                    floatArrayOf(
                        state.opponentCloakRgb[0] * 0.6f + 0.18f,
                        state.opponentCloakRgb[1] * 0.7f + 0.32f,
                        state.opponentCloakRgb[2] * 0.9f + 0.45f
                    )
                } else state.opponentCloakRgb

                val oppX = state.opponentPosX
                val playerX = state.playerPosX

                if (state.opponentRigType == CharacterRigType.GARGOYLE_BOSS) {
                    rigRenderer.drawGargoyleBoss(
                        prog = litProg, vpMatrix = vpMatrix,
                        worldX = oppX, worldZ = -2.65f, facingYawDeg = 0f, charScale = 1.24f,
                        stoneRgb = oppCloak, accentRgb = state.opponentTrimRgb, eyeRgb = state.opponentEyeRgb,
                        animState = state.opponentAnim, animTimeSec = state.opponentAnimTimeSec,
                        worldTime = t, hitFlash = oppHit
                    )
                } else {
                    rigRenderer.drawWizard(
                        prog = litProg, vpMatrix = vpMatrix,
                        worldX = oppX, worldZ = -2.65f, facingYawDeg = 0f, charScale = 1.22f,
                        robeRgb = oppCloak, trimRgb = state.opponentTrimRgb, wandCoreRgb = state.opponentEyeRgb,
                        animState = state.opponentAnim, animTimeSec = state.opponentAnimTimeSec,
                        worldTime = t, hitFlash = oppHit
                    )
                }

                val playerHit = if (state.playerAnim == DuelAnimState.HIT_RECOIL && state.playerAnimTimeSec < 0.25f) {
                    (1f - state.playerAnimTimeSec / 0.25f)
                } else 0f
                rigRenderer.drawWizard(
                    prog = litProg, vpMatrix = vpMatrix,
                    worldX = playerX, worldZ = 2.65f, facingYawDeg = 166f, charScale = 1.18f,
                    robeRgb = state.playerHouseRgb, trimRgb = floatArrayOf(0.88f, 0.70f, 0.30f),
                    wandCoreRgb = state.activeSpellRgb,
                    animState = state.playerAnim, animTimeSec = state.playerAnimTimeSec,
                    worldTime = t, hitFlash = playerHit, alpha = 0.96f
                )
            }
            SceneDisplayMode.GRIMOIRE_SHOWCASE, SceneDisplayMode.HALL_PREVIEW -> {
                rigRenderer.drawWizard(
                    prog = litProg, vpMatrix = vpMatrix,
                    worldX = 0f, worldZ = 0f, facingYawDeg = 0f, charScale = 1.25f,
                    robeRgb = state.playerHouseRgb, trimRgb = floatArrayOf(0.88f, 0.70f, 0.30f),
                    wandCoreRgb = state.activeSpellRgb,
                    animState = state.playerAnim, animTimeSec = state.playerAnimTimeSec,
                    worldTime = t
                )
            }
        }

        // 3. Flying 3D Spell Projectiles with trails
        for (proj in state.projectiles) {
            val zStart = if (proj.fromPlayer) 2.15f else -2.15f
            val zEnd = if (proj.fromPlayer) -2.45f else 2.55f
            val xStart = if (proj.fromPlayer) state.playerPosX + 0.35f else state.opponentPosX
            val xEnd = if (proj.fromPlayer) state.opponentPosX else state.playerPosX
            val p = proj.progress.coerceIn(0f, 1f)
            val px = xStart + (xEnd - xStart) * p
            val pz = zStart + (zEnd - zStart) * p
            val py = 1.66f + sin(p * Math.PI).toFloat() * proj.arcHeight

            drawLitPrimitive(sphereMesh, px, py, pz, 0.25f, 0.25f, 0.25f, 1f, 1f, 1f,
                proj.spellId.rgb[0] * 2.0f, proj.spellId.rgb[1] * 2.0f, proj.spellId.rgb[2] * 2.0f, 0.9f)
            for (k in 1..4) {
                val tp = (p - k * 0.055f).coerceAtLeast(0f)
                val tx = xStart + (xEnd - xStart) * tp
                val tz = zStart + (zEnd - zStart) * tp
                val ty = 1.66f + sin(tp * Math.PI).toFloat() * proj.arcHeight
                val sc = 0.16f - k * 0.025f
                drawLitPrimitive(sphereMesh, tx, ty, tz, sc, sc, sc,
                    proj.spellId.rgb[0], proj.spellId.rgb[1], proj.spellId.rgb[2],
                    proj.spellId.rgb[0] * 1.3f, proj.spellId.rgb[1] * 1.3f, proj.spellId.rgb[2] * 1.3f, 0.5f, 0.72f)
            }
        }

        // 4. Translucent Fresnel Shield Domes, Telegraph Orbs, Candlelight Glows & Embers
        GLES20.glDepthMask(false)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glUseProgram(fresnelProg.program)
        GLES20.glUniform3f(fresnelProg.uCameraPos, camX, camY, camZ)

        if (state.mode == SceneDisplayMode.DUEL_ARENA && state.playerShieldAlpha > 0.02f) {
            drawFresnelSphere(state.playerPosX, 1.38f, 2.60f, 1.48f, 0.96f, 0.80f, 0.34f, state.playerShieldAlpha * 0.8f, 2.2f)
        }
        if (state.mode == SceneDisplayMode.DUEL_ARENA && state.playerHealGlow > 0.02f) {
            drawFresnelSphere(state.playerPosX, 1.40f, 2.60f, 1.28f + (1f - state.playerHealGlow) * 0.45f, 0.42f, 0.96f, 0.72f, state.playerHealGlow * 0.72f, 1.8f)
        }
        if (state.mode == SceneDisplayMode.DUEL_ARENA && state.opponentTelegraphRatio > 0.55f && !state.opponentStunned) {
            val charge = (state.opponentTelegraphRatio - 0.55f) / 0.45f
            val r = 0.36f + charge * 0.48f
            drawFresnelSphere(state.opponentPosX, 1.85f, -1.95f, r, state.opponentEyeRgb[0], state.opponentEyeRgb[1], state.opponentEyeRgb[2], 0.38f + charge * 0.46f, 1.6f)
        }
        if (state.mode == SceneDisplayMode.DUEL_ARENA && state.opponentStunned) {
            drawFresnelSphere(state.opponentPosX, 2.75f, -2.65f, 0.65f, 0.98f, 0.82f, 0.36f, 0.45f + 0.25f * sin(t * 10f), 2.4f)
        }

        // Glow halos around hovering 3D wax candles
        if (state.mode != SceneDisplayMode.GRIMOIRE_SHOWCASE) {
            for (c in floatingCandles) {
                val bobY = c[1] + sin(t * 1.4f + c[3]) * 0.16f
                drawFresnelSphere(c[0], bobY + 0.28f, c[2], 0.22f * flicker, 1.0f, 0.76f, 0.32f, 0.48f, 1.3f)
            }
        }

        for (e in embers) {
            val ex = e[0] + sin(t * 0.8f + e[4]) * 0.42f
            val ey = ((e[1] + t * e[3]) % 4.8f) + 0.25f
            val ez = e[2]
            drawFresnelSphere(ex, ey, ez, 0.055f, 1.0f, 0.74f, 0.32f, 0.65f, 1.0f)
        }

        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(true)
    }

    private fun drawCathedralChamber(t: Float, flicker: Float, compact: Boolean) {
        // Checkered flagstone floor visible cleanly from 360°
        val range = if (compact) 2 else 4
        for (ix in -range..range) {
            for (iz in -range..range) {
                val checker = ((ix + iz) and 1) == 0
                val shade = if (checker) 0.16f else 0.10f
                drawLitPrimitive(
                    boxMesh, ix * 1.85f, -0.09f, iz * 1.85f,
                    1.80f, 0.18f, 1.80f,
                    shade, shade * 0.92f, shade * 1.06f,
                    spec = if (checker) 0.48f else 0.22f
                )
            }
        }

        // Glowing central rune duel sigil ring on the stone floor
        val sigilGlow = 0.26f + 0.10f * sin(t * 2.1f)
        val sigilRadius = if (compact) 1.55f else 2.55f
        drawLitPrimitive(
            ringMesh, 0f, 0.015f, 0f,
            sigilRadius, 1f, sigilRadius,
            0.88f, 0.68f, 0.30f,
            0.88f * sigilGlow, 0.65f * sigilGlow, 0.22f * sigilGlow,
            spec = 0.6f, alpha = 0.88f
        )

        if (compact) {
            // Stone pedestal molding ring for Grimoire 3D Showcase
            drawLitPrimitive(torusMesh, 0f, 0.04f, 0f, 1.65f, 0.4f, 1.65f, 0.56f, 0.44f, 0.24f, spec = 0.6f)
            return
        }

        // Enclosed Gothic vaulted cathedral rows: fluted pillars + torus capitals + pointed arches!
        for (row in arrayOf(-5.6f, -1.8f, 2.0f, 5.8f)) {
            for (side in arrayOf(-4.5f, 4.5f)) {
                drawLitPrimitive(pillarMesh, side, 2.7f, row, 1f, 1f, 1f, 0.22f, 0.20f, 0.24f, spec = 0.18f)
                drawLitPrimitive(torusMesh, side, 5.32f, row, 0.44f, 1.0f, 0.44f, 0.52f, 0.42f, 0.24f, spec = 0.6f)
                drawLitPrimitive(boxMesh, side, 0.35f, row, 1.1f, 0.7f, 1.1f, 0.17f, 0.16f, 0.19f, spec = 0.22f)
            }
            // True curved pointed Gothic ceiling vault rib spanning overhead!
            drawLitPrimitive(archMesh, 0f, 5.3f, row, 1f, 1f, 1f, 0.19f, 0.17f, 0.21f, spec = 0.18f)
        }

        // 4-sided enclosed distant castle perimeter & stained glass rose windows
        drawLitPrimitive(boxMesh, 0f, 3.8f, -8.8f, 17f, 8.2f, 0.6f, 0.09f, 0.08f, 0.12f, spec = 0.1f)
        drawLitPrimitive(boxMesh, 0f, 3.8f, 8.8f, 17f, 8.2f, 0.6f, 0.09f, 0.08f, 0.12f, spec = 0.1f)
        drawLitPrimitive(boxMesh, -8.8f, 3.8f, 0f, 0.6f, 8.2f, 17f, 0.09f, 0.08f, 0.12f, spec = 0.1f)
        drawLitPrimitive(boxMesh, 8.8f, 3.8f, 0f, 0.6f, 8.2f, 17f, 0.09f, 0.08f, 0.12f, spec = 0.1f)

        // Glowing stained-glass lancet & rose windows on opposite ends so 360° orbit always looks rich!
        for (zPos in arrayOf(-8.35f, 8.35f)) {
            drawLitPrimitive(boxMesh, 0f, 3.9f, zPos, 2.5f, 4.6f, 0.12f, 0.20f, 0.30f, 0.56f, 0.16f, 0.28f, 0.58f, spec = 0.4f)
            drawLitPrimitive(
                torusMesh, 0f, 4.6f, zPos + if (zPos < 0) 0.12f else -0.12f,
                1.1f, 0.9f, 1.1f, 0.72f, 0.54f, 0.24f, spec = 0.8f
            )
        }

        // Wall braziers flanking combat zone with dancing flames
        for (side in arrayOf(-4.0f, 4.0f)) {
            for (z in arrayOf(-1.8f, 2.0f)) {
                drawLitPrimitive(boxMesh, side, 2.15f, z, 0.42f, 0.14f, 0.42f, 0.18f, 0.14f, 0.11f, spec = 0.7f)
                drawLitPrimitive(
                    diamondMesh, side, 2.56f + sin(t * 11f + z) * 0.05f, z,
                    0.34f * flicker, 0.70f * flicker, 0.34f * flicker,
                    1.0f, 0.76f, 0.30f, 1.45f * flicker, 0.80f * flicker, 0.22f * flicker, spec = 0.2f
                )
            }
        }

        // Hanging Rotating Brass Astrolabe Chandelier overhead
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 5.1f, 0f)
        Matrix.rotateM(modelMatrix, 0, t * 14f, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, 1.75f, 0.8f, 1.75f)
        drawWithModel(torusMesh, 0.78f, 0.60f, 0.26f, 0.25f, 0.18f, 0.06f, spec = 0.9f)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 5.1f, 0f)
        Matrix.rotateM(modelMatrix, 0, -t * 18f, 0f, 1f, 0f)
        Matrix.rotateM(modelMatrix, 0, 58f, 1f, 0f, 0f)
        Matrix.scaleM(modelMatrix, 0, 1.25f, 0.8f, 1.25f)
        drawWithModel(torusMesh, 0.88f, 0.70f, 0.32f, 0.28f, 0.22f, 0.08f, spec = 0.95f)

        // Hovering 3D wax candles drifting lazily around the cathedral hall
        for (c in floatingCandles) {
            val bobY = c[1] + sin(t * 1.4f + c[3]) * 0.16f
            drawLitPrimitive(candleStickMesh, c[0], bobY, c[2], 1f, 1f, 1f, 0.92f, 0.88f, 0.78f, spec = 0.2f)
            drawLitPrimitive(diamondMesh, c[0], bobY + 0.28f, c[2], 0.09f * flicker, 0.20f * flicker, 0.09f * flicker, 1f, 0.88f, 0.45f, 1.4f * flicker, 0.85f * flicker, 0.25f * flicker, spec = 0.1f)
        }
    }

    private fun drawWithModel(
        mesh: GlMesh,
        r: Float, g: Float, b: Float,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f,
        spec: Float = 0.3f,
        alpha: Float = 1f
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(litProg.uMvp, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(litProg.uModel, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(litProg.uBaseColor, r, g, b)
        GLES20.glUniform3f(litProg.uEmissive, er, eg, eb)
        GLES20.glUniform1f(litProg.uSpecular, spec)
        GLES20.glUniform1f(litProg.uAlpha, alpha)
        mesh.vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(litProg.aPos, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(litProg.aPos)
        mesh.vertexBuffer.position(3)
        GLES20.glVertexAttribPointer(litProg.aNormal, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(litProg.aNormal)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun drawLitPrimitive(
        mesh: GlMesh,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f,
        spec: Float = 0.2f,
        alpha: Float = 1f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        drawWithModel(mesh, r, g, b, er, eg, eb, spec, alpha)
    }

    private fun drawFresnelSphere(
        x: Float, y: Float, z: Float,
        radius: Float,
        r: Float, g: Float, b: Float,
        alpha: Float,
        power: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, radius, radius, radius)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(fresnelProg.uMvp, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(fresnelProg.uModel, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(fresnelProg.uColor, r, g, b)
        GLES20.glUniform1f(fresnelProg.uAlpha, alpha)
        GLES20.glUniform1f(fresnelProg.uPower, power)

        sphereMesh.vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(fresnelProg.aPos, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, sphereMesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(fresnelProg.aPos)

        sphereMesh.vertexBuffer.position(3)
        GLES20.glVertexAttribPointer(fresnelProg.aNormal, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, sphereMesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(fresnelProg.aNormal)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, sphereMesh.vertexCount)
    }
}
