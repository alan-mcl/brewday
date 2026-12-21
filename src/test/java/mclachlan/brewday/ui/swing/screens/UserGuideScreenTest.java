package mclachlan.brewday.ui.swing.screens;

import javax.swing.SwingUtilities;
import mclachlan.brewday.ui.swing.SwingTestSupport;
import org.junit.BeforeClass;
import org.junit.Test;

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
		String text = holder[0].getGuideArea().getText();
		assertTrue(text.contains("process-centric"));
		assertTrue(text.contains("Known limitations"));
		assertTrue(text.contains("Save All"));
	}
}
