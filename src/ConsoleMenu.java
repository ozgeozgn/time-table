import java.util.Scanner;

/**
 * Shows the main menu (Screen 1) and runs the option the coordinator selects.
 */
public class ConsoleMenu {

    private Scanner scanner;
    private DataLoader loader;
    private Scheduler scheduler;          // 0..1: created after the data is loaded
    private ReportPrinter printer;
    private EmailGenerator emailGenerator;

    public ConsoleMenu() {
        this.scanner = new Scanner(System.in);
        this.loader = new DataLoader();
        this.scheduler = null;
        this.printer = new ReportPrinter();
        this.emailGenerator = new EmailGenerator();
    }

    /** Shows the menu until the coordinator chooses 0 (FR-32, NFR-07). */
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("==================================================");
            System.out.println("   DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
            System.out.println("          Software Engineering Department");
            System.out.println("==================================================");
            System.out.println(" 1. Load input data");
            System.out.println(" 2. Generate timetable automatically");
            System.out.println(" 3. View timetable by year group");
            System.out.println(" 4. View all scheduled sessions");
            System.out.println(" 5. View unscheduled sessions and warnings");
            System.out.println(" 6. Modify / remove an assignment");
            System.out.println(" 7. Generate classroom request email");
            System.out.println(" 8. Save timetable to file");
            System.out.println(" 0. Exit");
            System.out.println("--------------------------------------------------");
            System.out.print("Select an option: ");

            if (!scanner.hasNextLine()) {   // input closed: stop without an error (NFR-02)
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": loadData(); break;
                case "2": generateTimetable(); break;
                case "3": viewYearTimetable(); break;
                case "4": viewAllSessions(); break;
                case "5": viewUnscheduled(); break;
                case "6": modifyAssignment(); break;
                case "7": createClassroomRequest(); break;
                case "8": saveTimetable(); break;
                case "0":
                    System.out.println("Goodbye.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option \"" + choice + "\". Please enter a number from 0 to 8.");
            }
            System.out.println();
        }
    }

    /** Screen 2: reads the input files and shows the counts and warnings (FR-01 – FR-07, FR-36 – FR-38). */
    private void loadData() {
        System.out.println("=== LOAD INPUT DATA ===");
        loader.loadAll("data");
        scheduler = null;   // a new data set needs a new timetable

        if (!loader.getCourses().isEmpty() || !loader.getInstructors().isEmpty()) {
            int mandatory = 0;
            for (SpecialRequest r : loader.getRequests()) {
                if (r.isMandatory()) {
                    mandatory++;
                }
            }
            int preferred = loader.getRequests().size() - mandatory;
            System.out.println("Reading data/courses.csv ........ " + loader.getCourses().size() + " courses loaded");
            System.out.println("Reading data/instructors.txt .... " + loader.getInstructors().size() + " instructors loaded");
            System.out.println("Reading data/rooms.csv .......... " + loader.getRooms().size() + " rooms loaded");
            System.out.println("Reading data/constraints.txt .... " + loader.getRequests().size() + " requests loaded ("
                    + mandatory + " mandatory, " + preferred + " preferred)");
        }

        if (!loader.getWarnings().isEmpty()) {
            System.out.println();
            System.out.println("WARNINGS:");
            for (String w : loader.getWarnings()) {
                System.out.println("  " + w);
            }
        }
        System.out.println();
        if (loader.getCourses().isEmpty()) {
            System.out.println("No courses loaded. Check the files in data/ and choose option 1 again.");
        } else {
            System.out.println("Data loaded with " + loader.getWarnings().size() + " warnings.");
        }
        System.out.print("Press Enter to return to the main menu...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        System.out.println();
    }

    /** Screen 3: runs the algorithm on the loaded data and shows the result of every session (FR-08 – FR-16). */
    private void generateTimetable() {
        if (loader.getCourses().isEmpty()) {
            System.out.println("No data loaded. Choose option 1 first.");
            return;
        }
        scheduler = new Scheduler(loader);   // a new run starts from an empty timetable
        scheduler.generate();
        printer.printSummary(scheduler);
        System.out.print("Press Enter to return to the main menu...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        System.out.println();
    }

    private void viewYearTimetable() {
        // TODO (code-v4): ask for a year group, then printer.printYearTimetable(...) (Screen 4)
        System.out.println("View timetable by year group: not implemented yet (planned for code-v4).");
    }

    private void viewAllSessions() {
        // TODO (code-v4): printer.printAllSessions(...)
        System.out.println("View all scheduled sessions: not implemented yet (planned for code-v4).");
    }

    private void viewUnscheduled() {
        // TODO (code-v4): printer.printUnscheduled(scheduler) (Screen 5)
        System.out.println("View unscheduled sessions and warnings: not implemented yet (planned for code-v4).");
    }

    private void modifyAssignment() {
        // TODO (code-v5): read session, day, start time and room; scheduler.modify(...) (Screen 6)
        System.out.println("Modify / remove an assignment: not implemented yet (planned for code-v5).");
    }

    private void createClassroomRequest() {
        // TODO (code-v6): choose a NO_ROOM session; emailGenerator.createDraft(...) and saveDraft(...) (Screen 7)
        System.out.println("Generate classroom request email: not implemented yet (planned for code-v6).");
    }

    private void saveTimetable() {
        // TODO (code-v6): printer.saveToFile(..., "output/timetable.csv") (FR-33)
        System.out.println("Save timetable to file: not implemented yet (planned for code-v6).");
    }
}
