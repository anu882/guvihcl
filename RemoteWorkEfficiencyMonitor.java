import com.mongodb.client.*;
import org.bson.Document;
import java.util.Scanner;

public class RemoteWorkEfficiencyMonitor {

    // Node for Doubly Linked List
    static class EmployeeNode {
        String employeeId;
        String employeeName;
        double hoursWorked;
        int tasksCompleted;
        double productivityScore;
        EmployeeNode prev, next;

        EmployeeNode(String employeeId, String employeeName, double hoursWorked, int tasksCompleted, double productivityScore) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.hoursWorked = hoursWorked;
            this.tasksCompleted = tasksCompleted;
            this.productivityScore = productivityScore;
        }
    }

    // Doubly Linked List with MongoDB Integration
    static class EmployeeDLL {
        EmployeeNode head, tail;
        MongoCollection<Document> collection;

        EmployeeDLL(MongoCollection<Document> collection) {
            this.collection = collection;
        }

        // Load existing records
        void loadFromDatabase() {
            FindIterable<Document> docs = collection.find();
            for (Document doc : docs) {
                String id = doc.getString("employeeId");
                String name = doc.getString("employeeName");
                double hours = parseDouble(doc.get("hoursWorked"));
                int tasks = parseInt(doc.get("tasksCompleted"));
                double score = parseDouble(doc.get("productivityScore"));

                EmployeeNode newNode = new EmployeeNode(id, name, hours, tasks, score);
                if (head == null) head = tail = newNode;
                else {
                    tail.next = newNode;
                    newNode.prev = tail;
                    tail = newNode;
                }
            }
        }

        private int parseInt(Object obj) {
            if (obj instanceof Integer) return (Integer) obj;
            else if (obj instanceof String) return Integer.parseInt((String) obj);
            else return 0;
        }

        private double parseDouble(Object obj) {
            if (obj instanceof Double) return (Double) obj;
            else if (obj instanceof Integer) return ((Integer) obj).doubleValue();
            else if (obj instanceof String) return Double.parseDouble((String) obj);
            else return 0.0;
        }

        // Add employee efficiency record
        void addEmployee(String employeeId, String employeeName, double hoursWorked, int tasksCompleted, double productivityScore) {
            EmployeeNode newNode = new EmployeeNode(employeeId, employeeName, hoursWorked, tasksCompleted, productivityScore);
            if (head == null) head = tail = newNode;
            else {
                tail.next = newNode;
                newNode.prev = tail;
                tail = newNode;
            }

            Document doc = new Document("employeeId", employeeId)
                    .append("employeeName", employeeName)
                    .append("hoursWorked", hoursWorked)
                    .append("tasksCompleted", tasksCompleted)
                    .append("productivityScore", productivityScore);
            collection.insertOne(doc);
            System.out.println("✅ Employee record added successfully!");
        }

        // Display all employee records
        void displayAllEmployees() {
            if (head == null) {
                System.out.println("No employee records found.");
                return;
            }

            EmployeeNode current = head;
            System.out.println("\n--- Employee Efficiency Records ---");
            while (current != null) {
                System.out.printf("ID: %s | Name: %s | Hours Worked: %.2f | Tasks: %d | Productivity Score: %.2f%n",
                        current.employeeId, current.employeeName, current.hoursWorked, current.tasksCompleted, current.productivityScore);
                System.out.println("---------------------------------------------------------");
                current = current.next;
            }
        }

        // Search employee by ID
        EmployeeNode searchEmployee(String employeeId) {
            EmployeeNode current = head;
            while (current != null) {
                if (current.employeeId.equals(employeeId)) return current;
                current = current.next;
            }
            return null;
        }

        // Update employee record
        void updateEmployee(String employeeId, double newHours, int newTasks, double newScore) {
            EmployeeNode node = searchEmployee(employeeId);
            if (node != null) {
                node.hoursWorked = newHours;
                node.tasksCompleted = newTasks;
                node.productivityScore = newScore;

                collection.updateOne(
                        new Document("employeeId", employeeId),
                        new Document("$set", new Document("hoursWorked", newHours)
                                .append("tasksCompleted", newTasks)
                                .append("productivityScore", newScore))
                );
                System.out.println("✅ Employee record updated successfully!");
            } else {
                System.out.println("❌ Employee not found.");
            }
        }

        // Delete employee record
        void deleteEmployee(String employeeId) {
            EmployeeNode node = searchEmployee(employeeId);
            if (node != null) {
                if (node.prev != null) node.prev.next = node.next;
                if (node.next != null) node.next.prev = node.prev;
                if (node == head) head = node.next;
                if (node == tail) tail = node.prev;

                collection.deleteOne(new Document("employeeId", employeeId));
                System.out.println("✅ Employee record deleted successfully!");
            } else {
                System.out.println("❌ Employee not found.");
            }
        }

        // Calculate average productivity score
        void calculateAverageProductivity() {
            if (head == null) {
                System.out.println("No data to calculate productivity.");
                return;
            }

            double sum = 0;
            int count = 0;
            EmployeeNode current = head;
            while (current != null) {
                sum += current.productivityScore;
                count++;
                current = current.next;
            }

            double avg = sum / count;
            System.out.printf("📊 Average Productivity Score: %.2f (%d employees)%n", avg, count);
        }
    }

    // Main program
    public static void main(String[] args) {
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase database = mongoClient.getDatabase("remote_work_db");
        MongoCollection<Document> collection = database.getCollection("employee_efficiency");

        EmployeeDLL employeeList = new EmployeeDLL(collection);
        employeeList.loadFromDatabase();

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n--- Remote Work Efficiency Monitor ---");
            System.out.println("1. Add Employee Efficiency Record");
            System.out.println("2. Display All Employee Records");
            System.out.println("3. Search Employee by ID");
            System.out.println("4. Update Employee Record");
            System.out.println("5. Delete Employee Record");
            System.out.println("6. Calculate Average Productivity");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            while (!sc.hasNextInt()) {
                System.out.print("Invalid input. Enter a number: ");
                sc.next();
            }
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Employee ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter Employee Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Hours Worked: ");
                    double hours = sc.nextDouble();
                    System.out.print("Enter Tasks Completed: ");
                    int tasks = sc.nextInt();
                    System.out.print("Enter Productivity Score (0-100): ");
                    double score = sc.nextDouble();
                    sc.nextLine();
                    employeeList.addEmployee(id, name, hours, tasks, score);
                }
                case 2 -> employeeList.displayAllEmployees();
                case 3 -> {
                    System.out.print("Enter Employee ID to search: ");
                    String id = sc.nextLine();
                    EmployeeNode e = employeeList.searchEmployee(id);
                    if (e != null)
                        System.out.printf("✅ Found Employee:\nName: %s\nHours: %.2f\nTasks: %d\nScore: %.2f%n",
                                e.employeeName, e.hoursWorked, e.tasksCompleted, e.productivityScore);
                    else
                        System.out.println("❌ Employee not found.");
                }
                case 4 -> {
                    System.out.print("Enter Employee ID to update: ");
                    String id = sc.nextLine();
                    System.out.print("Enter new Hours Worked: ");
                    double hours = sc.nextDouble();
                    System.out.print("Enter new Tasks Completed: ");
                    int tasks = sc.nextInt();
                    System.out.print("Enter new Productivity Score (0-100): ");
                    double score = sc.nextDouble();
                    sc.nextLine();
                    employeeList.updateEmployee(id, hours, tasks, score);
                }
                case 5 -> {
                    System.out.print("Enter Employee ID to delete: ");
                    String id = sc.nextLine();
                    employeeList.deleteEmployee(id);
                }
                case 6 -> employeeList.calculateAverageProductivity();
                case 7 -> System.out.println("👋 Exiting...");
                default -> System.out.println("Invalid choice. Try again!");
            }
        } while (choice != 7);

        mongoClient.close();
        sc.close();
    }
}
