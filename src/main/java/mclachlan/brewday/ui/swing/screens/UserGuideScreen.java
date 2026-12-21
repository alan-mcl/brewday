package mclachlan.brewday.ui.swing.screens;

import java.awt.BorderLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import mclachlan.brewday.ui.swing.app.SwingScreen;
import mclachlan.brewday.util.AppContentRoot;

import static mclachlan.brewday.util.StringUtils.getUiString;

/**
 * Help screen that shows the process-centric user guide.
 */
public class UserGuideScreen extends JPanel implements SwingScreen
{
	private final JTextArea guideArea;

	public UserGuideScreen()
	{
		super(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		guideArea = new JTextArea(loadGuide());
		guideArea.setEditable(false);
		guideArea.setLineWrap(true);
		guideArea.setWrapStyleWord(true);
		guideArea.setName("help.user.guide");
		guideArea.setCaretPosition(0);
		add(new JScrollPane(guideArea), BorderLayout.CENTER);
	}

	private static String loadGuide()
	{
		Path guide = AppContentRoot.resolvePath("doc/user-guide.md");
		if (Files.isRegularFile(guide))
		{
			try
			{
				return Files.readString(guide, StandardCharsets.UTF_8);
			}
			catch (IOException e)
			{
				return getUiString("ui.help.guide.unavailable");
			}
		}
		return getUiString("ui.help.guide.unavailable");
	}

	JTextArea getGuideArea()
	{
		return guideArea;
	}
}
