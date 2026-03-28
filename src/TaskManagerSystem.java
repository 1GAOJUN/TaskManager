import org.jfree.chart.ChartPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.Timer; // 明确只导入Swing的Timer

/**
 * 任务管理系统主界面（终极修复版：解决Timer冲突、无时间/提醒）
 */
public class TaskManagerSystem extends JFrame {
    // 数据存储
    private List<Habit> habitList;
    private List<Todo> todoList;
    private List<DataRecord> recordList;

    // 定时器（明确类型为javax.swing.Timer）
    private javax.swing.Timer timeUpdateTimer;
    private javax.swing.Timer countdownTimer;
    private boolean isCountdownPaused = false;
    private int countdownTotalSeconds = 0;

    // UI组件
    private JLabel lblCurrentTime;
    private JTabbedPane mainTabbedPane;

    // 倒计时组件
    private PlaceholderTextField tfHour, tfMinute, tfSecond;
    private JLabel lblCountdownDisplay;
    private JButton btnStartCountdown, btnPauseCountdown, btnCloseCountdown;

    // 构造方法
    public TaskManagerSystem() {
        // 初始化数据
        habitList = FileStorageUtil.loadHabits();
        todoList = FileStorageUtil.loadTodos();
        recordList = FileStorageUtil.loadRecords();

        // 初始化界面
        initUI();

        // 启动定时器（仅时间更新）
        startTimers();

        // 窗口关闭时保存数据
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAllData();
                if (timeUpdateTimer != null) timeUpdateTimer.stop();
                if (countdownTimer != null) countdownTimer.stop();
            }
        });
    }

    // 初始化界面
    private void initUI() {
        setTitle("任务管理系统");
        setSize(900, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // 顶部工具栏（置顶按钮）
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(Color.WHITE);
        JCheckBox cbAlwaysOnTop = new JCheckBox("窗口置顶");
        cbAlwaysOnTop.addActionListener(e -> setAlwaysOnTop(cbAlwaysOnTop.isSelected()));
        topPanel.add(cbAlwaysOnTop);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 中间标签页（核心功能区）
        mainTabbedPane = new JTabbedPane(JTabbedPane.TOP);
        mainTabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 添加各功能标签页
        mainTabbedPane.addTab("首页总览", createHomePanel());
        mainTabbedPane.addTab("每日习惯", createHabitPanel());
        mainTabbedPane.addTab("待办事项", createTodoPanel());
        mainTabbedPane.addTab("倒计时工具", createCountdownPanel());
        mainTabbedPane.addTab("数据可视化", createChartPanel());

        mainPanel.add(mainTabbedPane, BorderLayout.CENTER);

        // 底部时间栏
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(Color.WHITE);
        lblCurrentTime = new JLabel();
        lblCurrentTime.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        lblCurrentTime.setForeground(new Color(50, 50, 50));
        bottomPanel.add(lblCurrentTime);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // 启动定时器（仅保留时间更新）
    private void startTimers() {
        // 实时时间更新（每秒）
        timeUpdateTimer = new javax.swing.Timer(1000, e -> updateCurrentTime());
        timeUpdateTimer.start();

        // 立即更新一次时间
        updateCurrentTime();
    }

    // 更新实时时间
    private void updateCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
        lblCurrentTime.setText(sdf.format(new Date()));

        // 跨天重置习惯打卡状态
        checkCrossDayReset();
    }

    // 跨天重置习惯打卡状态
    private void checkCrossDayReset() {
        long today = System.currentTimeMillis() / (1000 * 60 * 60 * 24);
        boolean needSave = false;

        for (Habit habit : habitList) {
            if (habit.getLastCheckDate() != today) {
                habit.setChecked(false);
                habit.setLastCheckDate(today);
                needSave = true;
            }
        }

        if (needSave) {
            FileStorageUtil.saveHabits(habitList);
            // 记录昨日数据
            recordYesterdayData();
        }
    }

    // 记录昨日数据（仅用于可视化）
    private void recordYesterdayData() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        String yesterday = sdf.format(cal.getTime());

        // 统计昨日数据
        int totalHabits = habitList.size();
        int checkedHabits = (int) habitList.stream().filter(Habit::isChecked).count();
        int totalTodos = todoList.size();
        int completedTodos = (int) todoList.stream().filter(Todo::isCompleted).count();

        // 添加记录
        recordList.add(new DataRecord(yesterday, totalHabits, checkedHabits, totalTodos, completedTodos));
        FileStorageUtil.saveRecords(recordList);
    }

    // 保存所有数据
    private void saveAllData() {
        FileStorageUtil.saveHabits(habitList);
        FileStorageUtil.saveTodos(todoList);
        FileStorageUtil.saveRecords(recordList);
    }

    // -------------------------- 各功能面板创建 --------------------------

    // 1. 首页总览面板
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 统计卡片
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        statsPanel.setBackground(Color.WHITE);

        // 习惯统计
        JPanel habitStatCard = createStatCard("今日习惯",
                habitList.size() + "个",
                (int) habitList.stream().filter(Habit::isChecked).count() + "个已打卡",
                new Color(33, 150, 243));
        statsPanel.add(habitStatCard);

        // 待办统计
        JPanel todoStatCard = createStatCard("今日待办",
                todoList.size() + "个",
                (int) todoList.stream().filter(Todo::isCompleted).count() + "个已完成",
                new Color(76, 175, 80));
        statsPanel.add(todoStatCard);

        // 连续打卡统计
        int maxContinuous = habitList.stream().mapToInt(Habit::getContinuousDays).max().orElse(0);
        JPanel continuousCard = createStatCard("最长连续打卡",
                maxContinuous + "天",
                "继续保持！",
                new Color(255, 152, 0));
        statsPanel.add(continuousCard);

        // 快捷入口
        JPanel quickCard = new JPanel(new FlowLayout(FlowLayout.CENTER));
        quickCard.setBackground(Color.WHITE);
        quickCard.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true));
        JButton btnToCountdown = new JButton("打开倒计时工具");
        btnToCountdown.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnToCountdown.addActionListener(e -> mainTabbedPane.setSelectedIndex(3));
        quickCard.add(btnToCountdown);
        statsPanel.add(quickCard);

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    // 创建统计卡片
    private JPanel createStatCard(String title, String value1, String value2, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(color, 1, true));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        lblTitle.setForeground(color);
        card.add(lblTitle, BorderLayout.NORTH);

        JLabel lblValue1 = new JLabel(value1);
        lblValue1.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        lblValue1.setForeground(new Color(50, 50, 50));
        card.add(lblValue1, BorderLayout.CENTER);

        JLabel lblValue2 = new JLabel(value2);
        lblValue2.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        lblValue2.setForeground(new Color(100, 100, 100));
        card.add(lblValue2, BorderLayout.SOUTH);

        return card;
    }

    // 2. 每日习惯面板（彻底删除所有时间输入/显示）
    private JPanel createHabitPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 顶部操作栏（仅保留名称+添加按钮）
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);

        PlaceholderTextField tfHabitName = new PlaceholderTextField(15);
        tfHabitName.setPlaceholder("习惯名称");
        JButton btnAddHabit = new JButton("添加习惯");

        btnAddHabit.addActionListener(e -> {
            String name = tfHabitName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "请输入习惯名称！");
                return;
            }
            // 仅传名称，无任何时间参数
            habitList.add(new Habit(name));
            FileStorageUtil.saveHabits(habitList);
            tfHabitName.setText("");
            refreshHabitList(panel);
        });

        topPanel.add(new JLabel("新增习惯："));
        topPanel.add(tfHabitName);
        topPanel.add(btnAddHabit);
        panel.add(topPanel, BorderLayout.NORTH);

        // 习惯列表（无任何时间显示）
        refreshHabitList(panel);

        return panel;
    }

    // 刷新习惯列表（彻底删除时间显示）
    private void refreshHabitList(JPanel parentPanel) {
        // 移除旧列表
        Component[] components = parentPanel.getComponents();
        for (Component c : components) {
            if (c instanceof JScrollPane) {
                parentPanel.remove(c);
                break;
            }
        }

        // 创建新列表（仅显示名称+连续天数）
        JPanel listPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        listPanel.setBackground(Color.WHITE);

        for (Habit habit : habitList) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            itemPanel.setBackground(Color.WHITE);
            itemPanel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));

            // 仅显示习惯名称+连续天数，无任何时间
            JCheckBox cbCheck = new JCheckBox(habit.getName() + " (连续：" + habit.getContinuousDays() + "天)");
            cbCheck.setSelected(habit.isChecked());
            cbCheck.setFont(new Font("微软雅黑", Font.PLAIN, 14));

            cbCheck.addActionListener(e -> {
                habit.setChecked(cbCheck.isSelected());
                if (cbCheck.isSelected()) {
                    habit.setContinuousDays(habit.getContinuousDays() + 1);
                } else {
                    habit.setContinuousDays(Math.max(0, habit.getContinuousDays() - 1));
                }
                habit.setLastCheckDate(System.currentTimeMillis() / (1000 * 60 * 60 * 24));
                FileStorageUtil.saveHabits(habitList);
                refreshHabitList(parentPanel);
                // 刷新首页数据
                mainTabbedPane.setComponentAt(0, createHomePanel());
            });

            JButton btnDelete = new JButton("删除");
            btnDelete.setForeground(Color.RED);
            btnDelete.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(parentPanel, "确定删除该习惯？");
                if (confirm == JOptionPane.YES_OPTION) {
                    habitList.remove(habit);
                    FileStorageUtil.saveHabits(habitList);
                    refreshHabitList(parentPanel);
                    mainTabbedPane.setComponentAt(0, createHomePanel());
                }
            });

            itemPanel.add(cbCheck);
            itemPanel.add(Box.createHorizontalGlue());
            itemPanel.add(btnDelete);
            listPanel.add(itemPanel);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        parentPanel.add(scrollPane, BorderLayout.CENTER);
        parentPanel.revalidate();
        parentPanel.repaint();
    }

    // 3. 待办事项面板（仅保留核心，无年份，分月/日/时/分）
    private JPanel createTodoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 顶部操作栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.WHITE);

        PlaceholderTextField tfTodoContent = new PlaceholderTextField(20);
        tfTodoContent.setPlaceholder("待办内容");

        JComboBox<Todo.Priority> cbPriority = new JComboBox<>(Todo.Priority.values());

        // 仅保留月/日/时/分（无年份）
        Calendar now = Calendar.getInstance();
        JSpinner spMonth = new JSpinner(new SpinnerNumberModel(now.get(Calendar.MONTH)+1, 1, 12, 1));
        JSpinner spDay = new JSpinner(new SpinnerNumberModel(now.get(Calendar.DAY_OF_MONTH), 1, 31, 1));
        JSpinner spHour = new JSpinner(new SpinnerNumberModel(now.get(Calendar.HOUR_OF_DAY), 0, 23, 1));
        JSpinner spMinute = new JSpinner(new SpinnerNumberModel(now.get(Calendar.MINUTE), 0, 59, 1));

        JButton btnAddTodo = new JButton("添加待办");
        btnAddTodo.addActionListener(e -> {
            String content = tfTodoContent.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "请输入待办内容！");
                return;
            }
            Todo.Priority priority = (Todo.Priority) cbPriority.getSelectedItem();

            // 生成截止时间：自动取当前年份 + 月日时分
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = (int) spMonth.getValue() - 1;
            int day = (int) spDay.getValue();
            int hour = (int) spHour.getValue();
            int minute = (int) spMinute.getValue();

            cal.set(year, month, day, hour, minute, 0);
            Date deadline = cal.getTime();

            todoList.add(new Todo(content, priority, deadline));
            FileStorageUtil.saveTodos(todoList);
            tfTodoContent.setText("");
            refreshTodoList(panel);
        });

        topPanel.add(new JLabel("新增待办："));
        topPanel.add(tfTodoContent);
        topPanel.add(new JLabel("优先级："));
        topPanel.add(cbPriority);
        topPanel.add(new JLabel("截止时间："));
        topPanel.add(spMonth);
        topPanel.add(new JLabel("月"));
        topPanel.add(spDay);
        topPanel.add(new JLabel("日"));
        topPanel.add(spHour);
        topPanel.add(new JLabel("时"));
        topPanel.add(spMinute);
        topPanel.add(new JLabel("分"));
        topPanel.add(btnAddTodo);
        panel.add(topPanel, BorderLayout.NORTH);

        // 待办列表
        refreshTodoList(panel);

        // 底部操作
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Color.WHITE);
        JButton btnClearCompleted = new JButton("清空已完成");
        btnClearCompleted.addActionListener(e -> {
            todoList.removeIf(Todo::isCompleted);
            FileStorageUtil.saveTodos(todoList);
            refreshTodoList(panel);
            mainTabbedPane.setComponentAt(0, createHomePanel());
        });
        bottomPanel.add(btnClearCompleted);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // 刷新待办列表（无年份显示）
    private void refreshTodoList(JPanel parentPanel) {
        // 移除旧列表
        Component[] components = parentPanel.getComponents();
        for (Component c : components) {
            if (c instanceof JScrollPane) {
                parentPanel.remove(c);
                break;
            }
        }

        // 创建新列表
        JPanel listPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        listPanel.setBackground(Color.WHITE);

        SimpleDateFormat sdf = new SimpleDateFormat("MM月dd日 HH:mm");
        for (Todo todo : todoList) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            itemPanel.setBackground(Color.WHITE);
            itemPanel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));

            JCheckBox cbComplete = new JCheckBox();
            cbComplete.setSelected(todo.isCompleted());

            JLabel lblContent = new JLabel(todo.getContent() +
                    " | 优先级：" + todo.getPriority() +
                    " | 截止：" + sdf.format(todo.getDeadline()));
            lblContent.setFont(new Font("微软雅黑", Font.PLAIN, 14));

            // 优先级颜色
            if (todo.getPriority() == Todo.Priority.HIGH) {
                lblContent.setForeground(Color.RED);
            } else if (todo.getPriority() == Todo.Priority.MID) {
                lblContent.setForeground(Color.ORANGE);
            } else {
                lblContent.setForeground(Color.GRAY);
            }

            // 完成状态样式
            if (todo.isCompleted()) {
                lblContent.setFont(lblContent.getFont().deriveFont(Font.ITALIC));
                lblContent.setForeground(new Color(150, 150, 150));
            }

            cbComplete.addActionListener(e -> {
                todo.setCompleted(cbComplete.isSelected());
                FileStorageUtil.saveTodos(todoList);
                refreshTodoList(parentPanel);
                mainTabbedPane.setComponentAt(0, createHomePanel());
            });

            JButton btnDelete = new JButton("删除");
            btnDelete.setForeground(Color.RED);
            btnDelete.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(parentPanel, "确定删除该待办？");
                if (confirm == JOptionPane.YES_OPTION) {
                    todoList.remove(todo);
                    FileStorageUtil.saveTodos(todoList);
                    refreshTodoList(parentPanel);
                    mainTabbedPane.setComponentAt(0, createHomePanel());
                }
            });

            itemPanel.add(cbComplete);
            itemPanel.add(lblContent);
            itemPanel.add(Box.createHorizontalGlue());
            itemPanel.add(btnDelete);
            listPanel.add(itemPanel);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        parentPanel.add(scrollPane, BorderLayout.CENTER);
        parentPanel.revalidate();
        parentPanel.repaint();
    }

    // 4. 倒计时工具面板（保留核心，无提醒）
    private JPanel createCountdownPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // 左侧快速按钮
        JPanel quickBtnPanel = new JPanel();
        quickBtnPanel.setLayout(new BoxLayout(quickBtnPanel, BoxLayout.Y_AXIS));
        quickBtnPanel.setBackground(new Color(245, 245, 245));
        quickBtnPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        JButton btn1Min = createQuickCountdownBtn("1分钟", 0, 1, 0);
        JButton btn3Min = createQuickCountdownBtn("3分钟", 0, 3, 0);
        JButton btn10Min = createQuickCountdownBtn("10分钟", 0, 10, 0);
        JButton btn25Min = createQuickCountdownBtn("25分钟", 0, 25, 0);

        quickBtnPanel.add(Box.createVerticalGlue());
        quickBtnPanel.add(btn1Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn3Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn10Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn25Min);
        quickBtnPanel.add(Box.createVerticalGlue());

        panel.add(quickBtnPanel, BorderLayout.WEST);

        // 右侧倒计时主体
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(245, 245, 245));

        // 标题
        JLabel lblTitle = new JLabel("设置倒计时时间");
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 24));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(lblTitle);
        rightPanel.add(Box.createVerticalStrut(25));

        // 输入框
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        inputPanel.setBackground(new Color(245, 245, 245));

        tfHour = new PlaceholderTextField(3);
        tfHour.setText("0");
        tfHour.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfHour);
        inputPanel.add(new JLabel(" 小时 "));

        tfMinute = new PlaceholderTextField(3);
        tfMinute.setText("0");
        tfMinute.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfMinute);
        inputPanel.add(new JLabel(" 分钟 "));

        tfSecond = new PlaceholderTextField(3);
        tfSecond.setText("0");
        tfSecond.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfSecond);
        inputPanel.add(new JLabel(" 秒 "));

        rightPanel.add(inputPanel);
        rightPanel.add(Box.createVerticalStrut(30));

        // 倒计时显示
        lblCountdownDisplay = new JLabel("00:00:00");
        lblCountdownDisplay.setFont(new Font("Digital-7", Font.BOLD, 70));
        lblCountdownDisplay.setForeground(new Color(25, 118, 210));
        lblCountdownDisplay.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(lblCountdownDisplay);
        rightPanel.add(Box.createVerticalStrut(30));

        // 按钮
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        btnPanel.setBackground(new Color(245, 245, 245));

        btnStartCountdown = new JButton("开始倒计时");
        btnStartCountdown.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnStartCountdown.setPreferredSize(new Dimension(160, 50));
        btnStartCountdown.setBackground(new Color(76, 175, 80));
        btnStartCountdown.setForeground(Color.WHITE);
        btnStartCountdown.setFocusPainted(false);
        btnStartCountdown.addActionListener(new CountdownStartListener());

        btnPauseCountdown = new JButton("暂停");
        btnPauseCountdown.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnPauseCountdown.setPreferredSize(new Dimension(100, 50));
        btnPauseCountdown.setBackground(new Color(255, 152, 0));
        btnPauseCountdown.setForeground(Color.WHITE);
        btnPauseCountdown.setFocusPainted(false);
        btnPauseCountdown.setEnabled(false);
        btnPauseCountdown.addActionListener(new CountdownPauseListener());

        btnCloseCountdown = new JButton("关闭");
        btnCloseCountdown.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnCloseCountdown.setPreferredSize(new Dimension(100, 50));
        btnCloseCountdown.setBackground(new Color(244, 67, 54));
        btnCloseCountdown.setForeground(Color.WHITE);
        btnCloseCountdown.setFocusPainted(false);
        btnCloseCountdown.setEnabled(false);
        btnCloseCountdown.addActionListener(new CountdownCloseListener());

        btnPanel.add(btnStartCountdown);
        btnPanel.add(btnPauseCountdown);
        btnPanel.add(btnCloseCountdown);
        rightPanel.add(btnPanel);

        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    // 创建快速倒计时按钮
    private JButton createQuickCountdownBtn(String text, int hour, int min, int sec) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(120, 45));
        btn.setBackground(new Color(33, 150, 243));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);

        btn.addActionListener(e -> {
            if (btnStartCountdown.isEnabled()) {
                tfHour.setText(String.valueOf(hour));
                tfMinute.setText(String.valueOf(min));
                tfSecond.setText(String.valueOf(sec));
            } else {
                JOptionPane.showMessageDialog(this, "请先关闭倒计时再修改时间！");
            }
        });
        return btn;
    }

    // 倒计时开始监听
    private class CountdownStartListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int hour = Integer.parseInt(tfHour.getText().trim());
                int minute = Integer.parseInt(tfMinute.getText().trim());
                int second = Integer.parseInt(tfSecond.getText().trim());

                if (hour < 0 || hour > 23) {
                    JOptionPane.showMessageDialog(null, "小时必须在 0-23 之间！");
                    return;
                }
                if (minute < 0 || minute > 59) {
                    JOptionPane.showMessageDialog(null, "分钟必须在 0-59 之间！");
                    return;
                }
                if (second < 0 || second > 59) {
                    JOptionPane.showMessageDialog(null, "秒必须在 0-59 之间！");
                    return;
                }

                countdownTotalSeconds = hour * 3600 + minute * 60 + second;
                if (countdownTotalSeconds <= 0) {
                    JOptionPane.showMessageDialog(null, "请输入有效的正整数时间！");
                    return;
                }

                updateCountdownLabel();
                isCountdownPaused = false;
                btnPauseCountdown.setText("暂停");
                lblCountdownDisplay.setForeground(new Color(25, 118, 210));

                tfHour.setEditable(false);
                tfMinute.setEditable(false);
                tfSecond.setEditable(false);
                btnStartCountdown.setEnabled(false);
                btnPauseCountdown.setEnabled(true);
                btnCloseCountdown.setEnabled(true);

                countdownTimer = new javax.swing.Timer(1000, new CountdownListener());
                countdownTimer.start();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "请输入纯数字！");
            }
        }
    }

    // 倒计时暂停监听
    private class CountdownPauseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!isCountdownPaused) {
                countdownTimer.stop();
                isCountdownPaused = true;
                btnPauseCountdown.setText("继续");
                lblCountdownDisplay.setForeground(Color.ORANGE);
            } else {
                countdownTimer.start();
                isCountdownPaused = false;
                btnPauseCountdown.setText("暂停");
                lblCountdownDisplay.setForeground(new Color(25, 118, 210));
            }
        }
    }

    // 倒计时关闭监听
    private class CountdownCloseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (countdownTimer != null) countdownTimer.stop();
            isCountdownPaused = false;
            countdownTotalSeconds = 0;
            updateCountdownLabel();

            btnStartCountdown.setEnabled(true);
            btnPauseCountdown.setEnabled(false);
            btnCloseCountdown.setEnabled(false);
            btnPauseCountdown.setText("暂停");
            lblCountdownDisplay.setForeground(new Color(25, 118, 210));

            tfHour.setEditable(true);
            tfMinute.setEditable(true);
            tfSecond.setEditable(true);
        }
    }

    // 倒计时监听器（无提醒）
    private class CountdownListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            countdownTotalSeconds--;
            if (countdownTotalSeconds <= 0) {
                countdownTimer.stop();
                lblCountdownDisplay.setText("时间到！");
                lblCountdownDisplay.setForeground(Color.RED);

                btnStartCountdown.setEnabled(true);
                btnPauseCountdown.setEnabled(false);
                btnCloseCountdown.setEnabled(false);
                btnPauseCountdown.setText("暂停");
                tfHour.setEditable(true);
                tfMinute.setEditable(true);
                tfSecond.setEditable(true);

                return;
            }
            updateCountdownLabel();
        }
    }

    // 更新倒计时显示
    private void updateCountdownLabel() {
        int hour = countdownTotalSeconds / 3600;
        int remain = countdownTotalSeconds % 3600;
        int min = remain / 60;
        int sec = remain % 60;
        lblCountdownDisplay.setText(String.format("%02d:%02d:%02d", hour, min, sec));
    }

    // 5. 数据可视化面板
    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 标签页切换图表
        JTabbedPane chartTabbedPane = new JTabbedPane(JTabbedPane.TOP);
        chartTabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 习惯打卡完成率图表
        ChartPanel habitChartPanel = ChartUtil.createHabitCompletionChart(recordList);
        chartTabbedPane.addTab("习惯打卡完成率", habitChartPanel);

        // 待办完成率图表
        ChartPanel todoChartPanel = ChartUtil.createTodoCompletionChart(recordList);
        chartTabbedPane.addTab("待办完成率", todoChartPanel);

        panel.add(chartTabbedPane, BorderLayout.CENTER);

        return panel;
    }

    // 程序入口
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TaskManagerSystem().setVisible(true);
        });
    }

    // -------------------------- 自定义占位符文本框 --------------------------
    static class PlaceholderTextField extends JTextField {
        private String placeholder;

        public PlaceholderTextField() {
            super();
        }

        public PlaceholderTextField(int columns) {
            super(columns);
        }

        public String getPlaceholder() {
            return placeholder;
        }

        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (placeholder == null || placeholder.isEmpty() || !getText().isEmpty()) {
                return;
            }

            // 绘制占位符文本
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(getDisabledTextColor());
            FontMetrics fm = g.getFontMetrics();
            int y = fm.getMaxAscent() + getInsets().top;
            g2.drawString(placeholder, getInsets().left, y);
        }
    }
}