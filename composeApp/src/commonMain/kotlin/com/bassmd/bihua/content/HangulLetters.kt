package com.bassmd.bihua.content

/**
 * The Korean names of the forty Hangul letters. A letter card shows the sound
 * it makes, but a learner asking "what is this letter called?" needs the name:
 * ㅇ is 이응, not the empty sound it makes at the start of a syllable.
 */
object HangulLetters {

    private val names = mapOf(
        'ㄱ' to "기역",
        'ㄲ' to "쌍기역",
        'ㄴ' to "니은",
        'ㄷ' to "디귿",
        'ㄸ' to "쌍디귿",
        'ㄹ' to "리을",
        'ㅁ' to "미음",
        'ㅂ' to "비읍",
        'ㅃ' to "쌍비읍",
        'ㅅ' to "시옷",
        'ㅆ' to "쌍시옷",
        'ㅇ' to "이응",
        'ㅈ' to "지읒",
        'ㅉ' to "쌍지읒",
        'ㅊ' to "치읓",
        'ㅋ' to "키읔",
        'ㅌ' to "티읕",
        'ㅍ' to "피읖",
        'ㅎ' to "히읗",
        'ㅏ' to "아",
        'ㅐ' to "애",
        'ㅑ' to "야",
        'ㅒ' to "얘",
        'ㅓ' to "어",
        'ㅔ' to "에",
        'ㅕ' to "여",
        'ㅖ' to "예",
        'ㅗ' to "오",
        'ㅘ' to "와",
        'ㅙ' to "왜",
        'ㅚ' to "외",
        'ㅛ' to "요",
        'ㅜ' to "우",
        'ㅝ' to "워",
        'ㅞ' to "웨",
        'ㅟ' to "위",
        'ㅠ' to "유",
        'ㅡ' to "으",
        'ㅢ' to "의",
        'ㅣ' to "이",
    )

    fun name(character: String): String? =
        if (character.length == 1) names[character[0]] else null
}
