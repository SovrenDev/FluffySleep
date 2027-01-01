package fluffysleep;

import LogColors.LogColors;
import com.google.gson.Gson;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.StandardProtocolFamily;
import java.net.URL;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * date: 2026-12-30
 * @author Sovren
 */
public class Display {
    private final JFrame frame;
    public final String TITLE = "Fluffy Control Config Panel v" + Main.version;

    private Point mouseClickPoint; // Store initial mouse position on click
    // Color & fonts
    public static final Font menuFont = new Font("Monospaced", Font.BOLD, 12);
    public static final Color backgroundColor = new Color(0, 128, 128);
    public static final Color panelColor = new Color(174, 178, 188);

    public Display(Gson gson) {
        frame = new JFrame(TITLE);
        frame.setPreferredSize(new Dimension(364,394));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setUndecorated(true);
        frame.setResizable(true);

        // Icon
        URL resource = Display.class.getResource("/res/FluffyControlIcon.png");
        if (resource != null) {
            ImageIcon iconImage = new ImageIcon(resource);
            frame.setIconImage(iconImage.getImage());
        } else {
            System.err.println("Could not find IconImage");
        }

        //<editor-fold desc="Top Menu Bar">
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(panelColor);
        menuBar.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));

        JLabel label = new JLabel("  " + TITLE);
        label.setFont(menuFont);
        menuBar.add(label);

        menuBar.add(Box.createHorizontalGlue());

        JButton closeBtn = new JButton("-");
        closeBtn.setFont(menuFont);
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> {
            LogColors.printInfo("Program hidden");
            frame.setVisible(false);
        });
        menuBar.add(closeBtn);

        frame.setJMenuBar(menuBar);

        // Drag behavior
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
                frame.setLocation(
                        currentScreenLocation.x - mouseClickPoint.x,
                        currentScreenLocation.y - mouseClickPoint.y
                );
            }
        };
        menuBar.addMouseListener(dragAdapter);
        menuBar.addMouseMotionListener(dragAdapter);
        // </editor-fold>

        Config loadedConfig = Config.loadFile(gson, new File(Config.configFile), false);

        //<editor-fold desc="Main Panel">
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBackground(backgroundColor);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        frame.setContentPane(rootPanel);

        //<editor-fold desc="Application Settings">
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Display.panelColor);

        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Section Box
        JPanel formGroup = new JPanel(new GridBagLayout());
        formGroup.setBackground(Display.panelColor);
        TitledBorder groupBorder = BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED),
                " [ Application Settings ] "
        );
        groupBorder.setTitleFont(new Font("Monospaced", Font.BOLD, 12));
        formGroup.setBorder(groupBorder);

        // Bedtime config
        JLabel bedtimeLabel = createLabel("    Bedtime:");
        JTextField bedtimeField = createTextField("23,30");
        LocalTime bedtimeTime = loadedConfig.getBedtime();
        if (bedtimeTime != null) { // pre-selects the last selection
            bedtimeField.setText(bedtimeTime.toString());
        } else {
            bedtimeField.setText("09:00");
        }

        bedtimeField.addActionListener(e -> {
            String input = bedtimeField.getText().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            try{
                LocalTime validatedTime = LocalTime.parse(input, formatter);
                LogColors.printInfo("Time set: " + validatedTime);
            } catch (DateTimeException ex) {
                bedtimeField.setText("24-hour HH:mm format only!");
                LogColors.printWarn("Invalid format. 24-Hour HH:mm format only");
            }
        });

        // Wake up config
        JLabel wakeupLabel = createLabel("    Wake-up:");
        JTextField wakeupField = createTextField("9,0");
        LocalTime wakeupTime = loadedConfig.getWakeup();
        if (wakeupTime != null) { // pre-selects the last selection
            wakeupField.setText(wakeupTime.toString());
        } else {
            wakeupField.setText("09:00");
        }

        wakeupField.addActionListener(e -> {
            String input = wakeupField.getText().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            try{
                LocalTime validatedTime = LocalTime.parse(input, formatter);
                LogColors.printInfo("Time set: " + validatedTime);
            } catch (DateTimeException ex) {
                wakeupField.setText("24-hour HH:mm format only!");
                LogColors.printWarn("Invalid format. 24-Hour HH:mm format only");
            }
        });

        // Interface config
        JLabel interfaceTypeLabel = createLabel("    Network interface:");
        String[] check = {"Ethernet", "Wi-Fi"};
        JList<String> interfaceTypeList = new JList<>(check);
        interfaceTypeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        interfaceTypeList.setSelectedValue(loadedConfig.getINTERFACE_TYPE(), true); // pre-selects the last selection

        interfaceTypeList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                String strInterfaceType = interfaceTypeList.getSelectedValue();
                if(strInterfaceType != null) {
                    LogColors.printInfo("Selected Interface: " + strInterfaceType);
                    loadedConfig.setINTERFACE_TYPE(strInterfaceType); // Temp save
                }
            }
        });

        // Warn popup toggle
        JLabel warnWindowToggleLabel = createLabel("    Warn popup: ");
        Boolean[] warnWindowCheck = {true,false};

        JList<Boolean> warnWindowToggleList = new JList<>(warnWindowCheck);
        warnWindowToggleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        warnWindowToggleList.setSelectedValue(loadedConfig.isWarnWindow(), true); // pre-selects the last selection

        warnWindowToggleList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                Boolean strWarnWindow = warnWindowToggleList.getSelectedValue();
                if(strWarnWindow != null) {
                    LogColors.printInfo("Selected: " + strWarnWindow);
                    loadedConfig.setWarnWindow(strWarnWindow); // Temp save
                }
            }
        });

        // Warn popup location
        JLabel warnWindowLocationLabel = createLabel("    Warn popup location:");
        String[] warnWindowLocationCheck = {"TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT"};
        JList<String> warnWindowLocationList = new JList<>(warnWindowLocationCheck);
        warnWindowLocationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        warnWindowLocationList.setSelectedValue(loadedConfig.getWarnWindowLocation(), true); // pre-selects the last selection

        warnWindowLocationList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                String strWindowLocation = warnWindowLocationList.getSelectedValue();
                if(strWindowLocation != null) {
                    LogColors.printInfo("Set warn window location to " + strWindowLocation);
                    loadedConfig.setWarnWindowLocation(strWindowLocation); // Temp save
                }
            }
        });

        addFormRow(formGroup, 0, bedtimeLabel, bedtimeField);
        addFormRow(formGroup, 1, wakeupLabel, wakeupField);
        addFormRow(formGroup, 2, interfaceTypeLabel, interfaceTypeList);
        addFormRow(formGroup, 3, warnWindowToggleLabel, warnWindowToggleList);
        addFormRow(formGroup, 4, warnWindowLocationLabel, warnWindowLocationList);
        mainPanel.add(formGroup, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setBackground(Display.panelColor);
        JButton saveButton = createButton("[Save]");
        saveButton.addActionListener(e -> {
            // Save code here then ->
            boolean canSave = true;

            String input = bedtimeField.getText().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            try{
                LocalTime validatedTime = LocalTime.parse(input, formatter);
                LogColors.printInfo("Time set: " + validatedTime);
                loadedConfig.setBedtime(validatedTime);
            } catch (DateTimeException ex) {
                bedtimeField.setText("24-hour HH:mm format only!");
                LogColors.printWarn("Invalid format. 24-Hour HH:mm format only");
                canSave = false;
            }
            String input2 = wakeupField.getText().trim();
            try{
                LocalTime validatedTime = LocalTime.parse(input2, formatter);
                LogColors.printInfo("Time set: " + validatedTime);
                loadedConfig.setWakeup(validatedTime);
            } catch (DateTimeException ex) {
                wakeupField.setText("24-hour HH:mm format only!");
                LogColors.printWarn("Invalid format. 24-Hour HH:mm format only");
                canSave = false;
            }
            // Actual save
            if (canSave){
                String jsonOutput = gson.toJson(loadedConfig);
                Config.writeToFile(new File(Config.configFile), jsonOutput);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid format.","Warning", JOptionPane.ERROR_MESSAGE);
            }
        });


        JButton quitButton = createButton("[Quit]");
        quitButton.addActionListener(e -> {
            System.out.printf("%nQuitting program...%n");
            System.exit(0);
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(quitButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        rootPanel.add(mainPanel, BorderLayout.CENTER);
        //</editor-fold>

        frame.pack();

        startSocketServer(frame);
    }

    public void show() {
        // GUI Setup
        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel");
        } catch (Exception e) {
            // Fallback to cross-platform Metal if Motif isn't supported
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
        // Launch Game
        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    public static void startSocketServer(JFrame frame) {
        new Thread(() -> {
            try {
                UnixDomainSocketAddress address =
                        UnixDomainSocketAddress.of("/tmp/fluffysleep.sock");
                try (ServerSocketChannel server =
                             ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
                    Files.deleteIfExists(Path.of("/tmp/fluffysleep.sock"));
                    server.bind(address);

                    while (true) {
                        try (SocketChannel client = server.accept()) {
                            ByteBuffer buffer = ByteBuffer.allocate(100);
                            client.read(buffer);

                            String command = new String(
                                    buffer.array(), 0, buffer.position()
                            ).trim();
                            if (command.equals("show")) {
                                SwingUtilities.invokeLater(() -> {
                                    frame.setVisible(true);
                                    frame.setState(JFrame.NORMAL);
                                    frame.toFront();
                                    LogColors.printInfo("Showing Config Window");
                                });
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "socket-listener").start();
    }

    // Format for formGroup
    private static void addFormRow(JPanel panel, int row, JComponent label, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(4, 10, 4, 10); // Top, Left, Bottom, Right padding
        gbc.anchor = GridBagConstraints.NORTHWEST; // Keep labels aligned with the top of their JLists

        // Left column (Label)
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(label, gbc);

        // Right column (Field / List)
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Display.menuFont);
        label.setForeground(Color.BLACK);
        return label;
    }

    private JTextField createTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(Display.menuFont);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
        return field;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Display.menuFont);
        button.setBackground(Display.panelColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}