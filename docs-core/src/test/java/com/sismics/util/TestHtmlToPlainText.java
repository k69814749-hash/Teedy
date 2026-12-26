package com.sismics.util;

import org.jsoup.Jsoup;
import org.junit.Assert;
import org.junit.Test;

/**
 * Tests of {@link HtmlToPlainText}.
 */
public class TestHtmlToPlainText {
    private String convert(String html) {
        return new HtmlToPlainText().getPlainText(Jsoup.parse(html));
    }

    @Test
    public void testEmptyDocument() {
        Assert.assertEquals("", convert(""));
        Assert.assertEquals("", convert("   "));
    }

    @Test
    public void testParagraph() {
        Assert.assertEquals("\nHello world\n", convert("<p>Hello <b>world</b></p>"));
    }

    @Test
    public void testHeadings() {
        Assert.assertEquals("\nTitle\n", convert("<h1>Title</h1>"));
        Assert.assertEquals("\nSub\n", convert("<h2>Sub</h2>"));
        Assert.assertEquals("\nPart\n", convert("<h3>Part</h3>"));
    }

    @Test
    public void testUnorderedList() {
        Assert.assertEquals("\n * One\n * Two\n * Three",
                convert("<ul><li>One</li><li>Two</li><li>Three</li></ul>"));
    }

    @Test
    public void testDefinitionList() {
        Assert.assertEquals("  Term\nDefinition\n", convert("<dl><dt>Term</dt><dd>Definition</dd></dl>"));
    }

    @Test
    public void testLineBreak() {
        Assert.assertEquals("line1\nline2", convert("line1<br>line2"));
    }

    @Test
    public void testTableRow() {
        Assert.assertEquals("\nCell1Cell2", convert("<table><tr><td>Cell1</td><td>Cell2</td></tr></table>"));
    }

    @Test
    public void testButtonAnchor() {
        Assert.assertEquals("link <https://example.com/page>",
                convert("<a href=\"https://example.com/page\">link</a>"));
    }

    @Test
    public void testAnchorWithBaseUri() {
        String text = new HtmlToPlainText().getPlainText(
                Jsoup.parse("<p><a href=\"/page\">link</a></p>", "https://example.com/"));
        Assert.assertEquals("\nlink <https://example.com/page>\n", text);
    }

    @Test
    public void testCollapseConsecutiveSpaces() {
        Assert.assertEquals("\na\n b", convert("<p>a</p>  <span> </span> b"));
    }

    @Test
    public void testLongTextWrapsAtEightyColumns() {
        StringBuilder words = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            words.append("word").append(i).append(' ');
        }
        String text = convert("<p>" + words.toString().trim() + "</p>");
        Assert.assertTrue(text.contains("\n"));
        Assert.assertTrue(text.startsWith("\nword0 word1"));
        for (String line : text.substring(1).split("\n")) {
            Assert.assertTrue("line too long: " + line, line.length() <= 81);
        }
    }
}
