// This is a demonstration of a JShell startup script

// Imports
import java.io.PrintStream;
import org.dellroad.jct.demo.DemoMain;
import org.dellroad.jct.jshell.JShellShellSession;

// Get the ClassLoader in use
ClassLoader loader = Thread.currentThread().getContextClassLoader();

// Get session
JShellShellSession session = JShellShellSession.getCurrent();

// Get the output stream for the JShell session so we can print stuff to the user.
// This will be System.out when connected to the demo from the command line, but not
// if connected via an SSH connection (for example), so we can't assume that.
PrintStream out = session.getOutputStream();

// Get DemoMain singleton
DemoMain demo = DemoMain.getInstance();

// Emit a greeting
out.println();
out.println("*** Welcome to the Java Console Toolkit JShell demo from \"startup.jsh\".");
for (String[] pair : new String[][] { { "DemoMain", "demo" }, { "JShellShellSession", "session" } })
    out.println(String.format("*** The %s singleton is available as \"%s\".", pair[0], pair[1]));
out.println();
