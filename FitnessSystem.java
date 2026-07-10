import java.util.*;
import java.io.*;

public class FitnessSystem {

    // ------------------------------- Structures -------------------------------
    static class Task {
        String name;
        int target, completed, points;
        boolean isCompleted;

        Task(String n, int t, int p) {
            name = n;
            target = t;
            points = p;
            completed = 0;
            isCompleted = false;
        }
    }

    static class Member {
        int id, age, attendanceCount = 0, totalPoints = 0, remainingTrialDays = 0;
        double bmi;
        String name, plan, trainer;
        boolean isRegular = false, isTrial = false;
        List<String> workoutPlan = new ArrayList<>();
        List<Task> weeklyTasks = new ArrayList<>();
    }

    static class Attendance {
        int memberID;
        String time;

        Attendance(int id, String t) {
            memberID = id;
            time = t;
        }
    }

    static class Supplement {
        int memberID, priority;
        String goal, supplement;
    }

    // ------------------------------- Subsystems -------------------------------
    static class MemberList {
        private final LinkedList<Member> members = new LinkedList<>();

        void add(Member m) {
            members.add(m);
            System.out.println("Member added successfully!");
        }

        LinkedList<Member> all() {
            return members;
        }

        Member find(int id) {
            for (Member m : members)
                if (m.id == id) return m;
            return null;
        }

        void remove(int id) {
            members.removeIf(m -> m.id == id);
        }

        void displayAll() {
            if (members.isEmpty()) {
                System.out.println("No members found.");
                return;
            }

            System.out.printf("%-6s%-15s%-5s%-8s%-15s%-15s%-10s%-10s%-10s%-10s%-10s%n",
                    "ID", "Name", "Age", "BMI", "Plan", "Trainer", "Attend",
                    "Regular?", "Trial?", "DaysLeft", "Points");

            System.out.println("----------------------------------------------------------------------------------------");

            for (Member m : members)
                System.out.printf("%-6d%-15s%-5d%-8.2f%-15s%-15s%-10d%-10s%-10s%-10d%d%n",
                        m.id, m.name, m.age, m.bmi, m.plan, m.trainer,
                        m.attendanceCount, (m.isRegular ? "Yes" : "No"),
                        (m.isTrial ? "Yes" : "No"), m.remainingTrialDays, m.totalPoints);
        }

        void addWorkout(int id, String ex) {
            Member m = find(id);
            if (m == null) {
                System.out.println("Member not found.");
                return;
            }
            m.workoutPlan.add(ex);
            System.out.println("Added \"" + ex + "\" to " + m.name + "'s workout plan.");
        }

        void showWorkout(int id) {
            Member m = find(id);
            if (m == null) {
                System.out.println("Member not found.");
                return;
            }
            System.out.println("Workout plan for " + m.name + ":");
            if (m.workoutPlan.isEmpty())
                System.out.println("- No exercises yet.");
            else
                for (int i = 0; i < m.workoutPlan.size(); i++)
                    System.out.println((i + 1) + ". " + m.workoutPlan.get(i));
        }

        void addTask(int id, Task t) {
            Member m = find(id);
            if (m == null) {
                System.out.println("Member not found.");
                return;
            }
            m.weeklyTasks.add(t);
            System.out.println("Task \"" + t.name + "\" added.");
        }

        void updateTask(int id, String name, int p) {
            Member m = find(id);
            if (m == null) {
                System.out.println("Member not found.");
                return;
            }
            for (Task t : m.weeklyTasks) {
                if (t.name.equals(name)) {
                    t.completed += p;
                    if (t.completed >= t.target) {
                        t.completed = t.target;
                        t.isCompleted = true;
                        m.totalPoints += t.points;
                        System.out.println("Task \"" + t.name + "\" completed! Points +" + t.points);
                    } else {
                        System.out.println("Progress: " + t.completed + "/" + t.target);
                    }
                    return;
                }
            }
            System.out.println("Task not found.");
        }

        void showTasks(int id) {
            Member m = find(id);
            if (m == null) {
                System.out.println("Member not found.");
                return;
            }
            System.out.println("Tasks for " + m.name + ":");
            if (m.weeklyTasks.isEmpty()) {
                System.out.println("No tasks assigned.");
                return;
            }
            for (Task t : m.weeklyTasks)
                System.out.println("- " + t.name + " | " + t.completed + "/" + t.target
                        + " | Pts " + t.points + " | Done: " + (t.isCompleted ? "Yes" : "No"));
        }
    }

    static class HashTable {
        private final Map<Integer, Member> table = new HashMap<>();

        void build(List<Member> l) {
            table.clear();
            for (Member m : l)
                table.put(m.id, m);
        }

        Member get(int id) {
            return table.get(id);
        }
    }

    static class QueueSystem {
        private final Queue<Attendance> q = new LinkedList<>();

        void checkIn(int id, String t) {
            q.add(new Attendance(id, t));
            System.out.println("        Member " + id + " checked in at " + t);
        }

        void checkOut() {
            if (q.isEmpty()) {
                System.out.println("No one to check out.");
                return;
            }
            Attendance a = q.poll();
            System.out.println("Member " + a.memberID + " checked out.");
        }

        void show() {
            if (q.isEmpty()) {
                System.out.println("No members currently checked in.");
                return;
            }
            System.out.println("Current Check-ins:");
            for (Attendance a : q)
                System.out.println("ID " + a.memberID + " | " + a.time);
        }
    }

    static class SupplementManager {
        // Lower priority number = higher priority (served first), matching the
        // original C++ comparator (1 = High, 3 = Low).
        private final PriorityQueue<Supplement> pq =
                new PriorityQueue<>(Comparator.comparingInt(s -> s.priority));

        void add(Supplement s) {
            pq.add(s);
            System.out.println("Supplement added!");
        }

        void serve() {
            if (pq.isEmpty()) {
                System.out.println("No supplements pending.");
                return;
            }
            Supplement s = pq.poll();
            System.out.println("Serve " + s.memberID + " (" + s.goal + ") - " + s.supplement);
        }

        void show() {
            if (pq.isEmpty()) {
                System.out.println("No supplement requests.");
                return;
            }
            List<Supplement> tmp = new ArrayList<>(pq);
            tmp.sort(Comparator.comparingInt(s -> s.priority));
            System.out.println("Pending Supplements:");
            for (Supplement s : tmp)
                System.out.println("Member " + s.memberID + " | " + s.goal
                        + " | " + s.supplement + " | P" + s.priority);
        }
    }

    static class History {
        private final Deque<String> s = new ArrayDeque<>();

        void push(String a) {
            s.push(a);
        }

        void undo() {
            if (s.isEmpty())
                System.out.println("Nothing to undo.");
            else {
                System.out.println("Undo: " + s.peek());
                s.pop();
            }
        }

        void show() {
            if (s.isEmpty()) {
                System.out.println("No history.");
                return;
            }
            System.out.println("Action History:");
            for (String item : s)
                System.out.println("- " + item);
        }
    }

    static class TrainerGraph {
        private final Map<String, List<String>> adj = new HashMap<>();

        void add(String t, String c) {
            adj.computeIfAbsent(t, k -> new ArrayList<>()).add(c);
        }

        void show(String t) {
            if (!adj.containsKey(t)) {
                System.out.println("No customers for " + t);
                return;
            }
            System.out.println("Customers under " + t + ":");
            for (String x : adj.get(t))
                System.out.println("- " + x);
        }
    }

    // ------------------------------- Instances -------------------------------
    private final MemberList members = new MemberList();
    private final HashTable hash = new HashTable();
    private final QueueSystem queueSys = new QueueSystem();
    private final SupplementManager supp = new SupplementManager();
    private final History history = new History();
    private final TrainerGraph trainers = new TrainerGraph();
    private final Scanner sc = new Scanner(System.in);

    // ------------------------------- Main Run -------------------------------
    public void run() {
        int choice;
        do {
            System.out.println("\n====== FITNESS MANAGEMENT SYSTEM ======");
            System.out.println("1. Add Member\n2. Display Members\n3. Search Member\n4. Delete Member");
            System.out.println("5. Member Check-in\n6. Member Check-out\n7. View Check-ins");
            System.out.println("8. Add Supplement Priority\n9. Serve Next Supplement\n10. View Supplement Queue");
            System.out.println("11. Undo Last Action\n12. View Action History\n13. Save to File");
            System.out.println("14. Display Regular Customers\n15. Display Customers by Trainer");
            System.out.println("16. Activate Trial Membership\n17. Check Trial Status\n18. Convert Trial to Full");
            System.out.println("19. Add Exercise to Workout Plan\n20. View Member Workout Plan");
            System.out.println("21. Add Weekly Task\n22. Update Task Progress\n23. View Weekly Tasks");
            System.out.println("0. Exit");
            System.out.println("---------------------------------------");
            System.out.print("Enter your choice: ");
            choice = readInt();
            System.out.println("---------------------------------------");

            switch (choice) {
                case 1:  addMember(); break;
                case 2:  members.displayAll(); break;
                case 3:  searchMember(); break;
                case 4:  deleteMember(); break;
                case 5:  memberCheckIn(); break;
                case 6:  queueSys.checkOut(); break;
                case 7:  queueSys.show(); break;
                case 8:  addSupplement(); break;
                case 9:  supp.serve(); break;
                case 10: supp.show(); break;
                case 11: history.undo(); break;
                case 12: history.show(); break;
                case 13: saveToFile(); break;
                case 14: showRegular(); break;
                case 15: showTrainerCustomers(); break;
                case 16: activateTrial(); break;
                case 17: checkTrial(); break;
                case 18: convertTrial(); break;
                case 19: addWorkout(); break;
                case 20: viewWorkout(); break;
                case 21: addTask(); break;
                case 22: updateTask(); break;
                case 23: viewTasks(); break;
                case 0:  System.out.println("Exiting program..."); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ------------------------------- Helpers -------------------------------
    private int readInt() {
        while (!sc.hasNextInt()) {
            sc.next(); // discard invalid token
        }
        return sc.nextInt();
    }

    private double readDouble() {
        while (!sc.hasNextDouble()) {
            sc.next();
        }
        return sc.nextDouble();
    }

    private String readLine() {
        return sc.nextLine();
    }

    // ------------------------------- Operations -------------------------------
    private void addMember() {
        Member m = new Member();
        sc.nextLine(); // consume leftover newline
        System.out.print("Enter ID: ");
        m.id = readInt();
        sc.nextLine();
        System.out.print("Enter Name: ");
        m.name = readLine();
        System.out.print("Enter Age: ");
        m.age = readInt();
        System.out.print("Enter BMI: ");
        m.bmi = readDouble();
        sc.nextLine();
        System.out.print("Enter Plan: ");
        m.plan = readLine();
        System.out.print("Enter Trainer: ");
        m.trainer = readLine();

        members.add(m);
        hash.build(members.all());
        trainers.add(m.trainer, m.name);
        history.push("Added " + m.name);
    }

    private void searchMember() {
        System.out.print("Enter ID: ");
        int id = readInt();
        hash.build(members.all());
        Member m = hash.get(id);
        if (m != null)
            System.out.println("Found: " + m.name + " (" + m.plan + ")");
        else
            System.out.println("Not found.");
    }

    private void deleteMember() {
        System.out.print("Enter ID to delete: ");
        int id = readInt();
        members.remove(id);
        hash.build(members.all());
        System.out.println("Member deleted.");
        history.push("Deleted ID " + id);
    }

    private void memberCheckIn() {
        System.out.print("Enter ID and Time: ");
        int id = readInt();
        String t = sc.next();
        queueSys.checkIn(id, t);

        hash.build(members.all());
        Member m = hash.get(id);
        if (m != null) {
            m.attendanceCount++;
            if (!m.isRegular && m.attendanceCount >= 8) {
                m.isRegular = true;
                System.out.println("        " + m.name + " is now a REGULAR MEMBER!");
                try (FileWriter fw = new FileWriter("regular_customers.txt", true)) {
                    fw.write(m.id + "," + m.name + "," + m.plan + ","
                            + m.attendanceCount + ",10%\n");
                } catch (IOException e) {
                    System.out.println("Error writing regular customer file: " + e.getMessage());
                }
            }
            if (m.isTrial) {
                m.remainingTrialDays--;
                if (m.remainingTrialDays <= 0) {
                    System.out.println("Trial expired for " + m.name);
                    m.isTrial = false;
                } else
                    System.out.println("Trial days left: " + m.remainingTrialDays);
            }
        }
        history.push("Checked in " + id);
    }

    private void addSupplement() {
        Supplement s = new Supplement();
        System.out.print("Enter Member ID: ");
        s.memberID = readInt();
        sc.nextLine();
        System.out.print("Enter Goal: ");
        s.goal = readLine();
        System.out.print("Enter Supplement: ");
        s.supplement = readLine();
        System.out.print("Priority (1=High, 3=Low): ");
        s.priority = readInt();

        supp.add(s);
        history.push("Added supplement " + s.memberID);
    }

    private void activateTrial() {
        System.out.print("Enter Member ID and Trial Days: ");
        int id = readInt();
        int days = readInt();
        hash.build(members.all());
        Member m = hash.get(id);
        if (m == null) {
            System.out.println("Member not found.");
            return;
        }
        m.isTrial = true;
        m.remainingTrialDays = days;
        System.out.println("Trial activated for " + m.name + " (" + days + " days)");
    }

    private void checkTrial() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        hash.build(members.all());
        Member m = hash.get(id);
        if (m == null) {
            System.out.println("Member not found.");
            return;
        }
        if (m.isTrial)
            System.out.println(m.name + " has " + m.remainingTrialDays + " trial days left.");
        else
            System.out.println("Not a trial member.");
    }

    private void convertTrial() {
        System.out.print("Enter Member ID to upgrade: ");
        int id = readInt();
        hash.build(members.all());
        Member m = hash.get(id);
        if (m != null && m.isTrial) {
            m.isTrial = false;
            m.plan = "Full";
            System.out.println("Trial converted to FULL membership for " + m.name + "!");
        } else
            System.out.println("Not a trial member.");
    }

    private void addWorkout() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        sc.nextLine();
        System.out.print("Enter Exercise: ");
        String ex = readLine();
        members.addWorkout(id, ex);
    }

    private void viewWorkout() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        members.showWorkout(id);
    }

    private void addTask() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        sc.nextLine();
        System.out.print("Enter Task Name: ");
        String n = readLine();
        System.out.print("Enter Target and Points: ");
        int t = readInt();
        int p = readInt();
        members.addTask(id, new Task(n, t, p));
    }

    private void updateTask() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        sc.nextLine();
        System.out.print("Enter Task Name: ");
        String n = readLine();
        System.out.print("Enter Progress: ");
        int prog = readInt();
        members.updateTask(id, n, prog);
    }

    private void viewTasks() {
        System.out.print("Enter Member ID: ");
        int id = readInt();
        members.showTasks(id);
    }

    private void showRegular() {
        System.out.println("===== REGULAR CUSTOMERS =====");
        try (BufferedReader br = new BufferedReader(new FileReader("regular_customers.txt"))) {
            String line;
            while ((line = br.readLine()) != null)
                System.out.println(line);
        } catch (IOException e) {
            // Matches original behavior: silently show nothing if file doesn't exist yet.
        }
    }

    private void showTrainerCustomers() {
        sc.nextLine();
        System.out.print("Enter Trainer Name: ");
        String t = readLine();
        trainers.show(t);
    }

    private void saveToFile() {
        try (FileWriter f = new FileWriter("members.txt")) {
            for (Member m : members.all())
                f.write(m.id + "," + m.name + "," + m.age + "," + m.bmi + ","
                        + m.plan + "," + m.trainer + "," + m.attendanceCount + ","
                        + m.isRegular + "," + m.isTrial + ","
                        + m.remainingTrialDays + "," + m.totalPoints + "\n");
            System.out.println("Members saved.");
        } catch (IOException e) {
            System.out.println("Error saving members: " + e.getMessage());
        }
    }

    // ------------------------------- MAIN -------------------------------
    public static void main(String[] args) {
        FitnessSystem app = new FitnessSystem();
        app.run();
    }
}