# MEMORY MART データ設計（ER図）

Memory Archive ／ 2126年の記憶販売店を支えるデータ構成（Firebase / Cloud Firestore）

```mermaid
erDiagram
    users ||--o{ products : "所有"
    products ||--|| memories : "商品化"
    contents ||--o{ memories : "分類"
    emotions ||--o{ memories : "感情"
    memories ||--o{ media : "保有"

    users {
        string user_id PK "4桁ユーザーID"
        string name "名前"
        string email "メールアドレス"
        timestamp created_at "登録日時"
    }

    products {
        string product_id PK "商品ID"
        string user_id FK "ユーザーID"
        string name "商品名"
        string status "販売状態"
        int display_order "並び順"
    }

    memories {
        string memory_id PK "記憶ID"
        string product_id FK "商品ID"
        string content_id FK "記憶の中身"
        string emotion_id FK "感情の中身"
        string title "タイトル"
        string content "内容"
        string emotion_context "当時の感情・背景"
        int recorded_year "記録された年代"
        int price "値段"
        string visibility "公開範囲"
        timestamp created_at "登録日時"
    }

    contents {
        string content_id PK "中身ID"
        string name "中身名"
    }

    emotions {
        string emotion_id PK "感情ID"
        string name "感情名"
    }

    media {
        string media_id PK "メディアID"
        string memory_id FK "記憶ID"
        string media_type "種類"
        string file_url "ファイル"
    }