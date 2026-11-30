
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core.simple;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class SimpleCommandLineParserTest {

    @Test(dataProvider = "data")
    public void testCommandLineParse(List<String> inputLines, ParseResult expected) {

        // Create parser
        final SimpleCommandLineParser parser = new SimpleCommandLineParser();

        // Parse command line
        ParseResult.Partial continuation = null;
        for (int i = 0; i < inputLines.size(); i++) {
            final String line = inputLines.get(i);
            final boolean last = i == inputLines.size() - 1;
            ParseResult actual = parser.parseCommandLine(line, continuation);
            if (actual instanceof ParseResult.Partial partialResult && !last) {
                continuation = partialResult;
                continue;
            }
            if (!last)
                throw new AssertionError(String.format("test has extra (>%d) line(s) but we got %s", i + 1, actual));
            Assert.assertEquals(actual, expected);
        }
    }

    @DataProvider(name = "data")
    public Object[][] genTruncationCases() {
        return new Object[][] {

            // Simple tests
            {
                List.of(""),
                new ParseResults.Success(List.of())
            },
            {
                List.of("     "),
                new ParseResults.Success(List.of())
            },
            {
                List.of("  x  "),
                new ParseResults.Success(List.of("x"))
            },
            {
                List.of("this is a test"),
                new ParseResults.Success(List.of("this", "is", "a", "test"))
            },

            // Quoting
            {
                List.of("this is \"a test\" ok?"),
                new ParseResults.Success(List.of("this", "is", "a test", "ok?"))
            },

            // Line continuations outside quote
            {
                List.of(
                    "\\",
                    ""
                ),
                new ParseResults.Success(List.of())
            },
            {
                List.of(
                    "this is \\"
                ),
                new ParseResults.Partial(List.of("this", "is"), (String)null, false)
            },
            {
                List.of(
                    "this is abc\\"
                ),
                new ParseResults.Partial(List.of("this", "is"), "abc", false)
            },
            {
                List.of(
                    "this is \\",
                    "a test"
                ),
                new ParseResults.Success(List.of("this", "is", "a", "test"))
            },

            // Line continuation within quote - using backslash
            {
                List.of(
                    "this \"is \\"
                ),
                new ParseResults.Partial(List.of("this"), "is ", true)
            },
            {
                List.of(
                    "this \"is \\",
                    "a test\""
                ),
                new ParseResults.Success(List.of("this", "is a test"))
            },
            {
                List.of(
                    "\"foo \\\\\\",
                    " bar\""
                ),
                new ParseResults.Success(List.of("foo \\ bar"))
            },

            // Line continuation within quote - no backslash
            {
                List.of(
                    "this \"is"
                ),
                new ParseResults.Partial(List.of("this"), "is", true)
            },
            {
                List.of(
                    "this \"is",
                    "a test\""
                ),
                new ParseResults.Success(List.of("this", "isa test"))
            },
            {
                List.of(
                    "\"foo \\",
                    "bar\""
                ),
                new ParseResults.Success(List.of("foo bar"))
            },

            // Misc backslash escapes within double quotes
            {
                List.of(
                    "test 123 \"\\b\\t\\n\\f\\r \\'foo\\' \\\"bar\\\" back\\\\slash \\141\\142\\143\\041 \\u0064\\u0065\\u0066\""
                ),
                new ParseResults.Success(List.of("test", "123", "\b\t\n\f\r 'foo' \"bar\" back\\slash abc! def"))
            },
            {
                List.of(
                    "\"\\12345\" \\",
                    "\"\\12x\""
                ),
                new ParseResults.Success(List.of("S45", "\nx"))
            },
            {
                List.of(
                    "foo\\ bar"
                ),
                new ParseResults.Success(List.of("foo bar"))
            },

            // Syntax errors
            {
                List.of(
                    "\"\\z\""
                ),
                new ParseResults.Error(1, "invalid backslash escape")
            },
            {
                List.of(
                    "\"\\u004\""
                ),
                new ParseResults.Error(1, "truncated Unicode escape")
            },
            {
                List.of(
                    "\"\\u00g3\""
                ),
                new ParseResults.Error(1, "invalid Unicode escape")
            },
            {
                List.of(
                    "\"\\w\""
                ),
                new ParseResults.Error(1, "invalid backslash escape")
            },
        };
    }
}
