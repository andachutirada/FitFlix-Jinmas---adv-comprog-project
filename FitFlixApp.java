// FitFlixApp.java
// FitFlix — Watch Movies While You Work Out
// Design Patterns: Factory Method + Decorator + Observer
//
// HOW TO RUN:
//   javac *.java
//   java FitFlixApp

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class FitFlixApp extends JFrame {

    // ── Colour palette ────────────────────────────────
    private static final Color C_BG      = new Color(15,  15,  20);
    private static final Color C_SURFACE = new Color(24,  24,  32);
    private static final Color C_CARD    = new Color(32,  32,  44);
    private static final Color C_BORDER  = new Color(55,  55,  75);
    private static final Color C_RED     = new Color(229, 57,  53);
    private static final Color C_REDHOV  = new Color(183, 28,  28);
    private static final Color C_GREEN   = new Color(56,  180, 90);
    private static final Color C_BLUE    = new Color(66,  133, 244);
    private static final Color C_PURPLE  = new Color(149, 117, 205);
    private static final Color C_YELLOW  = new Color(255, 193, 7);
    private static final Color C_TEXT    = new Color(240, 240, 250);
    private static final Color C_MUTED   = new Color(140, 140, 160);
    private static final Color C_WKBADGE = new Color(40,  80,  40);
    private static final Color C_MVBADGE = new Color(30,  55,  90);

    // ── App state ─────────────────────────────────────
    private Session            session;
    private Timer              ticker;
    private boolean            paused = false;
    private int                totalSessionSecs = 0; // target duration

    // ── Content catalogue ─────────────────────────────
    private final List<Content> workouts = new ArrayList<>();
    private final List<Content> movies   = new ArrayList<>();

    // ── Root card layout ──────────────────────────────
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel     rootPanel  = new JPanel(rootLayout);

    // ── Main screen refs ──────────────────────────────
    private JPanel     mainWrapper;
    private JLabel     topbarUserLabel;
    private JButton    tabBrowse, tabQueue, tabSession;
    private CardLayout pageLayout;
    private JPanel     pagePanel;

    // ── Queue page ────────────────────────────────────
    private JPanel queueListInner;

    // ── Session page live widgets ─────────────────────
    private JLabel         statCal, statTime, statPct;
    private JProgressBar   progWorkout, progMovie;
    private JPanel         dualScreenPanel;
    private JPanel         notifInner;
    private JButton        pauseButton;
    private RunnerBar      runnerBar;
    private MockVideoPanel workoutVideoPanel, movieVideoPanel;

    // ═════════════════════════════════════════════════════════
    public FitFlixApp() {
        super("FitFlix — Watch & Work Out");
        setSize(860, 700);
        setMinimumSize(new Dimension(760, 620));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);

        // ① FACTORY METHOD
        workouts.add(ContentFactory.createWorkout("Cardio Blast",       "High intensity", 30));
        workouts.add(ContentFactory.createWorkout("Full Body Strength", "Medium",         45));
        workouts.add(ContentFactory.createWorkout("Morning Yoga",       "Low intensity",  20));
        movies.add(ContentFactory.createMovie("Inception",    "Action",      "2h 28min"));
        movies.add(ContentFactory.createMovie("The Proposal", "Comedy",      "1h 48min"));
        movies.add(ContentFactory.createMovie("Free Solo",    "Documentary", "1h 40min"));

        rootPanel.setBackground(C_BG);
        rootPanel.add(makeWelcomeScreen(), "welcome");
        rootPanel.add(makeMainScreen(),    "main");
        rootPanel.add(makeCompletionScreen(), "done");

        setContentPane(rootPanel);
        rootLayout.show(rootPanel, "welcome");
    }

    // ═════════════════════════════════════════════════════════
    // WELCOME SCREEN
    // ═════════════════════════════════════════════════════════
    private JPanel makeWelcomeScreen() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(C_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(44, 52, 44, 52)));
        card.setPreferredSize(new Dimension(440, 400));

        JLabel logo    = mkLabel("FitFlix", 38, Font.BOLD, C_RED, SwingConstants.CENTER);
        JLabel tagline = mkLabel("Watch movies while you work out  💪🎬", 13, Font.PLAIN, C_MUTED, SwingConstants.CENTER);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        JTextField nameField  = mkField("Your name  (e.g. Beam)");
        JTextField coachField = mkField("Coach name  (e.g. Somchai)");
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        coachField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        errLbl.setForeground(C_RED);
        errLbl.setAlignmentX(LEFT_ALIGNMENT);

        JButton goBtn = mkRedBtn("Get Started  →");
        goBtn.setAlignmentX(LEFT_ALIGNMENT);
        goBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        ActionListener go = ev -> {
            String name  = nameField.getText().trim();
            String coach = coachField.getText().trim();
            if (name.isEmpty()) { errLbl.setText("Please enter your name."); nameField.requestFocus(); return; }
            if (coach.isEmpty()) coach = "Somchai";
            initSession(name, coach);
            rootLayout.show(rootPanel, "main");
        };
        goBtn.addActionListener(go);
        nameField.addActionListener(go);
        coachField.addActionListener(go);

        card.add(logo);
        card.add(Box.createVerticalStrut(6));
        card.add(tagline);
        card.add(Box.createVerticalStrut(30));
        card.add(mkFieldLabel("Your name"));
        card.add(Box.createVerticalStrut(5));
        card.add(nameField);
        card.add(Box.createVerticalStrut(16));
        card.add(mkFieldLabel("Coach name  (for notifications)"));
        card.add(Box.createVerticalStrut(5));
        card.add(coachField);
        card.add(Box.createVerticalStrut(10));
        card.add(errLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(goBtn);

        bg.add(card);
        return bg;
    }

    // ═════════════════════════════════════════════════════════
    // COMPLETION SCREEN
    // ═════════════════════════════════════════════════════════
    private JPanel makeCompletionScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(C_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_GREEN, 2, true),
            new EmptyBorder(40, 50, 40, 50)));
        card.setPreferredSize(new Dimension(500, 420));

        // Animated trophy panel
        TrophyPanel trophy = new TrophyPanel();
        trophy.setAlignmentX(CENTER_ALIGNMENT);
        trophy.setPreferredSize(new Dimension(120, 120));
        trophy.setMaximumSize(new Dimension(120, 120));

        JLabel hooray = mkLabel("🎉  You Crushed It!", 30, Font.BOLD, C_YELLOW, SwingConstants.CENTER);
        JLabel sub    = mkLabel("Amazing session! Your body thanks you.", 14, Font.PLAIN, C_MUTED, SwingConstants.CENTER);
        hooray.setAlignmentX(CENTER_ALIGNMENT);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JLabel calSummary  = mkLabel("", 22, Font.BOLD, C_GREEN,  SwingConstants.CENTER);
        JLabel timeSummary = mkLabel("", 22, Font.BOLD, C_BLUE,   SwingConstants.CENTER);
        calSummary.setAlignmentX(CENTER_ALIGNMENT);
        timeSummary.setAlignmentX(CENTER_ALIGNMENT);
        calSummary.setName("calSummary");
        timeSummary.setName("timeSummary");

        JButton doneBtn = mkRedBtn("Back to Browse");
        doneBtn.setAlignmentX(CENTER_ALIGNMENT);
        doneBtn.addActionListener(e -> {
            rootLayout.show(rootPanel, "main");
            showPage("browse", tabBrowse);
        });

        card.add(trophy);
        card.add(Box.createVerticalStrut(16));
        card.add(hooray);
        card.add(Box.createVerticalStrut(8));
        card.add(sub);
        card.add(Box.createVerticalStrut(24));
        card.add(calSummary);
        card.add(Box.createVerticalStrut(6));
        card.add(timeSummary);
        card.add(Box.createVerticalStrut(30));
        card.add(doneBtn);

        panel.add(card);
        // Start trophy animation
        Timer t = new Timer(40, e -> trophy.repaint());
        t.start();
        return panel;
    }

    private void showCompletionScreen() {
        // Find and update summary labels
        for (Component c : ((JPanel)((JPanel)rootPanel.getComponent(2))
                .getComponent(0)).getComponents()) {
            try {
                JPanel card = (JPanel)((JPanel)rootPanel.getComponent(2)).getComponent(0);
                for (Component comp : card.getComponents()) {
                    if (comp instanceof JLabel) {
                        JLabel lbl = (JLabel) comp;
                        if ("calSummary".equals(lbl.getName()))
                            lbl.setText("🔥  " + (session != null ? session.getCalories() : 0) + " kcal burned");
                        if ("timeSummary".equals(lbl.getName()))
                            lbl.setText("⏱  " + (session != null ? session.getElapsedSeconds()/60 : 0) + " min " + (session != null ? session.getElapsedSeconds()%60 : 0) + " sec");
                    }
                }
            } catch (Exception ignored) {}
        }
        rootLayout.show(rootPanel, "done");
    }

    // ═════════════════════════════════════════════════════════
    // MAIN SCREEN SHELL
    // ═════════════════════════════════════════════════════════
    private JPanel makeMainScreen() {
        mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setBackground(C_BG);

        // Top bar
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(C_SURFACE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(12, 22, 12, 22)));
        JLabel logoLbl = mkLabel("FitFlix", 20, Font.BOLD, C_RED, SwingConstants.LEFT);
        topbarUserLabel = mkLabel("", 13, Font.PLAIN, C_MUTED, SwingConstants.RIGHT);
        topbar.add(logoLbl,         BorderLayout.WEST);
        topbar.add(topbarUserLabel, BorderLayout.EAST);

        // Tab row
        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabRow.setBackground(C_SURFACE);
        tabRow.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        tabBrowse  = mkTabBtn("Browse");
        tabQueue   = mkTabBtn("My Queue  (0)");
        tabSession = mkTabBtn("Session");
        tabRow.add(tabBrowse);
        tabRow.add(tabQueue);
        tabRow.add(tabSession);
        setActiveTab(tabBrowse);

        tabBrowse.addActionListener(e  -> showPage("browse", tabBrowse));
        tabQueue.addActionListener(e   -> { refreshQueuePage(); showPage("queue", tabQueue); });
        tabSession.addActionListener(e -> { refreshSessionScreens(); showPage("session", tabSession); });

        pageLayout = new CardLayout();
        pagePanel  = new JPanel(pageLayout);
        pagePanel.setBackground(C_BG);
        pagePanel.add(new JPanel(),      "browse");
        pagePanel.add(makeQueuePage(),   "queue");
        pagePanel.add(makeSessionPage(), "session");

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(C_BG);
        center.add(tabRow,    BorderLayout.NORTH);
        center.add(pagePanel, BorderLayout.CENTER);

        mainWrapper.add(topbar, BorderLayout.NORTH);
        mainWrapper.add(center, BorderLayout.CENTER);
        return mainWrapper;
    }

    private void initSession(String name, String coach) {
        session = new Session(name);
        session.addObserver(new CoachObserver(coach));
        session.addObserver(new FitnessTrackerObserver());
        session.addObserver(new TVDisplayObserver());
        topbarUserLabel.setText(name + "   ");
        rebuildBrowsePage();
        showPage("browse", tabBrowse);
    }

    private void showPage(String name, JButton tab) {
        setActiveTab(tab);
        pageLayout.show(pagePanel, name);
    }

    // ═════════════════════════════════════════════════════════
    // BROWSE PAGE
    // ═════════════════════════════════════════════════════════
    private void rebuildBrowsePage() {
        pagePanel.remove(0);
        pagePanel.add(makeBrowsePage(), "browse", 0);
        pagePanel.revalidate();
        pagePanel.repaint();
    }

    private JPanel makeBrowsePage() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(C_BG);
        inner.setBorder(new EmptyBorder(20, 24, 20, 24));

        inner.add(mkSectionLabel("💪  Workout Videos"));
        inner.add(Box.createVerticalStrut(10));
        for (Content c : workouts) {
            inner.add(makeContentCard(c));
            inner.add(Box.createVerticalStrut(10));
        }
        inner.add(Box.createVerticalStrut(10));
        inner.add(mkSectionLabel("🎬  Movies"));
        inner.add(Box.createVerticalStrut(10));
        for (Content c : movies) {
            inner.add(makeContentCard(c));
            inner.add(Box.createVerticalStrut(10));
        }
        inner.add(Box.createVerticalStrut(16));

        JButton nextBtn = mkRedBtn("Next: View My Queue  →");
        nextBtn.setAlignmentX(LEFT_ALIGNMENT);
        nextBtn.addActionListener(e -> { refreshQueuePage(); showPage("queue", tabQueue); });
        inner.add(nextBtn);
        inner.add(Box.createVerticalStrut(20));

        JScrollPane scroll = new JScrollPane(inner,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(C_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(C_BG);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel makeContentCard(Content c) {
        boolean isWorkout = c.getType().equals("Workout");
        Color accent = isWorkout ? C_GREEN : C_BLUE;

        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(C_CARD);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(14, 18, 14, 18)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        JLabel badge = new JLabel(c.getType());
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setForeground(accent);
        badge.setOpaque(true);
        badge.setBackground(isWorkout ? C_WKBADGE : C_MVBADGE);
        badge.setBorder(new EmptyBorder(2, 8, 2, 8));

        JLabel title = mkLabel(c.getTitle(), 14, Font.BOLD, C_TEXT, SwingConstants.LEFT);
        JLabel meta  = mkLabel(c.getMeta(),  12, Font.PLAIN, C_MUTED, SwingConstants.LEFT);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(badge);

        JPanel leftCol = new JPanel();
        leftCol.setOpaque(false);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.add(badgeRow);
        leftCol.add(Box.createVerticalStrut(4));
        leftCol.add(title);
        leftCol.add(Box.createVerticalStrut(2));
        leftCol.add(meta);

        JButton addBtn = new JButton("+ Add to Queue");
        addBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        addBtn.setForeground(Color.WHITE);
        addBtn.setBackground(accent);
        addBtn.setOpaque(true);
        addBtn.setBorderPainted(false);
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.setPreferredSize(new Dimension(148, 38));
        addBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (addBtn.isEnabled()) addBtn.setBackground(accent.darker()); }
            public void mouseExited(MouseEvent e)  { if (addBtn.isEnabled()) addBtn.setBackground(accent); }
        });
        addBtn.addActionListener(e -> openEffectsDialog(c, addBtn, accent));

        card.add(leftCol, BorderLayout.CENTER);
        card.add(addBtn,  BorderLayout.EAST);
        return card;
    }

    // ── ② DECORATOR dialog — FIXED: all effects independently ticked ──
    private void openEffectsDialog(Content base, JButton sourceBtn, Color accent) {
        JDialog dlg = new JDialog(this, "Add Effects — " + base.getTitle(), true);
        dlg.setSize(400, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);
        dlg.getContentPane().setBackground(C_CARD);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_CARD);
        body.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel h1 = mkLabel("② Decorator Pattern", 13, Font.BOLD, accent, SwingConstants.LEFT);
        JLabel h2 = mkLabel("Choose effects to wrap onto: \"" + base.getTitle() + "\"", 12, Font.PLAIN, C_MUTED, SwingConstants.LEFT);
        h1.setAlignmentX(LEFT_ALIGNMENT);
        h2.setAlignmentX(LEFT_ALIGNMENT);
        body.add(h1);
        body.add(Box.createVerticalStrut(4));
        body.add(h2);
        body.add(Box.createVerticalStrut(20));

        // ── KEY FIX: all effects listed separately, each with own JCheckBox ──
        String[] allEffects = base.getType().equals("Workout")
            ? new String[]{"Calorie Counter", "Workout Timer"}
            : new String[]{"Subtitles", "HD Quality"};

        List<JCheckBox> boxes = new ArrayList<>();
        for (String eff : allEffects) {
            JCheckBox cb = new JCheckBox(eff, true); // pre-ticked
            cb.setFont(new Font("SansSerif", Font.PLAIN, 14));
            cb.setForeground(C_TEXT);
            cb.setBackground(C_CARD);
            cb.setFocusPainted(false);
            cb.setAlignmentX(LEFT_ALIGNMENT);
            // Each checkbox is INDEPENDENT — no group, no mutual exclusion
            boxes.add(cb);
            body.add(cb);
            body.add(Box.createVerticalStrut(12));
        }

        body.add(Box.createVerticalStrut(16));

        JButton confirmBtn = mkRedBtn("Add to Queue  →");
        confirmBtn.setAlignmentX(LEFT_ALIGNMENT);
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        ActionListener doAdd = ev -> {
            Content decorated = base;
            for (JCheckBox cb : boxes) {
                if (!cb.isSelected()) continue;
                switch (cb.getText()) {
                    case "Calorie Counter": decorated = new CalorieCounterDecorator(decorated); break;
                    case "Workout Timer":   decorated = new WorkoutTimerDecorator(decorated);   break;
                    case "Subtitles":       decorated = new SubtitleDecorator(decorated);       break;
                    case "HD Quality":      decorated = new HDDecorator(decorated);             break;
                }
            }
            session.addToQueue(decorated);
            updateQueueCount();
            dlg.dispose();
            sourceBtn.setText("✓  Added");
            sourceBtn.setBackground(C_GREEN);
            sourceBtn.setEnabled(false);
        };
        confirmBtn.addActionListener(doAdd);
        dlg.getRootPane().setDefaultButton(confirmBtn);
        body.add(confirmBtn);
        dlg.setContentPane(body);
        dlg.setVisible(true);
    }

    // ═════════════════════════════════════════════════════════
    // QUEUE PAGE
    // ═════════════════════════════════════════════════════════
    private JPanel makeQueuePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(C_BG);
        page.setBorder(new EmptyBorder(20, 24, 16, 24));

        queueListInner = new JPanel();
        queueListInner.setLayout(new BoxLayout(queueListInner, BoxLayout.Y_AXIS));
        queueListInner.setBackground(C_BG);

        JScrollPane scroll = new JScrollPane(queueListInner,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(C_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton backBtn  = mkGhostBtn("←  Back to Browse");
        JButton startBtn = mkRedBtn("Start Session  →");
        JButton clearBtn = mkGhostBtn("Clear All");

        backBtn.addActionListener(e  -> showPage("browse", tabBrowse));
        clearBtn.addActionListener(e -> {
            if (session != null) { session.clearQueue(); updateQueueCount(); }
            rebuildBrowsePage();
            refreshQueuePage();
        });
        startBtn.addActionListener(e -> {
            if (session == null || session.getQueue().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add some content first!", "FitFlix", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // Calculate total session duration
            totalSessionSecs = 0;
            for (Content c : session.getQueue()) {
                if (c.getType().equals("Workout")) {
                    String meta = c.getMeta();
                    try {
                        int mins = Integer.parseInt(meta.split(" ")[0]);
                        totalSessionSecs += mins * 60;
                    } catch (Exception ignored) { totalSessionSecs += 1800; }
                }
            }
            if (totalSessionSecs == 0) totalSessionSecs = 1800;
            refreshSessionScreens();
            showPage("session", tabSession);
            startSession();
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(C_BG);
        btnRow.setBorder(new EmptyBorder(12, 0, 0, 0));
        btnRow.add(backBtn);
        btnRow.add(startBtn);
        btnRow.add(clearBtn);

        page.add(scroll, BorderLayout.CENTER);
        page.add(btnRow,  BorderLayout.SOUTH);
        return page;
    }

    private void refreshQueuePage() {
        if (queueListInner == null) return;
        queueListInner.removeAll();
        List<Content> q = (session == null) ? new ArrayList<>() : session.getQueue();
        if (q.isEmpty()) {
            JLabel empty = mkLabel("Your queue is empty — browse content and click Add to Queue!", 13, Font.PLAIN, C_MUTED, SwingConstants.LEFT);
            empty.setBorder(new EmptyBorder(30, 4, 0, 0));
            empty.setAlignmentX(LEFT_ALIGNMENT);
            queueListInner.add(empty);
        } else {
            for (int i = 0; i < q.size(); i++) {
                queueListInner.add(makeQueueRow(q.get(i), i));
                queueListInner.add(Box.createVerticalStrut(8));
            }
        }
        queueListInner.revalidate();
        queueListInner.repaint();
    }

    private JPanel makeQueueRow(Content c, int idx) {
        boolean isWorkout = c.getType().equals("Workout");
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(C_CARD);
        row.setOpaque(true);
        row.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(12, 16, 12, 12)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel icon = new JLabel(isWorkout ? "💪" : "🎬");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 26));

        JLabel name = mkLabel(c.getTitle(), 13, Font.BOLD, C_TEXT, SwingConstants.LEFT);
        String raw = c.getDescription();
        String effects = "No effects added";
        if (raw.contains("\n   + ")) {
            effects = raw.substring(raw.indexOf("\n   + "))
                .replaceAll("\n   \\+ ", "").trim().replace("\n   + ", " · ");
        }
        JLabel effs = mkLabel(effects, 11, Font.PLAIN, C_MUTED, SwingConstants.LEFT);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(name);
        info.add(Box.createVerticalStrut(3));
        info.add(effs);

        JButton removeBtn = new JButton("✕");
        removeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        removeBtn.setForeground(C_MUTED);
        removeBtn.setBorderPainted(false);
        removeBtn.setContentAreaFilled(false);
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { removeBtn.setForeground(C_RED); }
            public void mouseExited(MouseEvent e)  { removeBtn.setForeground(C_MUTED); }
        });
        removeBtn.addActionListener(e -> {
            session.removeFromQueue(idx);
            updateQueueCount();
            refreshQueuePage();
        });

        row.add(icon,      BorderLayout.WEST);
        row.add(info,      BorderLayout.CENTER);
        row.add(removeBtn, BorderLayout.EAST);
        return row;
    }

    // ═════════════════════════════════════════════════════════
    // SESSION PAGE
    // ═════════════════════════════════════════════════════════
    private JPanel makeSessionPage() {
        JPanel page = new JPanel(new BorderLayout(0, 0));
        page.setBackground(C_BG);
        page.setBorder(new EmptyBorder(14, 20, 10, 20));

        // ── Top row: stats + circular timer ───────────
        statCal  = mkLabel("0", 24, Font.BOLD, C_TEXT, SwingConstants.LEFT);
        statTime = mkLabel("0", 24, Font.BOLD, C_TEXT, SwingConstants.LEFT);
        statPct  = mkLabel("0%", 24, Font.BOLD, C_GREEN, SwingConstants.LEFT);


        JPanel statsLeft = new JPanel(new GridLayout(3, 1, 0, 6));
        statsLeft.setOpaque(false);
        statsLeft.add(mkStatMini(statCal,  "kcal", "🔥 Calories"));
        statsLeft.add(mkStatMini(statTime, "min",  "⏱ Time"));
        statsLeft.add(mkStatMini(statPct,  "",     "📊 Progress"));

        JPanel topRow = new JPanel(new BorderLayout(16, 0));
        topRow.setOpaque(false);
        topRow.setPreferredSize(new Dimension(0, 170));
        topRow.add(statsLeft,    BorderLayout.CENTER);

        // ── Runner progress bar ────────────────────────
        runnerBar = new RunnerBar();
        runnerBar.setPreferredSize(new Dimension(0, 54));
        runnerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        // ── Dual mock video screens ────────────────────
        workoutVideoPanel = new MockVideoPanel("Workout", C_GREEN);
        movieVideoPanel   = new MockVideoPanel("Movie",   C_RED);
        progWorkout = new JProgressBar(0, 100);
        progMovie   = new JProgressBar(0, 100);
        styleBar(progWorkout, C_GREEN);
        styleBar(progMovie,   C_RED);

        dualScreenPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        dualScreenPanel.setOpaque(false);
        dualScreenPanel.setPreferredSize(new Dimension(0, 155));

        // ── Observer notification feed ─────────────────
        JLabel notifHdr = mkLabel("OBSERVER NOTIFICATIONS", 10, Font.BOLD, C_MUTED, SwingConstants.LEFT);
        notifInner = new JPanel();
        notifInner.setLayout(new BoxLayout(notifInner, BoxLayout.Y_AXIS));
        notifInner.setBackground(C_BG);
        JScrollPane notifScroll = new JScrollPane(notifInner,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        notifScroll.setBorder(null);
        notifScroll.getViewport().setBackground(C_BG);
        notifScroll.setPreferredSize(new Dimension(0, 110));

        // ── Control buttons ────────────────────────────
        JButton backBtn = mkGhostBtn("←  Queue");
        pauseButton     = mkGhostBtn("Pause");
        JButton endBtn  = mkGhostBtn("End Session");
        endBtn.setForeground(C_RED);
        endBtn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_RED, 1, true), new EmptyBorder(8, 16, 8, 16)));
        backBtn.addActionListener(e -> { refreshQueuePage(); showPage("queue", tabQueue); });
        pauseButton.addActionListener(e -> togglePause());
        endBtn.addActionListener(e -> stopSession());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(C_BG);
        btnRow.add(backBtn);
        btnRow.add(pauseButton);
        btnRow.add(endBtn);

        // Assemble
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(C_BG);
        center.add(topRow);
        center.add(Box.createVerticalStrut(10));
        center.add(runnerBar);
        center.add(Box.createVerticalStrut(10));
        center.add(dualScreenPanel);
        center.add(Box.createVerticalStrut(8));
        center.add(notifHdr);
        center.add(Box.createVerticalStrut(4));
        center.add(notifScroll);

        page.add(center, BorderLayout.CENTER);
        page.add(btnRow,  BorderLayout.SOUTH);
        return page;
    }

    private void refreshSessionScreens() {
        if (dualScreenPanel == null || session == null) return;
        dualScreenPanel.removeAll();
        Content workout = null, movie = null;
        for (Content c : session.getQueue()) {
            if (c.getType().equals("Workout") && workout == null) workout = c;
            if (c.getType().equals("Movie")   && movie   == null) movie   = c;
        }
        workoutVideoPanel.setContent(workout != null ? workout.getTitle() : "No workout queued", workout != null ? workout.getMeta() : "");
        movieVideoPanel.setContent(movie != null ? movie.getTitle() : "No movie queued", movie != null ? movie.getMeta() : "");
        dualScreenPanel.add(wrapScreen("💪 WORKOUT", workoutVideoPanel, progWorkout, C_GREEN));
        dualScreenPanel.add(wrapScreen("🎬 MOVIE",   movieVideoPanel,   progMovie,   C_RED));
        if (statPct != null) statPct.setText("0%");
        if (statCal != null) statCal.setText("0");
        if (statTime != null) statTime.setText("0");
        dualScreenPanel.revalidate();
        dualScreenPanel.repaint();
    }

    private JPanel wrapScreen(String hdr, MockVideoPanel vp, JProgressBar pb, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(C_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(3, 0, 0, 0, accent),
            new EmptyBorder(8, 10, 10, 10)));
        JLabel h = mkLabel(hdr, 10, Font.BOLD, accent, SwingConstants.LEFT);
        pb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        card.add(h,  BorderLayout.NORTH);
        card.add(vp, BorderLayout.CENTER);
        card.add(pb, BorderLayout.SOUTH);
        return card;
    }

    // ─── Session control ──────────────────────────────
    private void startSession() {
        if (ticker != null) ticker.stop();
        paused = false;
        pauseButton.setText("Pause");
        if (notifInner != null) { notifInner.removeAll(); notifInner.revalidate(); }
        workoutVideoPanel.play();
        movieVideoPanel.play();

        // ③ OBSERVER PATTERN
        session.start();
        pushNotif("Coach " + getCoachName(), "Session started! Good luck " + session.getUserName() + "! 💪", C_GREEN);
        pushNotif("Fitness Tracker", "Workout tracking active — logging calories.", C_BLUE);
        pushNotif("TV Display", "Content loaded and ready. Enjoy! 🎬", C_RED);

        ticker = new Timer(1000, e -> {
            if (paused) return;
            session.tick();
            int elapsed = session.getElapsedSeconds();
            int cal     = session.getCalories();
            int pct     = totalSessionSecs > 0 ? Math.min((elapsed * 100) / totalSessionSecs, 100) : 0;

            statCal.setText(String.valueOf(cal));
            statTime.setText(String.valueOf(elapsed / 60));
            statPct.setText(pct + "%");

            // Progress bars
            progWorkout.setValue(pct);
            progMovie.setValue(Math.min((int)(pct * 0.8), 100));

            // Runner animation
            if (runnerBar != null) runnerBar.setProgress(pct);


            // Video progress
            workoutVideoPanel.setElapsed(elapsed);
            movieVideoPanel.setElapsed(elapsed);

            // Observer every 15 s
            if (elapsed % 15 == 0 && elapsed > 0) {
                pushNotif("Fitness Tracker",
                    cal + " kcal burned | " + (elapsed/60) + "m " + (elapsed%60) + "s | " + pct + "% complete", C_BLUE);
            }
        });
        ticker.start();
    }

    private void togglePause() {
        if (ticker == null) return;
        paused = !paused;
        pauseButton.setText(paused ? "Resume" : "Pause");
        if (paused) { workoutVideoPanel.pause(); movieVideoPanel.pause(); }
        else        { workoutVideoPanel.play();  movieVideoPanel.play();  }
    }

    private void stopSession() {
        if (ticker != null) { ticker.stop(); ticker = null; }
        workoutVideoPanel.stop();
        movieVideoPanel.stop();
        if (session != null && session.isActive()) {
            session.end();
            pushNotif("Coach " + getCoachName(), "Great work! You burned " + session.getCalories() + " kcal. 🔥", C_GREEN);
            pushNotif("Fitness Tracker", "Session saved — " + session.getElapsedSeconds()/60 + " min logged.", C_BLUE);
        }
        paused = false;
        pauseButton.setText("Pause");
        // Show completion screen after short delay
        Timer delay = new Timer(800, e -> showCompletionScreen());
        delay.setRepeats(false);
        delay.start();
    }

    // ── Push notification ─────────────────────────────
    private void pushNotif(String who, String msg, Color dot) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(C_SURFACE);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(7, 12, 7, 12)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JPanel dotP = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dot);
                g2.fillOval(0, 4, 9, 9);
            }
        };
        dotP.setOpaque(false);
        dotP.setPreferredSize(new Dimension(9, 18));

        JLabel txt = new JLabel("<html><b>" + who + "</b> — " + msg + "</html>");
        txt.setFont(new Font("SansSerif", Font.PLAIN, 11));
        txt.setForeground(C_TEXT);

        card.add(dotP, BorderLayout.WEST);
        card.add(txt,  BorderLayout.CENTER);

        notifInner.add(card, 0);
        notifInner.add(Box.createVerticalStrut(4), 1);
        while (notifInner.getComponentCount() > 20) notifInner.remove(notifInner.getComponentCount()-1);
        notifInner.revalidate();
        notifInner.repaint();
    }

    // ═════════════════════════════════════════════════════════
    // INNER CLASS — Runner bar (character walks along progress)
    // ═════════════════════════════════════════════════════════
    class RunnerBar extends JPanel {
        private int pct = 0;
        private int runnerFrame = 0;
        private Timer animTimer;

        RunnerBar() {
            setOpaque(false);
            animTimer = new Timer(200, e -> { runnerFrame = (runnerFrame+1)%4; repaint(); });
            animTimer.start();
        }

        void setProgress(int p) { this.pct = Math.min(p, 100); repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int trackY = h - 14, trackH = 8;
            int pad = 24;

            // Track background
            g2.setColor(C_SURFACE);
            g2.fillRoundRect(pad, trackY, w - pad*2, trackH, trackH, trackH);

            // Progress fill (gradient-like)
            if (pct > 0) {
                int fillW = (int)((w - pad*2) * pct / 100.0);
                GradientPaint gp = new GradientPaint(pad, 0, C_GREEN, pad + fillW, 0, C_BLUE);
                g2.setPaint(gp);
                g2.fillRoundRect(pad, trackY, fillW, trackH, trackH, trackH);
            }

            // % checkpoints
            int[] checkpoints = {25, 50, 75, 100};
            for (int cp : checkpoints) {
                int cpX = pad + (int)((w - pad*2) * cp / 100.0);
                g2.setColor(pct >= cp ? C_YELLOW : C_BORDER);
                g2.fillOval(cpX-5, trackY-1, 10, 10);
                g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                g2.setColor(C_MUTED);
                g2.drawString(cp + "%", cpX - 8, trackY - 4);
            }

            // Runner character at current position
            int runX = pad + (int)((w - pad*2) * pct / 100.0);
            int runY = trackY - 24;
            drawRunner(g2, runX, runY, runnerFrame);
        }

        private void drawRunner(Graphics2D g2, int x, int y, int frame) {
            // Head
            g2.setColor(new Color(255, 200, 140));
            g2.fillOval(x-7, y, 14, 14);
            // Body
            g2.setColor(C_RED);
            g2.fillRoundRect(x-5, y+14, 10, 12, 4, 4);
            // Legs (animated)
            g2.setColor(new Color(60, 60, 80));
            int legOff = (frame % 2 == 0) ? 4 : -4;
            g2.fillRoundRect(x-4, y+26, 4, 8 + legOff, 2, 2);
            g2.fillRoundRect(x+1, y+26, 4, 8 - legOff, 2, 2);
            // Arms (animated)
            g2.setColor(new Color(255, 200, 140));
            int armOff = (frame % 2 == 0) ? 3 : -3;
            g2.drawLine(x-5, y+17, x-10, y+20+armOff);
            g2.drawLine(x+5, y+17, x+10, y+20-armOff);
        }
    }

    // ═════════════════════════════════════════════════════════
    // INNER CLASS — Mock Video Player
    // ═════════════════════════════════════════════════════════
    class MockVideoPanel extends JPanel {
        private String title    = "";
        private String meta     = "";
        private String type     = "";
        private Color  accent;
        private boolean playing = false;
        private int     elapsed = 0;
        private int     scanline = 0;
        private Timer   animTimer;
        // Fake video frames for workout
        private int frameIdx = 0;
        private static final int TOTAL_SECS = 5400; // 90 min max

        MockVideoPanel(String type, Color accent) {
            this.type   = type;
            this.accent = accent;
            setBackground(Color.BLACK);
            setOpaque(true);
            animTimer = new Timer(80, e -> { scanline = (scanline+2) % getHeight(); frameIdx++; repaint(); });
        }

        void setContent(String title, String meta) { this.title = title; this.meta = meta; }
        void setElapsed(int s) { this.elapsed = s; repaint(); }
        void play()  { playing = true;  animTimer.start(); }
        void pause() { playing = false; animTimer.stop(); }
        void stop()  { playing = false; animTimer.stop(); repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // Background scene
            if (type.equals("Workout")) {
                drawWorkoutScene(g2, w, h);
            } else {
                drawMovieScene(g2, w, h);
            }

            // Scanline effect when playing
            if (playing) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRect(0, scanline, w, 2);
            }

            // Overlay gradient at bottom
            GradientPaint overlay = new GradientPaint(0, h-50, new Color(0,0,0,0), 0, h, new Color(0,0,0,200));
            g2.setPaint(overlay);
            g2.fillRect(0, h-50, w, 50);

            // Title + meta bottom-left
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString(title, 8, h - 16);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.setColor(new Color(200,200,200));
            g2.drawString(meta, 8, h - 6);

            // Time bottom-right
            int mm = elapsed/60, ss = elapsed%60;
            String timeStr = String.format("%02d:%02d", mm, ss);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(accent);
            g2.drawString(timeStr, w - g2.getFontMetrics().stringWidth(timeStr) - 8, h - 6);

            // Playing indicator
            if (!playing) {
                g2.setColor(new Color(0,0,0,120));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255,255,255,200));
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                String msg = "⏸  Paused";
                g2.drawString(msg, w/2 - g2.getFontMetrics().stringWidth(msg)/2, h/2);
            }
        }

        private void drawWorkoutScene(Graphics2D g2, int w, int h) {
            // Sky gradient
            GradientPaint sky = new GradientPaint(0,0, new Color(20,30,60), 0,h, new Color(50,80,40));
            g2.setPaint(sky);
            g2.fillRect(0, 0, w, h);

            // Moving ground lines (simulate treadmill)
            int lineCount = 6;
            int spacing   = w / lineCount;
            int offset    = (frameIdx * 3) % spacing;
            g2.setColor(new Color(80,120,60,120));
            for (int i = -1; i <= lineCount+1; i++) {
                int lx = i * spacing - offset;
                g2.drawLine(lx, h*2/3, lx + 20, h);
            }

            // Ground
            g2.setColor(new Color(60,100,50));
            g2.fillRect(0, h*3/4, w, h/4);

            // Stick figure runner (center)
            int cx = w/2, cy = h/2 - 5;
            int legPhase = (frameIdx/3) % 4;
            drawStickFigure(g2, cx, cy, legPhase, h);
        }

        private void drawStickFigure(Graphics2D g2, int cx, int cy, int phase, int h) {
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int headR = 8;
            g2.drawOval(cx-headR, cy-headR*2-headR, headR*2, headR*2);
            g2.drawLine(cx, cy-headR, cx, cy+12); // body
            // arms
            int armSwing = phase < 2 ? 8 : -8;
            g2.drawLine(cx, cy-2, cx-12, cy+armSwing);
            g2.drawLine(cx, cy-2, cx+12, cy-armSwing);
            // legs
            int[] legX = {-10, 10, 10, -10};
            int[] legY = {12, 22, 22, 12};
            int lx1 = legX[phase], ly1 = legY[phase];
            int lx2 = legX[(phase+2)%4], ly2 = legY[(phase+2)%4];
            g2.drawLine(cx, cy+12, cx+lx1, cy+ly1+14);
            g2.drawLine(cx, cy+12, cx+lx2, cy+lx2+14);
            g2.setStroke(new BasicStroke(1f));
        }

        private void drawMovieScene(Graphics2D g2, int w, int h) {
            // Night city background
            GradientPaint bg2 = new GradientPaint(0,0, new Color(10,10,30), 0,h, new Color(5,5,15));
            g2.setPaint(bg2);
            g2.fillRect(0, 0, w, h);

            // Stars
            g2.setColor(new Color(255,255,255,160));
            int[][] stars = {{10,8},{40,15},{70,5},{90,20},{120,10},{50,30},{100,35},{20,40}};
            for (int[] s : stars) g2.fillOval(s[0]%w, s[1], 2, 2);

            // City skyline
            g2.setColor(new Color(20,20,50));
            int[][] buildings = {{0,40,18,h},{20,25,15,h},{38,35,20,h},{60,15,25,h},{88,30,18,h},{108,20,20,h},{130,38,15,h}};
            for (int[] b : buildings) {
                if (b[0] < w) g2.fillRect(b[0], h - b[1] - b[3]/3, Math.min(b[2], w-b[0]), b[1] + b[3]/3);
            }

            // Window lights
            g2.setColor(new Color(255,230,100,180));
            int[][] wins = {{5,h-30},{25,h-18},{65,h-10},{94,h-24},{115,h-14}};
            for (int[] wn : wins) if (wn[0] < w) g2.fillRect(wn[0], wn[1], 4, 4);
        }

        @Override
        public Dimension getPreferredSize() { return new Dimension(200, 110); }
    }

    // ═════════════════════════════════════════════════════════
    // INNER CLASS — Trophy animation for completion screen
    // ═════════════════════════════════════════════════════════
    class TrophyPanel extends JPanel {
        private float bounce = 0;
        private int   frame  = 0;
        TrophyPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            float off = (float)(Math.sin(frame * 0.12) * 5);
            frame++;

            int cx = w/2;
            int ty = (int)(h/2 - 20 + off);

            // Glow
            for (int i = 5; i > 0; i--) {
                g2.setColor(new Color(255, 193, 7, 20*i));
                g2.fillOval(cx-20-i*3, ty-i*3, 40+i*6, 50+i*6);
            }

            // Trophy cup body
            g2.setColor(C_YELLOW);
            int[] cupX = {cx-18, cx+18, cx+14, cx-14};
            int[] cupY = {ty, ty, ty+28, ty+28};
            g2.fillPolygon(cupX, cupY, 4);

            // Trophy handles
            g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 180, 0));
            g2.drawArc(cx-26, ty+4,  16, 16, 90, 180);
            g2.drawArc(cx+10, ty+4,  16, 16, 90, -180);
            g2.setStroke(new BasicStroke(1));

            // Trophy stem + base
            g2.setColor(C_YELLOW);
            g2.fillRect(cx-5, ty+28, 10, 12);
            g2.fillRoundRect(cx-18, ty+40, 36, 8, 6, 6);

            // Star
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("★", cx-7, ty+20);

            // Confetti
            int[][] conf = {{-30,-20},{-10,-30},{20,-25},{35,-10},{-20,10},{30,5}};
            Color[] cols = {C_RED, C_GREEN, C_BLUE, C_YELLOW, C_PURPLE};
            for (int i = 0; i < conf.length; i++) {
                g2.setColor(cols[i % cols.length]);
                int confX = cx + conf[i][0] + (int)(Math.sin(frame*0.2 + i)*4);
                int confY = ty + conf[i][1] + (int)(Math.cos(frame*0.15 + i)*4);
                g2.fillRect(confX, confY, 5, 5);
            }
        }
    }

    // ═════════════════════════════════════════════════════════
    // UI HELPERS
    // ═════════════════════════════════════════════════════════
    private JPanel mkStatMini(JLabel valLbl, String unit, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setBackground(C_CARD);
        p.setBorder(new EmptyBorder(6, 12, 6, 12));
        JLabel lbl = mkLabel(label + ":  ", 11, Font.PLAIN, C_MUTED, SwingConstants.LEFT);
        JLabel ul  = mkLabel("  " + unit, 11, Font.PLAIN, C_MUTED, SwingConstants.LEFT);
        p.add(lbl); p.add(valLbl); p.add(ul);
        return p;
    }

    private void styleBar(JProgressBar pb, Color c) {
        pb.setValue(0);
        pb.setBorderPainted(false);
        pb.setForeground(c);
        pb.setBackground(C_BORDER);
    }

    private void updateQueueCount() {
        int n = (session == null) ? 0 : session.getQueue().size();
        tabQueue.setText("My Queue  (" + n + ")");
    }

    private String getCoachName() {
        if (session == null) return "Coach";
        for (SessionObserver o : session.getObservers())
            if (o instanceof CoachObserver) return o.getName().replace("Coach ", "");
        return "Coach";
    }

    private void setActiveTab(JButton active) {
        for (JButton b : new JButton[]{tabBrowse, tabQueue, tabSession}) {
            if (b == null) continue;
            boolean on = (b == active);
            b.setForeground(on ? C_RED : C_MUTED);
            b.setBorder(on
                ? BorderFactory.createCompoundBorder(new MatteBorder(0,0,2,0,C_RED), new EmptyBorder(10,18,10,18))
                : new EmptyBorder(10,18,12,18));
        }
    }

    private JLabel mkLabel(String t, int sz, int style, Color c, int align) {
        JLabel l = new JLabel(t, align);
        l.setFont(new Font("SansSerif", style, sz));
        l.setForeground(c);
        return l;
    }
    private JLabel mkSectionLabel(String t) {
        JLabel l = mkLabel(t, 12, Font.BOLD, C_MUTED, SwingConstants.LEFT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
    private JLabel mkFieldLabel(String t) {
        JLabel l = mkLabel(t, 12, Font.PLAIN, C_MUTED, SwingConstants.LEFT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
    private JTextField mkField(String tip) {
        JTextField f = new JTextField();
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setForeground(C_TEXT);
        f.setBackground(C_SURFACE);
        f.setCaretColor(C_TEXT);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true), new EmptyBorder(8,12,8,12)));
        f.setToolTipText(tip);
        return f;
    }
    private JButton mkRedBtn(String t) {
        JButton b = new JButton(t);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(C_RED);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10,22,10,22));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (b.isEnabled()) b.setBackground(C_REDHOV); }
            public void mouseExited(MouseEvent e)  { if (b.isEnabled()) b.setBackground(C_RED); }
        });
        return b;
    }
    private JButton mkGhostBtn(String t) {
        JButton b = new JButton(t);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setForeground(C_TEXT);
        b.setBackground(C_SURFACE);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(C_BORDER, 1, true), new EmptyBorder(8,16,8,16)));
        return b;
    }
    private JButton mkTabBtn(String t) {
        JButton b = new JButton(t);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setForeground(C_MUTED);
        b.setBackground(C_SURFACE);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10,18,12,18));
        return b;
    }

    // ═════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new FitFlixApp().setVisible(true));
    }
}