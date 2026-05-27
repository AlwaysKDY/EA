#if canImport(SwiftUI)
import SwiftUI
import Combine

/// 医生 ViewModel
@MainActor
public final class DoctorViewModel: ObservableObject {
    
    @Published public var doctors: [Doctor] = []
    
    private let database: AppDatabaseProtocol
    
    public init(database: AppDatabaseProtocol) {
        self.database = database
        Task { await loadDoctors() }
    }
    
    private func loadDoctors() async {
        let count = await database.doctorDao.getCount()
        if count == 0 {
            try? await database.doctorDao.insertAll(generateInitialDoctors())
        }
        doctors = await database.doctorDao.getAllDoctors()
    }
    
    private func generateInitialDoctors() -> [Doctor] {
        let names: [(String, String)] = [
            ("张爱宠", "女"), ("李明达", "男"), ("王小萌", "女"),
            ("陈思远", "男"), ("赵心怡", "女"), ("刘宇轩", "男"),
            ("林晓雪", "女"), ("黄志豪", "男"), ("周静怡", "女"), ("吴伟杰", "男")
        ]
        let specialties = [
            "犬猫内科", "宠物外科", "宠物皮肤科", "宠物眼科",
            "宠物牙科", "异宠诊疗", "宠物骨科", "宠物心脏科",
            "宠物中医", "宠物营养学"
        ]
        let hospitals = [
            "爱心宠物医院", "萌宠佳医", "宠爱有家动物诊所",
            "小脚丫宠物医院", "阳光宠物诊疗中心"
        ]
        let workTimes = [
            "周一至周五 9:00-18:00", "周一至周六 8:30-17:30",
            "全周 10:00-20:00", "周二至周日 9:00-19:00"
        ]
        
        return names.enumerated().map { index, nameGender in
            let (name, gender) = nameGender
            let exp = Int.random(in: 2...20)
            return Doctor(
                name: name,
                gender: gender,
                avatarResIndex: index,
                phone: "1\(Int.random(in: 30...99))\(Int.random(in: 1000...9999))\(Int.random(in: 1000...9999))",
                hospital: hospitals[index % hospitals.count],
                specialty: specialties[index],
                workTime: workTimes[index % workTimes.count],
                recentPatients: Int.random(in: 15...120),
                experience: exp,
                rating: Float(Int.random(in: 35...50)) / 10.0,
                introduction: "从事\(specialties[index])工作\(exp)年，擅长\(specialties[index])相关疾病的诊疗，对待每一位毛孩子都充满爱心与耐心。"
            )
        }
    }
}
#endif
