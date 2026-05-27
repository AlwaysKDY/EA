#if canImport(SwiftUI)
import SwiftUI

/// 设备页面
struct DeviceScreen: View {
    @StateObject private var viewModel = DeviceViewModel(
        bleManager: MockBLEManager(),
        database: InMemoryDatabase()
    )
    @State private var selectedMode = "定时"
    @State private var intervalText = "60"
    @State private var durationText = "1800"
    
    var body: some View {
        NavigationStack {
            List {
                connectionSection
                
                if viewModel.isConnected {
                    detectionSection
                }
                
                if viewModel.isDebugModeEnabled {
                    debugSection
                }
            }
            .navigationTitle("设备")
            .toolbar {
                Toggle("调试", isOn: Binding(
                    get: { viewModel.isDebugModeEnabled },
                    set: { viewModel.toggleDebugMode($0) }
                ))
            }
        }
    }
    
    private var connectionSection: some View {
        Section("连接") {
            if viewModel.isConnected {
                HStack {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(.green)
                    Text("已连接: \(viewModel.currentDevice ?? "")")
                }
                Button("断开连接", role: .destructive) {
                    viewModel.disconnectDevice()
                }
            } else {
                Button(viewModel.isScanning ? "扫描中..." : "扫描设备") {
                    Task { await viewModel.scanForDevices() }
                }
                .disabled(viewModel.isScanning)
                
                ForEach(viewModel.deviceList, id: \.self) { device in
                    Button(device.split(separator: "|").first.map(String.init) ?? device) {
                        Task { await viewModel.connectToDevice(device) }
                    }
                }
            }
        }
    }
    
    private var detectionSection: some View {
        Section("检测") {
            Picker("模式", selection: $selectedMode) {
                Text("定时").tag("定时")
                Text("连续").tag("连续")
            }
            .pickerStyle(.segmented)
            
            if selectedMode == "定时" {
                TextField("间隔（秒）", text: $intervalText)
                    .keyboardType(.numberPad)
            }
            TextField("时长（秒）", text: $durationText)
                .keyboardType(.numberPad)
            
            if viewModel.isDetecting {
                Button("停止检测", role: .destructive) {
                    viewModel.sendStopCommand()
                }
            } else {
                Button("开始检测") {
                    Task {
                        let duration = Int(durationText) ?? 1800
                        if selectedMode == "定时" {
                            let interval = Int(intervalText) ?? 60
                            await viewModel.sendTimedDetection(
                                userId: 1, petId: nil,
                                intervalSeconds: interval, durationSeconds: duration
                            )
                        } else {
                            await viewModel.sendContinuousDetection(
                                userId: 1, petId: nil, durationSeconds: duration
                            )
                        }
                    }
                }
                .buttonStyle(.borderedProminent)
            }
        }
    }
    
    private var debugSection: some View {
        Section("调试数据") {
            if viewModel.latestRawData.isEmpty {
                Text("暂无数据")
                    .foregroundColor(.secondary)
            } else {
                ForEach(Array(viewModel.latestRawData.prefix(5).enumerated()), id: \.offset) { _, data in
                    Text(data)
                        .font(.system(.caption, design: .monospaced))
                }
            }
        }
    }
}
#endif
