
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core.simple;

import java.util.List;

/**
 * Describes the outcome from an invocation of {@link CommandLineParser#parseCommandLine CommandLineParser.parseCommandLine()}.
 */
public sealed interface ParseResult {

    /**
     * Represents a successful outcome from {@link CommandLineParser#parseCommandLine CommandLineParser.parseCommandLine()}.
     */
    non-sealed interface Success extends ParseResult {

        /**
         * Get the individual command line arguments.
         *
         * @return list of zero or more command line arguments
         */
        List<String> arguments();
    }

    /**
     * Represents a partial outcome from {@link CommandLineParser#parseCommandLine CommandLineParser.parseCommandLine()}.
     */
    non-sealed interface Partial extends ParseResult {

        /**
         * Get the completed command line arguments parsed so far.
         *
         * @return list of zero or more command line arguments
         */
        List<String> arguments();

        /**
         * Get the partial command line argument straddling the end of the line, if any.
         *
         * <p>
         * This method always returns a non-null value when {@link #quoted} returns true.
         *
         * @return the partially completed next command line argument, if any, otherwise null
         */
        String nextArgument();

        /**
         * Determine whether the line continuation occurred within double quotes or not.
         *
         * @return true if the line ended within double quotes, otherwise false.
         */
        boolean quoted();
    }

    /**
     * Represents a failure outcome from {@link CommandLineParser#parseCommandLine CommandLineParser.parseCommandLine()}.
     */
    non-sealed interface Error extends ParseResult {

        /**
         * Get the offset of the error in the input string.
         *
         * @return error offset
         */
        int offset();

        /**
         * Get the description of the error.
         *
         * @return error message
         */
        String errorMessage();
    }
}
