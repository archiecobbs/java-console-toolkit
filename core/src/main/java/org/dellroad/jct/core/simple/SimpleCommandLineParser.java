
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core.simple;

import java.util.ArrayList;

/**
 * A simple command line parser:
 *
 * <ul>
 *  <li>Command name and parameters are separated by whitespace
 *  <li>Java-style doubly-quoted string literals are supported
 *  <li>Outside of double quotes, a backslash followed by any character X is parsed as character X
 *  <li>A backslash at the end of the line indicates that the command continues on the next line
 *    <ul>
 *      <li>This works both inside and outside of double quoting
 *      <li>The continuation backslash character is discarded from the input
 *    </ul>
 *  <li>Unclosed quote marks at the end of the line indicate that the command continues on the next line
 * </ul>
 */
public class SimpleCommandLineParser implements CommandLineParser {

// CommandLineParser

    @Override
    public ParseResult parseCommandLine(String line, ParseResult.Partial continuation) {

        // Sanity check
        if (line == null)
            throw new IllegalArgumentException("null line");

        // Initialize state
        final ArrayList<String> args = new ArrayList<>();
        StringBuilder arg = null;
        boolean inquote = false;
        if (continuation != null) {
            args.addAll(continuation.arguments());
            if (continuation.nextArgument() != null)
                arg = new StringBuilder(continuation.nextArgument());
            inquote = continuation.quoted();
        }

        // Parse command line
        final int posnLimit = line.length();
        int posn = 0;
        while (posn < posnLimit) {

            // Get next character
            char ch = line.charAt(posn++);

            // Handle unquoted vs. quoted state
            if (!inquote) {

                // Handle whitespace
                if (Character.isWhitespace(ch)) {
                    if (arg != null) {                      // terminate current unquoted word (if any)
                        args.add(arg.toString());
                        arg = null;
                    }
                    continue;
                }

                // Handle double quote
                if (ch == '"') {                            // enter quoted mode
                    if (arg == null)
                        arg = new StringBuilder();
                    inquote = true;
                    continue;
                }

                // Handle backslash
                if (ch == '\\') {
                    if (posn == posnLimit)
                        return new ParseResults.Partial(args, arg, false);
                    ch = line.charAt(posn++);               // an unquoted backslash escapes any single character
                }

                // Append character to current (or new) word
                if (arg == null)
                    arg = new StringBuilder();
                arg.append(ch);
            } else {
                assert arg != null;
                switch (ch) {
                case '"':                                   // exit quoted mode
                    inquote = false;
                    continue;
                case '\\':
                    if (posn == posnLimit)                  // explicit line continuation within double quotes
                        return new ParseResults.Partial(args, arg, true);
                    final int backslashPosn = posn - 1;

                    // Handle a simple (one character) escape
                    boolean simpleEscape = true;
                    switch ((ch = line.charAt(posn++))) {
                    case 'b':
                        ch = '\b';
                        break;
                    case 't':
                        ch = '\t';
                        break;
                    case 'n':
                        ch = '\n';
                        break;
                    case 'f':
                        ch = '\f';
                        break;
                    case 'r':
                        ch = '\r';
                        break;
                    case '\'':
                    case '\"':
                    case '\\':
                        break;
                    default:
                        simpleEscape = false;
                        break;
                    }
                    if (simpleEscape) {
                        arg.append(ch);
                        continue;
                    }

                    // Handle an octal escape
                    int charValue = this.plainDigit(ch, 8);
                    if (charValue != -1) {
                        for (int i = 0; i < 2 && (charValue & ~0x1f) == 0; i++, posn++) {
                            if (posn >= posnLimit || (ch = line.charAt(posn)) == '"')
                                break;
                            final int oct = this.plainDigit(ch, 8);
                            if (oct == -1)
                                break;
                            charValue = (charValue << 3) | oct;
                        }
                        arg.append((char)charValue);
                        continue;
                    }

                    // Handle a Unicode escape
                    if (ch == 'u') {
                        charValue = 0;
                        for (int i = 0; i < 4; i++) {
                            if (posn >= posnLimit || (ch = line.charAt(posn++)) == '"')
                                return new ParseResults.Error(backslashPosn, "truncated Unicode escape");
                            if (i == 0 && ch == 'u') {      // allow arbitrarily many 'u' characters per JLS
                                i--;
                                continue;
                            }
                            final int hex = this.plainDigit(ch, 16);
                            if (hex == -1)
                                return new ParseResults.Error(backslashPosn, "invalid Unicode escape");
                            charValue = (charValue << 4) | hex;
                        }
                        arg.append((char)charValue);
                        continue;
                    }

                    // Bogus
                    return new ParseResults.Error(backslashPosn, "invalid backslash escape");

                default:
                    arg.append(ch);
                    break;
                }
            }
        }

        // If line ended inside quote, that's an implicit line continuation
        if (inquote)
            return new ParseResults.Partial(args, arg, true);

        // If there was a word in progress, terminate and add to list
        if (arg != null)
            args.add(arg.toString());

        // Done
        return new ParseResults.Success(args);
    }

// Internal Methods

    private int plainDigit(char ch, int base) {
        return ch < 0x80 ? Character.digit(ch, base) : -1;
    }
}
