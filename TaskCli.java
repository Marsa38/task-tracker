import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class TaskCli {

    static final Path FILE = Path.of("tasks.json");
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    static final List<String> STATUSES = List.of("todo", "in-progress", "done");
    static final Pattern TASK = Pattern.compile(
            "\"id\":\\s*(\\d+),\\s*\"description\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\","
                    + "\\s*\"status\":\\s*\"([^\"]*)\",\\s*\"createdAt\":\\s*\"([^\"]*)\","
                    + "\\s*\"updatedAt\":\\s*\"([^\"]*)\"");

    static class Task {
        int id;
        String description, status, createdAt, updatedAt;

        Task(int id, String description, String status, String createdAt, String updatedAt) {
            this.id = id;
            this.description = description;
            this.status = status;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        String toJson() {
            return String.format("  {\"id\": %d, \"description\": \"%s\", \"status\": \"%s\", "
                    + "\"createdAt\": \"%s\", \"updatedAt\": \"%s\"}",
                    id, escape(description), status, createdAt, updatedAt);
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Usage: add \"description\" | list [todo|in-progress|done]");
            return;
        }
        List<Task> tasks = load();
        switch (args[0]) {
            case "add" -> add(tasks, args);
            case "list" -> list(tasks, args.length > 1 ? args[1] : null);
            case "update" -> update(tasks, args);
            case "delete" -> delete(tasks, args);
            case "mark-in-progress" -> mark(tasks, args, "in-progress");
            case "mark-done" -> mark(tasks, args, "done");
            default -> System.out.println("Usage: add | update | delete | list");
        }
    }

    static void add(List<Task> tasks, String[] args) throws IOException {
        if (args.length != 2 || args[1].isBlank()) {
            System.out.println("Usage: add \"description\"");
            return;
        }
        int id = tasks.stream().mapToInt(t -> t.id).max().orElse(0) + 1;
        String now = LocalDateTime.now().format(FMT);
        tasks.add(new Task(id, args[1], "todo", now, now));
        save(tasks);
        System.out.println("Task added successfully (ID: " + id + ")");
    }

    static void list(List<Task> tasks, String filter) {
        if (filter != null && !STATUSES.contains(filter)) {
            System.out.println("Unknown filter: " + filter + " (use: todo, in-progress, done)");
            return;
        }
        var shown = tasks.stream().filter(t -> filter == null || t.status.equals(filter)).toList();
        if (shown.isEmpty())
            System.out.println("No tasks found.");
        shown.forEach(t -> System.out.println(
                "[" + t.id + "] " + t.description + "  (" + t.status + ")  updated: " + t.updatedAt));
    }

    static Task find(List<Task> tasks, String idText) {
        try {
            int id = Integer.parseInt(idText);
            return tasks.stream().filter(t -> t.id == id).findFirst().orElseGet(() -> {
                System.out.println("Task with ID " + id + " not found.");
                return null;
            });
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID: " + idText);
            return null;
        }
    }

    static void update(List<Task> tasks, String[] args) throws IOException {
        if (args.length != 3 || args[2].isBlank()) {
            System.out.println("Usage: update <id> \"description\"");
            return;
        }
        Task t = find(tasks, args[1]);
        if (t == null)
            return;
        t.description = args[2];
        t.updatedAt = LocalDateTime.now().format(FMT);
        save(tasks);
        System.out.println("Task " + t.id + " updated successfully");
    }

    static void delete(List<Task> tasks, String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Usage: delete <id>");
            return;
        }
        Task t = find(tasks, args[1]);
        if (t == null)
            return;
        tasks.remove(t);
        save(tasks);
        System.out.println("Task " + t.id + " deleted successfully");
    }
    
    static void mark(List<Task> tasks, String[] args, String status) throws IOException {
        if (args.length != 2) {
            System.out.println("Usage: " + args[0] + " <id>");
            return;
        }
        Task t = find(tasks, args[1]);
        if (t == null)
            return;
        t.status = status;
        t.updatedAt = LocalDateTime.now().format(FMT);
        save(tasks);
        System.out.println("Task " + t.id + " marked as " + status);
    }
    // ---------- الملف ----------
    static List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(FILE))
            return tasks;
        Matcher m = TASK.matcher(Files.readString(FILE));
        while (m.find()) {
            tasks.add(new Task(Integer.parseInt(m.group(1)), unescape(m.group(2)),
                    m.group(3), m.group(4), m.group(5)));
        }
        return tasks;
    }

    static void save(List<Task> tasks) throws IOException {
        Files.writeString(FILE, tasks.stream().map(Task::toJson)
                .collect(Collectors.joining(",\n", "[\n", "\n]")));
    }

    static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                sb.append(next == 'n' ? '\n' : next);
            } else
                sb.append(c);
        }
        return sb.toString();
    }
}