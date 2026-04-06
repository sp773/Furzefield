import java.util.*;

public class Main {

    static FLC flc = new FLC();
    static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        setupTimetable();
        setupMembers();
        setupData();
        mainMenu();
    }
    static void setupTimetable() {
        Map<String, Double> price = new HashMap<>();
        price.put("Yoga",       12.00);
        price.put("Zumba",      10.00);
        price.put("Aquacise",    9.00);
        price.put("Box Fit",    11.00);
        price.put("Body Blitz", 13.00);
        price.put("Pilates",    12.50);

        String[][] schedule = {
            {"1","1","Saturday","Yoga",       "Zumba",      "Box Fit"   },
            {"1","1","Sunday",  "Aquacise",   "Body Blitz", "Pilates"   },
            {"2","1","Saturday","Zumba",      "Aquacise",   "Yoga"      },
            {"2","1","Sunday",  "Box Fit",    "Pilates",    "Body Blitz"},
            {"3","1","Saturday","Body Blitz", "Yoga",       "Zumba"     },
            {"3","1","Sunday",  "Pilates",    "Box Fit",    "Aquacise"  },
            {"4","1","Saturday","Aquacise",   "Body Blitz", "Pilates"   },
            {"4","1","Sunday",  "Yoga",       "Zumba",      "Box Fit"   },
            {"5","2","Saturday","Pilates",    "Zumba",      "Aquacise"  },
            {"5","2","Sunday",  "Body Blitz", "Yoga",       "Box Fit"   },
            {"6","2","Saturday","Box Fit",    "Pilates",    "Yoga"      },
            {"6","2","Sunday",  "Zumba",      "Aquacise",   "Body Blitz"},
            {"7","2","Saturday","Yoga",       "Box Fit",    "Body Blitz"},
            {"7","2","Sunday",  "Aquacise",   "Zumba",      "Pilates"   },
            {"8","2","Saturday","Zumba",      "Yoga",       "Aquacise"  },
            {"8","2","Sunday",  "Box Fit",    "Body Blitz", "Pilates"   },
        };
        String[] slots = {"Morning", "Afternoon", "Evening"};
        String[] slotCodes = {"M", "A", "E"};
        for (String[] row : schedule) {
            int week  = Integer.parseInt(row[0]);
            int month = Integer.parseInt(row[1]);
            String day = row[2];
            String dayCd = day.equals("Saturday") ? "Sa" : "Su";
            for (int i = 0; i < 3; i++) {
                String ex = row[3 + i];
                String id = "W" + week + dayCd + slotCodes[i];
                flc.addLesson(new Lesson(id, ex, day, slots[i], week, month, price.get(ex)));
            }
        }
    }
    static void setupMembers() {
        String[][] data = {
            {"1","Alice Brown"},  {"2","Bob Smith"},    {"3","Carol White"},
            {"4","David Jones"},  {"5","Emma Davis"},   {"6","Frank Miller"},
            {"7","Grace Wilson"}, {"8","Henry Moore"},  {"9","Isla Taylor"},
            {"10","Jack Anderson"}
        };
        for (String[] d : data)
            flc.addMember(new Member(Integer.parseInt(d[0]), d[1]));
    }
    static void setupData() {
        String[][] bookings = {
            {"W1SaM","1"},{"W1SaM","2"},{"W1SaM","3"},
            {"W1SaA","4"},{"W1SaA","5"},
            {"W1SaE","6"},{"W1SaE","7"},
            {"W1SuM","1"},{"W1SuM","8"},
            {"W1SuA","2"},{"W1SuA","9"},
            {"W1SuE","3"},{"W1SuE","10"},
            {"W2SaM","4"},{"W2SaM","5"},{"W2SaM","6"},
            {"W2SaA","7"},{"W2SaA","8"},
            {"W2SaE","1"},{"W2SaE","9"},
            {"W2SuM","2"},{"W2SuM","10"},
            {"W2SuA","3"},{"W2SuA","4"},
            {"W2SuE","5"},{"W2SuE","6"},
            {"W3SaM","7"},{"W3SaM","8"},{"W3SaM","9"},
            {"W3SaA","10"},{"W3SaA","1"},
            {"W3SaE","2"},{"W3SaE","3"},
            {"W3SuM","4"},{"W3SuM","5"},
            {"W3SuA","6"},{"W3SuA","7"},
            {"W3SuE","8"},{"W3SuE","9"},
            {"W4SaM","10"},{"W4SaM","1"},{"W4SaM","2"},
            {"W4SaA","3"},{"W4SaA","4"},
            {"W4SaE","5"},{"W4SaE","6"},
            {"W4SuM","7"},{"W4SuM","8"},
            {"W4SuA","9"},{"W4SuA","10"},
            {"W4SuE","1"},{"W4SuE","2"},
        };
        for (String[] b : bookings)
            flc.findLesson(b[0]).ifPresent(l ->
                flc.findMember(Integer.parseInt(b[1])).ifPresent(m ->
                    flc.bookLesson(m, l)));
        Object[][] reviews = {
            {"W1SaM","1",5,"Wonderful yoga session, very relaxing!"},
            {"W1SaM","2",4,"Great instructor, good pace."},
            {"W1SaM","3",4,"Enjoyed it, will come again."},
            {"W1SaA","4",3,"Zumba was ok, a bit crowded."},
            {"W1SaA","5",5,"Loved the energy in this class!"},
            {"W1SaE","6",4,"Box Fit was intense but fun."},
            {"W1SaE","7",3,"Good workout, nothing special."},
            {"W1SuM","1",5,"Aquacise is so refreshing!"},
            {"W1SuM","8",4,"Really enjoyed the water workout."},
            {"W1SuA","2",4,"Body Blitz really pushed me."},
            {"W1SuA","9",3,"Decent session overall."},
            {"W1SuE","3",2,"Pilates was too slow for my taste."},
            {"W1SuE","10",4,"Good evening stretch session."},
            {"W2SaM","4",5,"Best Zumba class I have attended!"},
            {"W2SaM","5",4,"Really enjoyed the music and moves."},
            {"W2SaM","6",3,"Fun but a bit repetitive."},
            {"W2SaA","7",4,"Aquacise afternoon was refreshing."},
            {"W2SaA","8",5,"Loved every minute of it!"},
            {"W2SaE","1",5,"Yoga in the evening is perfect."},
            {"W2SaE","9",4,"Great way to end the day."},
            {"W2SuM","2",3,"Box Fit was average this week."},
            {"W2SuM","10",4,"Solid workout session."},
            {"W2SuA","3",4,"Pilates was well structured."},
            {"W2SuA","4",5,"Excellent instructor today!"},
            {"W2SuE","5",4,"Body Blitz evening session was great."},
            {"W2SuE","6",3,"Good but quite tiring."},
            {"W3SaM","7",5,"Body Blitz morning is a great start!"},
            {"W3SaM","8",4,"Challenging but rewarding."},
            {"W3SaM","9",3,"Tough session, needed more warm up."},
            {"W3SaA","10",3,"Yoga afternoon was decent."},
            {"W3SaA","1",4,"Felt very relaxed afterwards."},
            {"W3SaE","2",4,"Zumba evening was so much fun!"},
            {"W3SaE","3",5,"Best Zumba session yet!"},
            {"W3SuM","4",3,"Pilates was ok, nothing special."},
            {"W3SuM","5",4,"Good morning stretch routine."},
            {"W3SuA","6",5,"Box Fit afternoon was brilliant!"},
            {"W3SuA","7",4,"Really pushed myself today."},
            {"W3SuE","8",4,"Aquacise is always enjoyable."},
            {"W3SuE","9",5,"Loved the evening Aquacise session!"},
            {"W4SaM","10",4,"Morning Aquacise sets the tone."},
            {"W4SaM","1",5,"Fantastic start to the weekend!"},
            {"W4SaM","2",4,"Great instructor and atmosphere."},
            {"W4SaA","3",5,"Body Blitz afternoon was excellent!"},
            {"W4SaA","4",4,"Really felt the burn today."},
            {"W4SaE","5",3,"Pilates evening was relaxing."},
            {"W4SaE","6",4,"Good session to wind down."},
            {"W4SuM","7",4,"Yoga on Sunday morning is peaceful."},
            {"W4SuM","8",5,"Perfect way to start Sunday!"},
            {"W4SuA","9",3,"Zumba was ok, instructor was new."},
            {"W4SuA","10",4,"Enjoyed the afternoon Zumba."},
            {"W4SuE","1",5,"Box Fit evening - great end to the week!"},
            {"W4SuE","2",4,"Tough but very satisfying session."},
        };
        for (Object[] r : reviews) {
            String lessonId = (String) r[0];
            int memberId    = Integer.parseInt((String) r[1]);
            int rating      = (int) r[2];
            String comment  = (String) r[3];
            flc.findLesson(lessonId).ifPresent(l ->
                l.getBookings().stream()
                    .filter(b -> b.getMember().getMemberId() == memberId)
                    .findFirst()
                    .ifPresent(b -> flc.attendLesson(b, rating, comment)));
        }
    }

    static void mainMenu() {
        while (true) {
            System.out.println("\n============================================");
            System.out.println("   Furzefield Leisure Centre - Main Menu");
            System.out.println("============================================");
            System.out.println("1. Book a group exercise lesson");
            System.out.println("2. Change / Cancel a booking");
            System.out.println("3. Attend a lesson");
            System.out.println("4. Monthly lesson report");
            System.out.println("5. Monthly champion lesson type report");
            System.out.println("0. Exit");
            System.out.println("--------------------------------------------");
            System.out.print("Select option: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> bookLesson();
                case "2" -> changeOrCancel();
                case "3" -> attendLesson();
                case "4" -> monthlyLessonReport();
                case "5" -> monthlyChampionReport();
                case "0" -> { System.out.println("Goodbye!"); return; }
                default  -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    static void bookLesson() {
        System.out.println("\n--- Book a Group Exercise Lesson ---");
        Member member = selectMember();
        if (member == null) return;

        List<Lesson> list = browseTimetable();
        if (list == null || list.isEmpty()) return;
        System.out.println("\nAvailable lessons:");
        list.forEach(System.out::println);

        System.out.print("\nEnter Lesson ID to book (or 0 to go back): ");
        String id = sc.nextLine().trim();
        if (id.equals("0")) return;

        Lesson lesson = flc.findLesson(id).orElse(null);
        if (lesson == null) { System.out.println("Lesson not found."); return; }

        System.out.println(flc.bookLesson(member, lesson));
    }

    static void changeOrCancel() {
        System.out.println("\n--- Change / Cancel a Booking ---");
        Member member = selectMember();
        if (member == null) return;

        List<Booking> active = member.getBookings().stream()
                .filter(b -> b.getStatus() == Booking.Status.BOOKED
                          || b.getStatus() == Booking.Status.CHANGED)
                .collect(java.util.stream.Collectors.toList());

        if (active.isEmpty()) { System.out.println("No active bookings found."); return; }

        System.out.println("\nYour active bookings:");
        active.forEach(System.out::println);

        System.out.print("\nEnter Booking ID (or 0 to go back): ");
        int bid = readInt();
        if (bid == 0) return;

        Booking booking = active.stream().filter(b -> b.getBookingId() == bid).findFirst().orElse(null);
        if (booking == null) { System.out.println("Booking not found."); return; }

        System.out.println("\n  1. Change to a different lesson");
        System.out.println("  2. Cancel this booking");
        System.out.print("Select: ");
        String opt = sc.nextLine().trim();

        if (opt.equals("1")) {
            List<Lesson> list = browseTimetable();
            if (list == null || list.isEmpty()) return;
            list.forEach(System.out::println);

            System.out.print("\nEnter new Lesson ID (or 0 to go back): ");
            String newId = sc.nextLine().trim();
            if (newId.equals("0")) return;
            Lesson newLesson = flc.findLesson(newId).orElse(null);
            if (newLesson == null) { System.out.println("Lesson not found."); return; }
            System.out.println(flc.changeBooking(booking, newLesson));

        } else if (opt.equals("2")) {
            System.out.println(flc.cancelBooking(booking));
        } else {
            System.out.println("Invalid option.");
        }
    }
    static void attendLesson() {
        System.out.println("\n--- Attend a Lesson ---");
        Member member = selectMember();
        if (member == null) return;

        List<Booking> myBookings = member.getBookings().stream()
                .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
                .collect(java.util.stream.Collectors.toList());

        if (myBookings.isEmpty()) { System.out.println("No bookings found."); return; }

        System.out.println("\nYour bookings:");
        myBookings.forEach(System.out::println);

        System.out.println("\n(Only BOOKED or CHANGED bookings can be attended)");
        System.out.print("Enter Booking ID to attend (or 0 to go back): ");
        int bid = readInt();
        if (bid == 0) return;
        Booking booking = myBookings.stream()
                .filter(b -> b.getBookingId() == bid)
                .findFirst().orElse(null);
        if (booking == null) { System.out.println("Booking not found."); return; }

        if (booking.getStatus() == Booking.Status.ATTENDED) {
            System.out.println("You have already attended this lesson.");
            return;
        }
        System.out.print("Rating (1=Very Dissatisfied, 2=Dissatisfied, 3=Ok, 4=Satisfied, 5=Very Satisfied): ");
        int rating = readInt();
        if (rating < 1 || rating > 5) { System.out.println("Invalid rating. Must be 1-5."); return; }

        System.out.print("Write your review: ");
        String comment = sc.nextLine().trim();

        System.out.println(flc.attendLesson(booking, rating, comment));
    }

    static void monthlyLessonReport() {
        System.out.println("\n--- Monthly Lesson Report ---");
        System.out.print("Enter month number (1 or 2): ");
        int month = readInt();
        flc.printMonthlyLessonReport(month);
    }

    static void monthlyChampionReport() {
        System.out.println("\n--- Monthly Champion Lesson Type Report ---");
        System.out.print("Enter month number (1 or 2): ");
        int month = readInt();
        flc.printMonthlyChampionReport(month);
    }

    static Member selectMember() {
        System.out.println("\nMembers:");
        flc.getMembers().forEach(m -> System.out.println("  " + m));
        System.out.print("Enter Member ID (or 0 to go back): ");
        int id = readInt();
        if (id == 0) return null;
        Member m = flc.findMember(id).orElse(null);
        if (m == null) System.out.println("Member not found.");
        return m;
    }

    static List<Lesson> browseTimetable() {
        System.out.println("View timetable by:");
        System.out.println("  1. Day (Saturday / Sunday)");
        System.out.println("  2. Exercise type");
        System.out.print("Select: ");
        String opt = sc.nextLine().trim();
        if (opt.equals("1")) {
            System.out.print("Enter day (Saturday / Sunday): ");
            String day = sc.nextLine().trim();
            List<Lesson> list = flc.getLessonsByDay(day);
            if (list.isEmpty()) {
                System.out.println("No lessons found for that day.");
                return null;
            }
            return list;
        } else if (opt.equals("2")) {
            System.out.println("Exercises: Yoga, Zumba, Aquacise, Box Fit, Body Blitz, Pilates");
            System.out.print("Enter exercise name: ");
            String ex = sc.nextLine().trim();
            List<Lesson> list = flc.getLessonsByExercise(ex);
            if (list.isEmpty()) {
                System.out.println("No lessons found for that exercise.");
                return null;
            }
            return list;
        } else {
            System.out.println("Invalid option.");
            return null;
        }
    }

    static int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
