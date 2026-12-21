package mclachlan.brewday.ui.swing.screens;

import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import mclachlan.brewday.ui.swing.SwingTestSupport;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UserGuideScreenTest
{
	@BeforeClass
	public static void requireDisplay()
	{
		SwingTestSupport.assumeDisplay();
	}

	@Test
	public void guideShowsProcessAndLimitations() throws Exception
	{
		UserGuideScreen[] holder = new UserGuideScreen[1];
		SwingUtilities.invokeAndWait(() -> holder[0] = new UserGuideScreen());

		assertEquals("text/html", holder[0].getGuideArea().getContentType());

		String html = holder[0].getGuideArea().getText();
		assertTrue(html.contains("<h1>"));
		assertTrue(html.contains("process-centric"));
		assertTrue(html.contains("Known limitations"));
		assertTrue(html.contains("Save All"));

		String displayed = displayedText(holder[0]);
		assertTrue(displayed.contains("Brewday user guide"));
		assertTrue(displayed.contains("process-centric"));
		assertFalse(displayed.contains("# Brewday user guide"));
		assertFalse(displayed.contains("## Known limitations"));
		assertFalse(displayed.contains("**Save All**"));
	}

	private static String displayedText(UserGuideScreen screen) throws BadLocationException
	{
		return screen.getGuideArea().getDocument().getText(
			0, screen.getGuideArea().getDocument().getLength());
	}
}
