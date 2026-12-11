# 入店画面のロゴ

入店画面だけが、この画像を使う。棚の上部の「MEMORY MART」は、文字のまま。

リソース名は `logo_memory_mart`。次のどちらか **1つだけ** を入れる。

- PNG（背景が透明）: `app/src/main/res/drawable-nodpi/logo_memory_mart.png`
- Vector Asset で変換した XML: `app/src/main/res/drawable/logo_memory_mart.xml`

ファイルが無い間は、入店画面の文字ロゴ（MEMORY MART）のまま。入れてからビルドし直すと、画像に切り替わる。

PNG と XML を同時に置かない。両方あると、`drawable-nodpi` の PNG が選ばれる。

画像ロゴのときは、その画像だけを出す。西暦は画像に入っているので、下の区切り線と「2126」は出さない。幅は画面幅の 86%、上限 400dp。画像の下の透明な余白ぶん、あいさつを上に寄せている。`EntranceLogoStyle` で幅を変えられる。

文字ロゴに戻ったときだけ、`SHOW_YEAR_BELOW_LOGO` が「2126」の表示を決める。既定は `true`。
