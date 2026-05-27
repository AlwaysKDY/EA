#if canImport(SwiftUI)
import SwiftUI

/// 个人中心页面
struct PersonalScreen: View {
    @StateObject private var viewModel = PersonalViewModel(database: InMemoryDatabase())
    @State private var showLoginSheet = false
    @State private var username = ""
    @State private var password = ""
    
    var body: some View {
        NavigationStack {
            if viewModel.loggedInUser != nil {
                loggedInView
            } else {
                loggedOutView
            }
        }
    }
    
    private var loggedInView: some View {
        List {
            Section {
                HStack {
                    Image(systemName: "person.circle.fill")
                        .font(.system(size: 50))
                        .foregroundColor(.blue)
                    VStack(alignment: .leading) {
                        Text(viewModel.loggedInUser ?? "")
                            .font(.title2)
                            .fontWeight(.bold)
                        Text(viewModel.currentUser?.email ?? "")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                .padding(.vertical, 8)
            }
            
            Section("宠物管理") {
                NavigationLink("我的宠物") {
                    PetScreen()
                }
            }
            
            Section {
                Button("退出登录", role: .destructive) {
                    viewModel.logout()
                }
            }
        }
        .navigationTitle("个人中心")
    }
    
    private var loggedOutView: some View {
        VStack(spacing: 20) {
            Spacer()
            Image(systemName: "person.circle")
                .font(.system(size: 80))
                .foregroundColor(.gray)
            Text("请登录")
                .font(.title)
            
            TextField("用户名", text: $username)
                .textFieldStyle(.roundedBorder)
                .padding(.horizontal, 40)
            
            SecureField("密码", text: $password)
                .textFieldStyle(.roundedBorder)
                .padding(.horizontal, 40)
            
            Button("登录") {
                Task { await viewModel.login(username: username, password: password) }
            }
            .buttonStyle(.borderedProminent)
            
            if case .failure(let msg) = viewModel.loginState {
                Text(msg)
                    .foregroundColor(.red)
                    .font(.caption)
            }
            
            Spacer()
        }
        .navigationTitle("个人中心")
    }
}
#endif
