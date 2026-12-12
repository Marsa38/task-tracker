import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
        if (args.length == 0) {
            System.out.println("Usage: add | update | delete | list");
            return;
        }

        // تجربة مؤقتة لدالة save
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task(1, "Buy milk", "todo", "2026-12-13", "2026-12-13"));
        save(tasks);
        System.out.println("Saved to tasks.json");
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
}