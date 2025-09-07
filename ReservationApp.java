package reservation;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Online Reservation System – Console Java App
 * -------------------------------------------------
 * Features:
 *  - Login (simple in-memory users)
 *  - Reservation (auto-fetch train by number, choose class, date, from->to)
 *  - PNR generation
 *  - View / Cancel reservation by PNR (with confirmation)
 *  - Central in-memory database services (can be swapped with real DB later)
 *
 * Compile:  javac ReservationApp.java
 * Run:      java ReservationApp
 */
public class ReservationApp {
    public static void main(String[] args) {
        new ReservationApp().run();
    }

    private final Scanner in = new Scanner(System.in);
    private final AuthService auth = new AuthService();
    private final TrainService trainService = new TrainService();
    private final ReservationService reservationService = new ReservationService(trainService);

    private User currentUser;

    private void run() {
        banner();
        while (true) {
            if (currentUser == null) doLogin();
            showMainMenu();
        }
    }

    private void banner() {
        System.out.println("\n============================================");
        System.out.println("         ONLINE RESERVATION SYSTEM");
        System.out.println("============================================\n");
    }

    private void doLogin() {
        System.out.println("Login required.\n");
        while (currentUser == null) {
            System.out.print("Login ID: ");
            String login = in.nextLine().trim();
            System.out.print("Password: ");
            String pass = in.nextLine();

            Optional<User> maybe = auth.authenticate(login, pass);
            if (maybe.isPresent()) {
                currentUser = maybe.get();
                System.out.println("\nWelcome, " + currentUser.fullName() + "!\n");
            } else {
                System.out.println("Invalid credentials. Try again.\n");
            }
        }
    }

    private void showMainMenu() {
        System.out.println("Main Menu:");
        System.out.println(" 1) Make Reservation");
        System.out.println(" 2) Cancel Reservation");
        System.out.println(" 3) View My Reservation by PNR");
        System.out.println(" 4) List Trains");
        System.out.println(" 5) Logout");
        System.out.println(" 0) Exit");
        System.out.print("Select option: ");
        String choice = in.nextLine().trim();
        System.out.println();
        switch (choice) {
            case "1" -> doReservation();
            case "2" -> doCancellation();
            case "3" -> doViewByPNR();
            case "4" -> listTrains();
            case "5" -> { currentUser = null; System.out.println("Logged out.\n"); }
            case "0" -> { System.out.println("Goodbye!"); System.exit(0); }
            default -> System.out.println("Unknown option.\n");
        }
    }

    private void listTrains() {
        System.out.println("Available Trains:");
        for (Train t : trainService.listAll()) {
            System.out.printf(" %s  %-30s  From: %-12s To: %-12s%n",
                    t.number(), t.name(), t.from(), t.to());
        }
        System.out.println();
    }

    private void doReservation() {
        System.out.println("=== Reservation Form ===");
        String name = promptNonEmpty("Passenger Name");
        int age = promptInt("Age", 1, 120);
        String phone = promptNonEmpty("Contact Phone");

        Train train = null;
        while (train == null) {
            String trainNo = promptNonEmpty("Train Number (e.g., 12001)");
            train = trainService.findByNumber(trainNo);
            if (train == null) {
                System.out.println("Train not found. Use 'List Trains' to see options.\n");
            } else {
                System.out.println("Train Name auto-fetched: " + train.name());
            }
        }

        ClassType cls = selectClassType();
        String doj = promptDate("Date of Journey (YYYY-MM-DD)");
        String from = promptNonEmpty("From (Origin)");
        String to = promptNonEmpty("To (Destination)");

        System.out.println("\nPlease confirm your details:");
        System.out.println(" Name       : " + name);
        System.out.println(" Age        : " + age);
        System.out.println(" Phone      : " + phone);
        System.out.println(" Train No   : " + train.number());
        System.out.println(" Train Name : " + train.name());
        System.out.println(" Class      : " + cls);
        System.out.println(" DOJ        : " + doj);
        System.out.println(" From       : " + from);
        System.out.println(" To         : " + to);
        if (!confirm("Insert / Book now? (y/n) ")) {
            System.out.println("Reservation aborted.\n");
            return;
        }

        Reservation r = reservationService.createReservation(
                currentUser, name, age, phone, train, cls, doj, from, to
        );
        System.out.println("\nReservation successful!\nPNR: " + r.pnr());
        System.out.println("Use this PNR to view or cancel your ticket.\n");
    }

    private void doCancellation() {
        System.out.println("=== Cancellation Form ===");
        String pnr = promptNonEmpty("Enter PNR");
        Optional<Reservation> maybe = reservationService.findByPNR(pnr);
        if (maybe.isEmpty()) {
            System.out.println("No reservation found for this PNR.\n");
            return;
        }
        Reservation r = maybe.get();
        printReservation(r);
        if (!confirm("\nConfirm cancellation? (y/n) ")) {
            System.out.println("Cancellation aborted.\n");
            return;
        }
        reservationService.cancel(pnr);
        System.out.println("\nTicket cancelled. A cancellation receipt has been generated.\n");
    }

    private void doViewByPNR() {
        String pnr = promptNonEmpty("Enter PNR to view");
        Optional<Reservation> maybe = reservationService.findByPNR(pnr);
        if (maybe.isEmpty()) {
            System.out.println("No reservation found for this PNR.\n");
            return;
        }
        printReservation(maybe.get());
        System.out.println();
    }

    // ----------------------- helpers -----------------------

    private void printReservation(Reservation r) {
        System.out.println("\nReservation Details:");
        System.out.println(" PNR        : " + r.pnr());
        System.out.println(" Passenger  : " + r.passengerName() + " (" + r.passengerAge() + ")");
        System.out.println(" Phone      : " + r.passengerPhone());
        System.out.println(" Booked By  : " + r.bookedBy().username());
        System.out.println(" Train No   : " + r.train().number());
        System.out.println(" Train Name : " + r.train().name());
        System.out.println(" Class      : " + r.classType());
        System.out.println(" DOJ        : " + r.dateOfJourney());
        System.out.println(" From->To   : " + r.from() + " -> " + r.to());
        System.out.println(" Status     : " + r.status());
        System.out.println(" Booked At  : " + r.createdAt());
        if (r.status() == ReservationStatus.CANCELLED) {
            System.out.println(" Cancelled At: " + r.cancelledAt());
        }
    }

    private boolean confirm(String prompt) {
        System.out.print(prompt);
        String ans = in.nextLine().trim().toLowerCase(Locale.ROOT);
        return ans.startsWith("y");
    }

    private String promptNonEmpty(String label) {
        while (true) {
            System.out.print(label + ": ");
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Value cannot be empty. Try again.");
        }
    }

    private int promptInt(String label, int min, int max) {
        while (true) {
            System.out.print(label + ": ");
            String s = in.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException ex) {
                System.out.printf("Please enter an integer between %d and %d.%n", min, max);
            }
        }
    }

    private String promptDate(String label) {
        // Basic YYYY-MM-DD validation; adapt to java.time for stricter checks if needed
        while (true) {
            System.out.print(label + ": ");
            String s = in.nextLine().trim();
            if (s.matches("\\d{4}-\\d{2}-\\d{2}")) return s;
            System.out.println("Invalid format. Use YYYY-MM-DD.");
        }
    }

    private ClassType selectClassType() {
        System.out.println("Select Class Type:");
        ClassType[] vals = ClassType.values();
        for (int i = 0; i < vals.length; i++) {
            System.out.printf(" %d) %s%n", i + 1, vals[i]);
        }
        while (true) {
            System.out.print("Choice: ");
            String s = in.nextLine().trim();
            try {
                int idx = Integer.parseInt(s) - 1;
                if (idx >= 0 && idx < vals.length) return vals[idx];
            } catch (NumberFormatException ignored) {}
            System.out.println("Invalid choice. Try again.");
        }
    }
}

// ======================= domain models =======================

enum ClassType { SLEEPER, AC_2TIER, AC_3TIER, CHAIR_CAR, FIRST_AC }

enum ReservationStatus { BOOKED, CANCELLED }

record User(String username, String fullName) {}

record Train(String number, String name, String from, String to) {}

record Reservation(
        String pnr,
        User bookedBy,
        String passengerName,
        int passengerAge,
        String passengerPhone,
        Train train,
        ClassType classType,
        String dateOfJourney,
        String from,
        String to,
        ReservationStatus status,
        Date createdAt,
        Date cancelledAt
) {}

// ======================= services =======================

class AuthService {
    private final Map<String, String> passwordByUser = new HashMap<>();
    private final Map<String, User> users = new HashMap<>();

    public AuthService() {
        // seed a couple of users
        users.put("admin", new User("admin", "System Admin"));
        passwordByUser.put("admin", "admin123");

        users.put("user1", new User("user1", "Alice Kumar"));
        passwordByUser.put("user1", "password");
    }

    public Optional<User> authenticate(String username, String password) {
        if (password.equals(passwordByUser.get(username))) {
            return Optional.of(users.get(username));
        }
        return Optional.empty();
    }
}

class TrainService {
    private final Map<String, Train> trains = new LinkedHashMap<>();

    public TrainService() {
        // Seed some demo trains
        add(new Train("12001", "Shatabdi Express", "New Delhi", "Bhopal"));
        add(new Train("12627", "Karnataka Express", "New Delhi", "Bengaluru"));
        add(new Train("12301", "Rajdhani Express", "Howrah", "New Delhi"));
        add(new Train("11019", "Konark Express", "Mumbai CSMT", "Bhubaneswar"));
        add(new Train("22691", "Rajdhani Express", "Bengaluru", "Hazrat Nizamuddin"));
    }

    private void add(Train t) { trains.put(t.number(), t); }

    public Train findByNumber(String number) { return trains.get(number); }

    public Collection<Train> listAll() { return trains.values(); }
}

class ReservationService {
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final TrainService trainService;
    private final AtomicLong seq = new AtomicLong(1000000000L); // 10-digit start

    public ReservationService(TrainService trainService) {
        this.trainService = trainService;
    }

    public Reservation createReservation(
            User bookedBy,
            String passengerName,
            int passengerAge,
            String passengerPhone,
            Train train,
            ClassType classType,
            String dateOfJourney,
            String from,
            String to
    ) {
        String pnr = generatePNR();
        Reservation res = new Reservation(
                pnr, bookedBy, passengerName, passengerAge, passengerPhone,
                train, classType, dateOfJourney, from, to,
                ReservationStatus.BOOKED, new Date(), null
        );
        reservations.put(pnr, res);
        return res;
    }

    public Optional<Reservation> findByPNR(String pnr) {
        Reservation r = reservations.get(pnr);
        return Optional.ofNullable(r);
    }

    public void cancel(String pnr) {
        Reservation current = reservations.get(pnr);
        if (current == null) return;
        if (current.status() == ReservationStatus.CANCELLED) return;
        Reservation cancelled = new Reservation(
                current.pnr(), current.bookedBy(), current.passengerName(), current.passengerAge(), current.passengerPhone(),
                current.train(), current.classType(), current.dateOfJourney(), current.from(), current.to(),
                ReservationStatus.CANCELLED, current.createdAt(), new Date()
        );
        reservations.put(pnr, cancelled);
    }

    private String generatePNR() {
        // Simple numeric PNR; you could add date prefix or checksum as needed
        return String.valueOf(seq.getAndIncrement());
    }
}
