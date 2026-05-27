import Foundation

/// 医生模型
public struct Doctor: Codable, Identifiable, Equatable {
    public var id: Int
    public var name: String
    public var gender: String           // "男" 或 "女"
    public var avatarResIndex: Int      // 系统头像索引
    public var phone: String            // 联系方式
    public var hospital: String         // 所属医院
    public var specialty: String        // 擅长专业
    public var workTime: String         // 工作时间
    public var recentPatients: Int      // 近期接诊量
    public var experience: Int          // 从业年限
    public var rating: Float            // 评分 (1-5)
    public var introduction: String     // 个人简介

    public init(
        id: Int = 0,
        name: String,
        gender: String,
        avatarResIndex: Int,
        phone: String,
        hospital: String,
        specialty: String,
        workTime: String,
        recentPatients: Int,
        experience: Int,
        rating: Float,
        introduction: String
    ) {
        self.id = id
        self.name = name
        self.gender = gender
        self.avatarResIndex = avatarResIndex
        self.phone = phone
        self.hospital = hospital
        self.specialty = specialty
        self.workTime = workTime
        self.recentPatients = recentPatients
        self.experience = experience
        self.rating = rating
        self.introduction = introduction
    }
}
