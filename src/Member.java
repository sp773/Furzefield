import java.util.ArrayList;
import java.util.List;

public class Member {
    private final int memberId;
    private final String name;
    private final List<Booking> bookings = new ArrayList<>();

    public Member(int memberId, String name) {
        this.memberId = memberId;
        this.name     = name;
    }

    public boolean hasConflict(Lesson lesson) {
        return bookings.stream()
                .filter(b -> b.getStatus() == Booking.Status.BOOKED
                          || b.getStatus() == Booking.Status.CHANGED)
                .anyMatch(b ->
                        b.getLesson().getWeekNumber() == lesson.getWeekNumber() &&
                        b.getLesson().getDay().equals(lesson.getDay()) &&
                        b.getLesson().getTimeSlot().equals(lesson.getTimeSlot()));
    }

    public boolean alreadyBooked(Lesson lesson) {
        return bookings.stream()
                .filter(b -> b.getStatus() == Booking.Status.BOOKED
                          || b.getStatus() == Booking.Status.CHANGED)
                .anyMatch(b -> b.getLesson().getLessonId().equals(lesson.getLessonId()));
    }

    public void addBooking(Booking b)    {
        bookings.add(b);
    }
    public int getMemberId() {
        return memberId;
    }
    public String getName(){
        return name;
    }
    public List<Booking> getBookings() {
        return bookings;
    }
    @Override
    public String toString() { return memberId + " - " + name; }
}
