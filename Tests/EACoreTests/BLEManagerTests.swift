import XCTest
@testable import EACore

final class BLEManagerTests: XCTestCase {
    
    var bleManager: MockBLEManager!
    
    override func setUp() {
        super.setUp()
        bleManager = MockBLEManager()
    }
    
    func testInitialState() {
        XCTAssertFalse(bleManager.isConnected)
        XCTAssertNil(bleManager.currentDevice)
        XCTAssertFalse(bleManager.isScanning)
    }
    
    func testScanForDevices() async {
        let devices = await bleManager.scanForDevices()
        XCTAssertFalse(devices.isEmpty)
        XCTAssertTrue(devices[0].contains("|"))
    }
    
    func testConnect() async {
        let success = await bleManager.connect(deviceIdentifier: "EA-Monitor-01|AA:BB:CC:DD:EE:FF")
        XCTAssertTrue(success)
        XCTAssertTrue(bleManager.isConnected)
        XCTAssertEqual(bleManager.currentDevice, "EA-Monitor-01")
    }
    
    func testDisconnect() async {
        _ = await bleManager.connect(deviceIdentifier: "EA-Monitor-01|AA:BB:CC:DD:EE:FF")
        bleManager.disconnect()
        XCTAssertFalse(bleManager.isConnected)
        XCTAssertNil(bleManager.currentDevice)
    }
    
    func testSendCommand_WhenConnected() async {
        _ = await bleManager.connect(deviceIdentifier: "Device|Address")
        let result = bleManager.sendCommand(Data([0xAA, 0x01, 0x3C, 0x1E, 0x55, 0x00]))
        XCTAssertTrue(result)
    }
    
    func testSendCommand_WhenDisconnected() {
        let result = bleManager.sendCommand(Data([0xAA, 0x01, 0x3C, 0x1E, 0x55, 0x00]))
        XCTAssertFalse(result)
    }
    
    func testDataListener() async {
        var receivedData: Data?
        bleManager.setDataListener { data in
            receivedData = data
        }
        
        let testData = Data([0x00, 0x64, 0x00, 0xC8, 0x01, 0x2C, 0x01, 0x90, 0x01, 0xF4])
        bleManager.simulateDataReceived(testData)
        
        XCTAssertEqual(receivedData, testData)
    }
}
