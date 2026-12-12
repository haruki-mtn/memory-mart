package jp.ac.memorymart.data.sample

import jp.ac.memorymart.domain.model.UserMemory
import jp.ac.memorymart.domain.model.toMemory
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.MemoryCategory.*
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.domain.model.PackageMotif.*
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.repository.MemoryRepository

object SamplePosts {
    private const val HOUR = 3_600_000L
    internal val archive = Seller("archive", "Memory Archive（公式）", "残された記憶を整理しています。", isOfficial = true)
    internal const val MY_DETOUR_ID = "market-00017"
    internal const val MY_LETTER_ID = "market-00018"
    val currentSeller = Seller("me", "あなた", "", isMe = true)
    private val mizuki = Seller("mizuki", "みずき", "学生。日常の小さな場面を残しています。")
    private val haru = Seller("haru", "ハル", "夜型。眠れない夜の記憶が多めです。")
    private val kaori = Seller("kaori", "かおり", "家族との時間を、少しずつ預けています。")
    private val yuto = Seller("yuto", "ゆうと", "部活と、実家の味の記憶です。")
    private val kotone = Seller("kotone", "ことね", "新しい暮らしを、記録しています。")
    private val ryo = Seller("ryo", "りょう", "自転車と、河原と、スポーツの記憶です。")
    internal val communitySellers = listOf(mizuki, haru, kaori, yuto, kotone, ryo)

    private data class Entry(
        val seller: Seller,
        val memory: UserMemory,
        val likes: Int,
        val hoursAgo: Int,
        val letter: String?,
        val coverImageName: String,
    )

    private fun entry(
        number: Int,
        seller: Seller,
        category: MemoryCategory,
        title: String,
        motif: PackageMotif,
        month: Int,
        place: String,
        feeling: String,
        likes: Int,
        hoursAgo: Int,
        summary: String,
        background: String,
        keywords: List<String>,
        companions: String? = null,
        year: Int = 2026,
        to: String? = null,
        handedOver: Boolean? = null,
        letter: String? = null,
        coverImageName: String = "thumb_user_${number.toString().padStart(2, '0')}",
    ): Entry {
        val suffix = number.toString().padStart(5, '0')
        return Entry(
            seller = seller,
            memory = UserMemory(
                id = "market-$suffix", ownerUid = seller.id, category = category, motif = motif,
                title = title, summary = summary, background = background,
                recordedYear = year, recordedMonth = month, place = place, companions = companions,
                feeling = feeling, keywords = keywords, deliveryTo = to, handedOver = handedOver,
                recordNo = "MM-${year}-U${suffix}", createdAtMillis = null,
            ),
            likes = likes,
            hoursAgo = hoursAgo,
            letter = letter,
            coverImageName = coverImageName,
        )
    }

    private val entries = listOf(
        entry(1, mizuki, DRINK, "夕立のあとの校庭", UMBRELLA, 7, "通学路", "すっきり", 38, 2,
            "帰り道、校庭の水たまりに空が映っていた。雨が上がると、土の匂いが少し濃くなった。",
            "昇降口で雨を待ってから、いつもの道に出た。", listOf("水たまり", "土の匂い", "夕立")),
        entry(2, haru, DRINK, "真夜中のコンビニ", CRESCENT_STAR, 2, "家の近く", "ぼんやり", 52, 5,
            "店の明かりが、人のいない歩道まで伸びていた。自動扉が閉まると、また夜の音だけになった。",
            "眠れずに上着を羽織り、家の近くを少し歩いた。", listOf("歩道", "明かり", "夜")),
        entry(3, kaori, DRINK, "川沿いの花火大会", FIREWORK, 8, "河川敷", "わくわく", 71, 24,
            "水面で光がほどけたあと、少し遅れて音が届いた。隣で子どもが次の花火を待っていた。",
            "家族で敷物を持って河川敷へ行った。", listOf("水面", "花火", "敷物"), companions = "家族"),
        entry(4, yuto, DRINK, "部活帰りの冷たい一本", ORANGE, 6, "駅前", "爽快", 24, 48,
            "駅前で冷たい瓶を開けた。手のひらの水滴と、ホームから吹いてきた風を覚えている。",
            "練習のあと、部活の仲間と駅まで歩いた。", listOf("水滴", "風", "駅前"), companions = "部活の仲間"),
        entry(5, kotone, SNACK, "日曜の遅い朝", TOAST, 3, "自宅", "のんびり", 45, 3,
            "遅く起きて窓を開けた。パンが焼けるまで、床の明るい四角を見ていた。",
            "新居に慣れはじめたころの日曜だった。", listOf("パン", "窓", "日差し")),
        entry(6, ryo, SNACK, "自転車で追いかけた夕焼け", BICYCLE, 5, "河原", "夢中", 33, 8,
            "河原を曲がるたび、見えなくなった夕焼けがまた現れた。帰るつもりの橋を一つ通り過ぎた。",
            "いつもの自転車で、川に沿って走った。", listOf("夕焼け", "自転車", "橋")),
        entry(7, mizuki, SNACK, "学園祭の準備の夜", BUNTING, 10, "教室", "高揚", 29, 24,
            "色紙の旗を教室の端から端へ渡した。窓が暗くなっても、誰かがはさみを動かしていた。",
            "学園祭の前日、クラスの仲間と残って準備した。", listOf("色紙", "はさみ", "教室"), companions = "クラスの仲間"),
        entry(8, kaori, SNACK, "こたつとテレビの音", TV, 1, "実家", "安心", 60, 72,
            "こたつに足を入れると、向こう側の足に触れた。テレビの話し声のそばで、みかんの皮をむいた。",
            "年明けに実家を訪ね、家族でこたつを囲んだ。", listOf("こたつ", "テレビ", "みかん"), companions = "家族"),
        entry(9, haru, CAN, "言えなかった「ごめん」", SPEECH_BUBBLE_EMPTY, 12, "校門", "後悔", 88, 4,
            "校門で友人に追いついたのに、言おうとした言葉が出なかった。別れたあとも、息の白さだけを覚えていた。",
            "昼の会話を思い返し、帰り道で声をかけようとした。", listOf("白い息", "校門", "言葉"), companions = "友人", year = 2025),
        entry(10, yuto, CAN, "父の味のカレー", POT, 4, "実家", "なつかしい", 47, 12,
            "父は玉ねぎを混ぜる手を止めず、火を弱める頃合いを教えてくれた。台所の窓が少し曇った。",
            "帰省した日に、いつものカレーを父と作った。", listOf("玉ねぎ", "鍋", "湯気"), companions = "父"),
        entry(11, kotone, CAN, "はじめての鍵", KEY, 3, "新居", "どきどき", 41, 48,
            "鍵を回して扉を開けた。家具のない部屋に、足音がいつもより大きく響いた。",
            "引っ越しの荷物が届く前に、家族と部屋へ入った。", listOf("鍵", "足音", "扉"), companions = "家族"),
        entry(12, ryo, CAN, "最後の大会の朝", MEDAL, 9, "体育館", "ふるえ", 56, 120,
            "体育館の床を踏むと、靴の音が高く響いた。仲間が並んで立つのを見て、ようやく息を吐いた。",
            "最後の大会の日、試合前に仲間と練習を始めた。", listOf("靴の音", "体育館", "息"), companions = "部活の仲間"),
        entry(13, kaori, DELIVERY, "まだ見ぬ子へ", SPROUT, 6, "自宅", "願い", 34, 6,
            "窓辺の鉢から小さな芽が出た朝、まだ会ったことのない子に短い手紙を書いた。",
            "鉢に水をやったあと、台所の机で書いた。", listOf("芽", "窓辺", "手紙"),
            to = "まだ見ぬ子", handedOver = false, letter = "今日は、小さな芽が出ました。\nあなたが好きになるものの話を、いつか聞かせてください。\n晴れたら、窓を一緒に開けましょう。"),
        entry(14, mizuki, DELIVERY, "十年後の私へ", CAPSULE, 11, "自室", "期待", 27, 24,
            "机の引き出しに手紙を一枚入れた。帰り道に友人と話していたことを、忘れる前に書いた。",
            "十年後も覚えていたい日を、一つ選んだ。", listOf("引き出し", "手紙", "帰り道"),
            to = "十年後の自分", handedOver = false, letter = "今日は、遠回りをして帰りました。\n何を話したかより、並んで歩いた速さを覚えています。\n今のあなたにも、そんな道がありますか。"),
        entry(15, ryo, DELIVERY, "育ててくれた祖母へ", HEART, 5, "自宅", "感謝", 63, 72,
            "祖母に手紙を手渡した。読み終えた祖母は紙を折り直し、台所の小さな引き出しにしまった。",
            "朝の台所で何度も聞いた声を思い出しながら書いた。", listOf("台所", "手紙", "引き出し"), companions = "祖母",
            to = "祖母", handedOver = true, letter = "朝、行ってらっしゃいと言ってくれた声を覚えています。\n帰るころには、台所に明かりがついていました。\nあの日々のことを、今もよく思い出します。"),
        entry(16, kotone, DELIVERY, "100年後の誰かへ", HOURGLASS, 12, "自宅", "祈り", 49, 144,
            "夜、自宅で湯を沸かしながら、百年先の人に今日のことを書いた。書き終えるころには窓が曇っていた。",
            "慣れた暮らしの音を、いつかの誰かに渡したくなった。", listOf("窓", "湯の音", "手紙"),
            to = "100年後の誰か", handedOver = false, letter = "今日は窓が曇るほど、外が冷えていました。\n湯が沸くあいだ、遠くを通る車の音を聞きました。\nあなたの夜には、どんな音がしますか。"),
    )

    private val recordsById = entries.associate { it.memory.id to it.memory }

    internal fun record(id: String): UserMemory? = recordsById[id]

    internal fun createMine(nowMillis: Long): List<Pair<MarketPost, UserMemory>> = listOf(
        entry(17, currentSeller, SNACK, "帰り道の寄り道", BICYCLE, 11, "商店街", "軽やか", 5, 48,
            "自転車を降りて、商店街を歩いた。店先の明かりが、夕暮れの道に伸びていた。",
            "まっすぐ帰るつもりだったけれど、まだ少し外にいたかった。", listOf("自転車", "夕暮れ", "寄り道"),
            coverImageName = "thumb_my_01"),
        entry(18, currentSeller, DELIVERY, "未来の自分へ", CAPSULE, 12, "自室", "期待", 7, 5,
            "机の灯りだけをつけて、五年後の自分に手紙を書いた。封をして、引き出しの奥に置いた。",
            "なんでもない夜のことを、いつか読み返したくなる気がした。", listOf("手紙", "机", "夜"),
            to = "五年後の自分", handedOver = false,
            letter = "今夜は、窓の外が静かです。机の上で湯気が消えるのを見ながら書いています。今のあなたは、どんな夜を過ごしていますか。",
            coverImageName = "thumb_my_02"),
    ).map { entry ->
        val record = entry.memory
        MarketPost(
            id = record.id, seller = currentSeller,
            memory = record.toMemory().copy(letterBody = entry.letter),
            likeCount = entry.likes, commentCount = 0, postedAtMillis = nowMillis - entry.hoursAgo * HOUR,
            coverImageName = entry.coverImageName,
        ) to record
    }

    fun create(repository: MemoryRepository, nowMillis: Long): List<MarketPost> {
        val official = repository.memories().mapIndexed { index, memory ->
            MarketPost(
                id = memory.id, seller = archive, memory = memory,
                likeCount = 20 + (index * 37 + 64) % 101, commentCount = 0,
                postedAtMillis = nowMillis - ((index * 11) % 30 + 1) * 24 * HOUR,
                coverImageName = "thumb_mm_${memory.recordNo.takeLast(4)}",
            )
        }
        val soldOut = repository.soldOutItems().mapIndexed { index, item ->
            // SOLD OUT は見出しとカテゴリだけを投稿に持たせる。
            val placeholder = Memory(
                id = item.id, category = item.category, motif = ORANGE, title = item.title,
                recordNo = "", recorderProfile = "", place = "", tags = emptyList(), recordedAt = "",
                summary = "", background = "", ingredients = emptyList(), containsNote = "",
                photos = emptyList(), audioCaption = null, dialogue = emptyList(),
            )
            MarketPost(
                id = item.id, seller = archive, memory = placeholder, likeCount = 0, commentCount = 0,
                postedAtMillis = nowMillis - (36 + index * 60) * HOUR, isSoldOut = true,
            )
        }
        val community = entries.map { entry ->
            MarketPost(
                id = entry.memory.id, seller = entry.seller,
                memory = entry.memory.toMemory().copy(
                    recorderProfile = entry.seller.displayName, letterBody = entry.letter,
                ),
                likeCount = entry.likes, commentCount = 0,
                postedAtMillis = nowMillis - entry.hoursAgo * HOUR,
                coverImageName = entry.coverImageName,
            )
        }
        return community + official + soldOut
    }
}
