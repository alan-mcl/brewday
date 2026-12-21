package mclachlan.brewday.ui.swing;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MarkdownHtmlTest
{
	@Test
	public void convertsGuideMarkdownSubset()
	{
		String markdown = """
			# Brewday user guide

			First line of a paragraph
			continues here.

			## Install and start

			- Linux uses `bin/Brewday`
			- Windows

			1. Open **Brewing > Recipes**
			2. Select **Save All**
			""";

		String html = MarkdownHtml.toHtml(markdown);

		assertTrue(html.contains("<h1>Brewday user guide</h1>"));
		assertTrue(html.contains("<h2>Install and start</h2>"));
		assertTrue(html.contains("<p>First line of a paragraph continues here.</p>"));
		assertTrue(html.contains("<ul><li>Linux uses <code>bin/Brewday</code></li><li>Windows</li></ul>"));
		assertTrue(html.contains("<ol><li>Open <b>Brewing &gt; Recipes</b></li><li>Select <b>Save All</b></li></ol>"));
		assertFalse(html.contains("# Brewday"));
		assertFalse(html.contains("**"));
	}

	@Test
	public void escapesHtmlAndLeavesUnsupportedSyntaxAsText()
	{
		String html = MarkdownHtml.toHtml("Use <tag> & value\n\n### Not a supported heading\n\n`a < b`\n");

		assertTrue(html.contains("<p>Use &lt;tag&gt; &amp; value</p>"));
		assertTrue(html.contains("<p>### Not a supported heading</p>"));
		assertTrue(html.contains("<code>a &lt; b</code>"));
		assertFalse(html.contains("<tag>"));
		assertFalse(html.contains("<h3>"));
	}
}
