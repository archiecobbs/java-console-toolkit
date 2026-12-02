
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.core;

import java.util.HashMap;
import java.util.Map;

public class AbstractConsoleRequest<R extends ConsoleRequest<R>> implements ConsoleRequest<R> {

    private final Map<String, String> env;

    /**
     * Constructor.
     *
     * @param env environment variable map, or null for an empty map
     */
    protected AbstractConsoleRequest(Map<String, String> env) {
        this.env = env != null ? env : new HashMap<>();
    }

    @Override
    public Map<String, String> getEnvironment() {
        return this.env;
    }
}
