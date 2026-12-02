
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core.simple;

import java.util.List;
import java.util.Objects;

/**
 * Concrete implementations of the {@link ParseResult} hierarchy classes.
 */
public final class ParseResults {

    public record Success(List<String> arguments) implements ParseResult.Success {
        public Success {
            if (arguments == null)
                throw new IllegalArgumentException("null arguments");
            if (arguments.stream().anyMatch(Objects::isNull))
                throw new IllegalArgumentException("null argument");
        }
    }

    public record Partial(List<String> arguments, String nextArgument, boolean quoted)
      implements ParseResult.Partial {
        public Partial {
            if (arguments == null)
                throw new IllegalArgumentException("null arguments");
            if (arguments.stream().anyMatch(Objects::isNull))
                throw new IllegalArgumentException("null argument");
            if (quoted && nextArgument == null)
                throw new IllegalArgumentException("null quoted nextArgument");
        }

        public Partial(List<String> arguments, StringBuilder nextArgument, boolean quoted) {
            this(arguments, nextArgument != null ? nextArgument.toString() : null, quoted);
        }
    }

    public record Error(int offset, String errorMessage) implements ParseResult.Error {
        public Error {
            if (offset <= 0)
                throw new IllegalArgumentException("negative offset");
            if (errorMessage == null)
                throw new IllegalArgumentException("null errorMessage");
        }
    }
}
