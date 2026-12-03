import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * CSE 355 -- Regular Expressions in Java
 * Scoring program. DO NOT MODIFY.
 *
 * Usage:
 *   java RegexScore        run every question, show the first failure of each
 *   java RegexScore 7      run only Q7 and show every test case
 *   java RegexScore -v     run every question and show every test case
 *
 * Partial credit: each question's points are split evenly across its test
 * cases. "Reject" tests (the pattern should NOT match / find nothing / change
 * nothing) earn credit only once ALL of the question's "accept" tests pass,
 * so an empty or never-matching pattern earns nothing. A test that throws an
 * exception or runs longer than 2 seconds (catastrophic backtracking) fails.
 */
public class RegexScore {

    private static final long TIMEOUT_MS = 2000;
    private static ExecutorService exec = newExecutor();

    // ------------------------------------------------------------------
    // Test-case plumbing
    // ------------------------------------------------------------------

    private static final class TestCase {
        final String input;
        final Object expected;
        final Callable<Object> actual;
        /** A "reject" test: expects false / null / 0 / nothing found / no change. */
        final boolean reject;

        TestCase(String input, Object expected, Callable<Object> actual) {
            this.input = input;
            this.expected = expected;
            this.actual = actual;
            this.reject = expected == null
                || Boolean.FALSE.equals(expected)
                || Integer.valueOf(0).equals(expected)
                || (expected instanceof List && ((List<?>) expected).isEmpty())
                || expected.equals(input);
        }
    }

    private static final class Question {
        final int number;
        final String title;
        final double points;
        final List<TestCase> cases = new ArrayList<>();

        Question(int number, String title, double points) {
            this.number = number;
            this.title = title;
            this.points = points;
        }

        Question add(String input, Object expected, Callable<Object> actual) {
            cases.add(new TestCase(input, expected, actual));
            return this;
        }
    }

    private static List<String> list(String... items) {
        return Arrays.asList(items);
    }

    private static String[] arr(String... items) {
        return items;
    }

    // ------------------------------------------------------------------
    // The tests
    // ------------------------------------------------------------------

    private static List<Question> buildQuestions() {
        List<Question> qs = new ArrayList<>();

        // ============================ PART A ============================

        Question q1 = new Question(1, "ZIP code", 4);
        for (String s : new String[] { "43210", "00501", "99999" }) {
            q1.add(s, true, () -> RegexTasks.isZipCode(s));
        }
        for (String s : new String[] { "4321", "432100", "4321a", "", " 43210", "43 210" }) {
            q1.add(s, false, () -> RegexTasks.isZipCode(s));
        }
        qs.add(q1);

        Question q2 = new Question(2, "Identifier", 4);
        for (String s : new String[] { "x", "_count", "total2", "camelCase_Var9", "__" }) {
            q2.add(s, true, () -> RegexTasks.isIdentifier(s));
        }
        for (String s : new String[] { "2fast", "has-dash", "has space", "", "dollar$" }) {
            q2.add(s, false, () -> RegexTasks.isIdentifier(s));
        }
        qs.add(q2);

        Question q3 = new Question(3, "Day name", 4);
        for (String s : new String[] { "Monday", "Tuesday", "Wednesday", "Thursday",
                                       "Friday", "Saturday", "Sunday" }) {
            q3.add(s, true, () -> RegexTasks.isDayName(s));
        }
        for (String s : new String[] { "monday", "Mon", "Funday", "Mondays", "day",
                                       "Mon day", "Wednesday Thursday" }) {
            q3.add(s, false, () -> RegexTasks.isDayName(s));
        }
        qs.add(q3);

        Question q4 = new Question(4, "Dollar amount", 4);
        for (String s : new String[] { "$5", "$12.99", "$0.50", "$1000" }) {
            q4.add(s, true, () -> RegexTasks.isDollarAmount(s));
        }
        for (String s : new String[] { "12.99", "$12.9", "$12.999", "$12x99",
                                       "$.99", "$", "$1,000", "$$5" }) {
            q4.add(s, false, () -> RegexTasks.isDollarAmount(s));
        }
        qs.add(q4);

        Question q5 = new Question(5, "Java file name", 4);
        for (String s : new String[] { "Main.java", "RegexScore.java", "my-file_2.java",
                                       "Main.test.java" }) {
            q5.add(s, true, () -> RegexTasks.isJavaFileName(s));
        }
        for (String s : new String[] { ".java", "Main.jav", "Mainxjava", "src/Main.java",
                                       "src\\Main.java", "My Main.java", "Main.java.bak",
                                       "Main.java\t" }) {
            q5.add(s, false, () -> RegexTasks.isJavaFileName(s));
        }
        qs.add(q5);

        Question q6 = new Question(6, "ISO date groups", 4);
        q6.add("2026-11-18", arr("2026", "11", "18"), () -> RegexTasks.parseIsoDate("2026-11-18"));
        q6.add("1999-01-31", arr("1999", "01", "31"), () -> RegexTasks.parseIsoDate("1999-01-31"));
        q6.add("0001-99-00", arr("0001", "99", "00"), () -> RegexTasks.parseIsoDate("0001-99-00"));
        for (String s : new String[] { "2026-1-18", "26-11-18", "2026/11/18",
                                       "x2026-11-18", "2026-11-18 " }) {
            q6.add(s, null, () -> RegexTasks.parseIsoDate(s));
        }
        qs.add(q6);

        Question q7 = new Question(7, "Counting \"the\"", 4);
        String[][] q7cases = {
            { "The theme of the play is theater. THE end.", "3" },
            { "Then there were others.", "0" },
            { "the", "1" },
            { "bathe the cat; the-end", "2" },
            { "", "0" },
            { "tHe other, ThE; (the)", "3" },
        };
        for (String[] c : q7cases) {
            q7.add(c[0], Integer.parseInt(c[1]), () -> RegexTasks.countThe(c[0]));
        }
        qs.add(q7);

        Question q8 = new Question(8, "TODO lines", 4);
        String todo1 = "TODO: write tests\n"
                     + "int x = 0; // TODO: not this one\n"
                     + "    TODO: fix the off-by-one bug\n"
                     + "\tTODO:handle tabs\n"
                     + "todo: lowercase does not count\n"
                     + "TODO:\n"
                     + "next line is not part of the empty TODO";
        q8.add(todo1, list("write tests", "fix the off-by-one bug", "handle tabs", ""),
               () -> RegexTasks.todoItems(todo1));
        String todo2 = "nothing to do here";
        q8.add(todo2, list(), () -> RegexTasks.todoItems(todo2));
        String todo3 = "x++;\nTODO: only on line two";
        q8.add(todo3, list("only on line two"), () -> RegexTasks.todoItems(todo3));
        String todo4 = "TODO: first\nTODO: second";
        q8.add(todo4, list("first", "second"), () -> RegexTasks.todoItems(todo4));
        qs.add(q8);

        // ============================ PART B ============================

        Question q9 = new Question(9, "24-hour time", 11);
        for (String s : new String[] { "00:00", "23:59", "09:30", "19:05", "20:00" }) {
            q9.add(s, true, () -> RegexTasks.isTime24(s));
        }
        for (String s : new String[] { "24:00", "29:00", "9:30", "12:60", "19:5",
                                       "12:345", "1a:00", "12-30", "" }) {
            q9.add(s, false, () -> RegexTasks.isTime24(s));
        }
        qs.add(q9);

        Question q10 = new Question(10, "E-mail address", 11);
        for (String s : new String[] { "jdoe@osu.edu", "first.last+tag@mail.cs.example.org",
                                       "a@b.co", "x_y%z-1@my-host.io" }) {
            q10.add(s, true, () -> RegexTasks.isEmail(s));
        }
        for (String s : new String[] { "jdoe@osu", "jdoe.osu.edu", "jdoe@@osu.edu", "jdoe@osu.e",
                                       "j doe@osu.edu", "jdoe@osu..edu", "jdoe@osu.edu1",
                                       "@osu.edu", "jdoe@.edu", "jdoe@osu.edu." }) {
            q10.add(s, false, () -> RegexTasks.isEmail(s));
        }
        qs.add(q10);

        Question q11 = new Question(11, "Phone normalization", 11);
        for (String s : new String[] { "(614) 555-1234", "614-555-1234", "614.555.1234",
                                       "6145551234", "614 555 1234", "(614)555-1234" }) {
            q11.add(s, "614-555-1234", () -> RegexTasks.normalizePhone(s));
        }
        for (String s : new String[] { "614-555-123", "614-5555-1234", "phone: 614-555-1234",
                                       "614_555_1234", "614--555-1234", "61455512345" }) {
            q11.add(s, null, () -> RegexTasks.normalizePhone(s));
        }
        qs.add(q11);

        Question q12 = new Question(12, "Doubled words", 12);
        String dw1 = "This is is a test of the the regex. Paris in the\nthe spring.";
        q12.add(dw1, list("is", "the", "the"), () -> RegexTasks.doubledWords(dw1));
        String dw2 = "The the cat sat.";
        q12.add(dw2, list("The"), () -> RegexTasks.doubledWords(dw2));
        String dw3 = "this is fine";
        q12.add(dw3, list(), () -> RegexTasks.doubledWords(dw3));
        String dw4 = "it is isn't it";
        q12.add(dw4, list(), () -> RegexTasks.doubledWords(dw4));
        String dw5 = "go go-kart";
        q12.add(dw5, list("go"), () -> RegexTasks.doubledWords(dw5));
        String dw6 = "no no, NO no";
        q12.add(dw6, list("no", "NO"), () -> RegexTasks.doubledWords(dw6));
        String dw7 = "a ab abc";
        q12.add(dw7, list(), () -> RegexTasks.doubledWords(dw7));
        qs.add(q12);

        Question q13 = new Question(13, "Log line (named groups)", 12);
        String l1 = "2026-11-18 14:03:22 [ERROR] Disk full on /dev/sda1";
        q13.add(l1, arr("2026-11-18", "14:03:22", "ERROR", "Disk full on /dev/sda1"),
                () -> RegexTasks.parseLogLine(l1));
        String l2 = "2026-01-02 00:00:00 [INFO] Started";
        q13.add(l2, arr("2026-01-02", "00:00:00", "INFO", "Started"),
                () -> RegexTasks.parseLogLine(l2));
        String l3 = "2026-07-04 23:59:59 [WARN] [cache] 90% used";
        q13.add(l3, arr("2026-07-04", "23:59:59", "WARN", "[cache] 90% used"),
                () -> RegexTasks.parseLogLine(l3));
        String l4 = "2026-07-04 08:15:00 [DEBUG] x=1";
        q13.add(l4, arr("2026-07-04", "08:15:00", "DEBUG", "x=1"),
                () -> RegexTasks.parseLogLine(l4));
        for (String s : new String[] { "2026-11-18 14:03:22 [FATAL] boom",
                                       "2026-11-18 14:03 [INFO] short time",
                                       "[INFO] no timestamp",
                                       "2026-11-18 14:03:22 [WARN] ",
                                       "2026-11-18 14:03:22 WARN missing brackets",
                                       "2026-11-18 14:03:22 [info] lowercase" }) {
            q13.add(s, null, () -> RegexTasks.parseLogLine(s));
        }
        qs.add(q13);

        Question q14 = new Question(14, "US dates to ISO", 12);
        String[][] q14cases = {
            { "Due 11/18/2026, moved to 12/01/2026.", "Due 2026-11-18, moved to 2026-12-01." },
            { "13/01/2026 stays", "13/01/2026 stays" },
            { "1/5/2026 stays", "1/5/2026 stays" },
            { "111/18/2026 stays", "111/18/2026 stays" },
            { "11/18/20261 stays", "11/18/20261 stays" },
            { "00/10/2026 and 02/32/2026 stay", "00/10/2026 and 02/32/2026 stay" },
            { "12/31/1999-01/01/2000", "1999-12-31-2000-01-01" },
            { "on 02/29/2028 and 10/10/2010", "on 2028-02-29 and 2010-10-10" },
            { "09/30/2026", "2026-09-30" },
        };
        for (String[] c : q14cases) {
            q14.add(c[0], c[1], () -> RegexTasks.usDatesToIso(c[0]));
        }
        qs.add(q14);

        Question q15 = new Question(15, "Strong password", 12);
        for (String s : new String[] { "Passw0rd!", "Aa1!Aa1!", "zZ9^lonGerPass", "!1aB&&&&" }) {
            q15.add(s, true, () -> RegexTasks.isStrongPassword(s));
        }
        for (String s : new String[] { "password1!", "PASSWORD1!", "Password!", "Password1",
                                       "Pa1!", "Pass word1!", "Aa1!Aa1", "Passw0rd!\n" }) {
            q15.add(s, false, () -> RegexTasks.isStrongPassword(s));
        }
        qs.add(q15);

        Question q16 = new Question(16, "Tokenizer", 12);
        q16.add("x = 3.14 * (y + 42)",
                list("ID:x", "OP:=", "NUM:3.14", "OP:*", "OP:(", "ID:y", "OP:+", "NUM:42", "OP:)"),
                () -> RegexTasks.tokenize("x = 3.14 * (y + 42)"));
        q16.add("foo_bar2", list("ID:foo_bar2"), () -> RegexTasks.tokenize("foo_bar2"));
        q16.add("a-b/c", list("ID:a", "OP:-", "ID:b", "OP:/", "ID:c"),
                () -> RegexTasks.tokenize("a-b/c"));
        q16.add("  10\t-  -5 ", list("NUM:10", "OP:-", "OP:-", "NUM:5"),
                () -> RegexTasks.tokenize("  10\t-  -5 "));
        q16.add("_tmp=0.5", list("ID:_tmp", "OP:=", "NUM:0.5"),
                () -> RegexTasks.tokenize("_tmp=0.5"));
        q16.add("", list(), () -> RegexTasks.tokenize(""));
        for (String s : new String[] { "a $ b", "3.x", "x = 1.", "y % 2", ".5" }) {
            q16.add(s, null, () -> RegexTasks.tokenize(s));
        }
        qs.add(q16);

        return qs;
    }

    // ------------------------------------------------------------------
    // Runner
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        int only = -1;
        boolean verbose = false;
        for (String a : args) {
            if (a.equals("-v")) {
                verbose = true;
            } else {
                try {
                    only = Integer.parseInt(a);
                    verbose = true;
                } catch (NumberFormatException e) {
                    System.out.println("Usage: java RegexScore [-v] [questionNumber]");
                    return;
                }
            }
        }

        List<Question> questions = buildQuestions();
        double total = 0, possible = 0, partA = 0, partB = 0;

        System.out.println("CSE 355 -- Regular Expressions in Java");
        System.out.println("=======================================");
        for (Question q : questions) {
            if (only != -1 && q.number != only) {
                continue;
            }
            if (q.number == 1 && only == -1) {
                System.out.println("\n--- Part A ---");
            } else if (q.number == 9 && only == -1) {
                System.out.println("\n--- Part B ---");
            }

            int passed = 0;
            boolean allAcceptPass = true;
            boolean[] ok = new boolean[q.cases.size()];
            String[] got = new String[q.cases.size()];
            for (int i = 0; i < q.cases.size(); i++) {
                String[] outcome = run(q.cases.get(i));
                ok[i] = outcome[0] != null;
                got[i] = outcome[1];
                if (!q.cases.get(i).reject && !ok[i]) {
                    allAcceptPass = false;
                }
            }
            List<String> report = new ArrayList<>();
            boolean shownFailure = false;
            for (int i = 0; i < q.cases.size(); i++) {
                TestCase tc = q.cases.get(i);
                boolean credited = ok[i] && (!tc.reject || allAcceptPass);
                if (credited) {
                    passed++;
                }
                String tag = credited ? "PASS"
                           : ok[i] ? "HELD" : "FAIL";
                if (verbose || (!ok[i] && !shownFailure)) {
                    report.add("    " + tag + "  input:    " + show(tc.input));
                    if (!ok[i] || verbose) {
                        report.add("          expected: " + show(tc.expected));
                        report.add("          got:      " + (ok[i] ? show(tc.expected) : got[i]));
                    }
                    shownFailure |= !ok[i];
                }
            }
            if (!allAcceptPass && verbose) {
                report.add("    (HELD = correct reject test, credited once every accept test passes)");
            }
            double earned = q.points * passed / q.cases.size();
            total += earned;
            possible += q.points;
            if (q.number <= 8) {
                partA += earned;
            } else {
                partB += earned;
            }
            System.out.printf("Q%-2d %-26s %2d/%-2d tests  %5.2f / %4.1f%n",
                              q.number, q.title, passed, q.cases.size(), earned, q.points);
            for (String line : report) {
                System.out.println(line);
            }
        }

        System.out.println("=======================================");
        if (only == -1) {
            System.out.printf("Part A: %6.2f / 32%n", partA);
            System.out.printf("Part B: %6.2f / 93%n", partB);
        }
        System.out.printf("TOTAL:  %6.2f / %.0f%n", total, possible);
        exec.shutdownNow();
    }

    /**
     * Runs a test with a timeout. Returns {"ok", null} on pass,
     * {null, description-of-actual} on failure.
     */
    private static String[] run(TestCase tc) {
        Future<Object> f = exec.submit(tc.actual);
        try {
            Object got = f.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (Objects.deepEquals(normalize(tc.expected), normalize(got))) {
                return new String[] { "ok", null };
            }
            return new String[] { null, show(got) };
        } catch (TimeoutException e) {
            f.cancel(true);
            exec.shutdownNow();     // abandon the stuck (daemon) thread
            exec = newExecutor();
            return new String[] { null, "TIMEOUT (> " + TIMEOUT_MS + " ms) -- catastrophic backtracking?" };
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            String msg = cause.getMessage() == null ? "" : cause.getMessage().split("\n")[0];
            return new String[] { null, "EXCEPTION " + cause.getClass().getSimpleName() + ": " + msg };
        } catch (Error e) {
            return new String[] { null, "ERROR " + e.getClass().getSimpleName() };
        }
    }

    /** Lists are compared as arrays so List vs. array never matters. */
    private static Object normalize(Object o) {
        if (o instanceof List) {
            return ((List<?>) o).toArray();
        }
        return o;
    }

    private static String show(Object o) {
        if (o == null) {
            return "null";
        }
        if (o instanceof String) {
            String s = (String) o;
            return "\"" + s.replace("\\", "\\\\").replace("\n", "\\n")
                           .replace("\t", "\\t").replace("\"", "\\\"") + "\"";
        }
        if (o instanceof Object[]) {
            List<String> parts = new ArrayList<>();
            for (Object x : (Object[]) o) {
                parts.add(show(x));
            }
            return "[" + String.join(", ", parts) + "]";
        }
        if (o instanceof List) {
            return show(((List<?>) o).toArray());
        }
        return String.valueOf(o);
    }

    private static ExecutorService newExecutor() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
    }
}
