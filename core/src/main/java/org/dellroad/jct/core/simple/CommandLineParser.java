
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core.simple;

/**
 * Parses a command line string into a command name and parameters.
 */
public interface CommandLineParser {

    /**
     * Parse the given command line into a command name and parameters.
     *
     * <p>
     * If the line does not contain even a command name, for example is pure whitespace,
     * then an empty list should be returned.
     *
     * <p>
     * If the line contains a syntax error, then an {@link ParseResult.Error} should be returned.
     *
     * <p>
     * If the line is incomplete (i.e., ends with a line continuation), then a {@link ParseResult.Partial}
     * should be returned. In that case the caller should read another line of input, and invoke this
     * method again, provding the previous result as {@code continuation}.
     *
     * @param line command line, must not be null
     * @param continuation the result from the previous continued line, if any, otherwise null
     * @return result of parse
     * @throws IllegalArgumentException if {@code line} is null
     */
    ParseResult parseCommandLine(String line, ParseResult.Partial continuation);

    /**
     * Parse the given command line into a command name and parameters.
     *
     * <p>
     * This is a convenience method, equivalent to: {@code parseCommandLine(line, null)}.
     *
     * @param line command line
     * @return result of parse
     * @throws IllegalArgumentException if {@code line} is null
     */
    default ParseResult parseCommandLine(String line) {
        return this.parseCommandLine(line, null);
    }
}
