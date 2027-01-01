const ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

/** 時刻48ビットと乱数80ビットを26文字にしたID。作った時刻の順に並ぶ。 */
export function newUlid(now: Date): string {
  const time = Array.from({ length: 10 }, (_, i) => ALPHABET[Math.floor(now.getTime() / 32 ** (9 - i)) % 32]);
  const random = Array.from(crypto.getRandomValues(new Uint8Array(16)), (byte) => ALPHABET[byte % 32]);
  return [...time, ...random].join("");
}
