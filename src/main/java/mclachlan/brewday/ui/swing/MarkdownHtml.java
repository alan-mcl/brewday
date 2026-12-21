package mclachlan.brewday.ui.swing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts the Markdown subset used by the user guide into HTML for Swing.
 * Supported syntax: level 1 and 2 headings, paragraphs, bullet lists,
 * numbered lists, bold text, and inline code. Other syntax is left as text.
 */
public final class MarkdownHtml
{
	private static final Pattern NUMBERED_ITEM = Pattern.compile("^\\d+\\.\\s+(.*)$");
	private static final Pattern BOLD = Pattern.compile("\\*\\*(.+?)\\*\\*");

	private enum Block
	{
		NONE,
		PARAGRAPH,
		UNORDERED_LIST,
		ORDERED_LIST
	}

	private MarkdownHtml()
	{
	}

	public static String toHtml(String markdown)
	{
		StringBuilder html = new StringBuilder();
		html.append("<html><body>");

		StringBuilder paragraph = new StringBuilder();
		Block block = Block.NONE;

		String source = markdown == null ? "" : markdown;
		String[] lines = source.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
		for (String rawLine : lines)
		{
			String line = rawLine.strip();
			if (line.isEmpty())
			{
				block = closeBlock(html, paragraph, block);
				continue;
			}

			if (line.startsWith("## "))
			{
				block = closeBlock(html, paragraph, block);
				html.append("<h2>").append(inline(line.substring(3).strip())).append("</h2>");
				continue;
			}
			if (line.startsWith("# "))
			{
				block = closeBlock(html, paragraph, block);
				html.append("<h1>").append(inline(line.substring(2).strip())).append("</h1>");
				continue;
			}

			if (line.startsWith("- "))
			{
				if (block != Block.UNORDERED_LIST)
				{
					block = closeBlock(html, paragraph, block);
					html.append("<ul>");
					block = Block.UNORDERED_LIST;
				}
				html.append("<li>").append(inline(line.substring(2).strip())).append("</li>");
				continue;
			}

			Matcher numbered = NUMBERED_ITEM.matcher(line);
			if (numbered.matches())
			{
				if (block != Block.ORDERED_LIST)
				{
					block = closeBlock(html, paragraph, block);
					html.append("<ol>");
					block = Block.ORDERED_LIST;
				}
				html.append("<li>").append(inline(numbered.group(1).strip())).append("</li>");
				continue;
			}

			if (block != Block.PARAGRAPH)
			{
				block = closeBlock(html, paragraph, block);
				block = Block.PARAGRAPH;
			}
			if (paragraph.length() > 0)
			{
				paragraph.append(' ');
			}
			paragraph.append(line);
		}

		closeBlock(html, paragraph, block);
		html.append("</body></html>");
		return html.toString();
	}

	private static Block closeBlock(StringBuilder html, StringBuilder paragraph, Block block)
	{
		if (block == Block.PARAGRAPH)
		{
			html.append("<p>").append(inline(paragraph.toString())).append("</p>");
			paragraph.setLength(0);
		}
		else if (block == Block.UNORDERED_LIST)
		{
			html.append("</ul>");
		}
		else if (block == Block.ORDERED_LIST)
		{
			html.append("</ol>");
		}
		return Block.NONE;
	}

	private static String inline(String text)
	{
		StringBuilder result = new StringBuilder();
		int index = 0;
		while (index < text.length())
		{
			if (text.charAt(index) == '`')
			{
				int end = text.indexOf('`', index + 1);
				if (end > index + 1)
				{
					result.append("<code>")
						.append(escape(text.substring(index + 1, end)))
						.append("</code>");
					index = end + 1;
					continue;
				}
			}
			int nextCode = text.indexOf('`', index);
			int end = nextCode < 0 ? text.length() : nextCode;
			if (nextCode == index)
			{
				result.append(escape("`"));
				index++;
				continue;
			}
			result.append(bold(escape(text.substring(index, end))));
			index = end;
		}
		return result.toString();
	}

	private static String bold(String escaped)
	{
		return BOLD.matcher(escaped).replaceAll("<b>$1</b>");
	}

	private static String escape(String text)
	{
		return text.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;");
	}
}
