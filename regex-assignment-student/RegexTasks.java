import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * CSE 355 -- Regular Expressions in Java
 *
 * DO NOT MODIFY THIS FILE. Every method below uses one of the pattern strings
 * you write in RegexPatterns.java. Read each method carefully: it tells you
 * HOW your pattern is used (matches() vs. find() vs. replaceAll(), which
 * groups are read, etc.), and that determines how you must write the pattern.
 *
 * Patterns are compiled inside each method (not once at class load) so that a
 * syntax error in one pattern only costs you that question, not the whole run.
 */
public final class RegexTasks {

    private RegexTasks() { }

    // =====================================================================
    // PART A -- Tutorial questions
    // =====================================================================

    /** Q1. matches(): the WHOLE string must match the pattern. */
    public static boolean isZipCode(String s) {
        return Pattern.matches(RegexPatterns.Q1_ZIP_CODE, s);
    }

    /** Q2. Whole-string match. */
    public static boolean isIdentifier(String s) {
        return Pattern.matches(RegexPatterns.Q2_IDENTIFIER, s);
    }

    /** Q3. Whole-string match. */
    public static boolean isDayName(String s) {
        return Pattern.matches(RegexPatterns.Q3_DAY_NAME, s);
    }

    /** Q4. Whole-string match. */
    public static boolean isDollarAmount(String s) {
        return Pattern.matches(RegexPatterns.Q4_DOLLARS, s);
    }

    /** Q5. Whole-string match. */
    public static boolean isJavaFileName(String s) {
        return Pattern.matches(RegexPatterns.Q5_JAVA_FILE, s);
    }

    /**
     * Q6. Whole-string match, then reads capturing groups 1, 2 and 3.
     * Returns {year, month, day}, or null if the string is not a date.
     */
    public static String[] parseIsoDate(String s) {
        Matcher m = Pattern.compile(RegexPatterns.Q6_ISO_DATE).matcher(s);
        if (!m.matches()) {
            return null;
        }
        return new String[] { m.group(1), m.group(2), m.group(3) };
    }

    /**
     * Q7. find(): searches for the pattern ANYWHERE in the text, repeatedly,
     * and counts the matches.
     */
    public static int countThe(String text) {
        Matcher m = Pattern.compile(RegexPatterns.Q7_WORD_THE).matcher(text);
        int count = 0;
        while (m.find()) {
            count++;
        }
        return count;
    }

    /**
     * Q8. find() over multi-line text; collects capturing group 1 of every
     * match, in order.
     */
    public static List<String> todoItems(String text) {
        Matcher m = Pattern.compile(RegexPatterns.Q8_TODO_LINE).matcher(text);
        List<String> items = new ArrayList<>();
        while (m.find()) {
            items.add(m.group(1));
        }
        return items;
    }

    // =====================================================================
    // PART B -- Applying what you learned
    // =====================================================================

    /** Q9. Whole-string match. */
    public static boolean isTime24(String s) {
        return Pattern.matches(RegexPatterns.Q9_TIME_24, s);
    }

    /** Q10. Whole-string match. */
    public static boolean isEmail(String s) {
        return Pattern.matches(RegexPatterns.Q10_EMAIL, s);
    }

    /**
     * Q11. Whole-string match, then builds "AAA-EEE-NNNN" from capturing
     * groups 1 (area code), 2 (exchange) and 3 (line number).
     * Returns null if the string is not a phone number.
     */
    public static String normalizePhone(String s) {
        Matcher m = Pattern.compile(RegexPatterns.Q11_PHONE).matcher(s);
        if (!m.matches()) {
            return null;
        }
        return m.group(1) + "-" + m.group(2) + "-" + m.group(3);
    }

    /**
     * Q12. find(); collects capturing group 1 (the word that was doubled)
     * from every match, in order.
     */
    public static List<String> doubledWords(String text) {
        Matcher m = Pattern.compile(RegexPatterns.Q12_DOUBLED_WORD).matcher(text);
        List<String> words = new ArrayList<>();
        while (m.find()) {
            words.add(m.group(1));
        }
        return words;
    }

    /**
     * Q13. Whole-string match, then reads the NAMED groups "date", "time",
     * "level" and "msg". Returns {date, time, level, msg}, or null.
     */
    public static String[] parseLogLine(String line) {
        Matcher m = Pattern.compile(RegexPatterns.Q13_LOG_LINE).matcher(line);
        if (!m.matches()) {
            return null;
        }
        return new String[] {
            m.group("date"), m.group("time"), m.group("level"), m.group("msg")
        };
    }

    /**
     * Q14. replaceAll(): every match is replaced by "$3-$1-$2", i.e.
     * group 3, a dash, group 1, a dash, group 2.
     */
    public static String usDatesToIso(String text) {
        return text.replaceAll(RegexPatterns.Q14_US_DATE, "$3-$1-$2");
    }

    /** Q15. Whole-string match. */
    public static boolean isStrongPassword(String s) {
        return Pattern.matches(RegexPatterns.Q15_STRONG_PASSWORD, s);
    }

    /**
     * Q16. A tiny lexer. Repeatedly calls find(); each match must begin
     * exactly where the previous one ended (no skipped characters), and the
     * matches must cover the entire input. For each match:
     *   - if named group "num" matched -> token "NUM:<text>"
     *   - else if named group "id" matched -> token "ID:<text>"
     *   - else if named group "op" matched -> token "OP:<text>"
     *   - otherwise (whitespace) -> no token
     * Returns the token list, or null if some character cannot be tokenized.
     */
    public static List<String> tokenize(String expr) {
        Matcher m = Pattern.compile(RegexPatterns.Q16_TOKEN).matcher(expr);
        List<String> tokens = new ArrayList<>();
        int pos = 0;
        while (pos < expr.length() && m.find()) {
            if (m.start() != pos || m.end() == pos) {
                return null; // skipped a character, or matched nothing
            }
            if (m.group("num") != null) {
                tokens.add("NUM:" + m.group("num"));
            } else if (m.group("id") != null) {
                tokens.add("ID:" + m.group("id"));
            } else if (m.group("op") != null) {
                tokens.add("OP:" + m.group("op"));
            }
            pos = m.end();
        }
        return pos == expr.length() ? tokens : null;
    }
}
