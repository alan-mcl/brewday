package mclachlan.brewday.ui.swing;

import java.awt.GraphicsEnvironment;
import java.util.function.BooleanSupplier;
import javax.swing.SwingUtilities;
import mclachlan.brewday.ui.swing.app.SwingUiErrors;
import org.junit.Assume;

/**
 * Shared helpers for Swing JUnit tests: suppress error dialogs and skip when no display.
 */
public final class SwingTestSupport
{
	private SwingTestSupport()
	{
	}

	/**
	 * Enables dialog suppression for the JVM and skips the test when AWT is headless.
	 */
	public static void assumeDisplay()
	{
		SwingUiErrors.setSuppressDialogs(true);
		Assume.assumeFalse("Swing UI test requires a display", GraphicsEnvironment.isHeadless());
	}

	/**
	 * Waits for background save or undo work and its event-thread completion to finish.
	 */
	public static void awaitBackground(BooleanSupplier condition) throws Exception
	{
		long deadline = System.currentTimeMillis() + 10000;
		while (System.currentTimeMillis() < deadline)
		{
			SwingUtilities.invokeAndWait(() -> { });
			if (condition.getAsBoolean())
			{
				return;
			}
			Thread.sleep(20);
		}
	}
}
