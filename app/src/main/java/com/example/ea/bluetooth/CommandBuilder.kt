package com.example.ea.bluetooth

object CommandBuilder {

    fun build(opcode: Byte, param: Byte): ByteArray {
        val core = byteArrayOf(0xAA.toByte(), opcode, param, 0x55.toByte())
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
