import XCTest
@testable import EACore

final class CommandBuilderTests: XCTestCase {
    
    func testBuild_ProducesCorrectLength() {
        let cmd = CommandBuilder.build(opcode: 0x01, param1: 60, param2: 30)
        // [0xAA, opcode, param1, param2, 0x55, crc] = 6 bytes
        XCTAssertEqual(cmd.count, 6)
    }
    
    func testBuild_StartsWithAA() {
        let cmd = CommandBuilder.build(opcode: 0x01, param1: 0, param2: 0)
        XCTAssertEqual(cmd[0], 0xAA)
    }
    
    func testBuild_EndsWithCorrectCRC() {
        let cmd = CommandBuilder.build(opcode: 0x01, param1: 60, param2: 30)
        // Verify CRC: XOR of all preceding bytes
        var expectedCrc: UInt8 = 0
        for i in 0..<5 {
            expectedCrc ^= cmd[i]
        }
        XCTAssertEqual(cmd[5], expectedCrc)
    }
    
    func testBuild_ContainsCorrectOpcode() {
        let cmd = CommandBuilder.build(opcode: 0x02, param1: 0, param2: 10)
        XCTAssertEqual(cmd[1], 0x02)
    }
    
    func testBuild_ContainsCorrectParams() {
        let cmd = CommandBuilder.build(opcode: 0x01, param1: 60, param2: 120)
        XCTAssertEqual(cmd[2], 60)
        XCTAssertEqual(cmd[3], 120)
    }
    
    func testBuild_HasTerminator0x55() {
        let cmd = CommandBuilder.build(opcode: 0x03, param1: 0, param2: 0)
        XCTAssertEqual(cmd[4], 0x55)
    }
    
    func testBuild_TimedDetectionCommand() {
        // 定时检测: opcode 0x01, interval 60s, duration 30s
        let cmd = CommandBuilder.build(opcode: 0x01, param1: 60, param2: 30)
        XCTAssertEqual(cmd[0], 0xAA)
        XCTAssertEqual(cmd[1], 0x01)
        XCTAssertEqual(cmd[2], 60)
        XCTAssertEqual(cmd[3], 30)
        XCTAssertEqual(cmd[4], 0x55)
    }
    
    func testBuild_ContinuousDetectionCommand() {
        // 连续检测: opcode 0x02, param1=0, duration
        let cmd = CommandBuilder.build(opcode: 0x02, param1: 0x00, param2: 60)
        XCTAssertEqual(cmd[1], 0x02)
        XCTAssertEqual(cmd[2], 0x00)
        XCTAssertEqual(cmd[3], 60)
    }
    
    func testBuild_StopCommand() {
        // 停止: opcode 0x03
        let cmd = CommandBuilder.build(opcode: 0x03, param1: 0x00, param2: 0x00)
        XCTAssertEqual(cmd[1], 0x03)
    }
}
