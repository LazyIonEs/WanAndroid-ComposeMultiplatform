import SwiftUI

struct CoinRankView: View {
    @ObservedObject var store: WanAndroidStore
    let initialTab: Int
    let onRequestAuth: () -> Void

    @State private var selectedTab: Int

    init(store: WanAndroidStore, initialTab: Int = 0, onRequestAuth: @escaping () -> Void) {
        self.store = store
        self.initialTab = initialTab
        self.onRequestAuth = onRequestAuth
        _selectedTab = State(initialValue: min(max(initialTab, 0), 1))
    }

    var body: some View {
        VStack(spacing: 0) {
            Picker("积分视图", selection: $selectedTab) {
                Text("全站排行").tag(0)
                Text("我的明细").tag(1)
            }
            .pickerStyle(.segmented)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)

            if selectedTab == 0 {
                rankTab
            } else {
                historyTab
            }
        }
        .navigationTitle("积分与排行")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            if !store.state.coinRank.loaded && !store.state.coinRank.loading {
                store.refreshCoinRank()
            }
            if store.isLoggedIn && !store.state.coinHistory.loaded && !store.state.coinHistory.loading {
                store.refreshCoinHistory()
            }
        }
    }

    @ViewBuilder
    private var rankTab: some View {
        let rank = store.state.coinRank
        if rank.items.isEmpty && (rank.loading || !rank.loaded) {
            ProgressView("正在加载排行榜…")
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else if rank.items.isEmpty {
            ContentUnavailableView {
                Label("加载排行失败", systemImage: "trophy")
            } description: {
                Text(rank.error ?? "暂时无法获取排行榜数据")
            } actions: {
                Button("重试") { store.refreshCoinRank() }.buttonStyle(.borderedProminent)
            }
        } else {
            List {
                if let myCoin = store.state.coinInfo {
                    Section("我的排名") {
                        LabeledContent {
                            HStack(spacing: 12) {
                                Text("\(myCoin.coinCount) 积分")
                                    .fontWeight(.semibold)
                                    .foregroundStyle(Color.accentColor)
                                Button("明细") { selectedTab = 1 }
                                    .buttonStyle(.bordered)
                                    .controlSize(.small)
                            }
                        } label: {
                            Label(
                                "第 \(myCoin.rank.isEmpty ? "--" : myCoin.rank) 名 · Lv.\(myCoin.level)",
                                systemImage: "star.circle.fill"
                            )
                        }
                    }
                }

                if rank.items.count >= 3 {
                    Section("前三甲") {
                        ForEach(Array(rank.items.prefix(3).enumerated()), id: \.offset) { idx, info in
                            let accent = podiumAccent(for: idx + 1)
                            LabeledContent {
                                Text("\(info.coinCount) 积分")
                                    .fontWeight(.semibold)
                                    .foregroundStyle(accent)
                            } label: {
                                Label {
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text("#\(idx + 1) \(info.displayName)").fontWeight(.medium)
                                        Text("Lv.\(info.level)").font(.caption).foregroundStyle(.secondary)
                                    }
                                } icon: {
                                    Image(systemName: "trophy.fill").foregroundStyle(accent)
                                }
                            }
                        }
                    }
                }

                Section {
                    ForEach(Array(rank.items.dropFirst(rank.items.count >= 3 ? 3 : 0).enumerated()), id: \.offset) { _, info in
                        LabeledContent {
                            Text("\(info.coinCount) 积分")
                                .fontWeight(.medium)
                                .foregroundStyle(Color.accentColor)
                        } label: {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("\(info.rank.isEmpty ? "-" : info.rank). \(info.displayName)")
                                Text("Lv.\(info.level)").font(.caption).foregroundStyle(.secondary)
                            }
                        }
                    }
                } header: {
                    HStack {
                        Text("榜单详情")
                        Spacer()
                        Text("已载入 \(rank.items.count) 名")
                    }
                }

                Section {
                    HStack {
                        Spacer()
                        if rank.loadingMore {
                            ProgressView("正在加载更多…")
                        } else if rank.hasMore {
                            Text("上拉加载更多")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                                .onAppear { store.loadMoreCoinRank() }
                        } else {
                            Text("已展示全部榜单")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                        }
                        Spacer()
                    }
                }
            }
            .listStyle(.insetGrouped)
            .refreshable { store.refreshCoinRank() }
        }
    }

    @ViewBuilder
    private var historyTab: some View {
        if !store.isLoggedIn {
            ContentUnavailableView {
                Label("登录后查看积分明细", systemImage: "sparkles")
            } description: {
                Text("每日签到与分享文章都会累积积分。")
            } actions: {
                Button("立即登录", action: onRequestAuth).buttonStyle(.borderedProminent)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else {
            let history = store.state.coinHistory
            if history.items.isEmpty && (history.loading || !history.loaded) {
                ProgressView("正在加载积分明细…")
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if history.items.isEmpty {
                ContentUnavailableView {
                    Label(history.error != nil ? "明细加载失败" : "暂无积分记录", systemImage: "tray")
                } description: {
                    Text(history.error ?? "签到或参与社区互动即可获取积分。")
                } actions: {
                    if history.error != nil {
                        Button("重试") { store.refreshCoinHistory() }.buttonStyle(.borderedProminent)
                    }
                }
            } else {
                List {
                    if let info = store.state.coinInfo {
                        Section("当前积分") {
                            LabeledContent("总积分", value: "\(info.coinCount)")
                            LabeledContent("等级与排名", value: "Lv.\(info.level) · 第 \(info.rank.isEmpty ? "--" : info.rank) 名")
                        }
                    }

                    Section("积分记录") {
                        ForEach(history.items) { record in
                            LabeledContent {
                                Text("+\(record.coinCount)")
                                    .fontWeight(.semibold)
                                    .foregroundStyle(Color.accentColor)
                            } label: {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(record.reason.isEmpty ? "积分变动" : record.reason)
                                    if !record.desc.isEmpty {
                                        Text(record.desc)
                                            .font(.caption)
                                            .foregroundStyle(.secondary)
                                    }
                                }
                            }
                        }
                    }

                    Section {
                        HStack {
                            Spacer()
                            if history.loadingMore {
                                ProgressView("正在加载更多…")
                            } else if history.hasMore {
                                Text("上拉加载更多")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                                    .onAppear { store.loadMoreCoinHistory() }
                            } else {
                                Text("已加载全部积分记录")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                            }
                            Spacer()
                        }
                    }
                }
                .listStyle(.insetGrouped)
                .refreshable { store.refreshCoinHistory() }
                .onAppear {
                    if !history.loaded && !history.loading {
                        store.refreshCoinHistory()
                    }
                }
            }
        }
    }

    private func podiumAccent(for place: Int) -> Color {
        switch place {
        case 1: ReadingStyle.gold
        case 2: ReadingStyle.silver
        default: ReadingStyle.bronze
        }
    }
}
