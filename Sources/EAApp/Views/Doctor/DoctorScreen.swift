#if canImport(SwiftUI)
import SwiftUI

/// 医生列表页面
struct DoctorScreen: View {
    @StateObject private var viewModel = DoctorViewModel(database: InMemoryDatabase())
    
    var body: some View {
        NavigationStack {
            List(viewModel.doctors) { doctor in
                NavigationLink {
                    DoctorDetailView(doctor: doctor)
                } label: {
                    doctorRow(doctor)
                }
            }
            .navigationTitle("推荐医生")
        }
    }
    
    private func doctorRow(_ doctor: Doctor) -> some View {
        HStack(spacing: 12) {
            Image(systemName: doctor.gender == "女" ? "person.circle.fill" : "person.circle")
                .font(.system(size: 40))
                .foregroundColor(.blue)
            
            VStack(alignment: .leading, spacing: 2) {
                HStack {
                    Text(doctor.name)
                        .font(.headline)
                    Text(doctor.specialty)
                        .font(.caption)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Color.blue.opacity(0.1))
                        .cornerRadius(4)
                }
                Text(doctor.hospital)
                    .font(.caption)
                    .foregroundColor(.secondary)
                HStack {
                    Label("\(doctor.experience)年", systemImage: "briefcase")
                    Label("\(doctor.recentPatients)人", systemImage: "person.2")
                    Label(String(format: "%.1f", doctor.rating), systemImage: "star.fill")
                        .foregroundColor(.orange)
                }
                .font(.caption2)
                .foregroundColor(.secondary)
            }
        }
        .padding(.vertical, 4)
    }
}

struct DoctorDetailView: View {
    let doctor: Doctor
    
    var body: some View {
        List {
            Section {
                HStack {
                    Image(systemName: "person.circle.fill")
                        .font(.system(size: 60))
                        .foregroundColor(.blue)
                    VStack(alignment: .leading) {
                        Text(doctor.name)
                            .font(.title2)
                            .fontWeight(.bold)
                        Text(doctor.specialty)
                            .foregroundColor(.secondary)
                    }
                }
            }
            
            Section("基本信息") {
                LabeledContent("性别", value: doctor.gender)
                LabeledContent("医院", value: doctor.hospital)
                LabeledContent("工作时间", value: doctor.workTime)
                LabeledContent("联系方式", value: doctor.phone)
                LabeledContent("从业年限", value: "\(doctor.experience)年")
                LabeledContent("近期接诊", value: "\(doctor.recentPatients)人")
                LabeledContent("评分", value: String(format: "%.1f / 5.0", doctor.rating))
            }
            
            Section("个人简介") {
                Text(doctor.introduction)
            }
        }
        .navigationTitle(doctor.name)
    }
}
#endif
