#if canImport(SwiftUI)
import SwiftUI

/// iOS 应用入口
@main
struct EAApp: App {
    @State private var showSplash = true
    
    var body: some Scene {
        WindowGroup {
            if showSplash {
                SplashView(onFinished: { showSplash = false })
            } else {
                MainTabView()
            }
        }
    }
}

/// 启动画面
struct SplashView: View {
    let onFinished: () -> Void
    @State private var opacity: Double = 0
    
    var body: some View {
        ZStack {
            Color.blue.opacity(0.1).ignoresSafeArea()
            VStack(spacing: 20) {
                Image(systemName: "heart.circle.fill")
                    .font(.system(size: 80))
                    .foregroundColor(.blue)
                Text("EA 宠物健康")
                    .font(.largeTitle)
                    .fontWeight(.bold)
                Text("电解质分析仪")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }
            .opacity(opacity)
        }
        .onAppear {
            withAnimation(.easeIn(duration: 0.8)) { opacity = 1 }
            DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) { onFinished() }
        }
    }
}
#endif
