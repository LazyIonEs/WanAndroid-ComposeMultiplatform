import SwiftUI

struct AuthSheetView: View {
    @ObservedObject var store: WanAndroidStore
    @Environment(\.dismiss) private var dismiss

    @State private var isRegisterMode = false
    @State private var username = ""
    @State private var password = ""
    @State private var confirmPassword = ""
    @State private var showPassword = false
    @State private var localError: String?

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    VStack(alignment: .leading, spacing: 8) {
                        Text(isRegisterMode ? "注册新账号" : "欢迎回来")
                            .font(.title2.bold())
                        Text("登录后可同步云端收藏夹、查看积分与个人排名。")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                    }
                    .padding(.vertical, 6)
                }
                .listRowBackground(Color.accentColor.opacity(0.10))

                Section {
                    Picker("模式", selection: $isRegisterMode) {
                        Text("登录").tag(false)
                        Text("注册").tag(true)
                    }
                    .pickerStyle(.segmented)
                    .onChange(of: isRegisterMode) { _, _ in
                        localError = nil
                        store.clearAuthError()
                    }
                }
                .listRowBackground(Color.clear)
                .listRowInsets(EdgeInsets(top: 0, leading: 0, bottom: 0, trailing: 0))

                Section {
                    TextField("用户名", text: $username)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()

                    HStack {
                        if showPassword {
                            TextField("密码（至少 6 位）", text: $password)
                                .textInputAutocapitalization(.never)
                                .autocorrectionDisabled()
                        } else {
                            SecureField("密码（至少 6 位）", text: $password)
                        }
                        Button {
                            showPassword.toggle()
                        } label: {
                            Image(systemName: showPassword ? "eye.slash" : "eye")
                                .foregroundStyle(.secondary)
                        }
                        .buttonStyle(.plain)
                    }

                    if isRegisterMode {
                        SecureField("确认密码", text: $confirmPassword)
                    }
                }

                if let errorMessage = localError ?? store.state.authError {
                    Section {
                        Label(errorMessage, systemImage: "exclamationmark.triangle.fill")
                            .font(.subheadline)
                            .foregroundStyle(.red)
                    }
                }

                Section {
                    Button {
                        submit()
                    } label: {
                        HStack {
                            Spacer()
                            if store.state.authLoading {
                                ProgressView().padding(.trailing, 6)
                            }
                            Text(isRegisterMode ? "注册并登录" : "立即登录")
                                .fontWeight(.semibold)
                            Spacer()
                        }
                        .padding(.vertical, 4)
                    }
                    .disabled(store.state.authLoading)
                }
            }
            .navigationTitle(isRegisterMode ? "注册" : "登录")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("关闭") { dismiss() }
                }
            }
            .onChange(of: store.state.user) { _, newUser in
                if newUser != nil {
                    dismiss()
                }
            }
        }
    }

    private func submit() {
        localError = nil
        store.clearAuthError()
        let cleanUser = username.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanUser.isEmpty else {
            localError = "请输入用户名"
            return
        }
        guard password.count >= 6 else {
            localError = "密码长度至少需要 6 位"
            return
        }
        if isRegisterMode {
            guard password == confirmPassword else {
                localError = "两次输入的密码不一致"
                return
            }
            store.register(username: cleanUser, password: password, repassword: confirmPassword)
        } else {
            store.login(username: cleanUser, password: password)
        }
    }
}
