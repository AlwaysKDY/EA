#if canImport(SwiftUI)
import SwiftUI

/// 主标签页视图 - 对应 Android 底部导航栏
struct MainTabView: View {
    @State private var selectedTab = 0
    
    var body: some View {
        TabView(selection: $selectedTab) {
            PersonalScreen()
                .tabItem {
                    Image(systemName: "person.fill")
                    Text("个人")
                }
                .tag(0)
            
            RecordScreen()
                .tabItem {
                    Image(systemName: "list.clipboard.fill")
                    Text("记录")
                }
                .tag(1)
            
            DeviceScreen()
                .tabItem {
                    Image(systemName: "antenna.radiowaves.left.and.right")
                    Text("设备")
                }
                .tag(2)
            
            DoctorScreen()
                .tabItem {
                    Image(systemName: "stethoscope")
                    Text("医生")
                }
                .tag(3)
        }
    }
}
#endif
