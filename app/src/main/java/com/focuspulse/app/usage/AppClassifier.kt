package com.focuspulse.app.usage

enum class Category(val label: String) {
    STUDY("Study"),
    WORK("Work"),
    SOCIAL("Social"),
    REELS("Reels/Short"),
    GAME("Game"),
    OTHER("Other")
}

object AppClassifier {
    private val study = setOf(
        "com.google.android.apps.docs", "com.microsoft.office.word",
        "com.microsoft.office.excel", "com.duolingo", "org.khanacademy.android",
        "com.google.android.apps.classroom", "com.coursera.android"
    )
    private val work = setOf(
        "com.slack", "com.microsoft.teams", "com.google.android.gm",
        "com.whatsapp.w4b", "com.notion.id", "com.trello", "com.google.android.calendar"
    )
    private val social = setOf(
        "com.instagram.android", "com.facebook.katana", "com.twitter.android",
        "com.snapchat.android", "com.linkedin.android", "org.telegram.messenger",
        "com.whatsapp", "com.discord"
    )
    private val reels = setOf(
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill",
        "com.google.android.youtube", "com.instagram.android"
    )
    private val games = setOf(
        "com.mojang.minecraftpe", "com.supercell.clashofclans",
        "com.riotgames.league.wildrift", "com.gameloft.android.ANMP.GloftA9HM"
    )

    fun classify(pkg: String): Category = when {
        study.any { pkg.startsWith(it) } -> Category.STUDY
        work.any { pkg.startsWith(it) } -> Category.WORK
        reels.any { pkg.startsWith(it) } -> Category.REELS
        social.any { pkg.startsWith(it) } -> Category.SOCIAL
        games.any { pkg.startsWith(it) } -> Category.GAME
        else -> Category.OTHER
    }
}
