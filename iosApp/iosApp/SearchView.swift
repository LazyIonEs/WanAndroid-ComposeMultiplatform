import SwiftUI

struct SearchView: View {
    @ObservedObject var store: WanAndroidStore
    @Binding var queryText: String
    let onRequestAuth: () -> Void

    @State private var selectedArticle: NativeArticle?

    private var searchFeed: NativeFeedState { store.state.search }
    private var hasActiveQuery: Bool { !store.state.searchQuery.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty }

    var body: some View {
        Group {
            if !hasActiveQuery {
                discoveryList
            } else {
                resultsList
            }
        }
        .navigationTitle("搜索")
        .navigationBarTitleDisplayMode(.inline)
        .onChange(of: queryText) { _, newValue in
            if newValue.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && hasActiveQuery {
                store.clearSearch()
            }
        }
        .onAppear {
            if queryText.isEmpty && hasActiveQuery {
                queryText = store.state.searchQuery
            }
            if store.state.hotKeys.isEmpty {
                store.loadHotKeys()
            }
        }
        .sheet(item: $selectedArticle) { article in
            if let url = article.url {
                ArticleBrowser(url: url).ignoresSafeArea()
            }
        }
    }

    @ViewBuilder
    private var discoveryList: some View {
        if store.state.hotKeys.isEmpty && store.state.searchHistory.isEmpty {
            ContentUnavailableView(
                "探索玩 Android 知识库",
                systemImage: "magnifyingglass",
                description: Text("输入 Compose、Kotlin、面试等关键词，支持空格组合多个词。")
            )
        } else {
            List {
                if !store.state.hotKeys.isEmpty {
                    Section("搜索热词") {
                        ForEach(Array(store.state.hotKeys.enumerated()), id: \.element.id) { index, hotKey in
                            let isHotTop = index < 3
                            Button {
                                submitQuery(hotKey.name)
                            } label: {
                                Label {
                                    Text(hotKey.name)
                                        .foregroundStyle(.primary)
                                } icon: {
                                    Image(systemName: isHotTop ? "flame.fill" : "magnifyingglass")
                                        .foregroundStyle(isHotTop ? ReadingStyle.hotOrange : .secondary)
                                }
                            }
                        }
                    }
                }

                if !store.state.searchHistory.isEmpty {
                    Section {
                        ForEach(store.state.searchHistory, id: \.self) { keyword in
                            Button {
                                submitQuery(keyword)
                            } label: {
                                Label {
                                    Text(keyword).foregroundStyle(.primary)
                                } icon: {
                                    Image(systemName: "clock").foregroundStyle(.secondary)
                                }
                            }
                        }
                        .onDelete { offsets in
                            for index in offsets {
                                store.removeSearchHistory(store.state.searchHistory[index])
                            }
                        }
                    } header: {
                        HStack {
                            Text("最近搜索")
                            Spacer()
                            Button("清空") {
                                store.clearSearchHistory()
                            }
                            .font(.caption)
                        }
                    }
                }
            }
            .listStyle(.insetGrouped)
        }
    }

    @ViewBuilder
    private var resultsList: some View {
        if searchFeed.articles.isEmpty && (searchFeed.loading || !searchFeed.loaded) {
            ProgressView("正在搜索…")
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else if searchFeed.articles.isEmpty {
            if let error = searchFeed.error {
                ContentUnavailableView {
                    Label("搜索失败", systemImage: "wifi.exclamationmark")
                } description: {
                    Text(error)
                } actions: {
                    Button("重试") { store.search(store.state.searchQuery) }
                        .buttonStyle(.borderedProminent)
                }
            } else {
                ContentUnavailableView.search(text: store.state.searchQuery)
            }
        } else {
            List {
                Section {
                    ForEach(searchFeed.articles) { article in
                        let collected = store.isCollected(article)
                        Button {
                            selectedArticle = article
                        } label: {
                            ArticleRow(
                                article: article,
                                showImage: false,
                                featured: false,
                                isCollected: collected,
                                highlightQuery: store.state.searchQuery,
                                onToggleCollect: {
                                    guard let id = article.collectTargetID else { return }
                                    if !store.isLoggedIn { onRequestAuth() } else { store.toggleCollect(articleId: id) }
                                }
                            )
                        }
                        .buttonStyle(.plain)
                    }
                } header: {
                    HStack {
                        Text("“\(store.state.searchQuery)” 的结果")
                        Spacer()
                        Text("已载入 \(searchFeed.articles.count) 篇")
                    }
                }

                Section {
                    HStack {
                        Spacer()
                        if searchFeed.loadingMore {
                            ProgressView("正在加载更多…")
                        } else if searchFeed.failedToLoadMore == true {
                            VStack(spacing: 8) {
                                Text(searchFeed.error ?? "加载失败")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                                Button("重试") { store.loadMoreSearch() }
                                    .buttonStyle(.bordered)
                            }
                        } else if searchFeed.hasMore {
                            Text("上拉加载更多")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                                .onAppear { store.loadMoreSearch() }
                        } else {
                            Text("已显示全部搜索结果")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                        }
                        Spacer()
                    }
                }
            }
            .listStyle(.insetGrouped)
        }
    }

    private func submitQuery(_ raw: String) {
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        queryText = trimmed
        guard !trimmed.isEmpty else { return }
        store.search(trimmed)
    }
}
