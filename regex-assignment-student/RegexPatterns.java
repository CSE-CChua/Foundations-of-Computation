/**
 * CSE 355 -- Regular Expressions in Java
 *
 * THIS IS THE ONLY FILE YOU EDIT AND SUBMIT.
 *
 * Replace each "" with a regular expression written as a Java string literal.
 * Remember: in Java source, a regex backslash must be written twice.
 *     regex  \d{3}      ->  Java  "\\d{3}"
 *     regex  \.         ->  Java  "\\."
 *     regex  \\ (a literal backslash)  ->  Java  "\\\\"
 *
 * See README.md for the full specification of each question, and
 * RegexTasks.java to see exactly how each pattern is used.
 *
 * Test with:   javac *.java && java RegexScore
 * Details for one question:   java RegexScore 7
 *
 * Name: _________Christopher Chua_____________
 */
public final class RegexPatterns {

    private RegexPatterns() { }

    // ===================== PART A (32 points) =====================

    /** Q1 (4 pts) Exactly five digits. */
    public static final String Q1_ZIP_CODE = "\\d{5}";

    /** Q2 (4 pts) Letter or underscore, then any letters/digits/underscores. */
    public static final String Q2_IDENTIFIER = "[A-Za-z_][A-Za-z0-9_]*";

    /** Q3 (4 pts) One of the seven capitalized English day names. */
    public static final String Q3_DAY_NAME = "(Mon|Tues|Wednes|Thurs|Fri|Satur|Sun)day";

    /** Q4 (4 pts) "$", digits, optionally "." and exactly two digits. */
    public static final String Q4_DOLLARS = "\\$\\d+(?:\\.\\d{2})?";

    /** Q5 (4 pts) A file name ending in ".java" with no whitespace or slashes. */
    public static final String Q5_JAVA_FILE = "[^\\s/\\\\]+\\.java";

    /** Q6 (4 pts) YYYY-MM-DD with groups 1=year, 2=month, 3=day. */
    public static final String Q6_ISO_DATE = "(\\d{4})-(\\d{2})-(\\d{2})";

    /** Q7 (4 pts) The whole word "the", any capitalization. */
    public static final String Q7_WORD_THE = "(?i)\\bthe\\b";

    /** Q8 (4 pts) Lines starting with TODO:, group 1 = the rest of the line. */
    public static final String Q8_TODO_LINE = "(?m)^[ \\t]*TODO:[ \\t]*([^\\r\\n]*)";

    // ===================== PART B (93 points) =====================

    /** Q9 (11 pts) 24-hour time HH:MM, 00:00 through 23:59. */
    public static final String Q9_TIME_24 = "(?:[01]\\d|2[0-3]):[0-5]\\d";

    /** Q10 (11 pts) Simplified e-mail address. */
    public static final String Q10_EMAIL = "[A-Za-z0-9._%+-]+@(?:[A-Za-z0-9-]+\\.)+[A-Za-z]{2,}";

    /** Q11 (11 pts) US phone number; groups 1, 2, 3 = area, exchange, line. */
    public static final String Q11_PHONE = "^(?=(?:\\(\\d{3}\\)|\\d{3})[ .-]?\\d{3}[ .-]?\\d{4}$)\\(?(\\d{3})\\)?[ .-]?(\\d{3})[ .-]?(\\d{4})$";

    /** Q12 (12 pts) A word immediately repeated; group 1 = the word. */
    public static final String Q12_DOUBLED_WORD = "(?i)\\b(\\w+)\\b\\s+\\b\\1\\b";

    /** Q13 (12 pts) Log line with named groups date, time, level, msg. */
    public static final String Q13_LOG_LINE = "(?<date>\\d{4}-\\d{2}-\\d{2}) (?<time>\\d{2}:\\d{2}:\\d{2}) \\[(?<level>DEBUG|INFO|WARN|ERROR)\\] (?<msg>.+)";

    /** Q14 (12 pts) MM/DD/YYYY date; groups 1, 2, 3 = month, day, year. */
    public static final String Q14_US_DATE = "(?<![A-Za-z0-9])(0[1-9]|1[0-2])/(0[1-9]|[12]\\d|3[01])/(\\d{4})(?![A-Za-z0-9])";

    /** Q15 (12 pts) Strong password (uses lookaheads). */
    public static final String Q15_STRONG_PASSWORD = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*])[A-Za-z\\d!@#$%^&*]{8,}$";

    /** Q16 (12 pts) One token: named groups num, id, op, or whitespace. */
    public static final String Q16_TOKEN = "(?<num>\\d+(?:\\.\\d+)?)|(?<id>[A-Za-z_][A-Za-z0-9_]*)|(?<op>[-+*/=()])|\\s+";
}
