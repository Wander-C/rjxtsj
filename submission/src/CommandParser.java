import java.util.*;

public class CommandParser {

    private static final Set<String> VALID_COMMANDS = new HashSet<>(Arrays.asList(
            "MKDIR", "TOUCH", "LS", "INFO"
    ));

    public String parseAndExecute(FileSystem fs, String commandLine) {
        if (commandLine == null || commandLine.isEmpty()) {
            return null;
        }

        String[] parts = commandLine.split(" ");
        if (parts.length == 0) {
            return null;
        }

        String command = parts[0];

        // 未知命令直接忽略，不输出任何内容
        if (!VALID_COMMANDS.contains(command)) {
            return null;
        }

        switch (command) {
            case "MKDIR":
                if (parts.length >= 2) {
                    fs.mkdir(parts[1]);
                }
                return null;

            case "TOUCH":
                if (parts.length >= 3) {
                    int size = 0;
                    try {
                        size = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException e) {
                        size = 0;
                    }
                    fs.touch(parts[1], size);
                }
                return null;

            case "LS":
                if (parts.length >= 2) {
                    return fs.ls(parts[1]);
                }
                return null;

            case "INFO":
                if (parts.length >= 2) {
                    return fs.info(parts[1]);
                }
                return null;

            default:
                return null;
        }
    }
}