import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Main {
	
	public static void main(String[] args) {
		
		try {
			Config config = new Config(args);
			String text = Files.readString(config.input(), StandardCharsets.UTF_8);
			String result = MarkdownConverter.toHtml(text, config.useHr());
			Files.writeString(config.output(), result);
		} catch (IllegalArgumentException e) {
			System.err.println(e.getMessage());
			System.exit(1);
		} catch (IOException e) {
			System.err.println("ERROR: file error: " + e.getMessage());
			System.exit(2);
		}
	}
}
