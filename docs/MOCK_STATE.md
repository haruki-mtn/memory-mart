# MemoryMart の実装状況

## 現在（R18）

- ホーム・検索・詳細・出品・削除は、リポジトリ経由で Azure の `MemoryApi` を使う。Firebase 未設定時は従来の設定案内を表示する。匿名認証による閲覧と、ログイン後の出品・削除を維持する。
- 写真と音声は API の一時 URL で取得し、写真がなければ Canvas の図案を表示する。出品には写真1枚と録音1件を使う。
- 公式お知らせ4件は `OfficialNotices.kt` で保持する。開始時刻の1・4・9・16日前の順に並び、先頭2件は未読。「あなたへ」と初回の検索履歴は空。
- Compose の記憶データは `ui/preview/PreviewData.kt`、ユニットテストは `TestFixtures.kt` などの固定データを使う。プレビュー用の記憶に写真素材は含めない。
- SOLD OUT の画面と経路は定義済み。通常の API フィードから SOLD OUT に進む導線はない。
- アプリ紹介の「モックアップ版について」は、既定の表示に合わせて維持している。

## R18 変更ファイル

### 実行時とリソース

- `core/config/MarketSettings.kt` — サンプル用の設定2つを削除。
- `data/auth/CurrentUserProvider.kt` — 既存の自分の出品者情報をサンプルから分離。
- `data/dialogue/RecordedDialogueProvider.kt` — API 由来の記録済み回答を参照。
- `data/repository/ApiPostRepository.kt` — 一覧・検索・詳細・いいねからサンプルとの混在経路を除去。
- `data/repository/InMemoryPostRepository.kt` — 初期表示を空に固定し、出品者とコメントの保持機構を維持。
- `data/repository/NotificationRepository.kt` — 公式お知らせから初期化。
- `data/repository/OfficialNotices.kt` — 公式お知らせの文面・順序・時刻・初期既読状態を移設。
- `data/repository/PostRepository.kt` — 自分の出品者情報の参照を変更。
- `data/repository/SearchHistoryRepository.kt` — 初回の履歴を空に変更。
- `di/AppGraph.kt` — サンプルのリポジトリと対話プロバイダーの配線を解除。
- `domain/model/Memory.kt` — 旧音声の URI を削除。
- `ui/navigation/MarketDetailNavigation.kt` — 記憶詳細を API に限定し、旧ローカル ID には既存の「見つからない」表示を使用。
- `ui/navigation/MarketNavigation.kt` — 検索からサンプルの同伴者情報の参照を削除。
- `ui/navigation/MemoryMartNavHost.kt` — 記憶詳細と対話の呼び出しを整理。
- `res/values/strings.xml` — 参照がなくなった旧音声操作と出品者別関連欄の文言を削除。
- `res/raw/keep.xml` — 画像の保持指定をロゴのみに変更。

### プレビュー

- `ui/preview/PreviewData.kt` — 写真なしの4カテゴリの記憶、自分の出品、音声あり・なしと画面用の固定データを追加。
- `ui/comments/MarketCommentsScreen.kt` — コメント行・抜粋・画面・入力。
- `ui/components/IngredientLabel.kt` — 音声付きと手紙の成分表示。
- `ui/components/ShelfCardPreviews.kt` — 4カテゴリ、SOLD OUT、4棚の並び、ガイド。
- `ui/components/illustration/ProductArtPreviews.kt` — SOLD OUT の図案2種。
- `ui/detail/MarketDetailComponents.kt` — 詳細情報、操作欄、出品者、関連の記憶。
- `ui/detail/MemoryDetailScreen.kt` — 記憶詳細とお届け物の2状態。旧音声の代わりにプレビューで音声ボタンを表示。
- `ui/detail/RemotePostDetail.kt` — 自分の API 記憶の詳細。
- `ui/dialogue/AiDialogueScreen.kt` — 記録なしの回答と質問候補。
- `ui/home/MarketHomeScreen.kt` — ホームのフィード。
- `ui/home/MarketPostCard.kt` — フィードカード、SOLD OUT カード、出品者のアイコン。
- `ui/listingreceipt/ListingReceiptPreviews.kt` — 最終、印字中、押印前・中、題名の長短、お届け物、写真なし、小画面。
- `ui/notice/MarketNoticesScreen.kt` — 公式・個人向けタブと公式の詳細。
- `ui/profile/MarketProfileScreen.kt` — マイページ。
- `ui/profile/MarketSellerScreen.kt` — 出品者の見出し。
- `ui/search/SearchScreen.kt` — 検索結果グリッド。
- `ui/soldout/SoldOutScreen.kt` — 通常、いいね済み、関連の記憶なし。

### テスト

- `TestFixtures.kt` — 検索、コメント、整形、セッション向けの固定データを追加。
- `ExhibitionLogicTest.kt` — セッションと実行時の対話プロバイダーを固定データで検証。旧台本の件数・本文・写真を固定する `sampleScriptStaysIntact` を削除。
- `InMemoryCommentRepositoryTest.kt` — コメントの投稿・削除・制限といいねの連動を固定データで検証。旧データでコメント付き投稿が18件あることを固定する `sampleCountsComeFromChronologicalCommentsOn18Posts` を削除。
- `MarketProfileNoticesTest.kt` — 公式お知らせの時刻・既読と、出品者名の更新を検証。架空の個人向け通知の内容に関する検証を空表示の確認に更新。
- `ListingReceiptFormatterTest.kt` — 受付票の記録と写真枚数を固定データで検証。
- `MemoryLabelFormatterTest.kt` — 原材料と本文・写真・音声の内容量を固定データで検証。
- `Phase2MemoryTest.kt` — 感情が空のときの原材料の表示を固定データで検証。
- `PostSearchEngineTest.kt` — 検索対象・絞り込み・並び順・初回空の履歴を検証。

### 削除した実装と画像

- `data/sample/SamplePosts.kt` — 旧ローカルの出品データ。
- `data/sample/SampleMemories.kt` — 旧記憶の台本と写真参照。
- `data/sample/SampleComments.kt` — 架空のコメントの生成。
- `data/sample/SampleNotifications.kt` — 架空の個人向け通知の生成。公式部分は移設。
- `data/repository/SampleMemoryRepository.kt` — 旧記憶の参照経路。
- `data/repository/MemoryRepository.kt` — 参照がなくなった旧記憶の取得契約。
- `data/dialogue/StaticDialogueProvider.kt` — 旧台本用の対話プロバイダー。
- `ui/components/AudioPlaceholder.kt` — 旧音声の再生演出。
- `res/drawable-nodpi/memory_*.jpg` — 23枚（01〜15 の `_1` と、01・03・04・05・08・10・12・14 の `_2`）。
- `res/drawable-nodpi/thumb_mm_0001.jpg`〜`thumb_mm_0020.jpg` — 20枚。
- `res/drawable-nodpi/thumb_my_01.jpg`〜`thumb_my_02.jpg` — 2枚。
- `res/drawable-nodpi/thumb_user_01.jpg`〜`thumb_user_16.jpg` — 16枚。
- `AGENTS.md` — サンプル削除後の規約に更新。
- `docs/MOCK_STATE.md` — サンプル削除後の実装状況と履歴を記録。

## 履歴

- M1〜M5 は展示の記憶をローカルの固定データで表示し、マーケット画面、検索、コメント、出品受付票、マイページとお知らせを段階的に追加した。
- R1〜R13 は任意の画像、マーケットの画面構成、受付票の印字・受付印・QR、入店画面とアプリ紹介のブランド表示を整備した。
- R14 は一覧・検索・詳細を Azure API に移行し、R15 は写真・録音付きの出品と削除を API に移行した。
- R16 は旧 Firestore の記憶保存と未使用の実装を整理し、R17 は Kotlin のパッケージ構成を整理した。
- R18 は残っていた旧サンプルと画像を削除し、プレビューとテストの固定データを差し替えた。
