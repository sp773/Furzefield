import java.util.ArrayList;
import java.util.List;

public class Lesson {
    public static final int MAX_CAPACITY = 4;

    private final String lessonId;
    private final String exercise;
    private final String day;
    private final String timeSlot;
    private final int weekNumber;
    private final int month;
    private final double price;

    private final List<Booking> bookings = new ArrayList<>();
    private final List<Review>  reviews  = new ArrayList<>();

    public Lesson(String lessonId, String exercise, String day, String timeSlot,
                  int weekNumber, int month, double price) {
        this.lessonId   = lessonId;
        this.exercise   = exercise;
        this.day        = day;
        this.timeSlot   = timeSlot;
        this.weekNumber = weekNumber;
        this.month      = month;
        this.price      = price;
    }

    public boolean hasSpace() {
        long active = bookings.stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .count();
        return active < MAX_CAPACITY;
    }

    public void addBooking(Booking b){
        bookings.add(b);
    }
    public void removeBooking(Booking b){
        bookings.remove(b);
    }
    public void addReview(Review r){
        reviews.add(r);
    }
    public double getTotalIncome() {
        long attended = bookings.stream()
                .filter(b -> b.getStatus() == Booking.Status.ATTENDED).count();
        return attended * price;
    }

    public double getAverageRating() {
        return reviews.isEmpty() ? 0 :
                reviews.stream().mapToInt(Review::getRating).average().orElse(0);
    }

    public int getAttendedCount() {
        return (int) bookings.stream()
                .filter(b -> b.getStatus() == Booking.Status.ATTENDED).count();
    }

    public int getActiveCount() {
        return (int) bookings.stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED).count();
    }

    public String getLessonId(){
        return lessonId;
    }
    public String getExercise(){
        return exercise;
    }
    public String getDay(){
        return day;
    }
    public String getTimeSlot(){
        return timeSlot;
    }
    public int getWeekNumber(){
        return weekNumber;
    }
    public int getMonth(){
        return month;
    }
    public List<Booking> getBookings() {
        return bookings;
    }
    @Override
    public String toString() {
        return String.format("[%s] Week%d %s %s - %-12s | £%.2f | Booked: %d/%d",
                lessonId, weekNumber, day, timeSlot, exercise,
                price, getActiveCount(), MAX_CAPACITY);
    }
}
