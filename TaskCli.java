import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class TaskCli {

    private static final Path FILE = Path.of("tasks.json");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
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
        if (args.length == 0) {
            System.out.println("Usage: add | update | delete | list");
            return;
        }

        List<Task> tasks = load();

        switch (args[0]) {
            case "add" -> {
                if (args.length != 2) {
                    System.out.println("Usage: add \"description\"");
                    return;
                }
                add(tasks, args[1]);
            }
            case "list" -> list(tasks, args.length > 1 ? args[1] : null);
            default -> System.out.println("Unknown command: " + args[0]);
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

    static void add(List<Task> tasks, String description) throws IOException {
        if (description.isBlank()) {
            System.out.println("Description cannot be empty.");
            return;
        }
        int id = tasks.stream().mapToInt(t -> t.id).max().orElse(0) + 1;
        String now = LocalDateTime.now().format(FMT);
        tasks.add(new Task(id, description, "todo", now, now));
        save(tasks);
        System.out.println("Task added successfully (ID: " + id + ")");
    }

    static void list(List<Task> tasks, String filter) {
        if (filter != null && !filter.equals("todo")
                && !filter.equals("in-progress") && !filter.equals("done")) {
            System.out.println("Unknown filter: " + filter + " (use: todo, in-progress, done)");
            return;
        }

        int count = 0;
        for (Task t : tasks) {
            if (filter == null || t.status.equals(filter)) {
                System.out.println("[" + t.id + "] " + t.description
                        + "  (" + t.status + ")  updated: " + t.updatedAt);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No tasks found.");
        }
    }
}