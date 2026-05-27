import Foundation

/// BLE 管理器协议 - iOS 使用 CoreBluetooth 实现
public protocol BLEManagerProtocol {
    var isConnected: Bool { get }
    var currentDevice: String? { get }
    var isScanning: Bool { get }
    
    func scanForDevices() async -> [String]
    func connect(deviceIdentifier: String) async -> Bool
    func disconnect()
    func sendCommand(_ command: Data) -> Bool
    func setDataListener(_ callback: @escaping (Data) -> Void)
}

/// BLE 管理器模式
public enum BluetoothMode {
    case spp
    case ble
}

/// Mock BLE 管理器（用于测试）
public final class MockBLEManager: BLEManagerProtocol, @unchecked Sendable {
    public private(set) var isConnected: Bool = false
    public private(set) var currentDevice: String? = nil
    public private(set) var isScanning: Bool = false
    
    private var dataListener: ((Data) -> Void)?
    
    public init() {}
    
    public func scanForDevices() async -> [String] {
        isScanning = true
        // 模拟扫描延迟
        isScanning = false
        return ["EA-Monitor-01|AA:BB:CC:DD:EE:FF", "EA-Sensor-02|11:22:33:44:55:66"]
    }
    
    public func connect(deviceIdentifier: String) async -> Bool {
        isConnected = true
        currentDevice = deviceIdentifier.split(separator: "|").first.map(String.init)
        return true
    }
    
    public func disconnect() {
        isConnected = false
        currentDevice = nil
    }
    
    public func sendCommand(_ command: Data) -> Bool {
        return isConnected
    }
    
    public func setDataListener(_ callback: @escaping (Data) -> Void) {
        dataListener = callback
    }
    
    /// 模拟接收数据（测试用）
    public func simulateDataReceived(_ data: Data) {
        dataListener?(data)
    }
}
