package com.example.ea.bluetooth

object CommandBuilder {

    /**
     * 生成命令格式：
     * [0xAA] [opcode] [param1] [param2] [0x55] [crc]
     * - param1: interval（或 0）
     * - param2: duration
     */
    fun build(opcode: Byte, param1: Byte, param2: Byte): ByteArray {
        val core = byteArrayOf(0xAA.toByte(), opcode, param1, param2, 0x55.toByte())
        val crc = calculateCrc(core)
        return core + crc
    }

    private fun calculateCrc(bytes: ByteArray): Byte {
        var crc: Byte = 0x00
        for (b in bytes) {
            crc = (crc.toInt() xor b.toInt()).toByte()
        }
        return crc
    }
}
