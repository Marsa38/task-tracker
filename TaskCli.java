
public class TaskCli {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: add | update | delete | list");
            return;
        }

        String command = args[0];

        switch (command) {
            case "add" -> System.out.println("add: قريباً");
            case "list" -> System.out.println("list: قريباً");
            default -> System.out.println("Unknown command: " + command);
        }
    }
}