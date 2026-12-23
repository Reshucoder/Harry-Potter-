package com.example.gl3d

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Holds interleaved position (3 floats) + normal (3 floats) vertex buffers for OpenGL ES 2.0/3.0.
 */
class GlMesh(
    val vertexBuffer: FloatBuffer,
    val vertexCount: Int
) {
    companion object {
        const val FLOATS_PER_VERTEX = 6
        const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4
    }
}

object MeshBuilder {

    private fun pack(data: FloatArray): GlMesh {
        val bb = ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
        fb.put(data).position(0)
        return GlMesh(fb, data.size / GlMesh.FLOATS_PER_VERTEX)
    }

    private fun MutableList<Float>.addVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float
    ) {
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
        add(x); add(y); add(z)
        add(nx / len); add(ny / len); add(nz / len)
    }

    private fun MutableList<Float>.addTri(
        x0: Float, y0: Float, z0: Float,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float
    ) {
        val ux = x1 - x0; val uy = y1 - y0; val uz = z1 - z0
        val vx = x2 - x0; val vy = y2 - y0; val vz = z2 - z0
        val nx = uy * vz - uz * vy
        val ny = uz * vx - ux * vz
        val nz = ux * vy - uy * vx
        addVertex(x0, y0, z0, nx, ny, nz)
        addVertex(x1, y1, z1, nx, ny, nz)
        addVertex(x2, y2, z2, nx, ny, nz)
    }

    private fun MutableList<Float>.addQuad(
        x0: Float, y0: Float, z0: Float,
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float
    ) {
        addTri(x0, y0, z0, x1, y1, z1, x2, y2, z2)
        addTri(x0, y0, z0, x2, y2, z2, x3, y3, z3)
    }

    fun box(w: Float = 1f, h: Float = 1f, d: Float = 1f): GlMesh {
        val hx = w * 0.5f; val hy = h * 0.5f; val hz = d * 0.5f
        val list = ArrayList<Float>(36 * 6)
        list.addQuad(-hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz)
        list.addQuad(hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz)
        list.addQuad(-hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz)
        list.addQuad(hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz)
        list.addQuad(-hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz)
        list.addQuad(-hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz)
        return pack(list.toFloatArray())
    }

    fun taperedCylinder(
        bottomRadius: Float,
        topRadius: Float,
        height: Float,
        segments: Int = 18
    ): GlMesh {
        val hy = height * 0.5f
        val list = ArrayList<Float>(segments * 12 * 6)
        val slopeY = (bottomRadius - topRadius) / height.coerceAtLeast(0.001f)

        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

            val bx0 = bottomRadius * c0; val bz0 = bottomRadius * s0
            val bx1 = bottomRadius * c1; val bz1 = bottomRadius * s1
            val tx0 = topRadius * c0; val tz0 = topRadius * s0
            val tx1 = topRadius * c1; val tz1 = topRadius * s1

            list.addVertex(bx0, -hy, bz0, c0, slopeY, s0)
            list.addVertex(bx1, -hy, bz1, c1, slopeY, s1)
            list.addVertex(tx1, hy, tz1, c1, slopeY, s1)

            list.addVertex(bx0, -hy, bz0, c0, slopeY, s0)
            list.addVertex(tx1, hy, tz1, c1, slopeY, s1)
            list.addVertex(tx0, hy, tz0, c0, slopeY, s0)

            if (topRadius > 0.001f) {
                list.addVertex(0f, hy, 0f, 0f, 1f, 0f)
                list.addVertex(tx1, hy, tz1, 0f, 1f, 0f)
                list.addVertex(tx0, hy, tz0, 0f, 1f, 0f)
            }
            if (bottomRadius > 0.001f) {
                list.addVertex(0f, -hy, 0f, 0f, -1f, 0f)
                list.addVertex(bx0, -hy, bz0, 0f, -1f, 0f)
                list.addVertex(bx1, -hy, bz1, 0f, -1f, 0f)
            }
        }
        return pack(list.toFloatArray())
    }

    /**
     * Sculpted curved wrap-around 3D wizard cape draping naturally around back & sides.
     * Top hangs from y = 0, bottom flares out at y = -height.
     */
    fun curvedCape(
        topRadius: Float = 0.34f,
        bottomRadius: Float = 0.72f,
        height: Float = 1.48f,
        arcDegrees: Float = 205f,
        segments: Int = 18
    ): GlMesh {
        val list = ArrayList<Float>(segments * 12 * 6)
        val startRad = (-arcDegrees * 0.5f + 180f) * (PI.toFloat() / 180f)
        val stepRad = (arcDegrees * (PI.toFloat() / 180f)) / segments

        for (i in 0 until segments) {
            val a0 = startRad + i * stepRad
            val a1 = startRad + (i + 1) * stepRad
            val s0 = sin(a0); val c0 = cos(a0)
            val s1 = sin(a1); val c1 = cos(a1)

            // Subtle pleated cloth wave along bottom hem
            val pleat0 = sin(i * 1.9f) * 0.045f
            val pleat1 = sin((i + 1) * 1.9f) * 0.045f

            val tx0 = topRadius * s0; val tz0 = topRadius * c0
            val tx1 = topRadius * s1; val tz1 = topRadius * c1
            val bx0 = (bottomRadius + pleat0) * s0; val bz0 = (bottomRadius + pleat0) * c0
            val bx1 = (bottomRadius + pleat1) * s1; val bz1 = (bottomRadius + pleat1) * c1

            // Outer surface
            list.addVertex(bx0, -height, bz0, s0, 0.22f, c0)
            list.addVertex(bx1, -height, bz1, s1, 0.22f, c1)
            list.addVertex(tx1, 0f, tz1, s1, 0.22f, c1)

            list.addVertex(bx0, -height, bz0, s0, 0.22f, c0)
            list.addVertex(tx1, 0f, tz1, s1, 0.22f, c1)
            list.addVertex(tx0, 0f, tz0, s0, 0.22f, c0)

            // Inner surface facing inward so cape reads solid from 360°
            list.addVertex(bx1, -height, bz1, -s1, -0.1f, -c1)
            list.addVertex(bx0, -height, bz0, -s0, -0.1f, -c0)
            list.addVertex(tx0, 0f, tz0, -s0, -0.1f, -c0)

            list.addVertex(bx1, -height, bz1, -s1, -0.1f, -c1)
            list.addVertex(tx0, 0f, tz0, -s0, -0.1f, -c0)
            list.addVertex(tx1, 0f, tz1, -s1, -0.1f, -c1)
        }
        return pack(list.toFloatArray())
    }

    /**
     * True 3D Torus ring for astrolabe chandeliers, pillar capitals, belts, and floating halos.
     */
    fun torus(
        majorRadius: Float = 1f,
        minorRadius: Float = 0.08f,
        majorSegments: Int = 28,
        minorSegments: Int = 12
    ): GlMesh {
        val list = ArrayList<Float>(majorSegments * minorSegments * 6 * 6)
        for (i in 0 until majorSegments) {
            val u0 = (i.toDouble() / majorSegments) * 2.0 * PI
            val u1 = ((i + 1).toDouble() / majorSegments) * 2.0 * PI
            val cu0 = cos(u0).toFloat(); val su0 = sin(u0).toFloat()
            val cu1 = cos(u1).toFloat(); val su1 = sin(u1).toFloat()

            for (j in 0 until minorSegments) {
                val v0 = (j.toDouble() / minorSegments) * 2.0 * PI
                val v1 = ((j + 1).toDouble() / minorSegments) * 2.0 * PI
                val cv0 = cos(v0).toFloat(); val sv0 = sin(v0).toFloat()
                val cv1 = cos(v1).toFloat(); val sv1 = sin(v1).toFloat()

                fun emit(cu: Float, su: Float, cv: Float, sv: Float) {
                    val r = majorRadius + minorRadius * cv
                    list.addVertex(r * cu, minorRadius * sv, r * su, cv * cu, sv, cv * su)
                }

                emit(cu0, su0, cv0, sv0)
                emit(cu1, su1, cv0, sv0)
                emit(cu1, su1, cv1, sv1)

                emit(cu0, su0, cv0, sv0)
                emit(cu1, su1, cv1, sv1)
                emit(cu0, su0, cv1, sv1)
            }
        }
        return pack(list.toFloatArray())
    }

    /**
     * True curved Gothic pointed vault arch rib spanning X in [-halfSpan, +halfSpan].
     */
    fun pointedGothicArch(
        halfSpan: Float = 4.2f,
        archRise: Float = 3.2f,
        thickness: Float = 0.42f,
        depth: Float = 0.56f,
        steps: Int = 10
    ): GlMesh {
        val list = ArrayList<Float>(steps * 2 * 36 * 6)
        val hd = depth * 0.5f

        for (side in floatArrayOf(-1f, 1f)) {
            for (i in 0 until steps) {
                val t0 = i.toFloat() / steps
                val t1 = (i + 1).toFloat() / steps

                val x0 = side * halfSpan * (1f - t0)
                val y0 = archRise * sin(t0 * PI.toFloat() * 0.5f)
                val x1 = side * halfSpan * (1f - t1)
                val y1 = archRise * sin(t1 * PI.toFloat() * 0.5f)

                // Compute outward offset normal perpendicular to arch curve
                val dx = x1 - x0; val dy = y1 - y0
                val len = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                var nx = -dy / len * side
                var ny = dx / len * side
                if (ny < 0f) { nx = -nx; ny = -ny }

                val ox0 = x0 + nx * thickness; val oy0 = y0 + ny * thickness
                val ox1 = x1 + nx * thickness; val oy1 = y1 + ny * thickness

                // Front face
                list.addQuad(x0, y0, hd, x1, y1, hd, ox1, oy1, hd, ox0, oy0, hd)
                // Back face
                list.addQuad(x1, y1, -hd, x0, y0, -hd, ox0, oy0, -hd, ox1, oy1, -hd)
                // Inner curve soffit
                list.addQuad(x0, y0, -hd, x1, y1, -hd, x1, y1, hd, x0, y0, hd)
                // Outer ridge extrados
                list.addQuad(ox0, oy0, hd, ox1, oy1, hd, ox1, oy1, -hd, ox0, oy0, -hd)
            }
        }
        return pack(list.toFloatArray())
    }

    /**
     * Smooth UV sphere of radius 1.
     */
    fun sphere(rings: Int = 14, sectors: Int = 20): GlMesh {
        val list = ArrayList<Float>(rings * sectors * 6 * 6)
        for (r in 0 until rings) {
            val phi0 = (-PI / 2.0) + (r.toDouble() / rings) * PI
            val phi1 = (-PI / 2.0) + ((r + 1).toDouble() / rings) * PI
            val y0 = sin(phi0).toFloat(); val rad0 = cos(phi0).toFloat()
            val y1 = sin(phi1).toFloat(); val rad1 = cos(phi1).toFloat()

            for (s in 0 until sectors) {
                val th0 = (s.toDouble() / sectors) * 2.0 * PI
                val th1 = ((s + 1).toDouble() / sectors) * 2.0 * PI
                val x00 = rad0 * cos(th0).toFloat(); val z00 = rad0 * sin(th0).toFloat()
                val x01 = rad0 * cos(th1).toFloat(); val z01 = rad0 * sin(th1).toFloat()
                val x10 = rad1 * cos(th0).toFloat(); val z10 = rad1 * sin(th0).toFloat()
                val x11 = rad1 * cos(th1).toFloat(); val z11 = rad1 * sin(th1).toFloat()

                list.addVertex(x00, y0, z00, x00, y0, z00)
                list.addVertex(x01, y0, z01, x01, y0, z01)
                list.addVertex(x11, y1, z11, x11, y1, z11)

                list.addVertex(x00, y0, z00, x00, y0, z00)
                list.addVertex(x11, y1, z11, x11, y1, z11)
                list.addVertex(x10, y1, z10, x10, y1, z10)
            }
        }
        return pack(list.toFloatArray())
    }

    fun disc(radius: Float = 1f, segments: Int = 24): GlMesh {
        val list = ArrayList<Float>(segments * 3 * 6)
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            list.addVertex(0f, 0f, 0f, 0f, 1f, 0f)
            list.addVertex(radius * cos(a1).toFloat(), 0f, radius * sin(a1).toFloat(), 0f, 1f, 0f)
            list.addVertex(radius * cos(a0).toFloat(), 0f, radius * sin(a0).toFloat(), 0f, 1f, 0f)
        }
        return pack(list.toFloatArray())
    }

    fun ring(innerR: Float, outerR: Float, segments: Int = 36): GlMesh {
        val list = ArrayList<Float>(segments * 6 * 6)
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()

            list.addVertex(innerR * c0, 0f, innerR * s0, 0f, 1f, 0f)
            list.addVertex(outerR * c1, 0f, outerR * s1, 0f, 1f, 0f)
            list.addVertex(outerR * c0, 0f, outerR * s0, 0f, 1f, 0f)

            list.addVertex(innerR * c0, 0f, innerR * s0, 0f, 1f, 0f)
            list.addVertex(innerR * c1, 0f, innerR * s1, 0f, 1f, 0f)
            list.addVertex(outerR * c1, 0f, outerR * s1, 0f, 1f, 0f)
        }
        return pack(list.toFloatArray())
    }

    fun diamond(radius: Float = 0.5f, height: Float = 1f): GlMesh {
        val hy = height * 0.5f
        val list = ArrayList<Float>(8 * 3 * 6)
        val pts = arrayOf(
            floatArrayOf(radius, 0f, 0f),
            floatArrayOf(0f, 0f, radius),
            floatArrayOf(-radius, 0f, 0f),
            floatArrayOf(0f, 0f, -radius)
        )
        for (i in 0..3) {
            val a = pts[i]
            val b = pts[(i + 1) % 4]
            list.addTri(0f, hy, 0f, b[0], b[1], b[2], a[0], a[1], a[2])
            list.addTri(0f, -hy, 0f, a[0], a[1], a[2], b[0], b[1], b[2])
        }
        return pack(list.toFloatArray())
    }

    /**
     * Sculpted 3D bat/gargoyle wing with curved arch depth & scalloped trailing membrane.
     */
    fun wingMembrane(): GlMesh {
        val list = ArrayList<Float>(24 * 3 * 6)
        val root = floatArrayOf(0f, 0f, 0f)
        val elbow = floatArrayOf(0.50f, 0.44f, -0.09f)
        val wrist = floatArrayOf(0.95f, 0.36f, -0.03f)
        val tip = floatArrayOf(1.42f, 0.16f, 0.16f)
        val f1 = floatArrayOf(1.12f, -0.34f, 0.12f)
        val f2 = floatArrayOf(0.76f, -0.48f, 0.04f)
        val f3 = floatArrayOf(0.32f, -0.38f, -0.04f)

        val tris = arrayOf(
            arrayOf(root, elbow, f3),
            arrayOf(elbow, f2, f3),
            arrayOf(elbow, wrist, f2),
            arrayOf(wrist, f1, f2),
            arrayOf(wrist, tip, f1)
        )
        for (t in tris) {
            list.addTri(t[0][0], t[0][1], t[0][2], t[1][0], t[1][1], t[1][2], t[2][0], t[2][1], t[2][2])
            list.addTri(t[0][0], t[0][1], t[0][2], t[2][0], t[2][1], t[2][2], t[1][0], t[1][1], t[1][2])
        }
        return pack(list.toFloatArray())
    }
}
