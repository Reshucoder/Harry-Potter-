package com.example.gl3d

import android.opengl.GLES20
import android.opengl.Matrix
import com.example.domain.DuelAnimState
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Full 360-degree sculptural hierarchical skeletal renderer for native 3D characters:
 * - Wizard Rig: boots, pleated robe skirt, front/back stole, torus belt, rounded shoulder joints,
 *   curved wrap-around 3D billowing cape, sculpted hood + pointed hat, face contour, crystal-pommel wand.
 * - Gargoyle Boss Rig: floating spine-plated granite torso, muscular shoulders, horned snout,
 *   glowing rune eyes, bone-ribbed curved wings, articulated 3-segment swaying tail, orbiting crystals.
 */
class CharacterRigRenderer(
    private val box: GlMesh,
    private val robeSkirt: GlMesh,
    private val torsoCyl: GlMesh,
    private val limbCyl: GlMesh,
    private val wandCyl: GlMesh,
    private val sphere: GlMesh,
    private val wing: GlMesh,
    private val diamond: GlMesh,
    private val shadowDisc: GlMesh,
    private val cape: GlMesh,
    private val torus: GlMesh,
    private val hatCone: GlMesh
) {
    private val stack = Array(24) { FloatArray(16) }
    private var top = 0
    private val mvp = FloatArray(16)

    private fun push() {
        System.arraycopy(stack[top], 0, stack[top + 1], 0, 16)
        top++
    }

    private fun pop() {
        if (top > 0) top--
    }

    private fun translate(x: Float, y: Float, z: Float) = Matrix.translateM(stack[top], 0, x, y, z)
    private fun rotateX(deg: Float) = Matrix.rotateM(stack[top], 0, deg, 1f, 0f, 0f)
    private fun rotateY(deg: Float) = Matrix.rotateM(stack[top], 0, deg, 0f, 1f, 0f)
    private fun rotateZ(deg: Float) = Matrix.rotateM(stack[top], 0, deg, 0f, 0f, 1f)
    private fun scale(sx: Float, sy: Float, sz: Float) = Matrix.scaleM(stack[top], 0, sx, sy, sz)

    private fun drawMesh(
        mesh: GlMesh,
        prog: ShaderLibrary.LitProgram,
        vpMatrix: FloatArray,
        r: Float, g: Float, b: Float,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f,
        spec: Float = 0.25f,
        alpha: Float = 1f
    ) {
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, stack[top], 0)
        GLES20.glUniformMatrix4fv(prog.uMvp, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(prog.uModel, 1, false, stack[top], 0)
        GLES20.glUniform3f(prog.uBaseColor, r, g, b)
        GLES20.glUniform3f(prog.uEmissive, er, eg, eb)
        GLES20.glUniform1f(prog.uSpecular, spec)
        GLES20.glUniform1f(prog.uAlpha, alpha)

        mesh.vertexBuffer.position(0)
        GLES20.glVertexAttribPointer(prog.aPos, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(prog.aPos)

        mesh.vertexBuffer.position(3)
        GLES20.glVertexAttribPointer(prog.aNormal, 3, GLES20.GL_FLOAT, false, GlMesh.STRIDE_BYTES, mesh.vertexBuffer)
        GLES20.glEnableVertexAttribArray(prog.aNormal)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private data class Pose(
        val bodyPitch: Float,
        val bodyYaw: Float,
        val bodyRoll: Float,
        val bobY: Float,
        val lungeZ: Float,
        val rightShoulderX: Float,
        val rightShoulderZ: Float,
        val rightElbowX: Float,
        val leftShoulderX: Float,
        val leftShoulderZ: Float,
        val cloakSwing: Float,
        val wandGlow: Float,
        val wingFlapDeg: Float,
        val strideDeg: Float
    )

    private fun evaluatePose(state: DuelAnimState, t: Float, worldTime: Float): Pose {
        val breathe = sin(worldTime * 2.2f)
        val sway = cos(worldTime * 1.35f)
        return when (state) {
            DuelAnimState.IDLE -> Pose(
                bodyPitch = 2.5f + breathe * 1.5f,
                bodyYaw = sway * 5.5f,
                bodyRoll = sway * 1.4f,
                bobY = breathe * 0.032f,
                lungeZ = 0f,
                rightShoulderX = -32f + breathe * 4f,
                rightShoulderZ = -16f,
                rightElbowX = -26f,
                leftShoulderX = -14f - breathe * 2f,
                leftShoulderZ = 18f,
                cloakSwing = 8f + sin(worldTime * 2.5f) * 4.5f,
                wandGlow = 0.65f + 0.18f * sin(worldTime * 4.5f),
                wingFlapDeg = sin(worldTime * 3.1f) * 26f,
                strideDeg = sin(worldTime * 1.8f) * 5f
            )
            DuelAnimState.WINDUP -> {
                val p = (t / 0.5f).coerceIn(0f, 1f)
                Pose(
                    bodyPitch = -7f * p,
                    bodyYaw = -24f * p,
                    bodyRoll = 0f,
                    bobY = 0.05f * p,
                    lungeZ = -0.20f * p,
                    rightShoulderX = -102f * p + sin(worldTime * 12f) * 3f,
                    rightShoulderZ = -28f * p,
                    rightElbowX = -35f * p,
                    leftShoulderX = -28f * p,
                    leftShoulderZ = 30f * p,
                    cloakSwing = 24f * p,
                    wandGlow = 1.5f + 0.45f * sin(worldTime * 20f),
                    wingFlapDeg = 42f * p + sin(worldTime * 9f) * 14f,
                    strideDeg = 18f * p
                )
            }
            DuelAnimState.CAST_OFFENSIVE -> {
                val punch = exp(-t * 4.5f)
                Pose(
                    bodyPitch = 17f * punch,
                    bodyYaw = 22f * punch,
                    bodyRoll = -5f * punch,
                    bobY = 0.04f * punch,
                    lungeZ = 0.48f * punch,
                    rightShoulderX = -82f - 10f * punch,
                    rightShoulderZ = 12f * punch,
                    rightElbowX = -4f,
                    leftShoulderX = 24f * punch,
                    leftShoulderZ = 36f,
                    cloakSwing = 34f * punch + 10f,
                    wandGlow = 2.2f * punch + 0.55f,
                    wingFlapDeg = -36f * punch + 10f,
                    strideDeg = 28f * punch
                )
            }
            DuelAnimState.CAST_SHIELD -> {
                val lift = exp(-t * 2.5f)
                Pose(
                    bodyPitch = -4f,
                    bodyYaw = -12f * lift,
                    bodyRoll = 0f,
                    bobY = 0.02f,
                    lungeZ = -0.1f * lift,
                    rightShoulderX = -65f,
                    rightShoulderZ = 32f,
                    rightElbowX = -52f,
                    leftShoulderX = -60f,
                    leftShoulderZ = -26f,
                    cloakSwing = 16f + 12f * lift,
                    wandGlow = 1.6f,
                    wingFlapDeg = 18f,
                    strideDeg = 10f
                )
            }
            DuelAnimState.CAST_HEAL -> {
                val rise = exp(-t * 2.2f)
                Pose(
                    bodyPitch = -10f * rise,
                    bodyYaw = sway * 6f,
                    bodyRoll = 0f,
                    bobY = 0.16f * rise,
                    lungeZ = 0f,
                    rightShoulderX = -132f,
                    rightShoulderZ = -22f,
                    rightElbowX = -10f,
                    leftShoulderX = -118f,
                    leftShoulderZ = 22f,
                    cloakSwing = 26f * rise + 8f,
                    wandGlow = 1.95f,
                    wingFlapDeg = 34f,
                    strideDeg = 4f
                )
            }
            DuelAnimState.HIT_RECOIL -> {
                val snap = exp(-t * 4.0f)
                Pose(
                    bodyPitch = -24f * snap,
                    bodyYaw = 14f * snap,
                    bodyRoll = 12f * snap,
                    bobY = -0.05f * snap,
                    lungeZ = -0.45f * snap,
                    rightShoulderX = -20f + 24f * snap,
                    rightShoulderZ = -48f * snap,
                    rightElbowX = -12f,
                    leftShoulderX = -35f * snap,
                    leftShoulderZ = 52f * snap,
                    cloakSwing = 38f * snap,
                    wandGlow = 0.25f,
                    wingFlapDeg = -44f * snap,
                    strideDeg = -18f * snap
                )
            }
            DuelAnimState.STUNNED -> {
                val wobble = sin(worldTime * 6.5f)
                Pose(
                    bodyPitch = 18f + cos(worldTime * 3.8f) * 6f,
                    bodyYaw = wobble * 16f,
                    bodyRoll = wobble * 10f,
                    bobY = -0.08f,
                    lungeZ = -0.1f,
                    rightShoulderX = 12f,
                    rightShoulderZ = -32f,
                    rightElbowX = -18f,
                    leftShoulderX = 8f,
                    leftShoulderZ = 34f,
                    cloakSwing = 12f,
                    wandGlow = 0.15f,
                    wingFlapDeg = -18f + wobble * 10f,
                    strideDeg = 0f
                )
            }
            DuelAnimState.PARRY_REFLECT -> {
                val sweep = exp(-t * 3.6f)
                Pose(
                    bodyPitch = 6f * sweep,
                    bodyYaw = -28f * sweep,
                    bodyRoll = 6f * sweep,
                    bobY = 0.08f * sweep,
                    lungeZ = 0.28f * sweep,
                    rightShoulderX = -108f * sweep - 20f,
                    rightShoulderZ = 36f * sweep,
                    rightElbowX = -18f,
                    leftShoulderX = -20f,
                    leftShoulderZ = 30f,
                    cloakSwing = 34f * sweep,
                    wandGlow = 2.25f,
                    wingFlapDeg = 44f * sweep,
                    strideDeg = 22f * sweep
                )
            }
            DuelAnimState.VICTORY -> Pose(
                bodyPitch = -6f,
                bodyYaw = sin(worldTime * 1.4f) * 14f,
                bodyRoll = 0f,
                bobY = 0.06f + breathe * 0.03f,
                lungeZ = 0.1f,
                rightShoulderX = -142f + breathe * 6f,
                rightShoulderZ = -18f,
                rightElbowX = -12f,
                leftShoulderX = -15f,
                leftShoulderZ = 28f,
                cloakSwing = 15f + sin(worldTime * 3.0f) * 6f,
                wandGlow = 1.75f + 0.3f * sin(worldTime * 6f),
                wingFlapDeg = 38f + sin(worldTime * 3.5f) * 12f,
                strideDeg = 8f
            )
            DuelAnimState.DEFEAT -> {
                val fall = (t / 0.8f).coerceIn(0f, 1f)
                Pose(
                    bodyPitch = 42f * fall,
                    bodyYaw = 18f * fall,
                    bodyRoll = 22f * fall,
                    bobY = -0.58f * fall,
                    lungeZ = -0.2f * fall,
                    rightShoulderX = 28f * fall,
                    rightShoulderZ = -48f * fall,
                    rightElbowX = -10f,
                    leftShoulderX = 24f * fall,
                    leftShoulderZ = 44f * fall,
                    cloakSwing = 18f * fall,
                    wandGlow = 0.05f,
                    wingFlapDeg = -46f * fall,
                    strideDeg = 12f * fall
                )
            }
        }
    }

    fun drawWizard(
        prog: ShaderLibrary.LitProgram,
        vpMatrix: FloatArray,
        worldX: Float,
        worldZ: Float,
        facingYawDeg: Float,
        charScale: Float,
        robeRgb: FloatArray,
        trimRgb: FloatArray,
        wandCoreRgb: FloatArray,
        animState: DuelAnimState,
        animTimeSec: Float,
        worldTime: Float,
        hitFlash: Float = 0f,
        alpha: Float = 1f,
        showHat: Boolean = true
    ) {
        top = 0
        Matrix.setIdentityM(stack[0], 0)
        translate(worldX, 0f, worldZ)

        // Grounded soft contact shadow
        push()
        translate(0f, 0.02f, 0f)
        scale(0.86f * charScale, 1f, 0.86f * charScale)
        drawMesh(shadowDisc, prog, vpMatrix, 0.02f, 0.02f, 0.03f, spec = 0f, alpha = 0.56f * alpha)
        pop()

        val pose = evaluatePose(animState, animTimeSec, worldTime)
        val er = hitFlash * 0.85f
        val eg = hitFlash * 0.35f
        val eb = hitFlash * 0.25f

        rotateY(facingYawDeg + pose.bodyYaw)
        translate(0f, pose.bobY * charScale, pose.lungeZ * charScale)
        scale(charScale, charScale, charScale)
        rotateX(pose.bodyPitch)
        rotateZ(pose.bodyRoll)

        val robeDarkR = robeRgb[0] * 0.50f
        val robeDarkG = robeRgb[1] * 0.50f
        val robeDarkB = robeRgb[2] * 0.50f

        // Articulated boots stepping underneath robe skirt
        for (side in floatArrayOf(-1f, 1f)) {
            push()
            translate(side * 0.16f, 0.22f, 0f)
            rotateX(side * pose.strideDeg)
            push()
            translate(0f, -0.14f, 0.05f)
            scale(0.16f, 0.12f, 0.28f)
            drawMesh(sphere, prog, vpMatrix, 0.09f, 0.08f, 0.08f, spec = 0.45f, alpha = alpha)
            pop()
            pop()
        }

        // Flared pleated lower robe skirt
        push()
        translate(0f, 0.62f, 0f)
        drawMesh(robeSkirt, prog, vpMatrix, robeDarkR, robeDarkG, robeDarkB, er, eg, eb, spec = 0.16f, alpha = alpha)
        // Gold bottom hem ring
        translate(0f, -0.54f, 0f)
        scale(0.55f, 0.32f, 0.55f)
        drawMesh(torus, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], spec = 0.65f, alpha = alpha)
        pop()

        // Front & Back embroidered gold stole (looks tailored from 360°)
        for (zSign in floatArrayOf(-1f, 1f)) {
            push()
            translate(0f, 0.78f, zSign * 0.35f)
            scale(0.16f, 0.90f, 0.045f)
            drawMesh(box, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], er, eg, eb, spec = 0.60f, alpha = alpha)
            pop()
        }

        // Upper Torso & Gothic vestment
        push()
        translate(0f, 1.32f, 0f)
        drawMesh(torsoCyl, prog, vpMatrix, robeRgb[0], robeRgb[1], robeRgb[2], er, eg, eb, spec = 0.26f, alpha = alpha)

        // Sculpted 3D torus waist belt + clasp
        push()
        translate(0f, -0.28f, 0f)
        scale(0.32f, 0.75f, 0.32f)
        drawMesh(torus, prog, vpMatrix, 0.12f, 0.09f, 0.08f, spec = 0.42f, alpha = alpha)
        pop()
        push()
        translate(0f, -0.28f, 0.34f)
        scale(0.15f, 0.12f, 0.07f)
        drawMesh(box, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], spec = 0.85f, alpha = alpha)
        pop()

        // Rounded 3D Scarf / High Collar ring
        push()
        translate(0f, 0.35f, 0f)
        scale(0.34f, 0.95f, 0.32f)
        drawMesh(torus, prog, vpMatrix, trimRgb[0] * 0.85f, trimRgb[1] * 0.85f, trimRgb[2] * 0.85f, er, eg, eb, spec = 0.45f, alpha = alpha)
        pop()

        // Wrap-around curved 3D billowing Cape draping around back & sides
        push()
        translate(0f, 0.33f, 0f)
        rotateX(-pose.cloakSwing * 0.8f)
        drawMesh(cape, prog, vpMatrix, robeDarkR * 0.9f, robeDarkG * 0.9f, robeDarkB * 0.9f, er, eg, eb, spec = 0.22f, alpha = alpha)
        pop()

        // Head + Face + Sculpted Hood & Pointed Wizard Hat
        push()
        translate(0f, 0.64f, 0.02f)
        // Face skull contour
        push()
        scale(0.22f, 0.26f, 0.23f)
        drawMesh(sphere, prog, vpMatrix, 0.62f, 0.48f, 0.40f, er * 0.3f, eg * 0.3f, eb * 0.3f, spec = 0.18f, alpha = alpha)
        pop()
        // Hood shell wrapping sides & back
        push()
        translate(0f, 0.05f, -0.08f)
        scale(0.28f, 0.31f, 0.28f)
        drawMesh(sphere, prog, vpMatrix, robeDarkR, robeDarkG, robeDarkB, er, eg, eb, spec = 0.2f, alpha = alpha)
        pop()
        // Sculpted Pointed Gothic Hat
        if (showHat) {
            push()
            translate(0f, 0.22f, -0.02f)
            // Hat brim
            push()
            scale(0.56f, 0.06f, 0.56f)
            drawMesh(sphere, prog, vpMatrix, robeDarkR * 0.8f, robeDarkG * 0.8f, robeDarkB * 0.8f, spec = 0.25f, alpha = alpha)
            pop()
            // Gold hatband
            push()
            translate(0f, 0.04f, 0f)
            scale(0.27f, 0.45f, 0.27f)
            drawMesh(torus, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], spec = 0.72f, alpha = alpha)
            pop()
            // Angled pointed spire
            translate(0f, 0.34f, -0.05f)
            rotateX(-14f)
            drawMesh(hatCone, prog, vpMatrix, robeDarkR * 0.88f, robeDarkG * 0.88f, robeDarkB * 0.88f, spec = 0.22f, alpha = alpha)
            pop()
        }
        // Glowing eyes
        val eyeGlow = 0.45f + pose.wandGlow * 0.38f
        for (side in floatArrayOf(-0.08f, 0.08f)) {
            push()
            translate(side, 0.02f, 0.20f)
            scale(0.032f, 0.022f, 0.028f)
            drawMesh(
                sphere, prog, vpMatrix,
                wandCoreRgb[0], wandCoreRgb[1], wandCoreRgb[2],
                wandCoreRgb[0] * eyeGlow, wandCoreRgb[1] * eyeGlow, wandCoreRgb[2] * eyeGlow,
                spec = 0.1f, alpha = alpha
            )
            pop()
        }
        pop()

        // Left Arm with rounded shoulder + elbow joints
        push()
        translate(-0.41f, 0.22f, 0f)
        push()
        scale(0.145f, 0.145f, 0.145f)
        drawMesh(sphere, prog, vpMatrix, robeRgb[0], robeRgb[1], robeRgb[2], er, eg, eb, spec = 0.25f, alpha = alpha)
        pop()
        rotateZ(pose.leftShoulderZ)
        rotateX(pose.leftShoulderX)
        push()
        translate(0f, -0.24f, 0f)
        drawMesh(limbCyl, prog, vpMatrix, robeRgb[0] * 0.86f, robeRgb[1] * 0.86f, robeRgb[2] * 0.86f, er, eg, eb, spec = 0.22f, alpha = alpha)
        pop()
        translate(0f, -0.48f, 0.03f)
        push()
        scale(0.095f, 0.095f, 0.095f)
        drawMesh(sphere, prog, vpMatrix, robeDarkR, robeDarkG, robeDarkB, spec = 0.2f, alpha = alpha)
        pop()
        translate(0f, -0.06f, 0.04f)
        scale(0.08f, 0.08f, 0.08f)
        drawMesh(sphere, prog, vpMatrix, 0.72f, 0.58f, 0.48f, spec = 0.2f, alpha = alpha)
        pop()

        // Right Casting Arm + Rounded Joints + Crystal-Pommel Wand
        push()
        translate(0.41f, 0.22f, 0f)
        push()
        scale(0.145f, 0.145f, 0.145f)
        drawMesh(sphere, prog, vpMatrix, robeRgb[0], robeRgb[1], robeRgb[2], er, eg, eb, spec = 0.26f, alpha = alpha)
        pop()
        rotateZ(pose.rightShoulderZ)
        rotateX(pose.rightShoulderX)
        push()
        translate(0f, -0.22f, 0f)
        drawMesh(limbCyl, prog, vpMatrix, robeRgb[0], robeRgb[1], robeRgb[2], er, eg, eb, spec = 0.26f, alpha = alpha)
        pop()

        // Elbow sphere + forearm
        translate(0f, -0.44f, 0f)
        push()
        scale(0.105f, 0.105f, 0.105f)
        drawMesh(sphere, prog, vpMatrix, robeDarkR, robeDarkG, robeDarkB, spec = 0.2f, alpha = alpha)
        pop()
        rotateX(pose.rightElbowX)
        push()
        translate(0f, -0.20f, 0f)
        scale(0.88f, 0.88f, 0.88f)
        drawMesh(limbCyl, prog, vpMatrix, robeDarkR, robeDarkG, robeDarkB, er, eg, eb, spec = 0.24f, alpha = alpha)
        pop()
        // Gold cuff ring
        push()
        translate(0f, -0.38f, 0f)
        scale(0.11f, 0.6f, 0.11f)
        drawMesh(torus, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], spec = 0.85f, alpha = alpha)
        pop()
        // Hand
        translate(0f, -0.44f, 0f)
        push()
        scale(0.088f, 0.088f, 0.088f)
        drawMesh(sphere, prog, vpMatrix, 0.72f, 0.58f, 0.48f, spec = 0.2f, alpha = alpha)
        pop()

        // Carved Wand with Crystal Pommel
        rotateX(78f)
        push()
        translate(0f, 0.08f, 0f)
        scale(0.055f, 0.09f, 0.055f)
        drawMesh(diamond, prog, vpMatrix, trimRgb[0], trimRgb[1], trimRgb[2], wandCoreRgb[0] * 0.4f, wandCoreRgb[1] * 0.4f, wandCoreRgb[2] * 0.4f, spec = 0.9f, alpha = alpha)
        pop()
        push()
        translate(0f, -0.38f, 0f)
        drawMesh(wandCyl, prog, vpMatrix, 0.28f, 0.17f, 0.10f, spec = 0.55f, alpha = alpha)
        pop()

        // Glowing Wand Tip Core Orb
        push()
        translate(0f, -0.78f, 0f)
        val orbScale = 0.08f + 0.05f * pose.wandGlow.coerceAtMost(1.8f)
        scale(orbScale, orbScale, orbScale)
        drawMesh(
            sphere, prog, vpMatrix,
            1f, 1f, 1f,
            wandCoreRgb[0] * pose.wandGlow, wandCoreRgb[1] * pose.wandGlow, wandCoreRgb[2] * pose.wandGlow,
            spec = 0.9f, alpha = alpha
        )
        pop()

        pop() // Right arm
        pop() // Torso
    }

    fun drawGargoyleBoss(
        prog: ShaderLibrary.LitProgram,
        vpMatrix: FloatArray,
        worldX: Float,
        worldZ: Float,
        facingYawDeg: Float,
        charScale: Float,
        stoneRgb: FloatArray,
        accentRgb: FloatArray,
        eyeRgb: FloatArray,
        animState: DuelAnimState,
        animTimeSec: Float,
        worldTime: Float,
        hitFlash: Float = 0f
    ) {
        top = 0
        Matrix.setIdentityM(stack[0], 0)
        translate(worldX, 0f, worldZ)

        // Contact shadow
        push()
        translate(0f, 0.02f, 0f)
        scale(1.22f * charScale, 1f, 1.22f * charScale)
        drawMesh(shadowDisc, prog, vpMatrix, 0.01f, 0.02f, 0.02f, spec = 0f, alpha = 0.62f)
        pop()

        val pose = evaluatePose(animState, animTimeSec, worldTime)
        val hoverY = 0.66f + sin(worldTime * 2.4f) * 0.15f + pose.bobY
        val er = hitFlash * 0.7f
        val eg = hitFlash * 0.9f
        val eb = hitFlash * 0.5f

        rotateY(facingYawDeg + pose.bodyYaw)
        translate(0f, hoverY * charScale, pose.lungeZ * charScale)
        scale(charScale, charScale, charScale)
        rotateX(pose.bodyPitch + 10f)
        rotateZ(pose.bodyRoll)

        // Articulated 3-segment sweeping stone tail (great 360° silhouette!)
        push()
        translate(0f, 0.35f, -0.26f)
        for (seg in 0..2) {
            rotateX(-24f + sin(worldTime * 3.0f + seg * 0.9f) * 8f)
            rotateY(cos(worldTime * 2.2f + seg) * 14f)
            push()
            translate(0f, -0.26f, 0f)
            scale(0.68f - seg * 0.16f, 0.85f, 0.68f - seg * 0.16f)
            drawMesh(limbCyl, prog, vpMatrix, stoneRgb[0] * 0.75f, stoneRgb[1] * 0.75f, stoneRgb[2] * 0.75f, er, eg, eb, spec = 0.3f)
            pop()
            translate(0f, -0.46f, 0f)
        }
        scale(0.18f, 0.38f, 0.12f)
        drawMesh(diamond, prog, vpMatrix, accentRgb[0], accentRgb[1], accentRgb[2], eyeRgb[0] * 0.4f, eyeRgb[1] * 0.4f, eyeRgb[2] * 0.4f, spec = 0.75f)
        pop()

        // Lower stone spire pelvis
        push()
        translate(0f, 0.28f, -0.06f)
        scale(0.86f, 0.92f, 0.86f)
        rotateX(12f)
        drawMesh(robeSkirt, prog, vpMatrix, stoneRgb[0] * 0.72f, stoneRgb[1] * 0.72f, stoneRgb[2] * 0.72f, er, eg, eb, spec = 0.28f)
        pop()

        // Granite muscular chest + dorsal spine ridge plates
        push()
        translate(0f, 1.00f, 0f)
        scale(1.28f, 1.16f, 1.08f)
        drawMesh(torsoCyl, prog, vpMatrix, stoneRgb[0], stoneRgb[1], stoneRgb[2], er, eg, eb, spec = 0.36f)
        pop()
        for (i in 0..2) {
            push()
            translate(0f, 0.78f + i * 0.28f, -0.38f)
            rotateX(-36f)
            scale(0.12f, 0.34f, 0.22f)
            drawMesh(diamond, prog, vpMatrix, stoneRgb[0] * 0.58f, stoneRgb[1] * 0.58f, stoneRgb[2] * 0.58f, spec = 0.4f)
            pop()
        }

        // Chest Rune Core
        val pulse = 0.9f + 0.35f * sin(worldTime * 4.2f)
        push()
        translate(0f, 1.04f, 0.39f)
        scale(0.25f, 0.31f, 0.16f)
        drawMesh(
            diamond, prog, vpMatrix,
            eyeRgb[0], eyeRgb[1], eyeRgb[2],
            eyeRgb[0] * pulse * (0.7f + pose.wandGlow * 0.4f),
            eyeRgb[1] * pulse * (0.7f + pose.wandGlow * 0.4f),
            eyeRgb[2] * pulse * (0.7f + pose.wandGlow * 0.4f),
            spec = 0.9f
        )
        pop()

        // Head + Snout + Horns + Glowing Eyes
        push()
        translate(0f, 1.66f, 0.14f)
        push()
        scale(0.35f, 0.32f, 0.39f)
        drawMesh(sphere, prog, vpMatrix, stoneRgb[0] * 0.9f, stoneRgb[1] * 0.9f, stoneRgb[2] * 0.9f, er, eg, eb, spec = 0.3f)
        pop()
        // Sculpted jaw/snout
        push()
        translate(0f, -0.10f, 0.28f)
        scale(0.19f, 0.14f, 0.22f)
        drawMesh(sphere, prog, vpMatrix, stoneRgb[0] * 0.78f, stoneRgb[1] * 0.78f, stoneRgb[2] * 0.78f, spec = 0.32f)
        pop()
        // Multi-angled swept horns
        for (dir in floatArrayOf(-1f, 1f)) {
            push()
            translate(dir * 0.22f, 0.28f, -0.06f)
            rotateZ(-dir * 32f)
            rotateX(-24f)
            scale(0.08f, 0.50f, 0.08f)
            drawMesh(diamond, prog, vpMatrix, accentRgb[0] * 0.7f, accentRgb[1] * 0.7f, accentRgb[2] * 0.7f, spec = 0.5f)
            pop()
        }
        // Piercing glowing eyes
        for (dir in floatArrayOf(-0.12f, 0.12f)) {
            push()
            translate(dir, 0.04f, 0.33f)
            scale(0.065f, 0.036f, 0.04f)
            drawMesh(sphere, prog, vpMatrix, eyeRgb[0], eyeRgb[1], eyeRgb[2], eyeRgb[0] * 1.5f, eyeRgb[1] * 1.5f, eyeRgb[2] * 1.5f, spec = 0.9f)
            pop()
        }
        pop()

        // Sculpted curved 3D bone-ribbed wings
        for (dir in floatArrayOf(-1f, 1f)) {
            push()
            translate(dir * 0.40f, 1.26f, -0.22f)
            if (dir < 0f) rotateY(180f)
            rotateY(-dir * (16f + pose.wingFlapDeg * 0.4f))
            rotateZ(pose.wingFlapDeg * 0.85f)
            scale(1.18f, 1.18f, 1.18f)
            drawMesh(wing, prog, vpMatrix, stoneRgb[0] * 0.65f, stoneRgb[1] * 0.68f, stoneRgb[2] * 0.66f, er, eg, eb, spec = 0.35f)
            pop()
        }

        // Muscular rounded shoulders + clawed forearms
        for (dir in floatArrayOf(-1f, 1f)) {
            push()
            translate(dir * 0.58f, 1.16f, 0.06f)
            push()
            scale(0.20f, 0.20f, 0.20f)
            drawMesh(sphere, prog, vpMatrix, stoneRgb[0] * 0.88f, stoneRgb[1] * 0.88f, stoneRgb[2] * 0.88f, er, eg, eb, spec = 0.32f)
            pop()
            rotateZ(dir * 26f + if (dir > 0) pose.rightShoulderZ * 0.4f else pose.leftShoulderZ * 0.4f)
            rotateX(if (dir > 0) pose.rightShoulderX * 0.7f else pose.leftShoulderX * 0.7f - 18f)
            push()
            translate(0f, -0.32f, 0f)
            scale(1.18f, 1.12f, 1.18f)
            drawMesh(limbCyl, prog, vpMatrix, stoneRgb[0] * 0.85f, stoneRgb[1] * 0.85f, stoneRgb[2] * 0.85f, er, eg, eb, spec = 0.28f)
            pop()
            push()
            translate(0f, -0.68f, 0.08f)
            scale(0.16f, 0.24f, 0.16f)
            drawMesh(diamond, prog, vpMatrix, eyeRgb[0] * 0.7f, eyeRgb[1] * 0.7f, eyeRgb[2] * 0.7f, eyeRgb[0] * 0.5f, eyeRgb[1] * 0.5f, eyeRgb[2] * 0.5f, spec = 0.65f)
            pop()
            pop()
        }

        // Angled rotating arcane rune halo behind boss + 4 orbiting crystals
        push()
        translate(0f, 1.25f, -0.45f)
        rotateX(76f)
        rotateY(worldTime * 35f)
        scale(1.18f, 0.6f, 1.18f)
        drawMesh(torus, prog, vpMatrix, accentRgb[0], accentRgb[1], accentRgb[2], eyeRgb[0] * 0.55f, eyeRgb[1] * 0.55f, eyeRgb[2] * 0.55f, spec = 0.9f, alpha = 0.78f)
        pop()

        for (i in 0 until 4) {
            val angle = worldTime * 1.45f + i * 90f * (Math.PI.toFloat() / 180f)
            val ox = cos(angle) * 1.32f
            val oz = sin(angle) * 1.32f
            val oy = 1.05f + sin(worldTime * 3.1f + i * 1.4f) * 0.18f
            push()
            translate(ox, oy, oz)
            rotateY(worldTime * 90f + i * 45f)
            scale(0.22f, 0.38f, 0.22f)
            drawMesh(diamond, prog, vpMatrix, accentRgb[0], accentRgb[1], accentRgb[2], eyeRgb[0] * 0.7f, eyeRgb[1] * 0.7f, eyeRgb[2] * 0.7f, spec = 0.85f)
            pop()
        }
    }
}
