import java.util.List;
import java.util.regex.Pattern;

public class MarkdownConverter {

    // Things removed from anywhere in a line
    private static final Pattern URL = Pattern.compile("<?\\bhttps?://[^\\s<>*]+>?");
    private static final Pattern DISCORD_EMOJI = Pattern.compile("<a?:\\w+:\\d+>");
    private static final Pattern SHORTCODE = Pattern.compile(":[\\w+-]*[A-Za-z][\\w+-]*:");
    private static final Pattern EMOJI = Pattern.compile(
            "[0-9#*]\\x{FE0F}?\\x{20E3}"
            + "|[\\p{IsExtended_Pictographic}&&[^©®™]]"
            + "|[\\x{1F1E6}-\\x{1F1FF}\\x{1F3FB}-\\x{1F3FF}\\x{E0020}-\\x{E007F}\\x{FE0F}\\x{200D}]");

    // Formatting, longest marker first
    private static final Pattern BOLD_ITALIC = Pattern.compile("\\*\\*\\*(?!\\s)(.+?)(?<!\\s)\\*\\*\\*");
    private static final Pattern BOLD = Pattern.compile("\\*\\*(?!\\s)(.+?)(?<!\\s)\\*\\*");
    private static final Pattern UNDERLINE = Pattern.compile("__(?!\\s)(.+?)(?<!\\s)__");
    private static final Pattern ITALIC = Pattern.compile("\\*(?!\\s)([^*]+?)(?<!\\s)\\*");

    private MarkdownConverter() {
    }

    public static String toHtml(String markdown, boolean useHr) {
        // Some Windows editors put an invisible BOM at the start of UTF-8 files
        List<String> lines = markdown.replace("\uFEFF", "").lines().toList();
        StringBuilder html = new StringBuilder();
        String currentSender = "";			// sender of the lines being read
        String previousSender = ""; 		// last sender that was encountered

        for (int i=0; i < lines.size(); i++) {
            String line = clean(lines.get(i));
            
            if (line.startsWith("[")) {
            	//Extract the sender from these kinds of lines ([timestamp] username)
            	String rawLine = lines.get(i);
            	currentSender = rawLine.substring(rawLine.indexOf(']') + 1).strip();
            	continue;
            }

            if (line.isEmpty() || line.startsWith("{") || line.startsWith("#")) {
                continue;
            }
            
            //At this point of the loop it's clear we're appending text
            //So we check if there is a sender change (which requires a <hr>
            if (useHr && !currentSender.equals(previousSender)) {
            	html.append("<hr>\n\n");
            	previousSender = currentSender;
            }

            if (line.startsWith(">")) {
                String quote = line.substring(1).strip();
                if (!quote.isEmpty()) {
                    html.append("<blockquote>").append(format(quote)).append("</blockquote>\n\n");
                }
            } else {
                html.append("<p>").append(format(line)).append("</p>\n\n");
            }
        }        
        return html.toString();
    }

    private static String clean(String line) {
        line = URL.matcher(line).replaceAll("");
        line = DISCORD_EMOJI.matcher(line).replaceAll("");
        line = SHORTCODE.matcher(line).replaceAll("");
        line = EMOJI.matcher(line).replaceAll("");
        line = line.replace('\u201C', '"')				//takes care of differing " and ' symbols in the export
                .replace('\u201D', '"')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'');
        return line.replaceAll(" {2,}", " ").strip();
    }

    private static String format(String text) {
        // Escape characters that have a special meaning in HTML
        text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        text = BOLD_ITALIC.matcher(text).replaceAll("<strong><em>$1</em></strong>");
        text = BOLD.matcher(text).replaceAll("<strong>$1</strong>");
        text = UNDERLINE.matcher(text).replaceAll("<u>$1</u>");
        return ITALIC.matcher(text).replaceAll("<em>$1</em>");
    }
}