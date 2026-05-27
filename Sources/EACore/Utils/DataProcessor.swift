import Foundation

/// 数据处理器 - 解析 BLE 设备发送的原始数据包
public struct ProcessedPacket: Equatable {
    public let ch1Adc: Int
    public let ch2Adc: Int
    public let ch3Adc: Int
    public let ch4Adc: Int
    public let calAdc: Int
    
    public let na: Float
    public let k: Float
    public let ca: Float
    public let ph: Float
    
    public init(ch1Adc: Int, ch2Adc: Int, ch3Adc: Int, ch4Adc: Int, calAdc: Int,
                na: Float, k: Float, ca: Float, ph: Float) {
        self.ch1Adc = ch1Adc
        self.ch2Adc = ch2Adc
        self.ch3Adc = ch3Adc
        self.ch4Adc = ch4Adc
        self.calAdc = calAdc
        self.na = na
        self.k = k
        self.ca = ca
        self.ph = ph
    }
    
    public var description: String {
        String(format: "Na: %.5f,  K: %.5f,  Ca: %.5f,  pH: %.5f", na, k, ca, ph)
    }
}

public struct DataProcessor {
    
    /// 厂家校准值 - 需要替换为实际值
    private static let factoryCalibrationValue: Double = 1.0
    private static let vRef: Double = 3.3
    private static let adcMaxValue: Double = 4095.0
    private static let expectedPacketLength = 10 // 5 通道 * 2 字节
    
    /// 解析原始数据包（10字节）并计算最终通道值
    public static func parsePacket(_ raw: Data) -> ProcessedPacket? {
        guard raw.count == expectedPacketLength else { return nil }
        
        let bytes = [UInt8](raw)
        
        // 解析 5 个通道的 16 位 ADC 值（大端序）
        let ch1Adc = (Int(bytes[0]) << 8) | Int(bytes[1])
        let ch2Adc = (Int(bytes[2]) << 8) | Int(bytes[3])
        let ch3Adc = (Int(bytes[4]) << 8) | Int(bytes[5])
        let ch4Adc = (Int(bytes[6]) << 8) | Int(bytes[7])
        let calAdc = (Int(bytes[8]) << 8) | Int(bytes[9])
        
        // 计算电压值
        let calVoltage = vRef * factoryCalibrationValue * Double(calAdc) / adcMaxValue
        
        func adcToValue(_ adc: Int) -> Float {
            let voltage = vRef * factoryCalibrationValue * Double(adc) / adcMaxValue
            return Float(voltage / calVoltage)
        }
        
        return ProcessedPacket(
            ch1Adc: ch1Adc,
            ch2Adc: ch2Adc,
            ch3Adc: ch3Adc,
            ch4Adc: ch4Adc,
            calAdc: calAdc,
            na: adcToValue(ch1Adc),
            k: adcToValue(ch2Adc),
            ca: adcToValue(ch3Adc),
            ph: adcToValue(ch4Adc)
        )
    }
}
