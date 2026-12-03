
/*
 * Copyright (C) 2023 Archie L. Cobbs. All rights reserved.
 */

package org.dellroad.jct.ssh;

import java.io.IOException;
import java.util.Collections;
import java.util.function.Consumer;

import org.apache.sshd.common.channel.Channel;
import org.apache.sshd.server.Environment;
import org.apache.sshd.server.Signal;
import org.apache.sshd.server.channel.ChannelSession;
import org.dellroad.jct.core.Shell;
import org.dellroad.jct.core.ShellSession;
import org.dellroad.jct.core.simple.SimpleShellRequest;
import org.dellroad.jct.core.util.ConsoleUtil;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

public class JctShellCommand extends AbstractCommand<Shell, ShellSession> {

    private volatile Terminal terminal;

    public JctShellCommand(Shell shell, ChannelSession channel) {
        super(shell, channel);
    }

// AbstractCommand

    @Override
    protected ShellSession createSession() throws IOException {

        // Sanity check
        if (this.terminal != null)
            throw new IllegalStateException("session already created");

        // Build terminal
        TerminalBuilder builder = TerminalBuilder.builder()
          .name("ssh")
          .system(false)
          .encoding(this.charset)
          .signalHandler(ConsoleUtil.interruptHandler(() -> this.session, Terminal.SignalHandler.SIG_DFL))
          .streams(this.in, this.out);
        final String term = this.env.getEnv().get(Environment.ENV_TERM);
        if (term != null)
            builder = builder.type(term);
        this.terminal = builder.build();
        ShellSession newSession = null;
        try {

            // Configure it
            final Attributes attrs = this.terminal.getAttributes();
            SshUtil.updateAttributesFromEnvironment(attrs, this.env);
            this.terminal.setAttributes(attrs);
            SshUtil.updateSize(this.terminal, this.env);
            this.terminal.echo(false);

            // Create shell session
            final SimpleShellRequest request = new SimpleShellRequest(this.terminal, Collections.emptyList(), this.env.getEnv());
            newSession = this.factory.newShellSession(request);

            // Return shell session (or null if session creation failed, in which case an error should already be reported)
            return newSession;
        } finally {
            if (newSession == null)
                this.closeTerminal();
        }
    }

    @Override
    protected void handleChannelSignal(Channel channel, Signal signal) {
        super.handleChannelSignal(channel, signal);
//        this.log.debug("rec'd channel signal {}", signal.name());
        switch (signal) {
        case WINCH:
            this.withTerminal(t -> SshUtil.updateSize(t, this.env));
            break;
        default:
            break;
        }
//        SshUtil.mapSignalToTerminal(signal)
//          .ifPresent(this.terminal::raise);
    }

// Command

    @Override
    public void destroy(ChannelSession channel) throws Exception {
        try {
            this.closeTerminal();
        } finally {
            super.destroy(channel);
        }
    }

    protected void closeTerminal() {
        this.withTerminal(t -> {
            t.flush();
            try {
                t.close();
            } catch (IOException e) {
                // ignore
            }
        });
        this.terminal = null;
    }

    private boolean withTerminal(Consumer<? super Terminal> action) {
        final Terminal snapshot = this.terminal;
        if (snapshot != null) {
            action.accept(snapshot);
            return true;
        }
        return false;
    }
}
