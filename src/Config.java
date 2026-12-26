import java.nio.file.Path;

public final class Config {
	//final class prevents extension
	
	private static final String USAGE = "Usage: DiscordRPProcessor <input.txt> <optional: output.txt>\n"
			+ "add option --hr for <hr> elements between different user replies.";
	
	//final so they cannot be reassigned after creation
	private final Path input;
	private final Path output;
	private final boolean useHr;
	
	//accessors
	public Path input() {
		return input;
	}
	
	public Path output() {
		return output;
	}
	
	public boolean useHr() {
		return useHr;
	}
	
	//constructor takes args[] to parse and sets the instance variables
	public Config(String[] args) {
		
		Path input;
		boolean useHr = false;
		String outputName = "roleplayHTML.txt";
		boolean outputDefault = true;
		
		if (args.length < 1 || args.length > 3) {
			throw error("Unexpected number of arguments.");
		}
		
		//input must always be present as the first argument
		if (isValidFileExtension(args[0])) {
			input = Path.of(args[0]);
		} else {
			throw error ("Invalid input file extension.");
		}
		
		if (args.length == 1) {
			System.out.println("Using default output file name: " + outputName);
		}
		
		for (int i = 1; i < args.length; i++) {
			if (isOptionFlag(args[i])) {
				if (args[i].equals("--hr")) { //ever adding more? delegate to a separate option parser.
					useHr = true;
					continue;
				} else {
					throw error("Illegal option flag.");
				}
			}
			
			//argument is not an optionFlag, so it must be output.txt
			if (isValidFileExtension(args[i])) {
				outputName = args[i];
				outputDefault = false;
			} else {
				throw error ("Invalid output file name.");
			}
		}
		
		if (outputDefault) {
			System.out.println("Using default output file name: " + outputName);
		}
		
		//setting the actual Config variables
		this.input = input;
		this.useHr = useHr;
		this.output = Path.of(outputName);		
	}
	
	private static IllegalArgumentException error(String message) {
		return new IllegalArgumentException("ERROR: " + message + "\n" + USAGE);
	}
	
	private static boolean isValidFileExtension(String value) {
		return value.endsWith(".txt");
	}
	
	private static boolean isOptionFlag (String value) {
		return value.startsWith("--");
	}
}
