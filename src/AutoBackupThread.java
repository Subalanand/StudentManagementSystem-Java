public class AutoBackupThread extends Thread {
    private final StudentManager studentManager;
    private final long intervalMillis;
    private volatile boolean running = true;

    public AutoBackupThread(StudentManager studentManager, long intervalMillis) {
        super("Student-Auto-Backup");
        this.studentManager = studentManager;
        this.intervalMillis = intervalMillis;
        setDaemon(true);
    }

    public void stopBackup() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalMillis);
                if (running) {
                    studentManager.backup();
                }
            } catch (InterruptedException e) {
                if (!running) {
                    return;
                }
            } catch (Exception e) {
                System.err.println("Auto-backup failed: " + e.getMessage());
            }
        }
    }
}
