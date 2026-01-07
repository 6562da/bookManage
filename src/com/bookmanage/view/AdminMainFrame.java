package com.bookmanage.view;

import com.bookmanage.model.UserInfo;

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
        mainPanel.setBackground(new Color(245, 245, 250));

        // 顶部标题栏
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 标签页面板
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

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
        headerPanel.setBackground(new Color(46, 139, 87)); // 管理员用不同颜色
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("🔧 图书借阅管理系统 - 管理后台");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);

        JLabel userLabel = new JLabel("管理员：" + currentUser.getNickname());
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        userPanel.add(userLabel);

        JButton logoutBtn = new JButton("退出登录");
        logoutBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        logoutBtn.setFocusPainted(false);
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
        panel.setBackground(Color.WHITE);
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
            label.setFont(new Font("微软雅黑", Font.BOLD, 14));
            panel.add(label, gbc);

            gbc.gridx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            JLabel value = new JLabel(values[i] != null ? values[i] : "");
            value.setFont(new Font("微软雅黑", Font.PLAIN, 14));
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
