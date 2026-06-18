import javax.swing.*;
import java.awt.*;
import java.util.*;

// Base Person class
class Person {
    protected String name, email, password;
    public Person(String name, String email, String password) {
        this.name = name; this.email = email; this.password = password;
    }
}

// User class
class User extends Person {
    private java.util.List<Booking> bookings = new ArrayList<>();
    private Set<String> preferredGenres = new HashSet<>();

    public User(String name, String email, String password) {
        super(name, email, password);
    }

    public void addBooking(Booking booking) {
        bookings.add(booking);
        preferredGenres.add(booking.getMovie().getGenre());
    }

    public java.util.List<Booking> getBookings() { return bookings; }
    public Set<String> getPreferredGenres() { return preferredGenres; }
}

// Admin class
class Admin extends Person {
    public Admin(String name, String email, String password) {
        super(name, email, password);
    }
}

// Movie class
class Movie {
    private String title, genre, language;
    private double rating;
    private Map<String, Boolean> seats = new LinkedHashMap<>();

    public Movie(String title, String genre, double rating, String language) {
        this.title = title; this.genre = genre; this.rating = rating; this.language = language;
        // Seat map
        String[] rows = {"A", "B"};
        for (String row : rows) {
            for (int i = 1; i <= 5; i++) {
                seats.put(row + i, false);
            }
        }
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getLanguage() { return language; }
    public double getRating() { return rating; }
    public Map<String, Boolean> getSeats() { return seats; }

    @Override
    public String toString() {
        return title + " (" + genre + ", " + language + ", " + rating + ")";
    }
}

// Booking class 
class Booking {
    private Movie movie;
    private String showTime;
    private java.util.List<String> selectedSeats;
    private String theatre;
    private String paymentMethod;
    private double totalAmount;

    public Booking(Movie movie, String showTime, java.util.List<String> selectedSeats,
                   String theatre, String paymentMethod, double totalAmount) {
        this.movie = movie;
        this.showTime = showTime;
        this.selectedSeats = selectedSeats;
        this.theatre = theatre;
        this.paymentMethod = paymentMethod;
        this.totalAmount = totalAmount;
    }

    public Movie getMovie() { return movie; }

    @Override
    public String toString() {
        return "🎬 Movie: " + movie.getTitle() + "\nTheatre: " + theatre +
                "\nShow Time: " + showTime + "\nSeats: " + selectedSeats +
                "\nPayment Method: " + paymentMethod +
                "\nTotal Paid: ₹" + totalAmount;
    }
}

// Recommendation System
class RecommendationSystem {
    public static java.util.List<Movie> recommend(User user, java.util.List<Movie> allMovies) {
        java.util.List<Movie> rec = new ArrayList<>();
        for (Movie m : allMovies)
            if (user.getPreferredGenres().contains(m.getGenre())) rec.add(m);
        if (rec.isEmpty()) {
            allMovies.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
            return allMovies.subList(0, Math.min(3, allMovies.size()));
        }
        return rec;
    }
}

// GUI
public class MovieBookingGUI extends JFrame {
    private java.util.List<User> users = new ArrayList<>();
    private java.util.List<Movie> movies = new ArrayList<>();
    private Admin admin = new Admin("Admin", "admin@movie.com", "admin123");
    private User currentUser;

    public MovieBookingGUI() {
        setTitle("🎟 Movie Ticket Booking System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        preloadMovies();
        showWelcomeScreen();
    }

    // Welcome Screen
    private void showWelcomeScreen() {
        getContentPane().removeAll();
        setLayout(new GridLayout(5, 1, 10, 10));

        JLabel title = new JLabel("🎬 Movie Ticket Booking & Recommendation System", JLabel.CENTER);
        JButton register = new JButton("Register");
        JButton userLogin = new JButton("Login as User");
        JButton adminLogin = new JButton("Login as Admin");
        JButton exit = new JButton("Exit");

        add(title); add(register); add(userLogin); add(adminLogin); add(exit);

        register.addActionListener(e -> registerUser());
        userLogin.addActionListener(e -> userLogin());
        adminLogin.addActionListener(e -> adminLogin());
        exit.addActionListener(e -> System.exit(0));

        revalidate(); repaint();
    }

    // Register User
    private void registerUser() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] fields = {"Name:", name, "Email:", email, "Password:", pass};
        int res = JOptionPane.showConfirmDialog(this, fields, "Register", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            users.add(new User(name.getText(), email.getText(), new String(pass.getPassword())));
            JOptionPane.showMessageDialog(this, "Registration Successful!");
        }
    }

    // User Login
    private void userLogin() {
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] fields = {"Email:", email, "Password:", pass};
        int res = JOptionPane.showConfirmDialog(this, fields, "User Login", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            for (User u : users)
                if (u.email.equals(email.getText()) && u.password.equals(new String(pass.getPassword()))) {
                    currentUser = u;
                    showUserMenu();
                    return;
                }
            JOptionPane.showMessageDialog(this, "Invalid Credentials!");
        }
    }

     //  Admin Login
    private void adminLogin() {
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] fields = {"Email:", email, "Password:", pass};
        int res = JOptionPane.showConfirmDialog(this, fields, "Admin Login", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (email.getText().equals(admin.email) && new String(pass.getPassword()).equals(admin.password)) {
                showAdminMenu();
            } else JOptionPane.showMessageDialog(this, "Invalid Admin Login!");
        }
    }



    // User Menu
    private void showUserMenu() {
        getContentPane().removeAll();
        setLayout(new GridLayout(6, 1, 10, 10));

        JLabel title = new JLabel("Welcome, " + currentUser.name, JLabel.CENTER);
        JButton viewMovies = new JButton("View Movies");
        JButton bookTicket = new JButton("Book Ticket");
        JButton viewBookings = new JButton("View Bookings");
        JButton recs = new JButton("Recommendations");
        JButton logout = new JButton("Logout");

        add(title); add(viewMovies); add(bookTicket); add(viewBookings); add(recs); add(logout);

        viewMovies.addActionListener(e -> displayMovies());
        bookTicket.addActionListener(e -> bookTicket());
        viewBookings.addActionListener(e -> showBookings());
        recs.addActionListener(e -> showRecommendations());
        logout.addActionListener(e -> showWelcomeScreen());

        revalidate(); repaint();
    }

    // Admin Menu
    private void showAdminMenu() {
        getContentPane().removeAll();
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel title = new JLabel("Admin Panel", JLabel.CENTER);
        JButton addMovie = new JButton("Add Movie");
        JButton viewMovies = new JButton("View Movies");
        JButton back = new JButton("Logout");

        add(title); add(addMovie); add(viewMovies); add(back);

        addMovie.addActionListener(e -> addMovie());
        viewMovies.addActionListener(e -> displayMovies());
        back.addActionListener(e -> showWelcomeScreen());

        revalidate(); repaint();
    }

    // Display Movies
    private void displayMovies() {
        StringBuilder sb = new StringBuilder();
        for (Movie m : movies) sb.append(m).append("\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Available Movies", JOptionPane.INFORMATION_MESSAGE);
    }

    // Book Ticket (UPDATED)
    private void bookTicket() {
        String[] titles = movies.stream().map(Movie::getTitle).toArray(String[]::new);
        String selected = (String) JOptionPane.showInputDialog(this, "Choose a movie:", "Book Ticket",
                JOptionPane.PLAIN_MESSAGE, null, titles, titles[0]);
        if (selected == null) return;

        Movie movie = movies.stream().filter(m -> m.getTitle().equals(selected)).findFirst().orElse(null);

        // Theatre selection
        String[] theatres = {"PVR Cinemas", "Omaxe Mall", "Grand Venice Mall", "Cinepolis"};
        String theatre = (String) JOptionPane.showInputDialog(this, "Select Theatre:", "Choose Theatre",
                JOptionPane.PLAIN_MESSAGE, null, theatres, theatres[0]);
        if (theatre == null) return;

        // Seat selection
        JPanel seatPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        Map<String, JCheckBox> seatBoxes = new HashMap<>();
        for (Map.Entry<String, Boolean> entry : movie.getSeats().entrySet()) {
            JCheckBox seat = new JCheckBox(entry.getKey());
            seat.setEnabled(!entry.getValue());
            seatBoxes.put(entry.getKey(), seat);
            seatPanel.add(seat);
        }
        int res = JOptionPane.showConfirmDialog(this, seatPanel, "Select Seats", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        java.util.List<String> selectedSeats = new ArrayList<>();
        for (String seatID : seatBoxes.keySet())
            if (seatBoxes.get(seatID).isSelected()) {
                selectedSeats.add(seatID);
                movie.getSeats().put(seatID, true);
            }

        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No seats selected!");
            return;
        }

        String show = JOptionPane.showInputDialog("Enter Show Time (e.g., 7:00 PM):");

        // Payment selection
        String[] payments = {"Credit/Debit Card", "UPI", "Cash"};
        String payment = (String) JOptionPane.showInputDialog(this, "Select Payment Method:", "Payment",
                JOptionPane.PLAIN_MESSAGE, null, payments, payments[0]);

        // Student discount
        double price = selectedSeats.size() * 200;
        String studentID = JOptionPane.showInputDialog("Enter Student ID (optional for 10% discount):");
        if (studentID != null && !studentID.trim().isEmpty()) {
            price *= 0.9;
            JOptionPane.showMessageDialog(this, "10% Student Discount Applied!");
        }

        Booking booking = new Booking(movie, show, selectedSeats, theatre, payment, price);
        currentUser.addBooking(booking);
        JOptionPane.showMessageDialog(this, " Booking Confirmed!\n" + booking);
    }

    // Show Bookings
    private void showBookings() {
        if (currentUser.getBookings().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bookings yet!");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Booking b : currentUser.getBookings()) sb.append(b).append("\n\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Your Bookings", JOptionPane.INFORMATION_MESSAGE);
    }

    // Recommendations
    private void showRecommendations() {
        java.util.List<Movie> rec = RecommendationSystem.recommend(currentUser, movies);
        StringBuilder sb = new StringBuilder("Recommended Movies:\n");
        for (Movie m : rec) sb.append("- ").append(m).append("\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Recommendations", JOptionPane.INFORMATION_MESSAGE);
    }

    // Add Movie
    private void addMovie() {
        JTextField title = new JTextField();
        JTextField genre = new JTextField();
        JTextField rating = new JTextField();
        JTextField lang = new JTextField();
        Object[] fields = {"Title:", title, "Genre:", genre, "Rating:", rating, "Language:", lang};
        int res = JOptionPane.showConfirmDialog(this, fields, "Add Movie", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            movies.add(new Movie(title.getText(), genre.getText(), Double.parseDouble(rating.getText()), lang.getText()));
            JOptionPane.showMessageDialog(this, "Movie Added Successfully!");
        }
    }

    // Preload movies
    private void preloadMovies() {
        movies.add(new Movie("Inception", "Sci-Fi", 8.8, "English"));
        movies.add(new Movie("3 Idiots", "Comedy", 8.5, "Hindi"));
        movies.add(new Movie("Avengers", "Action", 8.4, "English"));
        movies.add(new Movie("Bahubali", "Action", 8.0, "Telugu"));
        movies.add(new Movie("Yeh Jawaani Hai Deewani", "Romance", 8.9, "Hindi"));
        movies.add(new Movie("Om Shanti Om", "Romantic/Musical", 8.9, "Hindi"));
        movies.add(new Movie("Sitaramam", "Romantic", 8.9, "Hindi"));
        movies.add(new Movie("Shinchan Spicy Kasukabe dancers", "Animation", 7.5, "Hindi"));
        

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieBookingGUI().setVisible(true));
    }
}
