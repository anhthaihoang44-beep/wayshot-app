package com.wayshot.app.data.gl

import android.opengl.GLES30
import android.util.Log

class GLShaderProgram(
    vertexShaderCode: String,
    fragmentShaderCode: String
) {
    val programId: Int

    init {
        val vertexShader = compileShader(GLES30.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentShaderCode)

        programId = GLES30.glCreateProgram()
        check(programId != 0) { "Không thể tạo OpenGL Program" }

        GLES30.glAttachShader(programId, vertexShader)
        GLES30.glAttachShader(programId, fragmentShader)
        GLES30.glLinkProgram(programId)

        val linkStatus = IntArray(1)
        GLES30.glGetProgramiv(programId, GLES30.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            val error = GLES30.glGetProgramInfoLog(programId)
            GLES30.glDeleteProgram(programId)
            throw RuntimeException("Lỗi link Shader Program: $error")
        }

        // Dọn dẹp shader sau khi link
        GLES30.glDeleteShader(vertexShader)
        GLES30.glDeleteShader(fragmentShader)
    }

    fun use() {
        GLES30.glUseProgram(programId)
    }

    fun getUniformLocation(name: String): Int =
        GLES30.glGetUniformLocation(programId, name)

    fun getAttribLocation(name: String): Int =
        GLES30.glGetAttribLocation(programId, name)

    fun setFloat(name: String, value: Float) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniform1f(loc, value)
    }

    fun setInt(name: String, value: Int) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniform1i(loc, value)
    }

    fun setVec2(name: String, x: Float, y: Float) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniform2f(loc, x, y)
    }

    fun setVec3(name: String, x: Float, y: Float, z: Float) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniform3f(loc, x, y, z)
    }

    fun setVec4(name: String, x: Float, y: Float, z: Float, w: Float) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniform4f(loc, x, y, z, w)
    }

    fun setMat4(name: String, matrix: FloatArray) {
        val loc = getUniformLocation(name)
        if (loc != -1) GLES30.glUniformMatrix4fv(loc, 1, false, matrix, 0)
    }

    fun delete() {
        GLES30.glDeleteProgram(programId)
    }

    companion object {
        private const val TAG = "GLShaderProgram"

        private fun compileShader(type: Int, shaderCode: String): Int {
            val shader = GLES30.glCreateShader(type)
            GLES30.glShaderSource(shader, shaderCode)
            GLES30.glCompileShader(shader)

            val compileStatus = IntArray(1)
            GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compileStatus, 0)
            if (compileStatus[0] == 0) {
                val error = GLES30.glGetShaderInfoLog(shader)
                GLES30.glDeleteShader(shader)
                Log.e(TAG, "Lỗi biên dịch shader: $error\nCode:\n$shaderCode")
                throw RuntimeException("Lỗi biên dịch Shader: $error")
            }
            return shader
        }
    }
}
