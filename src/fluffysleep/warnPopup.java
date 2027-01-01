package fluffysleep;

import com.google.gson.Gson;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

/**
 * date: 2027-01-01
 * @author Sovren
 */
public class warnPopup {
    private static Point mouseClickPoint; // Store initial mouse position on click

    private JDialog popup;
    private Timer timer;
    private int remainingSeconds;

    public void createWindow(Gson gson, int startSeconds){
        // Make sure no duplicate is created
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        if (popup != null) {
            popup.dispose();
            popup = null;
        }

        // Get time
        this.remainingSeconds = Math.max(0, startSeconds);


        popup = new JDialog((Frame) null, "BedtimeTimer", false);
        popup.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        popup.setUndecorated(true);
        popup.setType(Window.Type.UTILITY);
        popup.setAlwaysOnTop(true);

        // Load Corner Location
        Config loadedConfig = Config.loadFile(gson, new File(Config.configFile), false);
        String loadCorner = loadedConfig.getWarnWindowLocation();
        Corner targetCorner = Corner.valueOf(loadCorner);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
                BorderFactory.createEmptyBorder(5,15,5,15)
        ));
        content.setBackground(Color.LIGHT_GRAY);

        JLabel timeLabel = new JLabel(formatTime(remainingSeconds), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                super.paintComponent(g);
            }
        };
        timeLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        content.add(timeLabel, BorderLayout.CENTER);

        timer = new Timer(1000, e -> {
            remainingSeconds--;
            timeLabel.setText(formatTime(remainingSeconds));
            if (remainingSeconds <= 0){
                ((Timer) e.getSource()).stop();
                System.out.println("Timer has ended");
                timeLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
                timeLabel.setText("Go to bed!");
                timeLabel.setForeground(Color.RED);
                popup.pack();

                Result Location = getResult(popup, targetCorner);
                popup.setLocation(Location.x(), Location.y());
            }
        });
        timer.setInitialDelay(1000);

        // Make popup movable
        MouseAdapter dragAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Save mouse position relative to the window frame
                mouseClickPoint = e.getPoint();
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                // Calculate current screen coordinates minus click offset
                Point currentScreenLocation = e.getLocationOnScreen();
                popup.setLocation(
                        currentScreenLocation.x - mouseClickPoint.x,
                        currentScreenLocation.y - mouseClickPoint.y
                );
            }
        };
        popup.addMouseListener(dragAdapter);
        popup.addMouseMotionListener(dragAdapter);

        popup.add(content);
        popup.pack();
        // Set location of popup
        Result location = getResult(popup, targetCorner);
        popup.setLocation(location.x(), location.y());

        timer.start();
        popup.setVisible(true);
    }

    public enum Corner {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    private static Result getResult(JDialog popup, Corner corner) {
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration();
        Rectangle bounds = gc.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);

        int padding = 10; // Small gap from the screen edge

        int x = switch (corner){
            case TOP_LEFT, BOTTOM_LEFT -> bounds.x + insets.left + padding;
            case TOP_RIGHT, BOTTOM_RIGHT -> bounds.x + bounds.width - insets.right - popup.getWidth() - padding;
        };
        int y = switch (corner){
            case TOP_LEFT, TOP_RIGHT -> bounds.y + insets.top + padding;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> bounds.y + bounds.y + bounds.height - insets.bottom - popup.getHeight() - padding;
        };
        return new Result(x, y);
    }
    private record Result(int x, int y) {
    }

    private static String formatTime(int totalSeconds){
        // Hours? int hours = Math.max(0, totalSeconds) / 3600; and in return %02d: , hours
        int minutes = Math.max(0, totalSeconds) / 60;
        int seconds = Math.max(0, totalSeconds) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
