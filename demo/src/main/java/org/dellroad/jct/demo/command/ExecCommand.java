
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.demo.command;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import org.dellroad.jct.core.ConsoleSession;
import org.dellroad.jct.core.simple.AbstractSimpleCommand;

/**
 * An "exec" command that forks off a {@link Process}.
 */
public class ExecCommand extends AbstractSimpleCommand {

    public static final int FAILED_TO_EXECUTE_ERROR_CODE = 126;     // bash "Cannot execute" error code

    public ExecCommand() {
        super("command [arg ...]", "Execute an arbitrary system command.",
          "Executes a system command using a new java.lang.Process, inheriting the permissions of the Java process.");
    }

    @Override
    public int execute(ConsoleSession<?, ?> session, String name, List<String> args) throws InterruptedException {

        // Check usage
        if (args.isEmpty()) {
            this.printUsage(session, name);
            return 1;
        }

        // Fork it
        final Process process;
        try {
            process = new ProcessBuilder(args).start();
        } catch (IOException e) {
            e.printStackTrace(session.getErrorStream());
            return FAILED_TO_EXECUTE_ERROR_CODE;
        }

        // Do the I/O and wait for process to exit
        final ExecutorService executorService = Executors.newFixedThreadPool(2);
        try {
            try {

                // We don't support relaying console input to the sub-process (impossible to interrupt), so just close it
                this.closeQuietly(process.getOutputStream());

                // Start the I/O threads
                final Future<?> outputFuture = executorService.submit(
                  () -> this.transferTo(session.getOutputStream(), process::getInputStream));
                final Future<?> errorFuture = executorService.submit(
                  () -> this.transferTo(session.getErrorStream(), process::getErrorStream));

                // Wait for process to exit
                final int result = process.waitFor();

                // Wait for pipes to drain
                for (Future<?> future : List.of(outputFuture, errorFuture)) {
                    try {
                        future.get();
                    } catch (CancellationException | ExecutionException e) {
                        throw new RuntimeException("unexpected exception: " + e, e);
                    }
                }

                // Done
                return result;
            } finally {

                // Destroy process
                process.destroyForcibly();
            }
        } finally {

            // Clean up executor service
            executorService.shutdownNow();
        }
    }

    // For stdout and stderr
    private void transferTo(OutputStream output, Supplier<InputStream> supplier) {
        try (InputStream input = supplier.get()) {
            input.transferTo(output);
            output.flush();
        } catch (IOException e) {
            // ignore
        }
    }

    private void closeQuietly(Closeable stream) {
        try {
            stream.close();
        } catch (IOException e) {
            // ignore
        }
    }
}
