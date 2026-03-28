import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 桌面倒计时器（最终完整版）
 * 新增：底部实时年月日时间显示、左侧快速时间按钮、界面放大、输入限制、暂停/关闭、声音提醒
 */
public class DesktopCountdown extends JFrame {
    // 倒计时核心变量
    private int totalSeconds;
    private Timer countdownTimer;
    private boolean isPaused = false;

    // 时间显示相关变量（新增）
    private JLabel lblCurrentTime;
    private Timer timeUpdateTimer;

    // UI组件
    private JTextField tfHour, tfMinute, tfSecond;
    private JLabel lblTimeDisplay;
    private JButton btnStart, btnPause, btnClose;

    // 构造方法：初始化界面+启动实时时间
    public DesktopCountdown() {
        setTitle("桌面倒计时器");
        setSize(750, 500); // 适配底部时间栏，窗口高度微调
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();

        // 启动实时时间更新定时器（每秒刷新）
        timeUpdateTimer = new Timer(1000, e -> updateCurrentTime());
        timeUpdateTimer.start();
    }

    // 初始化界面（核心修改：新增底部时间栏）
    private void initUI() {
        // 主面板改为BorderLayout，实现左右分栏+底部时间栏
        JPanel mainPanel = new JPanel(new BorderLayout(20, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 10, 25));
        mainPanel.setBackground(new Color(245, 245, 245));

        // -------------------------- 左侧：快速时间选择面板 --------------------------
        JPanel quickBtnPanel = new JPanel();
        quickBtnPanel.setLayout(new BoxLayout(quickBtnPanel, BoxLayout.Y_AXIS));
        quickBtnPanel.setBackground(new Color(245, 245, 245));
        quickBtnPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        // 快速时间按钮（1/3/10/25分钟）
        JButton btn1Min = createQuickBtn("1分钟", 0, 1, 0);
        JButton btn3Min = createQuickBtn("3分钟", 0, 3, 0);
        JButton btn10Min = createQuickBtn("10分钟", 0, 10, 0);
        JButton btn25Min = createQuickBtn("25分钟", 0, 25, 0);

        // 按钮垂直居中+间距
        quickBtnPanel.add(Box.createVerticalGlue());
        quickBtnPanel.add(btn1Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn3Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn10Min);
        quickBtnPanel.add(Box.createVerticalStrut(20));
        quickBtnPanel.add(btn25Min);
        quickBtnPanel.add(Box.createVerticalGlue());

        mainPanel.add(quickBtnPanel, BorderLayout.WEST);

        // -------------------------- 右侧：原界面内容（输入+显示+按钮） --------------------------
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(245, 245, 245));

        // 1. 标题标签（放大字体）
        JLabel lblTitle = new JLabel("设置倒计时时间");
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 24));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(lblTitle);
        rightPanel.add(Box.createVerticalStrut(25));

        // 2. 时间输入面板（居中布局）
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        inputPanel.setBackground(new Color(245, 245, 245));

        // 小时输入
        tfHour = new JTextField("0", 3);
        tfHour.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfHour);
        inputPanel.add(new JLabel(" 小时 "));

        // 分钟输入
        tfMinute = new JTextField("0", 3);
        tfMinute.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfMinute);
        inputPanel.add(new JLabel(" 分钟 "));

        // 秒输入
        tfSecond = new JTextField("0", 3);
        tfSecond.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputPanel.add(tfSecond);
        inputPanel.add(new JLabel(" 秒 "));

        rightPanel.add(inputPanel);
        rightPanel.add(Box.createVerticalStrut(30));

        // 3. 倒计时显示标签（放大字体）
        lblTimeDisplay = new JLabel("00:00:00");
        lblTimeDisplay.setFont(new Font("Digital-7", Font.BOLD, 70));
        lblTimeDisplay.setForeground(new Color(25, 118, 210));
        lblTimeDisplay.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(lblTimeDisplay);
        rightPanel.add(Box.createVerticalStrut(30));

        // 4. 功能按钮面板（放大按钮）
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        btnPanel.setBackground(new Color(245, 245, 245));

        // 开始按钮
        btnStart = new JButton("开始倒计时");
        btnStart.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnStart.setPreferredSize(new Dimension(160, 50));
        btnStart.setBackground(new Color(76, 175, 80));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);
        btnStart.addActionListener(new StartButtonListener());

        // 暂停按钮
        btnPause = new JButton("暂停");
        btnPause.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnPause.setPreferredSize(new Dimension(100, 50));
        btnPause.setBackground(new Color(255, 152, 0));
        btnPause.setForeground(Color.WHITE);
        btnPause.setFocusPainted(false);
        btnPause.setEnabled(false);
        btnPause.addActionListener(new PauseButtonListener());

        // 关闭按钮
        btnClose = new JButton("关闭");
        btnClose.setFont(new Font("微软雅黑", Font.BOLD, 18));
        btnClose.setPreferredSize(new Dimension(100, 50));
        btnClose.setBackground(new Color(244, 67, 54));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setEnabled(false);
        btnClose.addActionListener(new CloseButtonListener());

        btnPanel.add(btnStart);
        btnPanel.add(btnPause);
        btnPanel.add(btnClose);
        rightPanel.add(btnPanel);

        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // -------------------------- 底部：实时时间显示栏（红框位置，核心新增） --------------------------
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        timePanel.setBackground(new Color(245, 245, 245));
        timePanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));

        lblCurrentTime = new JLabel();
        lblCurrentTime.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        lblCurrentTime.setForeground(new Color(50, 50, 50));
        timePanel.add(lblCurrentTime);

        mainPanel.add(timePanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // -------------------------- 快速时间按钮创建工具方法 --------------------------
    private JButton createQuickBtn(String text, int hour, int min, int sec) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(120, 45));
        btn.setBackground(new Color(33, 150, 243));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);

        // 点击事件：自动填充时间（仅倒计时未运行时生效）
        btn.addActionListener(e -> {
            if (btnStart.isEnabled()) { // 仅未开始倒计时时可修改
                tfHour.setText(String.valueOf(hour));
                tfMinute.setText(String.valueOf(min));
                tfSecond.setText(String.valueOf(sec));
            } else {
                JOptionPane.showMessageDialog(null, "⏸️ 请先关闭倒计时再修改时间！");
            }
        });
        return btn;
    }

    // -------------------------- 实时时间更新方法（核心新增） --------------------------
    private void updateCurrentTime() {
        // 格式化时间：yyyy年MM月dd日 HH:mm:ss
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm:ss");
        String currentTime = sdf.format(new Date());
        lblCurrentTime.setText(currentTime);
    }

    // -------------------------- 原有功能逻辑（完整保留） --------------------------
    // 开始按钮监听器（输入范围限制）
    private class StartButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int hour = Integer.parseInt(tfHour.getText().trim());
                int minute = Integer.parseInt(tfMinute.getText().trim());
                int second = Integer.parseInt(tfSecond.getText().trim());

                // 严格输入范围校验
                if (hour < 0 || hour > 23) {
                    JOptionPane.showMessageDialog(null, "❌ 小时必须在 0-23 之间！");
                    return;
                }
                if (minute < 0 || minute > 59) {
                    JOptionPane.showMessageDialog(null, "❌ 分钟必须在 0-59 之间！");
                    return;
                }
                if (second < 0 || second > 59) {
                    JOptionPane.showMessageDialog(null, "❌ 秒必须在 0-59 之间！");
                    return;
                }

                totalSeconds = hour * 3600 + minute * 60 + second;
                if (totalSeconds <= 0) {
                    JOptionPane.showMessageDialog(null, "❌ 请输入有效的正整数时间！");
                    return;
                }

                // 初始化状态
                updateTimeLabel();
                isPaused = false;
                btnPause.setText("暂停");
                lblTimeDisplay.setForeground(new Color(25, 118, 210));

                // 锁定输入+切换按钮状态
                tfHour.setEditable(false);
                tfMinute.setEditable(false);
                tfSecond.setEditable(false);
                btnStart.setEnabled(false);
                btnPause.setEnabled(true);
                btnClose.setEnabled(true);

                // 启动倒计时
                countdownTimer = new Timer(1000, new CountdownListener());
                countdownTimer.start();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "❌ 请输入纯数字！");
            }
        }
    }

    // 暂停/继续按钮监听器
    private class PauseButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!isPaused) {
                countdownTimer.stop();
                isPaused = true;
                btnPause.setText("继续");
                lblTimeDisplay.setForeground(Color.ORANGE);
            } else {
                countdownTimer.start();
                isPaused = false;
                btnPause.setText("暂停");
                lblTimeDisplay.setForeground(new Color(25, 118, 210));
            }
        }
    }

    // 关闭按钮监听器
    private class CloseButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (countdownTimer != null) countdownTimer.stop();
            isPaused = false;
            totalSeconds = 0;
            updateTimeLabel();

            // 重置状态
            btnStart.setEnabled(true);
            btnPause.setEnabled(false);
            btnClose.setEnabled(false);
            btnPause.setText("暂停");
            lblTimeDisplay.setForeground(new Color(25, 118, 210));

            // 恢复输入
            tfHour.setEditable(true);
            tfMinute.setEditable(true);
            tfSecond.setEditable(true);
        }
    }

    // 倒计时逻辑
    private class CountdownListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            totalSeconds--;
            if (totalSeconds <= 0) {
                countdownTimer.stop();
                lblTimeDisplay.setText("时间到！");
                lblTimeDisplay.setForeground(Color.RED);

                // 重置状态
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
                btnClose.setEnabled(false);
                btnPause.setText("暂停");
                tfHour.setEditable(true);
                tfMinute.setEditable(true);
                tfSecond.setEditable(true);

                playReminderSound();
                return;
            }
            updateTimeLabel();
        }
    }

    // 时间格式化
    private void updateTimeLabel() {
        int hour = totalSeconds / 3600;
        int remain = totalSeconds % 3600;
        int min = remain / 60;
        int sec = remain % 60;
        lblTimeDisplay.setText(String.format("%02d:%02d:%02d", hour, min, sec));
    }

    // 提醒声音
    private void playReminderSound() {
        Toolkit.getDefaultToolkit().beep();
        try {
            Clip clip = AudioSystem.getClip();
            AudioInputStream inputStream = AudioSystem.getAudioInputStream(
                    DesktopCountdown.class.getResource("/javax/swing/plaf/metal/sounds/awtherro.wav")
            );
            clip.open(inputStream);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            System.out.println("音频播放失败，使用系统提醒");
        }
        JOptionPane.showMessageDialog(null, "⏰ 倒计时结束！", "提醒", JOptionPane.INFORMATION_MESSAGE);
    }

    // 程序入口
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DesktopCountdown().setVisible(true);
        });
    }
}