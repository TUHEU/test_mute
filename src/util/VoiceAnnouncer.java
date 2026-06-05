package util;

/**
 * Text-to-speech utility — appointment reminders ONLY.
 * Uses PowerShell on Windows, 'say' on macOS, espeak on Linux.
 *
 * Call VoiceAnnouncer.setMuted(true) to silence all speech.
 * The muted state persists for the entire session.
 */
public class VoiceAnnouncer {

    // ── Mute state ────────────────────────────────────────────────────────────
    private static volatile boolean muted = false;

    public static void setMuted(boolean mute) { muted = mute; }
    public static boolean isMuted()           { return muted; }
    public static void toggleMute()           { muted = !muted; }

    /**
     * Speak an appointment reminder. Silently skipped when muted.
     */
    public static void speakAppointment(String text) {
        if (muted) return;
        String clean = text.replaceAll("[^a-zA-Z0-9 .,!?:@]", "");
        speak(clean);
    }

    private static void speak(String text) {
        new Thread(() -> {
            try {
                String os = System.getProperty("os.name", "").toLowerCase();
                ProcessBuilder pb;

                if (os.contains("win")) {
                    String script =
                            "Add-Type -AssemblyName System.Speech;" +
                            "$s = New-Object System.Speech.Synthesis.SpeechSynthesizer;" +
                            "$s.SelectVoiceByHints('Male');" +
                            "$s.Speak('" + text.replace("'", "") + "');";
                    pb = new ProcessBuilder("powershell", "-NoProfile", "-Command", script);
                } else if (os.contains("mac")) {
                    pb = new ProcessBuilder("say", "-v", "Alex", text);
                } else {
                    pb = new ProcessBuilder("espeak", "-v", "en+m3", "-s", "140", text);
                }

                pb.redirectErrorStream(true);
                pb.start().waitFor();
            } catch (Exception e) {
                System.out.println("VoiceAnnouncer: could not speak — " + e.getMessage());
            }
        }, "voice-appointment-thread").start();
    }
}
