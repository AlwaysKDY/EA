#if canImport(SwiftUI)
import SwiftUI
import Combine

/// 设备管理 ViewModel
@MainActor
public final class DeviceViewModel: ObservableObject {
    
    @Published public var deviceList: [String] = []
    @Published public var isConnected: Bool = false
    @Published public var currentDevice: String? = nil
    @Published public var isConnecting: Bool = false
    @Published public var isScanning: Bool = false
    @Published public var isDetecting: Bool = false
    @Published public var activeRecord: RecordEntity? = nil
    
    // 调试模式
    @Published public var isDebugModeEnabled: Bool = false
    @Published public var latestRawData: [String] = []
    @Published public var latestProcessedData: [String] = []
    
    private let bleManager: BLEManagerProtocol
    private let recordRepository: RecordRepository
    private let prefs: AppPreferences
    private var activeRecordId: Int64 = -1
    
    private static let debugLogMaxSize = 50
    
    public init(bleManager: BLEManagerProtocol, database: AppDatabaseProtocol, prefs: AppPreferences = AppPreferences()) {
        self.bleManager = bleManager
        self.recordRepository = RecordRepository(database: database)
        self.prefs = prefs
        
        setupDataListener()
    }
    
    public func toggleDebugMode(_ isEnabled: Bool) {
        isDebugModeEnabled = isEnabled
        if !isEnabled {
            latestRawData = []
            latestProcessedData = []
        }
    }
    
    public func scanForDevices() async {
        isScanning = true
        deviceList = []
        let devices = await bleManager.scanForDevices()
        deviceList = devices
        isScanning = false
    }
    
    public func connectToDevice(_ deviceIdentifier: String) async {
        isConnecting = true
        let success = await bleManager.connect(deviceIdentifier: deviceIdentifier)
        isConnecting = false
        
        if success {
            isConnected = true
            currentDevice = deviceIdentifier.split(separator: "|").first.map(String.init)
            prefs.setLastDevice(deviceIdentifier)
        } else {
            isConnected = false
            currentDevice = nil
        }
    }
    
    private func setupDataListener() {
        bleManager.setDataListener { [weak self] rawData in
            guard let self = self else { return }
            Task { @MainActor in
                self.handleDataReceived(rawData)
            }
        }
    }
    
    private func handleDataReceived(_ rawData: Data) {
        if isDebugModeEnabled {
            let packet = DataProcessor.parsePacket(rawData)
            
            let rawString = rawData.map { String($0) }.joined(separator: ", ")
            latestRawData.insert(rawString, at: 0)
            if latestRawData.count > Self.debugLogMaxSize {
                latestRawData = Array(latestRawData.prefix(Self.debugLogMaxSize))
            }
            
            let processedEntry = packet?.description ?? "Invalid Packet: \(rawString)"
            latestProcessedData.insert(processedEntry, at: 0)
            if latestProcessedData.count > Self.debugLogMaxSize {
                latestProcessedData = Array(latestProcessedData.prefix(Self.debugLogMaxSize))
            }
        }
        
        if isDetecting && activeRecordId != -1 {
            if let packet = DataProcessor.parsePacket(rawData) {
                let dataPoint = DataPointEntity(
                    recordId: activeRecordId,
                    timestamp: Date().timeIntervalSince1970 * 1000,
                    na: packet.na,
                    k: packet.k,
                    ca: packet.ca,
                    ph: packet.ph
                )
                Task {
                    await recordRepository.insertOnlyPoints([dataPoint])
                }
            }
        }
    }
    
    public func sendTimedDetection(userId: Int, petId: Int?, intervalSeconds: Int, durationSeconds: Int) async {
        let recordId = await startNewRecord(
            userId: userId, petId: petId,
            deviceName: currentDevice ?? "未知设备",
            mode: "定时", duration: durationSeconds, interval: intervalSeconds
        )
        activeRecordId = recordId
        let cmd = CommandBuilder.build(opcode: 0x01, param1: UInt8(intervalSeconds), param2: UInt8(durationSeconds))
        if bleManager.sendCommand(cmd) {
            isDetecting = true
        }
    }
    
    public func sendContinuousDetection(userId: Int, petId: Int?, durationSeconds: Int) async {
        let recordId = await startNewRecord(
            userId: userId, petId: petId,
            deviceName: currentDevice ?? "未知设备",
            mode: "连续", duration: durationSeconds, interval: nil
        )
        activeRecordId = recordId
        let cmd = CommandBuilder.build(opcode: 0x02, param1: 0x00, param2: UInt8(durationSeconds))
        if bleManager.sendCommand(cmd) {
            isDetecting = true
        }
    }
    
    public func sendStopCommand() {
        let cmd = CommandBuilder.build(opcode: 0x03, param1: 0x00, param2: 0x00)
        _ = bleManager.sendCommand(cmd)
        isDetecting = false
        activeRecord = nil
        activeRecordId = -1
    }
    
    public func disconnectDevice() {
        bleManager.disconnect()
        isConnected = false
        currentDevice = nil
        isConnecting = false
        isDetecting = false
        activeRecord = nil
        activeRecordId = -1
        prefs.setLastDevice("")
    }
    
    private func startNewRecord(userId: Int, petId: Int?, deviceName: String, mode: String, duration: Int, interval: Int?) async -> Int64 {
        let record = RecordEntity(
            userId: userId, petId: petId, deviceName: deviceName,
            mode: mode, duration: duration, interval: interval
        )
        let recordId = await recordRepository.insertOnlyRecord(record)
        activeRecord = RecordEntity(
            id: recordId, userId: userId, deviceName: deviceName,
            mode: mode, duration: duration, interval: interval, petId: petId
        )
        return recordId
    }
}
#endif
