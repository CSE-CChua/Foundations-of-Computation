# CSE 355 Programming Assignment: Regular Expressions in Java

**125 points** · Part A (Q1–Q8): 32 points · Part B (Q9–Q16): 93 points

## Overview

You will write **16 regular expressions**. You don't write any methods. The Java code that uses each pattern already exists. Your whole job is to fill in the pattern strings in `RegexPatterns.java`.

| File | What it is | Do you edit it? |
|---|---|---|
| `RegexPatterns.java` | 16 empty pattern strings, `Q1_…` through `Q16_…` | **Yes. This is the only file you submit.** |
| `RegexTasks.java` | The methods that use your patterns | No, but **read it**. |
| `RegexScore.java` | The scoring program (it has the `main`) | No |

Each method in `RegexTasks.java` shows **how** its pattern is used: whether the whole string must match, whether the pattern is searched for repeatedly in a longer text, and which groups are read afterward. You need to know that before you can write the right pattern.

### Building and testing

```
javac *.java
java RegexScore          # all questions; shows the first failing test of each
java RegexScore 7        # only Q7; shows every test case
java RegexScore -v       # every test case of every question
```

You need Java 11 or newer.

### How scoring works

Each question's points are split evenly across its test cases. There are two kinds of test:

- **Accept tests** check that the pattern matches what it should, finds what it should, or extracts the right groups.
- **Reject tests** check that the pattern does *not* match bad input (or finds nothing, or changes nothing).

**Reject tests earn credit only after every accept test for that question passes.** A pattern that matches nothing would "reject" everything, and that shouldn't earn points. In detailed output, a reject test that is correct but not yet credited is labeled `HELD`.

A test fails if it throws an exception (for example, an invalid regex or a group that doesn't exist) or runs longer than 2 seconds. The time limit catches catastrophic backtracking.

The tests you are given may not be the only tests used for grading. Write patterns that meet the **specification**, not just the visible tests.

---

## Background: regexes in Java

### Two levels of escaping

A regex in Java is written as a **string literal**. The Java compiler processes backslash escapes *before* the regex engine sees the string. So every backslash the regex needs must be written **twice** in the source code:

| You want the regex… | Meaning | Write in Java |
|---|---|---|
| `\d` | one digit | `"\\d"` |
| `\.` | a literal period | `"\\."` |
| `\$` | a literal dollar sign | `"\\$"` |
| `\b` | word boundary | `"\\b"` |
| `\\` | one literal backslash | `"\\\\"` (four!) |

If you write `"\d"`, it won't compile. If you write `"\b"`, it compiles, but Java reads it as a *backspace character*. That's a nasty silent bug.

### How the code uses your patterns

There are three ways the methods use a pattern. Look in `RegexTasks.java` to see which one each question uses.

- **`Pattern.matches(regex, s)`** / **`matcher.matches()`**: the regex must match the **entire** string. `"\\d{5}"` matches `"43210"` but not `"x43210"`. You don't need `^` and `$` here.
- **`matcher.find()`**: searches for the next place in the text where the regex matches. Each call continues where the last one stopped. A loop of `find()` calls visits every match.
- **`s.replaceAll(regex, replacement)`**: replaces every match. In the replacement string, `$1`, `$2`, … insert what capturing groups 1, 2, … matched.

### Toolbox reference

| Syntax | Meaning |
|---|---|
| `abc` | the literal characters a, b, c |
| `.` | any character except a line terminator |
| `[abc]`, `[a-z]`, `[A-Za-z0-9_]` | character class: one character from the set |
| `[^abc]` | negated class: one character **not** in the set |
| `\d` `\w` `\s` | digit; word char `[A-Za-z0-9_]`; whitespace (space, tab, **newline**, …) |
| `\D` `\W` `\S` | the opposites of the above |
| `*` `+` `?` | 0 or more; 1 or more; 0 or 1 (optional) |
| `{n}` `{n,}` `{n,m}` | exactly n; at least n; between n and m |
| `a\|b` | alternation: a or b |
| `( … )` | capturing group (numbered 1, 2, … by its opening parenthesis, left to right) |
| `(?: … )` | non-capturing group: groups without capturing |
| `(?<name> … )` | named capturing group, read with `m.group("name")` |
| `\1`, `\2` | backreference: the exact text group 1 (2, …) matched earlier |
| `^` `$` | start / end of input (or of each **line** in multiline mode) |
| `\b` | word boundary: between a `\w` and a non-`\w` character (or the edge of the string) |
| `(?= … )` | lookahead: succeeds if `…` matches here, but consumes nothing |
| `(?i)` `(?m)` | inline flags at the start of a pattern: case-insensitive; multiline |

Characters with special meaning (`. $ ^ * + ? ( ) [ ] { } | \`) must be escaped with a backslash to match them literally. Inside `[...]`, most of these lose their special meaning. The exceptions are `\`, `]`, `^` (when first), and `-` (unless it is first or last).

---

## Part A: Learning the tools (32 points, 4 each)

Each Part A question introduces one or two ideas. Read the **Concept** first.

### Q1: ZIP code · `isZipCode` · `Q1_ZIP_CODE`

**Concept: digit shorthand and exact counts.** `\d` matches one digit. A quantifier in braces repeats the item before it: `x{3}` means `xxx`. Because `isZipCode` uses `matches()`, the whole string must fit the pattern.

**Task:** Match a string of **exactly five digits**.
Accept: `43210`, `00501` · Reject: `4321`, `432100`, `4321a`, `" 43210"`, the empty string

### Q2: Identifier · `isIdentifier` · `Q2_IDENTIFIER`

**Concept: character classes and ranges, and the `*` quantifier.** `[aeiou]` matches one vowel. `[a-z]` matches one lowercase letter. You can combine ranges and characters: `[A-Za-z_]`. `*` means "zero or more of the previous item."

**Task:** Match a simplified identifier: **a letter or underscore, followed by zero or more letters, digits, or underscores.** (ASCII letters only.)
Accept: `x`, `_count`, `total2`, `camelCase_Var9` · Reject: `2fast`, `has-dash`, `has space`, `dollar$`, the empty string

### Q3: Day name · `isDayName` · `Q3_DAY_NAME`

**Concept: alternation and grouping.** `cat|dog` matches `cat` or `dog`. Alternation has the *lowest* precedence, so `Mon|Tuesday` means "`Mon`" or "`Tuesday`", not "`Mon` or `Tues`, followed by `day`". Use parentheses to limit how far an alternation reaches: `(Mon|Tues)day`.

**Task:** Match exactly one of the seven English day names, capitalized: `Monday` through `Sunday`. For full understanding, write `day` only **once** in your pattern.
Accept: `Monday`, `Wednesday`, `Saturday` · Reject: `monday`, `Mon`, `Funday`, `Mondays`, `Wednesday Thursday`

### Q4: Dollar amount · `isDollarAmount` · `Q4_DOLLARS`

**Concept: escaping metacharacters, `+`, and optional groups.** `$` means "end of input" and `.` means "any character", so matching them literally requires `\$` and `\.` (in Java: `"\\$"` and `"\\."`). `+` means "one or more." `?` makes the previous item optional, and that item can be a whole group: `(abc)?`.

**Task:** Match **a dollar sign, one or more digits, and then optionally a period followed by exactly two digits.** No commas.
Accept: `$5`, `$12.99`, `$0.50`, `$1000` · Reject: `12.99`, `$12.9`, `$12.999`, `$12x99`, `$.99`, `$1,000`

*Note:* if `$12x99` is accepted, you forgot to escape something.

### Q5: Java file name · `isJavaFileName` · `Q5_JAVA_FILE`

**Concept: negated character classes and the double-escaped backslash.** `[^abc]` matches any *one* character **except** a, b, or c. Shorthands like `\s` work inside classes too. To put a literal backslash in a regex you write `\\`, which in Java source becomes `"\\\\"`.

**Task:** Match **one or more characters that are not whitespace, a forward slash `/`, or a backslash `\`, followed by `.java`**.
Accept: `Main.java`, `my-file_2.java`, `Main.test.java` · Reject: `.java`, `Main.jav`, `Mainxjava`, `src/Main.java`, `src\Main.java`, `My Main.java`, `Main.java.bak`

### Q6: ISO date · `parseIsoDate` · `Q6_ISO_DATE`

**Concept: capturing groups.** Parentheses also *capture*: after a successful match, `m.group(1)` returns the text matched by the first `(`…`)`, `m.group(2)` the second, and so on. `parseIsoDate` returns `{group(1), group(2), group(3)}`.

**Task:** Match `YYYY-MM-DD`: **four digits, dash, two digits, dash, two digits**. Group 1 must capture the year, group 2 the month, and group 3 the day. Don't check whether the values are valid dates; `0001-99-00` is accepted.
`2026-11-18` → `{"2026", "11", "18"}` · `2026-1-18`, `26-11-18`, `2026/11/18`, `x2026-11-18` → `null`

### Q7: Counting a word · `countThe` · `Q7_WORD_THE`

**Concept: `find()`, word boundaries, and the case-insensitive flag.** `countThe` calls `find()` in a loop, so your pattern is searched for *anywhere* in the text. A plain `the` would also match inside `theme`, `bathe`, and `other`. `\b` is a **word boundary**: a zero-width position between a word character and a non-word character (or the start or end of the string). Putting `(?i)` at the very start of a pattern makes the rest of it case-insensitive.

**Task:** Match the **whole word "the" in any capitalization**.
`"The theme of the play is theater. THE end."` → 3 · `"Then there were others."` → 0 · `"bathe the cat; the-end"` → 2

### Q8: TODO lines · `todoItems` · `Q8_TODO_LINE`

**Concept: anchors and multiline mode.** `^` and `$` normally mean the start and end of the *whole input*. With the `(?m)` flag they also match at the start and end of **every line**. Also: `.` does not match a newline, but **`\s` does**. That matters here.

**Task:** Find every line that **begins with optional spaces or tabs, then `TODO:`, then optional spaces or tabs**. Group 1 captures the **rest of that line** (it may be empty). `TODO:` in the middle of a line doesn't count, and neither does lowercase `todo:`.

```
TODO: write tests                      -> "write tests"
int x = 0; // TODO: not this one       -> (no match)
    TODO: fix the off-by-one bug       -> "fix the off-by-one bug"
	TODO:handle tabs                   -> "handle tabs"
todo: lowercase does not count         -> (no match)
TODO:                                  -> ""   (NOT the next line's text!)
next line is not part of the empty TODO
```

*Hint:* "spaces or tabs" is not the same as `\s`.

---

## Part B: Putting it together (93 points)

Part B combines the Part A tools. A few questions also use a toolbox item that Part A didn't cover: **backreferences** (Q12), **named groups** (Q13), **non-capturing groups** (Q14), and **lookahead** (Q15). Each of those has a short note.

### Q9: 24-hour time (11 pts) · `isTime24` · `Q9_TIME_24`

Match `HH:MM` from `00:00` through `23:59`. Both fields have **exactly two digits**.
Accept: `00:00`, `09:30`, `19:05`, `23:59` · Reject: `24:00`, `29:00`, `9:30`, `12:60`, `19:5`, `12:345`, `12-30`

*Think about it:* `[0-2]\d` lets through hours 24 to 29. Which hours need different rules?

### Q10: E-mail address (11 pts) · `isEmail` · `Q10_EMAIL`

Match this simplified address format (real e-mail syntax is much messier):

1. **Local part:** one or more characters from letters, digits, `.` `_` `%` `+` `-`
2. then exactly one `@`
3. **Domain:** one or more **labels**, each made of one or more letters, digits, or hyphens and **followed by a period**
4. then a **top-level domain** of **two or more letters only**

Accept: `jdoe@osu.edu`, `first.last+tag@mail.cs.example.org`, `a@b.co`
Reject: `jdoe@osu`, `jdoe.osu.edu`, `jdoe@@osu.edu`, `jdoe@osu.e`, `j doe@osu.edu`, `jdoe@osu..edu`, `jdoe@osu.edu1`, `@osu.edu`, `jdoe@.edu`, `jdoe@osu.edu.`

### Q11: Phone number normalization (11 pts) · `normalizePhone` · `Q11_PHONE`

Match a US phone number written as **3 digits (the area code), 3 digits, and 4 digits**. The area code may optionally be wrapped in parentheses. Between the parts there may optionally be **one** separator: a dash, a period, or a space. Capture the three digit groups as groups 1, 2, and 3. The method then rebuilds the number as `AAA-EEE-NNNN`.

All of these → `614-555-1234`:
`(614) 555-1234` · `614-555-1234` · `614.555.1234` · `6145551234` · `614 555 1234` · `(614)555-1234`

All of these → `null`: `614-555-123`, `614-5555-1234`, `phone: 614-555-1234`, `614_555_1234`, `614--555-1234`

### Q12: Doubled words (12 pts) · `doubledWords` · `Q12_DOUBLED_WORD`

**New: backreferences.** `\1` matches *the same text* that group 1 matched earlier in this match. For example, `(\w)\1` matches `aa`, `bb`, `33`, but not `ab`.

Find each place where a **word** (one or more `\w` characters) is followed by **whitespace** (which may include a newline) and then **the same word again, ignoring case**. Both copies must be whole words. Group 1 is the first copy.

`"This is is a test of the the regex. Paris in the\nthe spring."` → `["is", "the", "the"]`
`"The the cat sat."` → `["The"]` · `"no no, NO no"` → `["no", "NO"]` · `"go go-kart"` → `["go"]`
`"this is fine"` → `[]` (the `is` inside `this` isn't a word) · `"it is isn't it"` → `[]`

### Q13: Log line (12 pts) · `parseLogLine` · `Q13_LOG_LINE`

**New: named groups.** `(?<year>\d{4})` captures like a numbered group, but the code can read it as `m.group("year")`.

Match a log line of this form, with **exactly one space** between fields:

```
2026-11-18 14:03:22 [ERROR] Disk full on /dev/sda1
```

| Named group | Contents |
|---|---|
| `date` | `YYYY-MM-DD` (digits only; no range checking) |
| `time` | `HH:MM:SS` (digits only; no range checking) |
| `level` | exactly one of `DEBUG`, `INFO`, `WARN`, `ERROR`, inside square brackets that are **not** part of the group |
| `msg` | the rest of the line: **one or more** characters of any kind (it may itself contain brackets) |

`2026-07-04 23:59:59 [WARN] [cache] 90% used` → `{"2026-07-04", "23:59:59", "WARN", "[cache] 90% used"}`
`null` for: an unknown level such as `[FATAL]`, a lowercase `[info]`, a missing seconds field, a missing timestamp, missing brackets, or an empty message.

### Q14: US dates to ISO (12 pts) · `usDatesToIso` · `Q14_US_DATE`

**New: non-capturing groups.** `replaceAll` rearranges each match into `$3-$1-$2`. So you must have **exactly three capturing groups, in the order month, day, year**. If you need parentheses for any other reason, use `(?:…)` so the group numbers don't shift.

Find each date written `MM/DD/YYYY` and rewrite it as `YYYY-MM-DD`. Rules:

- month `01`–`12`, day `01`–`31`, both **exactly two digits**; year exactly four digits
- you don't need to check days per month (`02/31/2026` is converted)
- the date must be a **whole token**: not preceded or followed by another digit or letter
- anything that doesn't qualify is left unchanged

`"Due 11/18/2026, moved to 12/01/2026."` → `"Due 2026-11-18, moved to 2026-12-01."`
`"12/31/1999-01/01/2000"` → `"1999-12-31-2000-01-01"`
Unchanged: `13/01/2026`, `1/5/2026`, `111/18/2026`, `11/18/20261`, `00/10/2026`, `02/32/2026`

### Q15: Strong password (12 pts) · `isStrongPassword` · `Q15_STRONG_PASSWORD`

**New: lookahead.** `(?=X)` checks that `X` matches *starting at the current position* but consumes nothing. Several lookaheads at the start of a pattern act like an AND of conditions over the whole string. For example, `(?=.*\d)` means "somewhere ahead there is a digit."

A strong password:

- is **at least 8 characters** long
- contains **no whitespace**
- contains at least one **uppercase letter**, one **lowercase letter**, one **digit**, and one **special character** from `! @ # $ % ^ & *`

Accept: `Passw0rd!`, `Aa1!Aa1!`, `!1aB&&&&` · Reject: `password1!`, `PASSWORD1!`, `Password!`, `Password1`, `Pa1!`, `Pass word1!`, `Aa1!Aa1`

### Q16: Tokenizer (12 pts) · `tokenize` · `Q16_TOKEN`

Read `tokenize` closely. It calls `find()` repeatedly and requires each match to start exactly where the previous one ended. So your pattern must match **exactly one token (or a run of whitespace)** at a time, and every character of the input must be covered. Write your pattern as an alternation of four alternatives:

| Alternative | Rule | Named group |
|---|---|---|
| number | one or more digits, optionally followed by `.` and one or more digits | `num` |
| identifier | a letter or underscore, then any letters, digits, underscores | `id` |
| operator | exactly one of `+ - * / = ( )` | `op` |
| whitespace | one or more whitespace characters | *(no named group)* |

`"x = 3.14 * (y + 42)"` → `[ID:x, OP:=, NUM:3.14, OP:*, OP:(, ID:y, OP:+, NUM:42, OP:)]`
`"  10\t-  -5 "` → `[NUM:10, OP:-, OP:-, NUM:5]` · `""` → `[]`
`null` (untokenizable): `"a $ b"`, `"3.x"`, `"x = 1."`, `"y % 2"`, `".5"`

*Hint:* inside a character class, where can `-` go so it means a literal hyphen?

---

## Submission

Submit **only** `RegexPatterns.java`, with your name in the header comment. It must compile with the provided `RegexTasks.java` and `RegexScore.java` unchanged. Your score is the `TOTAL` line from `java RegexScore`, run on the grader's copies of those files.
