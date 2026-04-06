import java.util.*;
import java.util.stream.Collectors;

public class FLC {
    private final List<Lesson>  lessons  = new ArrayList<>();
    private final List<Member>  members  = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public void addLesson(Lesson l) { lessons.add(l); }
    public void addMember(Member m) { members.add(m); }

    public List<Lesson> getLessonsByDay(String day) {
        return lessons.stream()
                .filter(l -> l.getDay().equalsIgnoreCase(day))
                .sorted(Comparator.comparingInt(Lesson::getWeekNumber)
                        .thenComparingInt(l -> slotOrder(l.getTimeSlot())))
                .collect(Collectors.toList());
    }

    public List<Lesson> getLessonsByExercise(String exercise) {
        return lessons.stream()
                .filter(l -> l.getExercise().equalsIgnoreCase(exercise))
                .sorted(Comparator.comparingInt(Lesson::getWeekNumber)
                        .thenComparingInt(l -> slotOrder(l.getTimeSlot())))
                .collect(Collectors.toList());
    }

    public String bookLesson(Member member, Lesson lesson) {
        if (member.alreadyBooked(lesson))
            return "ERROR: You already have a booking for this lesson.";
        if (member.hasConflict(lesson))
            return "ERROR: You already have a booking at this time slot.";
        if (!lesson.hasSpace())
            return "ERROR: This lesson is full (max 4 members).";

        Booking b = new Booking(member, lesson);
        lesson.addBooking(b);
        member.addBooking(b);
        bookings.add(b);
        return "SUCCESS: Booking confirmed!\n" + b;
    }

    public String changeBooking(Booking booking, Lesson newLesson) {
        if (booking.getStatus() == Booking.Status.CANCELLED)
            return "ERROR: Cannot change a cancelled booking.";
        if (booking.getStatus() == Booking.Status.ATTENDED)
            return "ERROR: Cannot change an already attended booking.";

        Member member = booking.getMember();
        Lesson oldLesson = booking.getLesson();

        if (newLesson.getLessonId().equals(oldLesson.getLessonId()))
            return "New lesson is the same as the current one.";
        if (!newLesson.hasSpace())
            return "New lesson is full.";

        boolean conflict = member.getBookings().stream()
                .filter(b -> b != booking)
                .filter(b -> b.getStatus() == Booking.Status.BOOKED
                          || b.getStatus() == Booking.Status.CHANGED)
                .anyMatch(b ->
                        b.getLesson().getWeekNumber() == newLesson.getWeekNumber() &&
                        b.getLesson().getDay().equals(newLesson.getDay()) &&
                        b.getLesson().getTimeSlot().equals(newLesson.getTimeSlot()));
        if (conflict) return "Time conflict with another booking.";
        oldLesson.removeBooking(booking);
        booking.setLesson(newLesson);
        booking.setStatus(Booking.Status.CHANGED);
        newLesson.addBooking(booking);

        return "SUCCESS: Booking #" + booking.getBookingId() + " changed to:\n" + booking;
    }
    public String cancelBooking(Booking booking) {
        if (booking.getStatus() == Booking.Status.CANCELLED)
            return "ERROR: Booking is already cancelled.";
        if (booking.getStatus() == Booking.Status.ATTENDED)
            return "ERROR: Cannot cancel an attended booking.";

        booking.getLesson().removeBooking(booking);
        booking.setStatus(Booking.Status.CANCELLED);
        return "SUCCESS: Booking #" + booking.getBookingId() + " cancelled. Place released.";
    }

    public String attendLesson(Booking booking, int rating, String comment) {
        if (booking.getStatus() == Booking.Status.CANCELLED)
            return "ERROR: Cannot attend a cancelled booking.";
        if (booking.getStatus() == Booking.Status.ATTENDED)
            return "ERROR: You have already attended this lesson.";

        booking.setStatus(Booking.Status.ATTENDED);
        if (!booking.getLesson().getBookings().contains(booking))
            booking.getLesson().addBooking(booking);

        Review r = new Review(booking, rating, comment);
        booking.getLesson().addReview(r);
        return "SUCCESS: Marked as attended.\n" + r;
    }

    public void printMonthlyLessonReport(int month) {
        System.out.println("\n====== MONTHLY LESSON REPORT - Month " + month + " ======");
        List<Lesson> monthLessons = lessons.stream()
                .filter(l -> l.getMonth() == month)
                .sorted(Comparator.comparingInt(Lesson::getWeekNumber)
                        .thenComparing(Lesson::getDay)
                        .thenComparingInt(l -> slotOrder(l.getTimeSlot())))
                .collect(Collectors.toList());

        if (monthLessons.isEmpty()) {
            System.out.println("No lessons found for month " + month + ".");
            return;
        }

        System.out.printf("  %-10s %-10s %-12s | %-8s | %s%n",
                "Day", "Time", "Exercise", "Attended", "Avg Rating");
        System.out.println("  " + "-".repeat(62));

        int weekNum = -1;
        for (Lesson l : monthLessons) {
            if (l.getWeekNumber() != weekNum) {
                weekNum = l.getWeekNumber();
                System.out.println("\n  Week " + weekNum + ":");
            }
            String rating = l.getAttendedCount() == 0 ? "N/A" :
                    String.format("%.1f", l.getAverageRating());
            System.out.printf("  %-10s %-10s %-12s | %-8d | %s%n",
                    l.getDay(), l.getTimeSlot(), l.getExercise(),
                    l.getAttendedCount(), rating);
        }
        System.out.println("\n" + "=".repeat(50));
    }

    public void printMonthlyChampionReport(int month) {
        System.out.println("\n====== MONTHLY CHAMPION REPORT - Month " + month + " ======");
        List<Lesson> monthLessons = lessons.stream()
                .filter(l -> l.getMonth() == month)
                .collect(Collectors.toList());

        if (monthLessons.isEmpty()) {
            System.out.println("No lessons found for month " + month + ".");
            return;
        }

        // Initialise all exercise types to 0 so every type appears
        Map<String, Double>  income   = new LinkedHashMap<>();
        Map<String, Integer> attended = new LinkedHashMap<>();
        for (Lesson l : monthLessons) {
            income.putIfAbsent(l.getExercise(),   0.0);
            attended.putIfAbsent(l.getExercise(), 0);
        }
        for (Lesson l : monthLessons) {
            income.merge(l.getExercise(),   l.getTotalIncome(),   Double::sum);
            attended.merge(l.getExercise(), l.getAttendedCount(), Integer::sum);
        }

        System.out.printf("  %-12s | %-10s | %s%n", "Exercise", "Attended", "Total Income");
        System.out.println("  " + "-".repeat(42));
        income.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-12s | %-10d | £%.2f%n",
                        e.getKey(), attended.get(e.getKey()), e.getValue()));

        String champion = income.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("N/A");
        System.out.println("\n  >>> CHAMPION: " + champion +
                " with £" + String.format("%.2f", income.getOrDefault(champion, 0.0)));
        System.out.println("=".repeat(50));
    }

    private int slotOrder(String slot) {
        if (slot.equals("Morning"))   return 0;
        if (slot.equals("Afternoon")) return 1;
        return 2;
    }

    public List<Lesson>  getLessons()  {
        return lessons;
    }
    public List<Member>  getMembers()  {
        return members;
    }
    public List<Booking> getBookings() {
        return bookings;
    }

    public Optional<Member>  findMember(int id)  {
        return members.stream().filter(m -> m.getMemberId() == id).findFirst();
    }
    public Optional<Lesson>  findLesson(String id) {
        return lessons.stream().filter(l -> l.getLessonId().equals(id)).findFirst();
    }
    public Optional<Booking> findBooking(int id) {
        return bookings.stream().filter(b -> b.getBookingId() == id).findFirst();
    }
}
