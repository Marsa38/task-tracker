import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class TaskCli {

    private static final Path FILE = Path.of("tasks.json");

    static class Task {
        int id;
        String description;
        String status;
        String createdAt;
        String updatedAt;

        Task(int id, String description, String status, String createdAt, String updatedAt) {
            this.id = id;
            this.description = description;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        String toJson() {
            return "  {\"id\": " + id
                    + ", \"description\": \"" + escape(description) + "\""
                    + ", \"status\": \"" + status + "\""
                    + ", \"createdAt\": \"" + createdAt + "\""
                    + ", \"updatedAt\": \"" + updatedAt + "\"}";
        }
    }

    public static void main(String[] args) throws IOException {
        List<Task> tasks = load();
        System.out.println("Loaded " + tasks.size() + " task(s)");
        for (Task t : tasks) {
            System.out.println(t.id + " - " + t.description);
        }
    }

    static void save(List<Task> tasks) throws IOException {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < tasks.size(); i++) {
            sb.append(tasks.get(i).toJson());
            if (i < tasks.size() - 1)
                sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        Files.writeString(FILE, sb.toString());
    }

    static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }


    static List<Task> load() throws IOException {
        if (!Files.exists(FILE)) {
            Files.writeString(FILE, "[]");
            return new ArrayList<>();
        }

        String json = Files.readString(FILE);
        List<Task> tasks = new ArrayList<>();

        Pattern p = Pattern.compile(
                "\\{\\s*\"id\"\\s*:\\s*(\\d+)\\s*,"
                        + "\\s*\"description\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"\\s*,"
                        + "\\s*\"status\"\\s*:\\s*\"([^\"]*)\"\\s*,"
                        + "\\s*\"createdAt\"\\s*:\\s*\"([^\"]*)\"\\s*,"
                        + "\\s*\"updatedAt\"\\s*:\\s*\"([^\"]*)\"\\s*\\}");

        Matcher m = p.matcher(json);
        while (m.find()) {
            tasks.add(new Task(
                    Integer.parseInt(m.group(1)),
                    unescape(m.group(2)),
                    m.group(3),
                    m.group(4),
                    m.group(5)));
        }
        return tasks;
    }

    static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                sb.append(next == 'n' ? '\n' : next);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}