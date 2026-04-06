public class Booking {
    public enum Status { BOOKED, CHANGED, CANCELLED, ATTENDED }

    private static int counter = 1;
    private final int bookingId;
    private final Member member;
    private Lesson lesson;
    private Status status;

    public Booking(Member member, Lesson lesson) {
        this.bookingId = counter++;
        this.member = member;
        this.lesson = lesson;
        this.status = Status.BOOKED;
    }

    public int     getBookingId() {
        return bookingId;
    }
    public Member  getMember()    {
        return member;
    }
    public Lesson  getLesson()    {
        return lesson;
    }
    public Status  getStatus()    {
        return status;
    }

    public void setLesson(Lesson l) {
        this.lesson = l;
    }
    public void setStatus(Status s) {
        this.status = s;
    }

    @Override
    public String toString() {
        return String.format("Booking#%d | %-15s | [%s] Week%d %s %s - %s | Status: %s",
                bookingId, member.getName(),
                lesson.getLessonId(), lesson.getWeekNumber(),
                lesson.getDay(), lesson.getTimeSlot(), lesson.getExercise(),
                status);
    }
}
