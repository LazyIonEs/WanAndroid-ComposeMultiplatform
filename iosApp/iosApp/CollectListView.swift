import SwiftUI

struct CollectListView: View {
    @ObservedObject var store: WanAndroidStore
    let onRequestAuth: () -> Void

    @State private var selectedArticle: NativeArticle?
    @State private var showAddSheet = false

    private var feed: NativeFeedState { store.state.collections }

    var body: some View {
        Group {
            if !store.isLoggedIn {
                ContentUnavailableView {
                    Label("登录后查看收藏", systemImage: "heart.text.square")
                } description: {
                    Text("登录玩 Android 账号后，随时回顾收藏的技术文章。")
                } actions: {
                    Button("立即登录", action: onRequestAuth)
                        .buttonStyle(.borderedProminent)
                }
            } else if feed.articles.isEmpty && (feed.loading || !feed.loaded) {
                ProgressView("正在加载收藏…")
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if feed.articles.isEmpty {
                ContentUnavailableView {
                    Label(feed.error != nil ? "加载失败" : "暂无收藏文章", systemImage: "heart")
                } description: {
                    Text(feed.error ?? "点击文章卡片上的爱心，或点击右上角添加站外文章。")
                } actions: {
                    if feed.error != nil {
                        Button("重试") { store.refreshCollections() }
                            .buttonStyle(.borderedProminent)
                    }
                }
            } else {
                List {
                    Section {
                        ForEach(feed.articles) { article in
                            Button {
                                selectedArticle = article
                            } label: {
                                ArticleRow(
                                    article: article,
                                    showImage: false,
                                    featured: false,
                                    isCollected: true,
                                    onToggleCollect: {
                                        if let id = article.articleID {
                                            store.uncollectFromMine(id: id, originId: article.originId ?? -1)
                                        }
                                    }
                                )
                            }
                            .buttonStyle(.plain)
                            .swipeActions(edge: .trailing) {
                                Button("取消收藏", role: .destructive) {
                                    if let id = article.articleID {
                                        store.uncollectFromMine(id: id, originId: article.originId ?? -1)
                                    }
                                }
                            }
                        }
                    } header: {
                        HStack {
                            Text("全部收藏")
                            Spacer()
                            Text("已载入 \(feed.articles.count) 篇")
                        }
                    }

                    Section {
                        HStack {
                            Spacer()
                            if feed.loadingMore {
                                ProgressView("正在加载更多…")
                            } else if feed.hasMore {
                                Text("上拉加载更多")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                                    .onAppear { store.loadMoreCollections() }
                            } else {
                                Text("已加载全部收藏")
                                    .font(.footnote)
                                    .foregroundStyle(.secondary)
                            }
                            Spacer()
                        }
                    }
                }
                .listStyle(.insetGrouped)
                .refreshable {
                    store.refreshCollections()
                }
            }
        }
        .navigationTitle("我的收藏")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if store.isLoggedIn {
                ToolbarItem(placement: .topBarTrailing) {
                    Button { showAddSheet = true } label: {
                        Image(systemName: "plus")
                    }
                    .accessibilityLabel("收藏站外文章")
                }
            }
        }
        .onAppear {
            if store.isLoggedIn && !feed.loaded && !feed.loading {
                store.refreshCollections()
            }
        }
        .onChange(of: store.isLoggedIn) { _, loggedIn in
            if loggedIn {
                store.refreshCollections()
            }
        }
        .sheet(item: $selectedArticle) { article in
            if let url = article.url {
                ArticleBrowser(url: url).ignoresSafeArea()
            }
        }
        .sheet(isPresented: $showAddSheet) {
            AddExternalCollectSheet(store: store)
        }
    }
}

private struct AddExternalCollectSheet: View {
    @ObservedObject var store: WanAndroidStore
    @Environment(\.dismiss) private var dismiss

    @State private var title = ""
    @State private var author = ""
    @State private var link = ""
    @State private var error: String?

    var body: some View {
        NavigationStack {
            Form {
                Section("文章信息") {
                    TextField("标题", text: $title)
                    TextField("作者（选填）", text: $author)
                    TextField("文章链接 (https://...)", text: $link)
                        .keyboardType(.URL)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                }
                if let error {
                    Section {
                        Text(error).foregroundStyle(.red).font(.footnote)
                    }
                }
            }
            .navigationTitle("收藏站外文章")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("取消") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("保存") {
                        let cleanTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
                        let cleanLink = link.trimmingCharacters(in: .whitespacesAndNewlines)
                        if cleanTitle.isEmpty {
                            error = "请输入标题"
                        } else if !cleanLink.hasPrefix("http://") && !cleanLink.hasPrefix("https://") {
                            error = "请输入有效的 http/https 链接"
                        } else {
                            store.collectExternal(
                                title: cleanTitle,
                                author: author.trimmingCharacters(in: .whitespacesAndNewlines),
                                link: cleanLink
                            )
                            dismiss()
                        }
                    }
                }
            }
        }
    }
}
