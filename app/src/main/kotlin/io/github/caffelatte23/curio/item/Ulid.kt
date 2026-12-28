package io.github.caffelatte23.curio.item

import java.security.SecureRandom
import java.time.Instant
import java.util.Random

private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
private const val TIME_LENGTH = 10
private const val RANDOM_LENGTH = 16
private const val BITS = 5
private const val MASK = 31

/** 時刻48ビットと乱数80ビットを26文字にしたID。作った時刻の順に並ぶ。 */
fun newUlid(now: Instant, random: Random = SecureRandom()): String = buildString(TIME_LENGTH + RANDOM_LENGTH) {
    val millis = now.toEpochMilli()
    for (i in TIME_LENGTH - 1 downTo 0) append(ALPHABET[(millis shr (i * BITS)).toInt() and MASK])
    repeat(RANDOM_LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
}
