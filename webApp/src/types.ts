/** The JSON view state exported by the Kotlin sharedLogic module. */
export interface ArticleTag {
  name?: string | null;
  url?: string | null;
}

export interface Article {
  id?: number | null;
  originId?: number | null;
  title: string;
  link: string;
  author?: string | null;
  shareUser?: string | null;
  niceDate?: string | null;
  niceShareDate?: string | null;
  chapterName?: string | null;
  superChapterName?: string | null;
  tags?: ArticleTag[] | null;
  desc?: string | null;
  envelopePic?: string | null;
  fresh?: boolean | null;
  collect?: boolean | null;
  pinned?: boolean;
}

export interface BannerItem {
  id: number;
  title: string;
  desc: string;
  imagePath: string;
  url: string;
}

export interface HotKey {
  id: number;
  name: string;
  link: string;
  order: number;
  visible: number;
}

export interface UserInfo {
  id: number;
  username: string;
  nickname: string;
  publicName: string;
  email: string;
  icon: string;
  coinCount: number;
  collectIds: number[];
}

export interface CoinInfo {
  coinCount: number;
  level: number;
  nickname: string;
  rank: string;
  userId: number;
  username: string;
}

export interface CoinRecord {
  id: number;
  coinCount: number;
  date: number;
  desc: string;
  reason: string;
  type: number;
  userId: number;
}

export interface CoinRankState {
  items: CoinInfo[];
  loading: boolean;
  refreshing: boolean;
  loadingMore: boolean;
  hasMore: boolean;
  error: string | null;
  loaded: boolean;
  failedToLoadMore: boolean;
  loadedPage: number | null;
}

export interface CoinHistoryState {
  items: CoinRecord[];
  loading: boolean;
  refreshing: boolean;
  loadingMore: boolean;
  hasMore: boolean;
  error: string | null;
  loaded: boolean;
  failedToLoadMore: boolean;
  loadedPage: number | null;
}

export interface FeedState {
  articles: Article[];
  loading: boolean;
  refreshing: boolean;
  loadingMore: boolean;
  loaded: boolean;
  loadedPage: number | null;
  hasMore: boolean;
  error: string | null;
  failedToLoadMore: boolean;
}

export interface AppState {
  home: FeedState;
  plaza: FeedState;
  projects: FeedState;
  categories: { id: number; name: string }[];
  selectedProjectId: number | null;
  categoriesLoading: boolean;
  categoriesError: string | null;
  banners?: BannerItem[];
  hotKeys: HotKey[];
  searchHistory: string[];
  searchQuery: string;
  search: FeedState;
  user: UserInfo | null;
  coinInfo: CoinInfo | null;
  authLoading: boolean;
  authError: string | null;
  collectedIds: number[];
  collections: FeedState;
  coinRank: CoinRankState;
  coinHistory: CoinHistoryState;
  actionMessage: string | null;
}

export type FeedSection = 'home' | 'plaza' | 'projects';
export type Section = FeedSection | 'search' | 'rank' | 'collect' | 'profile' | 'settings';
