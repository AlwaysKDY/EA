#if canImport(SwiftUI)
import SwiftUI

/// 记录页面
struct RecordScreen: View {
    @StateObject private var viewModel = RecordViewModel(database: InMemoryDatabase())
    
    var body: some View {
        NavigationStack {
            List {
                if viewModel.recordList.isEmpty {
                    ContentUnavailableView("暂无记录", systemImage: "doc.text.magnifyingglass")
                } else {
                    ForEach(viewModel.recordList) { item in
                        NavigationLink {
                            ChartScreen(recordId: item.record.id)
                        } label: {
                            recordRow(item)
                        }
                    }
                }
            }
            .navigationTitle("检测记录")
            .task { await viewModel.loadRecords() }
        }
    }
    
    private func recordRow(_ item: RecordWithUserAndPet) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack {
                Text(item.record.deviceName)
                    .font(.headline)
                Spacer()
                Text(item.record.mode)
                    .font(.caption)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 2)
                    .background(item.record.mode == "定时" ? Color.blue.opacity(0.1) : Color.green.opacity(0.1))
                    .cornerRadius(4)
            }
            
            if let petName = item.petName {
                HStack {
                    Image(systemName: "pawprint.fill")
                        .font(.caption)
                    Text(petName)
                        .font(.caption)
                }
                .foregroundColor(.orange)
            }
            
            Text(formatTimestamp(item.record.timestamp))
                .font(.caption)
                .foregroundColor(.secondary)
            
            if let diagnosis = item.record.diagnosis {
                Text(diagnosis)
                    .font(.caption)
                    .foregroundColor(diagnosis.contains("警告") ? .red : .green)
            }
        }
        .padding(.vertical, 4)
    }
    
    private func formatTimestamp(_ ms: Double) -> String {
        let date = Date(timeIntervalSince1970: ms / 1000)
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm"
        return formatter.string(from: date)
    }
}
#endif
