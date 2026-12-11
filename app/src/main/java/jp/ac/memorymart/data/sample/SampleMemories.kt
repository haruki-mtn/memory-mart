package jp.ac.memorymart.data.sample

import jp.ac.memorymart.data.model.DeliveryInfo
import jp.ac.memorymart.data.model.DeliveryStatus
import jp.ac.memorymart.data.model.DialogueEntry
import jp.ac.memorymart.data.model.Memory
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.MemoryPhoto
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.data.model.SoldOutItem

/**
 * 展示用の架空データ。文言は作品の台本なので、言い換えない。
 * 棚の並びは、記録番号の順。
 */
object SampleMemories {
    const val ID_SUMMER_SEA = "summer_sea"
    const val ID_AFTER_RAIN = "memory_drink_after_rain"
    const val ID_QUIET_NIGHT = "memory_drink_quiet"
    const val ID_FIRST_SNOW = "memory_drink_snow"
    const val ID_FIREWORKS = "memory_drink_fireworks"
    const val ID_SUNDAY = "sunday_morning"
    const val ID_WAY_HOME = "memory_snack_way_home"
    const val ID_FESTIVAL = "memory_snack_festival"
    const val ID_LIVING_ROOM = "memory_snack_living"
    const val ID_LUNCH = "memory_snack_lunch"
    const val ID_UNSPOKEN = "unspoken_words"
    const val ID_RECIPE = "memory_can_recipe"
    const val ID_ALONE = "memory_can_alone"
    const val ID_LAST_MATCH = "memory_can_match"
    const val ID_WATCH = "memory_can_watch"
    const val ID_TO_FUTURE = "letter_to_future"
    const val ID_UNSENT = "memory_letter_unsent"
    const val ID_CHILD = "memory_letter_child"
    const val ID_THANKS = "memory_letter_parents"
    const val ID_TO_SELF = "memory_letter_capsule"
    const val ID_SOLD_OUT = "sold_out_mother_voice"
    const val ID_SOLD_OUT_GRANDFATHER = "sold_out_grandfather_laugh"

    val soldOutItems: List<SoldOutItem> = listOf(
        SoldOutItem(
            id = ID_SOLD_OUT,
            title = "母の声",
            category = MemoryCategory.CAN,
        ),
        SoldOutItem(
            id = ID_SOLD_OUT_GRANDFATHER,
            title = "祖父の笑い声",
            category = MemoryCategory.DRINK,
        ),
    )

    val soldOut: SoldOutItem get() = soldOutItems.first()

    val all: List<Memory> = listOf(
        memory(
            id = ID_SUMMER_SEA,
            category = MemoryCategory.DRINK,
            motif = PackageMotif.ORANGE,
            title = "夏の海",
            recordNo = "MM-2026-0001",
            recorderProfile = "17歳・高校生",
            place = "海沿いの町",
            tags = listOf("名残惜しさ", "友情", "夏"),
            recordedAt = "2026年8月",
            summary = "高校最後の夏休み、友人二人と海へ行った一日。日差しが強くて、帰りの電車でも肌が熱かった。",
            background = "受験前の最後の夏だった。帰りの電車でも、誰も「楽しかった」とは言わなかった。この日が終わってしまうのが惜しかった。",
            ingredients = listOf("夏休み", "友人二人", "海", "日差し"),
            containsNote = "名残惜しさ",
            photos = shots(
                "memory_01_1" to "海沿いの道（写真）",
                "memory_01_2" to "砂浜に残った足あと（写真）",
            ),
            audioCaption = "波の音と笑い声",
            dialogue = listOf(
                q(
                    question = "その日は誰と一緒にいたのですか。",
                    answer = "記録によると、高校の友人二人と海へ出かけています。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな気持ちでしたか。",
                    answer = "『この夏が終わってほしくなかった』という記述が残っています。",
                    hasRecord = true,
                ),
                q(
                    question = "その日の天気はどうでしたか。",
                    answer = "記録によると、よく晴れた一日でした。",
                    hasRecord = true,
                ),
                q(
                    question = "その後、友人とはどうなりましたか。",
                    answer = "その後の関係については、保存された記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_AFTER_RAIN,
            category = MemoryCategory.DRINK,
            motif = PackageMotif.UMBRELLA,
            title = "雨上がりの匂い",
            recordNo = "MM-2026-0002",
            recorderProfile = "16歳・高校生",
            place = "通学路",
            tags = listOf("安心", "雨", "ささやかな幸せ"),
            recordedAt = "2026年6月",
            summary = "放課後の雨の日、傘を忘れた友人と、一本の傘に入って帰った。雨が上がると、アスファルトの匂いがした。",
            background = "特別な話はしなかった。ただ、肩が濡れても気にならなかった。",
            ingredients = listOf("雨", "一本の傘", "友人", "アスファルトの匂い"),
            containsNote = "安心",
            photos = shots("memory_02_1" to "雨の通学路（写真）"),
            audioCaption = "雨が傘を打つ音",
            dialogue = listOf(
                q(
                    question = "誰と帰りましたか。",
                    answer = "記録によると、同じクラスの友人と、一本の傘で帰っています。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな話をしましたか。",
                    answer = "会話の内容は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "楽しい時間でしたか。",
                    answer = "『肩が濡れても気にならなかった』という記述が残っています。",
                    hasRecord = true,
                ),
            ),
        ),
        memory(
            id = ID_QUIET_NIGHT,
            category = MemoryCategory.DRINK,
            motif = PackageMotif.CRESCENT_STAR,
            title = "夜更けの静けさ",
            recordNo = "MM-2026-0003",
            recorderProfile = "28歳・会社員",
            place = "自宅のベランダ",
            tags = listOf("疲れ", "ひとり", "冬"),
            recordedAt = "2026年1月",
            summary = "仕事から帰った冬の夜、ベランダに出て、しばらく空を見ていた。冷たい空気が、頭の中の音を消してくれた。",
            background = "仕事が思うようにいかず、誰にも言えない一日だった。星はあまり見えなかったが、息が白いのが、少しだけ面白かった。",
            ingredients = listOf("冬の夜", "ベランダ", "冷たい空気", "白い息"),
            containsNote = "疲れ",
            photos = shots(
                "memory_03_1" to "夜のベランダ（写真）",
                "memory_03_2" to "遠くの街の灯り（写真）",
            ),
            audioCaption = "遠くを走る電車の音",
            dialogue = listOf(
                q(
                    question = "その夜、誰かと一緒でしたか。",
                    answer = "記録によると、ひとりで過ごしています。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな気持ちでしたか。",
                    answer = "『頭の中の音が消えた』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "どれくらいの時間、外にいましたか。",
                    answer = "『しばらく』と書かれています。正確な時間は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "誰かに話しましたか。",
                    answer = "記録に、誰かに話したという記述はありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_FIRST_SNOW,
            category = MemoryCategory.DRINK,
            motif = PackageMotif.SNOWFLAKE,
            title = "初雪の朝",
            recordNo = "MM-2026-0004",
            recorderProfile = "20歳・大学生",
            place = "駅までの道",
            tags = listOf("驚き", "冬", "静けさ"),
            recordedAt = "2026年12月",
            summary = "朝、窓の外が白かった。初雪だった。駅までの道は、いつもより音が少なかった。",
            background = "寒くて布団から出たくなかったのに、雪を見たら、急いで外に出ていた。手袋を忘れて、手が真っ赤になった。",
            ingredients = listOf("初雪", "朝の窓", "駅までの道", "赤くなった手"),
            containsNote = "驚き",
            photos = shots(
                "memory_04_1" to "雪の積もった道（写真）",
                "memory_04_2" to "赤くなった手（写真）",
            ),
            audioCaption = "雪を踏む音",
            dialogue = listOf(
                q(
                    question = "寒かったですか。",
                    answer = "『手袋を忘れて、手が真っ赤になった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "初雪は、何時ごろでしたか。",
                    answer = "記録によると、朝に気づいています。正確な時刻は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "誰かと見ましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_FIREWORKS,
            category = MemoryCategory.DRINK,
            motif = PackageMotif.FIREWORK,
            title = "花火の夜",
            recordNo = "MM-2026-0005",
            recorderProfile = "25歳・会社員",
            place = "河川敷",
            tags = listOf("高揚感", "夏", "ひとときの輝き"),
            recordedAt = "2026年7月",
            summary = "友人たちと、河川敷で花火大会を見た。音がお腹に響くたびに、みんな同時に声を上げた。",
            background = "人混みの中で、帰りの電車が心配だった。それでも、最後の大きな花火が上がった瞬間は、何も考えていなかった。",
            ingredients = listOf("花火", "河川敷", "友人五人", "歓声"),
            containsNote = "高揚感",
            photos = shots(
                "memory_05_1" to "夜空と河川敷（写真）",
                "memory_05_2" to "ビニールシートの上（写真）",
            ),
            audioCaption = "花火の音と歓声",
            dialogue = listOf(
                q(
                    question = "何人で見ていましたか。",
                    answer = "記録によると、五人です。",
                    hasRecord = true,
                ),
                q(
                    question = "いちばん覚えているのは何ですか。",
                    answer = "『最後の大きな花火』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "帰りの電車は、混んでいましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_SUNDAY,
            category = MemoryCategory.SNACK,
            motif = PackageMotif.TOAST,
            title = "日曜日の朝",
            recordNo = "MM-2026-0006",
            recorderProfile = "35歳・会社員",
            place = "自宅の食卓",
            tags = listOf("日常", "家族", "春"),
            recordedAt = "2026年5月",
            summary = "父が焼いたトーストと、母が淹れたコーヒー。弟だけが寝坊して、いつもの日曜日が始まった。",
            background = "特別な日ではなく、当時は何とも思っていなかった。それでも記録を残したのは、「いつか思い出すかもしれない」と感じたから。",
            ingredients = listOf("トースト", "コーヒー", "家族四人", "寝坊した弟"),
            containsNote = "「何とも思っていなかった」",
            photos = shots("memory_06_1" to "食卓（写真）"),
            audioCaption = "食器の音と、家族の話し声",
            dialogue = listOf(
                q(
                    question = "家族は何人でしたか。",
                    answer = "記録によると、四人で朝食をとっています。",
                    hasRecord = true,
                ),
                q(
                    question = "この朝は、特別な日でしたか。",
                    answer = "いいえ。記録者は『ごく普通の日曜日』と書いています。",
                    hasRecord = true,
                ),
                q(
                    question = "弟は、何をしていましたか。",
                    answer = "記録によると、寝坊しています。",
                    hasRecord = true,
                ),
                q(
                    question = "この家族は、その後どうなりましたか。",
                    answer = "保存された記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_WAY_HOME,
            category = MemoryCategory.SNACK,
            motif = PackageMotif.BICYCLE,
            title = "放課後の帰り道",
            recordNo = "MM-2026-0007",
            recorderProfile = "14歳・中学生",
            place = "学校から家までの道",
            tags = listOf("日常", "仲間", "秋"),
            recordedAt = "2026年10月",
            summary = "部活のあと、友人たちと自転車を押しながら、いつもの道を歩いて帰った。話の内容は、ほとんど覚えていない。",
            background = "いつもの寄り道だった。この時間が、一日でいちばん好きだった。",
            ingredients = listOf("自転車", "夕暮れ", "仲間三人", "いつもの道"),
            containsNote = "愛着",
            photos = shots("memory_07_1" to "夕暮れの道（写真）"),
            audioCaption = "自転車の音と、笑い声",
            dialogue = listOf(
                q(
                    question = "何人で帰っていましたか。",
                    answer = "記録によると、四人です。",
                    hasRecord = true,
                ),
                q(
                    question = "この時間は、好きでしたか。",
                    answer = "『一日でいちばん好きな時間』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな話をしていましたか。",
                    answer = "会話の内容は、ほとんど記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "この道は、今もありますか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_FESTIVAL,
            category = MemoryCategory.SNACK,
            motif = PackageMotif.BUNTING,
            title = "文化祭の前夜",
            recordNo = "MM-2026-0008",
            recorderProfile = "17歳・高校生",
            place = "高校の教室",
            tags = listOf("高揚感", "仲間", "秋"),
            recordedAt = "2026年9月",
            summary = "文化祭の前日、夜遅くまで教室に残って、みんなで飾りつけをした。差し入れのスナック菓子が、机の上に広げられていた。",
            background = "眠かったが、帰りたくなかった。翌日の本番より、この夜のほうが楽しい気がした。",
            ingredients = listOf("飾りつけ", "スナック菓子", "夜の教室", "仲間"),
            containsNote = "高揚感",
            photos = shots(
                "memory_08_1" to "夜の教室（写真）",
                "memory_08_2" to "机の上のお菓子（写真）",
            ),
            audioCaption = "ざわめきと、段ボールを切る音",
            dialogue = listOf(
                q(
                    question = "何を作っていたのですか。",
                    answer = "記録によると、教室の飾りつけをしています。",
                    hasRecord = true,
                ),
                q(
                    question = "楽しかったですか。",
                    answer = "『本番より、この夜のほうが楽しい気がする』と書かれています。",
                    hasRecord = true,
                ),
                q(
                    question = "翌日の本番は、どうでしたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_LIVING_ROOM,
            category = MemoryCategory.SNACK,
            motif = PackageMotif.TV,
            title = "夜のリビング",
            recordNo = "MM-2026-0009",
            recorderProfile = "40歳・自営業",
            place = "自宅のリビング",
            tags = listOf("日常", "家族", "冬"),
            recordedAt = "2026年11月",
            summary = "夕食のあと、家族でテレビを見ていた。特に面白い番組ではなかったが、誰も部屋を出なかった。",
            background = "何でもない夜だった。ただ、みんなが同じ部屋にいることが、当たり前だった。",
            ingredients = listOf("テレビ", "リビング", "家族四人", "冬の夜"),
            containsNote = "安心",
            photos = shots("memory_09_1" to "テレビの明かりのリビング（写真）"),
            audioCaption = "テレビの音と、小さな笑い声",
            dialogue = listOf(
                q(
                    question = "家族は、みんな揃っていましたか。",
                    answer = "記録によると、四人全員が同じ部屋にいます。",
                    hasRecord = true,
                ),
                q(
                    question = "面白い番組でしたか。",
                    answer = "『特に面白くはなかった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "何を見ていましたか。",
                    answer = "番組名は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "その後、誰が先に寝ましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_LUNCH,
            category = MemoryCategory.SNACK,
            motif = PackageMotif.BELL,
            title = "昼休みの教室",
            recordNo = "MM-2026-0010",
            recorderProfile = "15歳・中学生",
            place = "中学校の教室",
            tags = listOf("日常", "友情", "春"),
            recordedAt = "2026年4月",
            summary = "昼休みのチャイムが鳴ると、教室が一気に騒がしくなる。席を寄せて、いつもの四人でお弁当を食べた。",
            background = "毎日同じことの繰り返しだった。それでも、午後の授業が始まるのが、少し惜しかった。",
            ingredients = listOf("チャイム", "教室", "お弁当", "友人三人"),
            containsNote = "楽しさ",
            photos = shots(
                "memory_10_1" to "昼休みの教室（写真）",
                "memory_10_2" to "机の上のお弁当（写真）",
            ),
            audioCaption = "チャイムと、教室のざわめき",
            dialogue = listOf(
                q(
                    question = "何人で食べていましたか。",
                    answer = "記録によると、四人です。",
                    hasRecord = true,
                ),
                q(
                    question = "楽しかったですか。",
                    answer = "『午後の授業が始まるのが、少し惜しかった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "お弁当の中身は、何でしたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_UNSPOKEN,
            category = MemoryCategory.CAN,
            motif = PackageMotif.SPEECH_BUBBLE_EMPTY,
            title = "言えなかった言葉",
            recordNo = "MM-2026-0011",
            recorderProfile = "18歳・高校生",
            place = "高校の校門",
            tags = listOf("後悔", "恋", "春"),
            recordedAt = "2026年3月",
            summary = "卒業式の日、ずっと好きだった人に何かを伝えようとして、結局伝えなかった。",
            background = "言ってしまえば、関係が変わってしまう気がして怖かった。伝えなかったことを、その日の夜に少しだけ後悔した。",
            ingredients = listOf("卒業式", "桜", "校門", "言葉（未使用）"),
            containsNote = "後悔",
            photos = shots("memory_11_1" to "校門の桜（写真）"),
            audioCaption = null,
            dialogue = listOf(
                q(
                    question = "何と伝えようとしたのですか。",
                    answer = "言葉の内容は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "後悔していましたか。",
                    answer = "その夜の記録に、後悔していたという記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "その日の天気はどうでしたか。",
                    answer = "記録によると、よく晴れていました。",
                    hasRecord = true,
                ),
                q(
                    question = "その人は、今どうしていますか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_RECIPE,
            category = MemoryCategory.CAN,
            motif = PackageMotif.POT,
            title = "祖母のレシピ",
            recordNo = "MM-2026-0012",
            recorderProfile = "22歳・大学生",
            place = "祖母の台所",
            tags = listOf("継承", "あたたかさ", "冬"),
            recordedAt = "2026年12月",
            summary = "祖母がつくる煮物の味を忘れたくなくて、作り方をノートに書き留めた。分量は「だいたい」ばかりだった。",
            background = "祖母は「目分量だから」と笑った。正確に残せないことが、少しだけもどかしかった。",
            ingredients = listOf("里芋", "祖母の目分量", "ノート", "台所"),
            containsNote = "あたたかさ",
            photos = shots(
                "memory_12_1" to "台所（写真）",
                "memory_12_2" to "手書きのノート（写真）",
            ),
            audioCaption = "鍋の煮える音と、祖母の笑い声",
            dialogue = listOf(
                q(
                    question = "何の料理ですか。",
                    answer = "記録によると、里芋の煮物です。",
                    hasRecord = true,
                ),
                q(
                    question = "正確なレシピは残っていますか。",
                    answer = "正確な分量は、記録されていません。ノートには『だいたい』と書かれています。",
                    hasRecord = false,
                ),
                q(
                    question = "祖母は、何と言っていましたか。",
                    answer = "『目分量だから』という発言が記録されています。",
                    hasRecord = true,
                ),
                q(
                    question = "祖母は、今どうしていますか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_ALONE,
            category = MemoryCategory.CAN,
            motif = PackageMotif.KEY,
            title = "初めての一人暮らし",
            recordNo = "MM-2026-0013",
            recorderProfile = "18歳・大学生",
            place = "初めて借りた部屋",
            tags = listOf("不安", "自立", "春"),
            recordedAt = "2026年4月",
            summary = "段ボールだらけの部屋で迎えた最初の夜。夕食は、近所のコンビニで買ったおにぎりだった。",
            background = "静かすぎる部屋が、少し怖かった。それでも、自分の鍵で開けるドアが嬉しかった。",
            ingredients = listOf("段ボール", "コンビニのおにぎり", "静かな部屋", "自分の鍵"),
            containsNote = "不安",
            photos = shots("memory_13_1" to "段ボールの山（写真）"),
            audioCaption = "冷蔵庫の低い音",
            dialogue = listOf(
                q(
                    question = "どんな夕食でしたか。",
                    answer = "記録によると、コンビニのおにぎりを食べています。",
                    hasRecord = true,
                ),
                q(
                    question = "寂しかったですか。",
                    answer = "『部屋が静かすぎて、少し怖かった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "家族に連絡しましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_LAST_MATCH,
            category = MemoryCategory.CAN,
            motif = PackageMotif.MEDAL,
            title = "最後の試合",
            recordNo = "MM-2026-0014",
            recorderProfile = "17歳・高校生",
            place = "市民体育館",
            tags = listOf("悔しさ", "仲間", "夏"),
            recordedAt = "2026年7月",
            summary = "部活最後の試合は、あと一歩で負けた。ロッカーに道具をしまうとき、誰も何も言わなかった。",
            background = "泣くつもりはなかったのに、帰りのバスで涙が止まらなかった。それでも、この三年間は無駄じゃなかったと思った。",
            ingredients = listOf("最後の試合", "体育館", "ロッカー", "帰りのバス"),
            containsNote = "悔しさ",
            photos = shots(
                "memory_14_1" to "体育館の床（写真）",
                "memory_14_2" to "ロッカーの前の靴（写真）",
            ),
            audioCaption = "体育館に響くホイッスル",
            dialogue = listOf(
                q(
                    question = "試合は、勝ちましたか。",
                    answer = "記録によると、あと一歩のところで負けています。",
                    hasRecord = true,
                ),
                q(
                    question = "泣きましたか。",
                    answer = "『帰りのバスで涙が止まらなかった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "後悔はありましたか。",
                    answer = "『この三年間は無駄じゃなかった』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "その後、部活の仲間とは、どうなりましたか。",
                    answer = "その後の関係については、保存された記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_WATCH,
            category = MemoryCategory.CAN,
            motif = PackageMotif.WATCH,
            title = "父の腕時計",
            recordNo = "MM-2026-0015",
            recorderProfile = "20歳・大学生",
            place = "実家の玄関",
            tags = listOf("感謝", "節目", "冬"),
            recordedAt = "2026年1月",
            summary = "成人の日の朝、父が黙って、腕時計を差し出した。少し古い、父のおさがりだった。",
            background = "うまく礼が言えなかった。針の音を聞きながら、その時計を、ずっと大事にしようと決めた。",
            ingredients = listOf("腕時計", "成人の日の朝", "父", "秒針の音"),
            containsNote = "感謝",
            photos = shots("memory_15_1" to "机の上の腕時計（写真）"),
            audioCaption = "秒針の音",
            dialogue = listOf(
                q(
                    question = "誰から渡されましたか。",
                    answer = "記録によると、父から渡されています。",
                    hasRecord = true,
                ),
                q(
                    question = "その場で、何と言いましたか。",
                    answer = "記録によると、うまく礼が言えなかったとあります。",
                    hasRecord = true,
                ),
                q(
                    question = "その腕時計は、今も使われていますか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_TO_FUTURE,
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.HOURGLASS,
            title = "100年後のあなたへ",
            recordNo = "MM-2026-0016",
            recorderProfile = "31歳・会社員",
            place = "自宅の机",
            tags = listOf("好奇心", "孤独", "冬"),
            recordedAt = "2026年11月",
            summary = "まだ会ったことのない、未来の誰かに宛てた短い手紙。",
            background = "深い意味があったわけではなく、ただ、誰かに読んでほしかった。",
            ingredients = listOf("手紙", "見知らぬ誰か", "朝"),
            containsNote = "好奇心",
            photos = emptyList(),
            audioCaption = null,
            letterBody = "そちらの世界でも、朝は来ていますか。",
            delivery = DeliveryInfo(
                to = "100年後の、見知らぬ誰か",
                status = DeliveryStatus.IN_TRANSIT,
            ),
            dialogue = listOf(
                q(
                    question = "誰に宛てた手紙ですか。",
                    answer = "100年後の、見知らぬ誰かに宛てられています。",
                    hasRecord = true,
                ),
                q(
                    question = "書いた人は、どんな人でしたか。",
                    answer = "記録によると、31歳の会社員です。それ以上の情報はありません。",
                    hasRecord = true,
                ),
                q(
                    question = "返事は、届きましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_UNSENT,
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.ENVELOPE,
            title = "出せなかった手紙",
            recordNo = "MM-2026-0017",
            recorderProfile = "24歳・会社員",
            place = "自室",
            tags = listOf("後悔", "勇気", "冬"),
            recordedAt = "2026年2月",
            summary = "喧嘩したままになっていた友人に宛てて、謝罪の手紙を書いた。便箋は、結局、引き出しにしまわれた。",
            background = "書くのに三時間かかった。ポストの前まで行ったが、投函できなかった。",
            ingredients = listOf("便箋", "謝罪", "引き出し", "ポスト"),
            containsNote = "後悔",
            photos = emptyList(),
            audioCaption = null,
            letterBody = "あの日は、ごめん。本当は、ずっとそう言いたかった。",
            delivery = DeliveryInfo(
                to = "喧嘩をした友人（名前は記録されていません）",
                status = DeliveryStatus.NOT_SHIPPED,
            ),
            dialogue = listOf(
                q(
                    question = "手紙は、届きましたか。",
                    answer = "記録によると、投函されていません。",
                    hasRecord = true,
                ),
                q(
                    question = "誰に宛てた手紙ですか。",
                    answer = "喧嘩をした友人に宛てられています。名前は記録されていません。",
                    hasRecord = true,
                ),
                q(
                    question = "その友人とは、仲直りできましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_CHILD,
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.SPROUT,
            title = "生まれてくる子へ",
            recordNo = "MM-2026-0018",
            recorderProfile = "30歳・事務職",
            place = "自宅の窓辺",
            tags = listOf("願い", "期待", "秋"),
            recordedAt = "2026年9月",
            summary = "まだ生まれていない子どもに宛てて、お腹に手を当てながら書いた短い手紙。",
            background = "不安もあった。それでも、この子の人生が少しでもやさしいものであるようにと願った。",
            ingredients = listOf("手紙", "お腹に当てた手", "毎朝", "願い"),
            containsNote = "不安",
            photos = emptyList(),
            audioCaption = null,
            letterBody = "あなたに会える日を、毎朝、数えています。",
            delivery = DeliveryInfo(
                to = "これから生まれる子",
                status = DeliveryStatus.IN_TRANSIT,
            ),
            dialogue = listOf(
                q(
                    question = "いつ書かれた手紙ですか。",
                    answer = "出産前の、2026年9月に書かれています。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな願いが込められていますか。",
                    answer = "『この子の人生が、やさしいものでありますように』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "子どもは、無事に生まれましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_THANKS,
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.HEART,
            title = "両親へのありがとう",
            recordNo = "MM-2026-0019",
            recorderProfile = "22歳・会社員",
            place = "自分の部屋",
            tags = listOf("感謝", "照れ", "春"),
            recordedAt = "2026年5月",
            summary = "母の日に、両親へ宛てて、感謝の手紙を書いた。直接は言えないので、紙に書くことにした。",
            background = "書き終えるのに、思ったより時間がかかった。渡すかどうかは、まだ決めていなかった。",
            ingredients = listOf("手紙", "感謝", "両親", "母の日"),
            containsNote = "照れ",
            photos = emptyList(),
            audioCaption = null,
            letterBody = "いつも何も言わないけれど、ちゃんと分かっています。ありがとう。",
            delivery = DeliveryInfo(
                to = "両親",
                status = DeliveryStatus.NOT_SHIPPED,
            ),
            dialogue = listOf(
                q(
                    question = "誰に宛てた手紙ですか。",
                    answer = "両親に宛てられています。",
                    hasRecord = true,
                ),
                q(
                    question = "なぜ、手紙にしたのですか。",
                    answer = "『直接は言えないから』と書かれています。",
                    hasRecord = true,
                ),
                q(
                    question = "手紙は、渡されましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
        memory(
            id = ID_TO_SELF,
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.CAPSULE,
            title = "十年後の自分へ",
            recordNo = "MM-2026-0020",
            recorderProfile = "18歳・高校生",
            place = "学校の教室",
            tags = listOf("期待", "不安", "春"),
            recordedAt = "2026年3月",
            summary = "卒業の前に、十年後の自分へ向けて、短い手紙を書いた。タイムカプセルに入れるための手紙だった。",
            background = "十年後の自分が、どんな大人になっているのか、想像できなかった。ただ、笑っていてほしいと思った。",
            ingredients = listOf("タイムカプセル", "便箋", "教室", "十年後"),
            containsNote = "期待",
            photos = emptyList(),
            audioCaption = null,
            letterBody = "いまの夢は、まだ覚えていますか。",
            delivery = DeliveryInfo(
                to = "十年後の自分",
                status = DeliveryStatus.IN_TRANSIT,
            ),
            dialogue = listOf(
                q(
                    question = "何のために書かれた手紙ですか。",
                    answer = "記録によると、タイムカプセルに入れるために書かれています。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな気持ちで書きましたか。",
                    answer = "『笑っていてほしい』という記述があります。",
                    hasRecord = true,
                ),
                q(
                    question = "どんな夢が書かれていますか。",
                    answer = "夢の内容は、記録されていません。",
                    hasRecord = false,
                ),
                q(
                    question = "この手紙は、開封されましたか。",
                    answer = "記録がありません。",
                    hasRecord = false,
                ),
            ),
        ),
    )

    private fun q(question: String, answer: String, hasRecord: Boolean) = DialogueEntry(
        question = question,
        answer = answer,
        hasRecord = hasRecord,
    )

    private fun shots(vararg entries: Pair<String, String>): List<MemoryPhoto> =
        entries.map { (resName, caption) -> MemoryPhoto(resName = resName, caption = caption) }

    private fun memory(
        id: String,
        category: MemoryCategory,
        motif: PackageMotif,
        title: String,
        recordNo: String,
        recorderProfile: String,
        place: String,
        tags: List<String>,
        recordedAt: String,
        summary: String,
        background: String,
        ingredients: List<String>,
        containsNote: String,
        photos: List<MemoryPhoto>,
        audioCaption: String?,
        dialogue: List<DialogueEntry>,
        letterBody: String? = null,
        delivery: DeliveryInfo? = null,
    ) = Memory(
        id = id,
        category = category,
        motif = motif,
        title = title,
        recordNo = recordNo,
        recorderProfile = recorderProfile,
        place = place,
        tags = tags,
        recordedAt = recordedAt,
        summary = summary,
        background = background,
        ingredients = ingredients,
        containsNote = containsNote,
        photos = photos,
        audioCaption = audioCaption,
        dialogue = dialogue,
        letterBody = letterBody,
        delivery = delivery,
    )
}
