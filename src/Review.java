public class Review {
    private static final String[] LABELS = {"", "Very Dissatisfied", "Dissatisfied", "Ok", "Satisfied", "Very Satisfied"};

    private final Booking booking;
    private final int rating;
    private final String comment;

    public Review(Booking booking, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be 1-5.");
        this.booking = booking;
        this.rating = rating;
        this.comment = comment;
    }

    public int getRating()  {
        return rating;
    }
    public String  getComment() {
        return comment;
    }
    public Booking getBooking() {
        return booking;
    }

    @Override
    public String toString() {
        return String.format("Review by %s | Rating: %d (%s) | \"%s\"",
                booking.getMember().getName(), rating, LABELS[rating], comment);
    }
}
