import SwiftUI

struct ProfileView: View {
    @ObservedObject var store: WanAndroidStore
    let onRequestAuth: () -> Void
    @AppStorage("appearance") private var appearance = AppAppearance.system.rawValue
    @State private var confirmLogout = false

    var body: some View {
        Form {
            accountHeroSection

            Section("我的空间") {
                NavigationLink {
                    CollectListView(store: store, onRequestAuth: onRequestAuth)
                } label: {
                    Label {
                        Text("我的收藏")
                    } icon: {
                        Image(systemName: "heart.fill").foregroundStyle(ReadingStyle.heartRed)
                    }
                }
                .badge(store.isLoggedIn ? store.state.collectedIds.count : 0)

                NavigationLink {
                    CoinRankView(store: store, initialTab: 0, onRequestAuth: onRequestAuth)
                } label: {
                    Label {
                        Text("积分排行榜")
                    } icon: {
                        Image(systemName: "trophy.fill").foregroundStyle(ReadingStyle.gold)
                    }
                }

                NavigationLink {
                    CoinRankView(store: store, initialTab: 1, onRequestAuth: onRequestAuth)
                } label: {
                    Label {
                        Text("我的积分明细")
                    } icon: {
                        Image(systemName: "sparkles").foregroundStyle(Color.accentColor)
                    }
                }
            }

            Section {
                Picker("外观主题", selection: $appearance) {
                    ForEach(AppAppearance.allCases) { option in
                        Text(option.title).tag(option.rawValue)
                    }
                }
                .pickerStyle(.inline)
            } header: {
                Text("外观")
            } footer: {
                Text("自动保存，下次打开继续使用。")
            }

            Section("关于 WanAndroid") {
                Link(destination: URL(string: "https://wanandroid.com")!) {
                    Label("玩 Android 开放社区", systemImage: "globe")
                }
                LabeledContent("版本", value: Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.0")
            }

            if store.isLoggedIn {
                Section {
                    Button("退出当前账号", role: .destructive) {
                        confirmLogout = true
                    }
                }
            }
        }
        .navigationTitle("我的")
        .navigationBarTitleDisplayMode(.inline)
        .confirmationDialog("退出登录", isPresented: $confirmLogout, titleVisibility: .visible) {
            Button("确认退出", role: .destructive) {
                store.logout()
            }
            Button("取消", role: .cancel) {}
        } message: {
            Text("退出后将清除本地会话 Cookie。")
        }
    }

    @ViewBuilder
    private var accountHeroSection: some View {
        Section {
            if let user = store.state.user {
                let coin = store.state.coinInfo
                HStack(spacing: 14) {
                    Image(systemName: "person.crop.circle.fill")
                        .font(.system(size: 52))
                        .foregroundStyle(Color.accentColor)
                    VStack(alignment: .leading, spacing: 4) {
                        HStack(spacing: 8) {
                            Text(user.displayName).font(.title3.bold())
                            if let coin {
                                Text("Lv.\(coin.level)")
                                    .font(.caption.weight(.semibold))
                                    .foregroundStyle(Color.accentColor)
                            }
                        }
                        Text("@\(user.username) · ID \(user.id)")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                .padding(.vertical, 4)

                LabeledContent("总积分", value: "\(coin?.coinCount ?? user.coinCount)")
                LabeledContent("全站排名", value: coin?.rank.isEmpty == false ? "第 \(coin!.rank) 名" : "--")
                LabeledContent("已收藏", value: "\(store.state.collectedIds.count) 篇")
            } else {
                VStack(alignment: .leading, spacing: 12) {
                    Label {
                        VStack(alignment: .leading, spacing: 3) {
                            Text("登录玩 Android 账号").font(.headline)
                            Text("同步文章收藏、积分明细与全站排名").font(.caption).foregroundStyle(.secondary)
                        }
                    } icon: {
                        Image(systemName: "person.crop.circle.badge.checkmark")
                            .font(.title2)
                            .foregroundStyle(Color.accentColor)
                    }

                    Button("立即登录 / 注册", action: onRequestAuth)
                        .buttonStyle(.borderedProminent)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding(.vertical, 4)
            }
        }
    }
}
