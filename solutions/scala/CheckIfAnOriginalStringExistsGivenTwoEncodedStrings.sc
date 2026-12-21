/**
 * Problem 2060. Check if an Original String Exists Given Two Encoded Strings
 *
 * An original string, consisting of lowercase English letters, can be encoded by the following steps:
 * Arbitrarily split it into a sequence of some number of non-empty substrings.
 * Arbitrarily choose some elements (possibly none) of the sequence, and replace each with its length (as a numeric
 * string).
 * Concatenate the sequence as the encoded string.
 * For example, one way to encode an original string "abcdefghijklmnop" might be:
 * Split it as a sequence: ["ab", "cdefghijklmn", "o", "p"].
 * Choose the second and third elements to be replaced by their lengths, respectively. The sequence becomes
 * ["ab", "12", "1", "p"].
 * Concatenate the elements of the sequence to get the encoded string: "ab121p".
 * Given two encoded strings s1 and s2, consisting of lowercase English letters and digits 1-9 (inclusive), return
 * true if there exists an original string that could be encoded as both s1 and s2. Otherwise, return false.
 * Note: The test cases are generated such that the number of consecutive digits in s1 and s2 does not exceed 3.
 *
 *
 * Example 1:
 * Input: s1 = "internationalization", s2 = "i18n"
 * Output: true
 * Explanation: It is possible that "internationalization" was the original string.
 * - "internationalization"
 * -> Split:       ["internationalization"]
 * -> Do not replace any element
 * -> Concatenate:  "internationalization", which is s1.
 * - "internationalization"
 * -> Split:       ["i", "nternationalizatio", "n"]
 * -> Replace:     ["i", "18",                 "n"]
 * -> Concatenate:  "i18n", which is s2
 *
 * Example 2:
 * Input: s1 = "l123e", s2 = "44"
 * Output: true
 * Explanation: It is possible that "leetcode" was the original string.
 * - "leetcode"
 * -> Split:      ["l", "e", "et", "cod", "e"]
 * -> Replace:    ["l", "1", "2",  "3",   "e"]
 * -> Concatenate: "l123e", which is s1.
 * - "leetcode"
 * -> Split:      ["leet", "code"]
 * -> Replace:    ["4",    "4"]
 * -> Concatenate: "44", which is s2.
 *
 * Example 3:
 * Input: s1 = "a5b", s2 = "c5b"
 * Output: false
 * Explanation: It is impossible.
 * - The original string encoded as s1 must start with the letter 'a'.
 * - The original string encoded as s2 must start with the letter 'c'.
 *
 *
 * Constraints:
 * - 1 <= s1.length, s2.length <= 40
 * - s1 and s2 consist of digits 1-9 (inclusive), and lowercase English letters only.
 * - The number of consecutive digits in s1 and s2 does not exceed 3.
 */
object Solution {
  def possiblyEquals(s1: String, s2: String): Boolean = {
    val (n, m) = (s1.length, s2.length)
    val memo = collection.mutable.HashMap.empty[Long, Boolean]

    // Every number that can be read starting at i (1 to 3 digits), with the index after it
    def runs(s: String, i: Int) = {
      (i until (i + 3 min s.length)).iterator
        .takeWhile(k => s(k).isDigit)
        .map(k => (s.substring(i, k + 1).toInt, k + 1))
    }

    // d = wildcard length owed by s1 minus wildcard length owed by s2
    def go(i: Int, j: Int, d: Int): Boolean = {
      val key = ((i * 41L + j) << 11) + d + 1000
      memo.getOrElse(key, {
        val r =
          if (i < n && s1(i).isDigit) {
            runs(s1, i).exists { case (v, k) => go(k, j, d + v) }
          } else if (j < m && s2(j).isDigit) {
            runs(s2, j).exists { case (v, k) => go(i, k, d - v) }
          } else if (d > 0) {
            j < m && go(i, j + 1, d - 1)   // s1's wildcard absorbs a letter of s2
          } else if (d < 0) {
            i < n && go(i + 1, j, d + 1)   // s2's wildcard absorbs a letter of s1
          } else if (i == n || j == m) {
            i == n && j == m
          } else {
            s1(i) == s2(j) && go(i + 1, j + 1, 0)
          }
        memo(key) = r
        r
      })
    }
    go(0, 0, 0)
  }
}
