package exam;
import java.util.*;

//---------------- CLASS 1: Main ----------------
public class ExamSystem {
 private static Scanner sc = new Scanner(System.in);
 private static User currentUser;

 public static void main(String[] args) {
     // Demo user
     currentUser = new User("user1", "1234", "Student", "student@mail.com");

     System.out.println("===== Welcome to Online Exam System =====");

     // Login
     if (!login()) return;

     // Menu
     boolean exit = false;
     while (!exit) {
         System.out.println("\n===== Main Menu =====");
         System.out.println("1. Update Profile");
         System.out.println("2. Update Password");
         System.out.println("3. Start Exam");
         System.out.println("4. Logout & Exit");
         System.out.print("Choose: ");
         int choice = sc.nextInt();
         sc.nextLine();

         switch (choice) {
             case 1 -> updateProfile();
             case 2 -> updatePassword();
             case 3 -> startExam();
             case 4 -> {
                 System.out.println("Session closed. Goodbye!");
                 exit = true;
             }
             default -> System.out.println("Invalid choice.");
         }
     }
 }

 private static boolean login() {
     System.out.print("Enter User ID: ");
     String id = sc.nextLine();
     System.out.print("Enter Password: ");
     String pwd = sc.nextLine();

     if (currentUser.getUserId().equals(id) && currentUser.getPassword().equals(pwd)) {
         System.out.println("✅ Login Successful! Welcome " + currentUser.getName());
         return true;
     } else {
         System.out.println("❌ Invalid login. Exiting...");
         return false;
     }
 }

 private static void updateProfile() {
     System.out.print("Enter new name: ");
     String name = sc.nextLine();
     System.out.print("Enter new email: ");
     String email = sc.nextLine();
     currentUser.setName(name);
     currentUser.setEmail(email);
     System.out.println("✅ Profile updated successfully.");
 }

 private static void updatePassword() {
     System.out.print("Enter old password: ");
     String oldPwd = sc.nextLine();
     if (!currentUser.getPassword().equals(oldPwd)) {
         System.out.println("❌ Wrong old password.");
         return;
     }
     System.out.print("Enter new password: ");
     String newPwd = sc.nextLine();
     currentUser.setPassword(newPwd);
     System.out.println("✅ Password updated successfully.");
 }

 private static void startExam() {
     Exam exam = new Exam();
     exam.start();
 }
}

//---------------- CLASS 2: User ----------------
class User {
 private String userId;
 private String password;
 private String name;
 private String email;

 public User(String userId, String password, String name, String email) {
     this.userId = userId;
     this.password = password;
     this.name = name;
     this.email = email;
 }

 public String getUserId() { return userId; }
 public String getPassword() { return password; }
 public String getName() { return name; }
 public String getEmail() { return email; }

 public void setPassword(String password) { this.password = password; }
 public void setName(String name) { this.name = name; }
 public void setEmail(String email) { this.email = email; }
}

//---------------- CLASS 3: Question ----------------
class Question {
 private String question;
 private String[] options;
 private int correctOption;

 public Question(String question, String[] options, int correctOption) {
     this.question = question;
     this.options = options;
     this.correctOption = correctOption;
 }

 public void display() {
     System.out.println(question);
     for (int i = 0; i < options.length; i++) {
         System.out.println((i + 1) + ". " + options[i]);
     }
 }

 public boolean checkAnswer(int ans) {
     return ans == correctOption;
 }
}

//---------------- CLASS 4: Exam ----------------
class Exam {
 private List<Question> questions;
 private int score;
 private static final int TIME_LIMIT = 30; // seconds

 public Exam() {
     questions = new ArrayList<>();
     loadQuestions();
 }

 private void loadQuestions() {
     questions.add(new Question("Which keyword is used to inherit a class in Java?",
             new String[]{"this", "super", "extends", "implements"}, 3));
     questions.add(new Question("Which of the following is not OOPs concept?",
             new String[]{"Polymorphism", "Abstraction", "Compilation", "Encapsulation"}, 3));
     questions.add(new Question("Which method is the entry point of Java program?",
             new String[]{"start()", "main()", "run()", "init()"}, 2));
 }

 public void start() {
     Scanner sc = new Scanner(System.in);
     score = 0;
     long startTime = System.currentTimeMillis();

     for (int i = 0; i < questions.size(); i++) {
         long elapsed = (System.currentTimeMillis() - startTime) / 1000;
         long remaining = TIME_LIMIT - elapsed;

         if (remaining <= 0) {
             System.out.println("\n⏰ Time is up! Auto submitting...");
             break;
         }

         System.out.println("\nQ" + (i + 1) + ": (Time left: " + remaining + "s)");
         questions.get(i).display();
         System.out.print("Your answer: ");
         int ans = sc.nextInt();

         if (questions.get(i).checkAnswer(ans)) {
             score++;
         }
     }
     System.out.println("\n===== Exam Finished =====");
     System.out.println("Your Score: " + score + "/" + questions.size());
 }
}
