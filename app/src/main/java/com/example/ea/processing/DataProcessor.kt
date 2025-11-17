package com.example.ea.processing

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

/**
 * ✅ 重构后的数据类
 *
 * 它仍然包含所有中间值，但它的 toString() 方法
 * 现在只返回最终的计算结果。
 */
data class ProcessedPacket(
    // 原始 ADC 值
    val ch1_adc: Int,
    val ch2_adc: Int,
    val ch3_adc: Int,
    val ch4_adc: Int,
    val cal_adc: Int, // 包内校准值

    // 计算后的最终值
    val na: Float,
    val k: Float,
    val ca: Float,
    val ph: Float
) {
    /**
     * ✅ 自定义 toString() (已修改)
     *
     * 现在【只】返回最终的计算值，格式为十进制浮点数。
     * 实现了 "计算后的数据单独显示"。
     */
    override fun toString(): String {
        return String.format(
            Locale.US,
            "Na: %.5f,  K: %.5f,  Ca: %.5f,  pH: %.5f",
            na, k, ca, ph
        )
    }
}

/**
 * 专用数据处理器 (Singleton)
 */
object DataProcessor {

    /**
     * ❗❗❗ 警告：关键参数 ❗❗❗
     *
     * 您必须将这个 1.0 替换为您从厂家获取的【实际校准值】。
     *
     * 根据您的描述 "3.3 * (ADC厂家给出的校准值) * ...",
     * 这个值 (FACTORY_CALIBRATION_VALUE) 就是 "ADC厂家给出的校准值"。
     *
     * 如果这个值保持为 1.0，您的计算结果将【不正确】。
     */
    private const val FACTORY_CALIBRATION_VALUE = 1.0 // ⬅️⬅️⬅️ 请修改此值！！！

    private const val V_REF = 3.3
    private const val ADC_MAX_VALUE = 4095.0 // 使用 Float/Double 以确保浮点数除法
    private const val EXPECTED_PACKET_LENGTH = 10 // 5 个通道 * 2 字节/通道

    /**
     * 解析一个原始数据包 (10 字节) 并计算最终的通道值。
     *
     * @param raw 蓝牙模块发送的原始字节数组 (应为 10 字节)。
     * @return 如果解析和计算成功，返回一个 [ProcessedPacket] 对象；如果包无效，则返回 null。
     */
    fun parsePacket(raw: ByteArray): ProcessedPacket? {
        // 1. 验证数据包长度
        if (raw.size != EXPECTED_PACKET_LENGTH) {
            return null // 包长度不正确
        }

        try {
            // 2. 解析字节 (大端)
            val buffer = ByteBuffer.wrap(raw).order(ByteOrder.BIG_ENDIAN)

            // 3. 提取 5 个通道的 16 位 ADC 原始值
            val ch1_adc = buffer.short.toUnsignedInt() // 通道1
            val ch2_adc = buffer.short.toUnsignedInt() // 通道2
            val ch3_adc = buffer.short.toUnsignedInt() // 通道3
            val ch4_adc = buffer.short.toUnsignedInt() // 通道4
            val cal_adc = buffer.short.toUnsignedInt() // 通道5 (单次校准值)

            // 4. 验证数据
            if (cal_adc == 0) {
                return null // 无效的校准值 (会导致除零)
            }

            // 5. 应用计算逻辑
            val na = calculateValue(ch1_adc, cal_adc)
            val k = calculateValue(ch2_adc, cal_adc)
            val ca = calculateValue(ch3_adc, cal_adc)
            val ph = calculateValue(ch4_adc, cal_adc)

            return ProcessedPacket(
                ch1_adc = ch1_adc, ch2_adc = ch2_adc, ch3_adc = ch3_adc, ch4_adc = ch4_adc, cal_adc = cal_adc,
                na = na, k = k, ca = ca, ph = ph
            )

        } catch (e: Exception) {
            return null
        }
    }

    /**
     * 执行您指定的计算公式
     */
    private fun calculateValue(channelAdc: Int, packetCalAdc: Int): Float {
        // 逻辑: 3.3 * (Factory_Cal) * (Channel_ADC) / 4095 / (Packet_Cal_ADC)
        val result = V_REF * FACTORY_CALIBRATION_VALUE * channelAdc.toDouble() / ADC_MAX_VALUE / packetCalAdc.toDouble()
        return result.toFloat()
    }

    /**
     * 辅助函数：将有符号的 Short 转换为无符号的 Int (0-65535)
     */
    private fun Short.toUnsignedInt(): Int = this.toInt() and 0xFFFF
}