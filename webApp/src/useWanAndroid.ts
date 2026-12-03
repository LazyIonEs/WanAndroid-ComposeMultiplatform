import { useEffect, useRef, useState } from 'react';
import { WanAndroidWebClient } from 'sharedLogic';
import type { AppState, CoinHistoryState, CoinRankState, FeedSection, FeedState, Section } from './types';

const emptyFeed = (hasMore = true): FeedState => ({
  articles: [], loading: false, refreshing: false, loadingMore: false,
  hasMore, loaded: false, loadedPage: null, error: null, failedToLoadMore: false,
});

const emptyCoinRank = (): CoinRankState => ({
  items: [], loading: false, refreshing: false, loadingMore: false,
  hasMore: true, loaded: false, loadedPage: null, error: null, failedToLoadMore: false,
});

const emptyCoinHistory = (): CoinHistoryState => ({
  items: [], loading: false, refreshing: false, loadingMore: false,
  hasMore: true, loaded: false, loadedPage: null, error: null, failedToLoadMore: false,
});

const initialState = (): AppState => ({
  home: emptyFeed(), plaza: emptyFeed(), projects: emptyFeed(),
  categories: [], selectedProjectId: null,
  categoriesLoading: false, categoriesError: null,
  banners: [],
  hotKeys: [],
  searchHistory: [],
  searchQuery: '',
  search: emptyFeed(false),
  user: null,
  coinInfo: null,
  authLoading: false,
  authError: null,
  collectedIds: [],
  collections: emptyFeed(),
  coinRank: emptyCoinRank(),
  coinHistory: emptyCoinHistory(),
  actionMessage: null,
});

type Client = InstanceType<typeof WanAndroidWebClient>;

/** React subscribes to Kotlin state; requests, caches and pagination stay in Kotlin. */
export function useWanAndroid(section: Section) {
  const [state, setState] = useState<AppState>(initialState);
  const [bridgeError, setBridgeError] = useState<string | null>(null);
  const client = useRef<Client | null>(null);
  const visitedFeeds = useRef(new Set<FeedSection>());
  const latestState = useRef<AppState>(state);
  latestState.current = state;

  useEffect(() => {
    const instance = new WanAndroidWebClient();
    client.current = instance;
    const stop = instance.watch((json: string) => {
      try {
        setState(JSON.parse(json) as AppState);
        setBridgeError(null);
      } catch {
        setBridgeError('读取页面数据失败，请刷新页面后重试。');
      }
    });
    visitedFeeds.current = new Set(['home']);
    instance.start();
    return () => {
      stop();
      instance.close();
      client.current = null;
    };
  }, []);

  useEffect(() => {
    const c = client.current;
    if (!c) return;
    if (section === 'home' || section === 'plaza' || section === 'projects') {
      if (!visitedFeeds.current.has(section)) {
        visitedFeeds.current.add(section);
        c.refresh(section);
      }
    } else if (section === 'search') {
      if (latestState.current.hotKeys.length === 0) c.loadHotKeys();
    } else if (section === 'rank') {
      if (!latestState.current.coinRank.loaded && !latestState.current.coinRank.loading) {
        c.refreshCoinRank();
      }
      if (latestState.current.user && !latestState.current.coinHistory.loaded && !latestState.current.coinHistory.loading) {
        c.refreshCoinHistory();
      }
    } else if (section === 'collect') {
      if (latestState.current.user && !latestState.current.collections.loaded && !latestState.current.collections.loading) {
        c.refreshCollections();
      }
    } else if (section === 'profile') {
      if (latestState.current.user) {
        c.refreshUserInfo();
      }
    }
  }, [section, state.user]);

  return {
    state,
    bridgeError,
    refresh: (feed: FeedSection) => client.current?.refresh(feed),
    loadMore: (feed: FeedSection) => client.current?.loadMore(feed),
    selectProject: (id: number) => client.current?.selectProject(id),
    loadHotKeys: () => client.current?.loadHotKeys(),
    search: (keyword: string) => client.current?.search(keyword),
    loadMoreSearch: () => client.current?.loadMoreSearch(),
    clearSearch: () => client.current?.clearSearch(),
    removeSearchHistory: (keyword: string) => client.current?.removeSearchHistory(keyword),
    clearSearchHistory: () => client.current?.clearSearchHistory(),
    login: (username: string, password: string) => client.current?.login(username, password),
    register: (username: string, password: string, repassword: string) =>
      client.current?.register(username, password, repassword),
    logout: () => client.current?.logout(),
    refreshUserInfo: () => client.current?.refreshUserInfo(),
    clearAuthError: () => client.current?.clearAuthError(),
    clearActionMessage: () => client.current?.clearActionMessage(),
    toggleCollect: (articleId: number) => client.current?.toggleCollect(articleId),
    refreshCollections: () => client.current?.refreshCollections(),
    loadMoreCollections: () => client.current?.loadMoreCollections(),
    uncollectFromMine: (id: number, originId: number) => client.current?.uncollectFromMine(id, originId),
    collectExternal: (title: string, author: string, link: string) =>
      client.current?.collectExternal(title, author, link),
    refreshCoinRank: () => client.current?.refreshCoinRank(),
    loadMoreCoinRank: () => client.current?.loadMoreCoinRank(),
    refreshCoinHistory: () => client.current?.refreshCoinHistory(),
    loadMoreCoinHistory: () => client.current?.loadMoreCoinHistory(),
  };
}
