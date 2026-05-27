import Foundation

/// 命令构建器 - 生成发送给 BLE 设备的指令
public struct CommandBuilder {
    
    /// 生成命令格式：[0xAA] [opcode] [param1] [param2] [0x55] [crc]
    /// - Parameters:
    ///   - opcode: 操作码
    ///   - param1: interval（或 0）
    ///   - param2: duration
    /// - Returns: 命令字节数组
    public static func build(opcode: UInt8, param1: UInt8, param2: UInt8) -> Data {
        var core: [UInt8] = [0xAA, opcode, param1, param2, 0x55]
        let crc = calculateCrc(core)
        core.append(crc)
        return Data(core)
    }
    
    private static func calculateCrc(_ bytes: [UInt8]) -> UInt8 {
        var crc: UInt8 = 0x00
        for b in bytes {
            crc ^= b
        }
        return crc
    }
}
