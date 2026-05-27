#if canImport(SwiftUI)
import SwiftUI
#if canImport(Charts)
import Charts
#endif

/// 图表页面 - 显示检测数据图表
struct ChartScreen: View {
    let recordId: Int64
    @StateObject private var viewModel = RecordViewModel(database: InMemoryDatabase())
    
    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                if viewModel.currentPoints.isEmpty {
                    ContentUnavailableView("暂无数据", systemImage: "chart.line.downtrend.xyaxis")
                } else {
                    #if canImport(Charts)
                    chartView
                    #else
                    dataTableView
                    #endif
                    
                    diagnosisView
                }
            }
            .padding()
        }
        .navigationTitle("数据图表")
        .task {
            await viewModel.loadPointsForRecord(recordId: recordId)
            await viewModel.diagnoseRecord(recordId: recordId)
        }
    }
    
    #if canImport(Charts)
    private var chartView: some View {
        VStack(spacing: 16) {
            // Na 图表
            chartSection(title: "Na (钠离子)", data: viewModel.currentPoints.map { ($0.timestamp, Double($0.na)) }, color: .blue)
            // K 图表
            chartSection(title: "K (钾离子)", data: viewModel.currentPoints.map { ($0.timestamp, Double($0.k)) }, color: .orange)
            // Ca 图表
            chartSection(title: "Ca (钙离子)", data: viewModel.currentPoints.map { ($0.timestamp, Double($0.ca)) }, color: .green)
            // pH 图表
            chartSection(title: "pH", data: viewModel.currentPoints.map { ($0.timestamp, Double($0.ph)) }, color: .red)
        }
    }
    
    private func chartSection(title: String, data: [(Double, Double)], color: Color) -> some View {
        VStack(alignment: .leading) {
            Text(title)
                .font(.headline)
            Chart {
                ForEach(Array(data.enumerated()), id: \.offset) { index, point in
                    LineMark(
                        x: .value("时间", index),
                        y: .value("值", point.1)
                    )
                    .foregroundStyle(color)
                }
            }
            .frame(height: 150)
        }
        .padding()
        .background(Color(.systemGray6))
        .cornerRadius(12)
    }
    #endif
    
    private var dataTableView: some View {
        VStack(alignment: .leading) {
            Text("检测数据")
                .font(.headline)
            ForEach(Array(viewModel.currentPoints.enumerated()), id: \.offset) { _, point in
                HStack {
                    Text(String(format: "Na:%.1f", point.na))
                    Text(String(format: "K:%.1f", point.k))
                    Text(String(format: "Ca:%.1f", point.ca))
                    Text(String(format: "pH:%.1f", point.ph))
                }
                .font(.system(.caption, design: .monospaced))
            }
        }
    }
    
    private var diagnosisView: some View {
        Group {
            if let diagnosis = viewModel.diagnosis {
                HStack {
                    Image(systemName: diagnosis.contains("警告") ? "exclamationmark.triangle.fill" : "checkmark.circle.fill")
                        .foregroundColor(diagnosis.contains("警告") ? .red : .green)
                    Text(diagnosis)
                        .font(.body)
                }
                .padding()
                .background(Color(.systemGray6))
                .cornerRadius(12)
            }
        }
    }
}
#endif
