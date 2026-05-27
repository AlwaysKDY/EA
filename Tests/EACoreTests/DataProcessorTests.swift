import XCTest
@testable import EACore

final class DataProcessorTests: XCTestCase {
    
    func testParsePacket_InvalidLength_ReturnsNil() {
        let shortData = Data([0x01, 0x02, 0x03])
        XCTAssertNil(DataProcessor.parsePacket(shortData))
    }
    
    func testParsePacket_EmptyData_ReturnsNil() {
        XCTAssertNil(DataProcessor.parsePacket(Data()))
    }
    
    func testParsePacket_ValidLength_ReturnsPacket() {
        let data = Data([0x00, 0x64, 0x00, 0xC8, 0x01, 0x2C, 0x01, 0x90, 0x01, 0xF4])
        let result = DataProcessor.parsePacket(data)
        XCTAssertNotNil(result)
    }
    
    func testParsePacket_CorrectADCValues() {
        // ch1=0x0064=100, ch2=0x00C8=200, ch3=0x012C=300, ch4=0x0190=400, cal=0x01F4=500
        let data = Data([0x00, 0x64, 0x00, 0xC8, 0x01, 0x2C, 0x01, 0x90, 0x01, 0xF4])
        let result = DataProcessor.parsePacket(data)!
        
        XCTAssertEqual(result.ch1Adc, 100)
        XCTAssertEqual(result.ch2Adc, 200)
        XCTAssertEqual(result.ch3Adc, 300)
        XCTAssertEqual(result.ch4Adc, 400)
        XCTAssertEqual(result.calAdc, 500)
    }
    
    func testParsePacket_CalculatedValues() {
        // With factoryCalibrationValue = 1.0, adcToValue should give adc/calAdc ratio
        let data = Data([0x00, 0x64, 0x00, 0xC8, 0x01, 0x2C, 0x01, 0x90, 0x01, 0xF4])
        let result = DataProcessor.parsePacket(data)!
        
        // na = ch1/cal = 100/500 = 0.2
        XCTAssertEqual(result.na, Float(100) / Float(500), accuracy: 0.001)
        // k = ch2/cal = 200/500 = 0.4
        XCTAssertEqual(result.k, Float(200) / Float(500), accuracy: 0.001)
        // ca = ch3/cal = 300/500 = 0.6
        XCTAssertEqual(result.ca, Float(300) / Float(500), accuracy: 0.001)
        // ph = ch4/cal = 400/500 = 0.8
        XCTAssertEqual(result.ph, Float(400) / Float(500), accuracy: 0.001)
    }
    
    func testParsePacket_AllZeros_CalAdcZero_ReturnsNilOrHandles() {
        // calAdc = 0 would cause division by zero
        let data = Data([0x00, 0x64, 0x00, 0xC8, 0x01, 0x2C, 0x01, 0x90, 0x00, 0x00])
        // The current implementation doesn't guard against div-by-zero in calVoltage
        // This tests that it at least doesn't crash
        let result = DataProcessor.parsePacket(data)
        // Result may be inf or nan depending on implementation
        XCTAssertNotNil(result)
    }
    
    func testParsePacket_MaxValues() {
        // Max 16-bit unsigned = 0xFFFF = 65535
        let data = Data([0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF])
        let result = DataProcessor.parsePacket(data)!
        
        XCTAssertEqual(result.ch1Adc, 65535)
        XCTAssertEqual(result.calAdc, 65535)
        // All channels equal cal, so ratio = 1.0
        XCTAssertEqual(result.na, 1.0, accuracy: 0.001)
    }
}
