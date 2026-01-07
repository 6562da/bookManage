package com.bookmanage.view;

import com.bookmanage.model.UserInfo;
import com.bookmanage.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 管理员主界面
 */
public class AdminMainFrame extends JFrame {

    private UserInfo currentUser;
    private JTabbedPane tabbedPane;

    public AdminMainFrame(UserInfo user) {
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        setTitle("图书借阅管理系统 - 管理员: " + currentUser.getNickname());
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BACKGROUND_COLOR);

        // 顶部标题栏
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 标签页面板
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.NORMAL_FONT);
        tabbedPane.setBackground(Theme.WHITE_COLOR);

        // 图书管理面板
        BookListPanel bookPanel = new BookListPanel(true); // true = 管理模式
        tabbedPane.addTab("📚 图书管理", bookPanel);

        // 用户管理面板
        UserListPanel userPanel = new UserListPanel();
        tabbedPane.addTab("👥 用户管理", userPanel);

        // 个人信息面板
        JPanel profilePanel = createProfilePanel();
        tabbedPane.addTab("👤 个人信息", profilePanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.ADMIN_HEADER_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("🔧 图书借阅管理系统 - 管理后台");
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.WHITE_COLOR);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        JLabel userLabel = new JLabel("管理员：" + currentUser.getNickname());
        userLabel.setFont(Theme.NORMAL_FONT);
        userLabel.setForeground(Theme.WHITE_COLOR);
        userPanel.add(userLabel);

        JButton logoutBtn = new JButton("退出登录");
        Theme.styleButton(logoutBtn, "DANGER");
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        userPanel.add(logoutBtn);

        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.WHITE_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // 用户信息展示
        String[] labels = { "用户名:", "昵称:", "角色:", "自我介绍:" };
        String[] values = { currentUser.getUsername(), currentUser.getNickname(),
                currentUser.getRole(), currentUser.getIntroduce() };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.anchor = GridBagConstraints.EAST;
            JLabel label = new JLabel(labels[i]);
            label.setFont(Theme.SUBTITLE_FONT);
            label.setForeground(Theme.PRIMARY_COLOR);
            panel.add(label, gbc);

            gbc.gridx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            JLabel value = new JLabel(values[i] != null ? values[i] : "");
            value.setFont(Theme.NORMAL_FONT);
            panel.add(value, gbc);
        }

        return panel;
    }

    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        }
    }
}
