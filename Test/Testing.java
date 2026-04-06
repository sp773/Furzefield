import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Testing {

    FLC    flc;
    Member alice;
    Member bob;
    Member carol;
    Member david;
    Lesson yoga;    // Week1, Month1, Saturday Morning,   Yoga,     £12.00
    Lesson zumba;   // Week1, Month1, Saturday Afternoon, Zumba,    £10.00
    Lesson boxFit;  // Week1, Month1, Saturday Evening,   Box Fit,  £11.00
    Lesson aqua;    // Week1, Month1, Sunday   Morning,   Aquacise, £9.00

    @BeforeEach
    void setUp() {
        flc   = new FLC();
        alice = new Member(1, "Alice");
        bob   = new Member(2, "Bob");
        carol = new Member(3, "Carol");
        david = new Member(4, "David");
        flc.addMember(alice);
        flc.addMember(bob);
        flc.addMember(carol);
        flc.addMember(david);

        yoga   = new Lesson("L1", "Yoga",     "Saturday", "Morning",   1, 1, 12.00);
        zumba  = new Lesson("L2", "Zumba",    "Saturday", "Afternoon", 1, 1, 10.00);
        boxFit = new Lesson("L3", "Box Fit",  "Saturday", "Evening",   1, 1, 11.00);
        aqua   = new Lesson("L4", "Aquacise", "Sunday",   "Morning",   1, 1,  9.00);
        flc.addLesson(yoga);
        flc.addLesson(zumba);
        flc.addLesson(boxFit);
        flc.addLesson(aqua);
    }

    @Test
    void testBookLesson() {
        // Successful booking
        String result = flc.bookLesson(alice, yoga);
        assertTrue(result.startsWith("SUCCESS"), "Booking should succeed");
        assertEquals(Booking.Status.BOOKED, alice.getBookings().get(0).getStatus());
        assertEquals(1, yoga.getActiveCount());

        // Duplicate booking blocked
        String duplicate = flc.bookLesson(alice, yoga);
        assertTrue(duplicate.startsWith("ERROR"), "Duplicate booking should be blocked");
        assertEquals(1, yoga.getActiveCount()); // count unchanged

        // Fill lesson to capacity then try one more
        flc.bookLesson(bob,   yoga);
        flc.bookLesson(carol, yoga);
        flc.bookLesson(david, yoga);
        Member extra = new Member(5, "Eve");
        String full = flc.bookLesson(extra, yoga);
        assertTrue(full.startsWith("ERROR"), "Booking a full lesson should be blocked");
        assertEquals(4, yoga.getActiveCount());
    }

    @Test
    void testChangeAndCancelBooking() {
        flc.bookLesson(alice, yoga);
        Booking booking   = alice.getBookings().get(0);
        int originalId    = booking.getBookingId();

        String changeResult = flc.changeBooking(booking, zumba);
        assertTrue(changeResult.startsWith("SUCCESS"), "Change should succeed");
        assertEquals(originalId, booking.getBookingId(), "Booking ID must stay the same");
        assertEquals(Booking.Status.CHANGED, booking.getStatus());
        assertEquals(0, yoga.getActiveCount(),  "Old lesson should have 0 active bookings");
        assertEquals(1, zumba.getActiveCount(), "New lesson should have 1 active booking");

        // Cancel the booking
        String cancelResult = flc.cancelBooking(booking);
        assertTrue(cancelResult.startsWith("SUCCESS"), "Cancel should succeed");
        assertEquals(Booking.Status.CANCELLED, booking.getStatus());
        assertEquals(0, zumba.getActiveCount(), "Cancelled lesson should release the place");
        assertTrue(zumba.hasSpace(), "Lesson should have space after cancellation");
    }

    @Test
    void testAttendLesson() {
        flc.bookLesson(alice, yoga);
        Booking booking = alice.getBookings().get(0);

        // Attend and write review
        String result = flc.attendLesson(booking, 5, "Loved it!");
        assertTrue(result.startsWith("SUCCESS"), "Attend should succeed");
        assertEquals(Booking.Status.ATTENDED, booking.getStatus());
        assertEquals(1, yoga.getAttendedCount());
        assertEquals(5.0, yoga.getAverageRating(), 0.01);

        // Cannot attend the same booking twice
        String again = flc.attendLesson(booking, 3, "Again?");
        assertTrue(again.startsWith("ERROR"), "Attending twice should be blocked");
        assertEquals(5.0, yoga.getAverageRating(), 0.01); // rating unchanged

        // Cannot attend a cancelled booking
        flc.bookLesson(bob, zumba);
        Booking bobBooking = bob.getBookings().get(0);
        flc.cancelBooking(bobBooking);
        String cancelled = flc.attendLesson(bobBooking, 4, "Should fail");
        assertTrue(cancelled.startsWith("ERROR"), "Attending a cancelled booking should be blocked");
    }

    @Test
    void testMonthlyLessonReportData() {
        // Book and attend two members with different ratings
        flc.bookLesson(alice, yoga);
        flc.bookLesson(bob,   yoga);
        Booking b1 = alice.getBookings().get(0);
        Booking b2 = bob.getBookings().get(0);
        flc.attendLesson(b1, 4, "Good session");
        flc.attendLesson(b2, 2, "Not great");

        // Book carol but do NOT attend
        flc.bookLesson(carol, yoga);

        // Attended count = 2 (alice + bob), not 3
        assertEquals(2, yoga.getAttendedCount(), "Only attended members should be counted");
        // Average = (4 + 2) / 2 = 3.0
        assertEquals(3.0, yoga.getAverageRating(), 0.01, "Average rating should be 3.0");

        // A lesson with no attendees should show 0 attended and 0.0 rating
        assertEquals(0, zumba.getAttendedCount());
        assertEquals(0.0, zumba.getAverageRating(), 0.01);
    }

    @Test
    void testMonthlyChampionReportData() {
        // Attend 3 Yoga sessions → 3 × £12 = £36
        flc.bookLesson(alice, yoga);
        flc.bookLesson(bob,   yoga);
        flc.bookLesson(carol, yoga);
        flc.attendLesson(alice.getBookings().get(0), 5, "Amazing!");
        flc.attendLesson(bob.getBookings().get(0),   4, "Good!");
        flc.attendLesson(carol.getBookings().get(0), 3, "Ok");

        // Book Zumba but do NOT attend → income should be £0
        flc.bookLesson(david, zumba);

        // Attend 1 Box Fit → 1 × £11 = £11
        Member eve = new Member(5, "Eve");
        flc.addMember(eve);
        flc.bookLesson(eve, boxFit);
        flc.attendLesson(eve.getBookings().get(0), 4, "Fun!");

        assertEquals(36.00, yoga.getTotalIncome(),   0.01, "Yoga income should be £36");
        assertEquals(0.00,  zumba.getTotalIncome(),  0.01, "Zumba income should be £0 (not attended)");
        assertEquals(11.00, boxFit.getTotalIncome(), 0.01, "Box Fit income should be £11");


        assertTrue(yoga.getTotalIncome() > boxFit.getTotalIncome(),
                "Yoga should have higher income than Box Fit");
        assertTrue(yoga.getTotalIncome() > zumba.getTotalIncome(),
                "Yoga should have higher income than Zumba");
    }
}
