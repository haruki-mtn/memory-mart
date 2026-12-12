package jp.ac.memorymart.data.sample

import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.domain.model.MarketPost

internal object SampleComments {
    private data class DemoComment(val authorId: String, val minutesAgo: Long, val text: String)

    private val demoComments = mapOf(
        SamplePosts.MY_DETOUR_ID to listOf(
            DemoComment("kotone", 960, "夕暮れの商店街を、ゆっくり歩きたくなりました。"),
            DemoComment("ryo", 130, "自転車を押して歩く帰り道、私にも覚えがあります。"),
        ),
        SamplePosts.MY_LETTER_ID to listOf(
            DemoComment("kaori", 50, "湯気が消えるまでの静かな時間が、目に浮かびました。"),
            DemoComment("mizuki", 10, "私も今夜のことを、少しだけ書き留めておきます。"),
        ),
    )

    fun createForMine(posts: List<MarketPost>, nowMillis: Long): Map<String, List<Comment>> =
        posts.associate { post ->
            post.id to demoComments.getValue(post.id).mapIndexed { index, seed ->
                Comment(
                    id = "sample-${post.id}-$index",
                    postId = post.id,
                    author = SamplePosts.communitySellers.first { it.id == seed.authorId },
                    text = seed.text,
                    postedAtMillis = nowMillis - seed.minutesAgo * 60_000L,
                )
            }
        }

    private val texts = mapOf(
        "market-00001" to listOf(
            "雨上がりの土の匂いを思い出しました。",
            "水たまりの空、帰り道につい見てしまいます。",
        ),
        "market-00002" to listOf(
            "夜道で店の明かりにほっとしたことがあります。",
            "扉が閉まったあとの静けさが浮かびました。",
        ),
        "market-00003" to listOf(
            "音を待つあの短い時間、懐かしいです。",
            "水面に映る花火もきれいだったでしょうね。",
            "敷物を広げて、空が暗くなるのを待った夏を思い出しました。",
        ),
        "market-00005" to listOf(
            "床の日差しを見ながら、ゆっくり朝ごはんを作りたくなりました。",
        ),
        "market-00008" to listOf(
            "みかんの皮をむくときの香りまで浮かびました。",
            "テレビを見ていなくても、つけていた部屋を思い出します。",
            "こたつの向こうに誰かの足があると、なんだか安心します。",
        ),
        "market-00009" to listOf(
            "冬の帰り道の空気を思い出しました。",
            "言葉より先に覚えている景色、私にもあります。",
            "白い息のところで、少し立ち止まって読みました。",
            "あの日の空気を残してくれて、ありがとう。",
        ),
        "market-00012" to listOf(
            "体育館に入ったときの靴の音が、耳に戻ってきました。",
            "仲間の顔を見て、息がほどける感じを覚えています。",
        ),
        "market-00015" to listOf(
            "手紙を折り直す手元が目に浮かびました。",
            "台所の明かりが見えると、帰ってきた気がします。",
            "小さな引き出しを開ける音まで想像しました。",
        ),
        SampleMemories.ID_LUNCH to listOf(
            "昼休みの教室のざわめきを思い出しました。",
            "あの短い休み時間が、毎日の楽しみでした。",
            "机の並んだ教室の景色が、ふっと浮かびました。",
            "何気ない昼のことを残してくれて、ありがとう。",
        ),
        SampleMemories.ID_CHILD to listOf(
            "手紙を開く日のことを想像しながら読みました。",
            "まだ会っていない人に向けた言葉が、あたたかいです。",
            "私も、今日の小さなことを手紙に書きたくなりました。",
            "ゆっくり読み返したくなる手紙でした。",
        ),
        SampleMemories.ID_WAY_HOME to listOf(
            "帰り道は、話しながら歩くと短く感じました。",
            "いつもの道を遠回りした放課後を思い出します。",
            "何を話したか忘れても、歩いた道は覚えています。",
            "久しぶりに、あの道を歩きたくなりました。",
        ),
        SampleMemories.ID_WATCH to listOf(
            "腕時計の音に耳を近づけたことがあります。",
            "毎日使うものに、こんなふうに時間が残るんですね。",
            "使い込んだ時計をそっと手に取るところを想像しました。",
        ),
        SampleMemories.ID_FIRST_SNOW to listOf(
            "雪の朝だけ、窓を開ける前から静かな気がします。",
            "起きてすぐに外を確かめた朝を思い出しました。",
            "今年の初雪も、窓辺で待ちたくなりました。",
        ),
        SampleMemories.ID_RECIPE to listOf(
            "台所で教わった手つきを思い出しました。",
            "家でよく作った料理を、久しぶりに作りたくなりました。",
            "あのころの食卓の匂いが懐かしいです。",
        ),
        SampleMemories.ID_SUMMER_SEA to listOf(
            "波の音を聞きながら、砂の上を歩いた夏を思い出しました。",
            "海から帰ったあとも、耳に波の音が残る気がします。",
            "読み終えると、夏の海を見に行きたくなりました。",
        ),
        SampleMemories.ID_TO_SELF to listOf(
            "今の自分に、昔の自分から手紙が来たらうれしいです。",
            "十年前の小さな出来事を思い返しながら読みました。",
            "今日のことを一つ書き残しておこうと思います。",
        ),
        SampleMemories.ID_LIVING_ROOM to listOf(
            "夜のリビングの明かりを思い出しました。",
            "家の中の何気ない夜の時間が、今は懐かしいです。",
        ),
        SampleMemories.ID_UNSENT to listOf(
            "手紙を書く時間にも、記憶が残るんですね。",
            "読み終えて、自分の引き出しの手紙を思い出しました。",
        ),
    )

    fun create(posts: List<MarketPost>, nowMillis: Long): Map<String, List<Comment>> {
        val authors = SamplePosts.communitySellers
        return posts.filter { !it.isSoldOut }.mapIndexedNotNull { postIndex, post ->
            val bodies = texts[post.id] ?: return@mapIndexedNotNull null
            val otherAuthors = authors.filterNot { it.id == post.seller.id }
            val spacing = (nowMillis - post.postedAtMillis) / (bodies.size + 1)
            post.id to bodies.mapIndexed { index, body ->
                Comment(
                    id = "sample-${post.id}-$index",
                    postId = post.id,
                    author = otherAuthors[(postIndex + index) % otherAuthors.size],
                    text = body,
                    postedAtMillis = post.postedAtMillis + spacing * (index + 1),
                )
            }
        }.toMap()
    }
}
