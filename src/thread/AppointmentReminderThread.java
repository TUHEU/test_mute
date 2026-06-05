package thread;

import dao.AppointmentDAO;
import dao.NotificationDAO;
import model.Appointment;
import model.Notification;
import javafx.application.Platform;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class AppointmentReminderThread {

    // ScheduledExecutorService runs a task on a fixed timer
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ReminderDaemon");
        t.setDaemon(true); // daemon = stops automatically when app closes
        return t;
    });

    private final AppointmentDAO  apptDAO  = new AppointmentDAO();
    private final NotificationDAO notifDAO = new NotificationDAO();

    // Keeps track of which appointments already got a reminder (avoids duplicates)
    private final Set<Integer> alreadyReminded = new HashSet<>();

    // Callback to update the JavaFX UI when a reminder fires
    private Consumer<String> onReminder;

    public void setOnReminder(Consumer<String> callback) {
        this.onReminder = callback;
    }

    // Start the background timer - runs checkReminders() every 60 seconds
    public void start() {
        scheduler.scheduleAtFixedRate(
            this::checkReminders,
            0,            // start immediately
            60,           // repeat every 60 seconds
            TimeUnit.SECONDS
        );
        System.out.println("Reminder thread started.");
    }

    // Stop the timer when app closes
    public void stop() {
        scheduler.shutdownNow();
        System.out.println("Reminder thread stopped.");
    }

    // This runs every 60 seconds in the background
    private void checkReminders() {
        try {
            // Ask the database: any appointments in the next 30 minutes?
            List<Appointment> upcoming = apptDAO.findReminderCandidates(30);

            for (Appointment a : upcoming) {
                // Skip if we already sent a reminder for this appointment
                if (alreadyReminded.contains(a.getId())) continue;
                alreadyReminded.add(a.getId());

                String message = "Appointment with " + a.getDoctorName() +
                                 " at " + a.getAppointmentTime() + " is in ~30 minutes!";

                // Save notification to database
                Notification n = new Notification();
                n.setUserId(1); // default to admin
                n.setTitle("Appointment Reminder");
                n.setMessage(message);
                n.setType("APPOINTMENT_REMINDER");
                notifDAO.insert(n);

                // Update the JavaFX screen safely using Platform.runLater
                // (background threads cannot touch the UI directly)
                if (onReminder != null) {
                    final String msg = message;
                    Platform.runLater(() -> onReminder.accept(msg));
                }
            }
        } catch (Exception e) {
            System.out.println("Reminder thread error: " + e.getMessage());
        }
    }
}
