package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;
import com.bookmanage.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 登录界面
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton confirmBtn;
    private JButton clearBtn;
    private JButton cancelBtn;
    private JButton registerBtn;

    private UserDao userDao;

    public LoginFrame() {
        userDao = new UserDao();
        initUI();
    }

    private void initUI() {
        setTitle("图书借阅管理系统");
        setSize(500, 380); // 稍微加大尺寸
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(Theme.BACKGROUND_COLOR);

        // 标题
        JLabel titleLabel = new JLabel("欢迎登录", JLabel.CENTER);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.PRIMARY_COLOR);
        titleLabel.setBounds(0, 30, 500, 40);
        mainPanel.add(titleLabel);

        // 用户名标签和输入框
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(Theme.NORMAL_FONT);
        usernameLabel.setBounds(100, 100, 60, 30);
        mainPanel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(170, 100, 200, 30);
        Theme.styleTextField(usernameField);
        mainPanel.add(usernameField);

        // 密码标签和输入框
        JLabel passwordLabel = new JLabel("密  码:");
        passwordLabel.setFont(Theme.NORMAL_FONT);
        passwordLabel.setBounds(100, 150, 60, 30);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(170, 150, 200, 30);
        Theme.styleTextField(passwordField);
        mainPanel.add(passwordField);

        // 按钮面板
        confirmBtn = new JButton("登录");
        Theme.styleButton(confirmBtn, "PRIMARY");
        confirmBtn.setBounds(100, 220, 90, 35);
        mainPanel.add(confirmBtn);

        cancelBtn = new JButton("退出");
        Theme.styleButton(cancelBtn, "DANGER");
        cancelBtn.setBounds(310, 220, 90, 35);
        mainPanel.add(cancelBtn);

        clearBtn = new JButton("重置");
        Theme.styleButton(clearBtn, "WARNING");
        clearBtn.setBounds(205, 220, 90, 35);
        mainPanel.add(clearBtn);

        // 注册链接
        registerBtn = new JButton("没有账号？立即注册");
        registerBtn.setBounds(0, 280, 500, 30);
        registerBtn.setFont(Theme.NORMAL_FONT);
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setFocusPainted(false);
        registerBtn.setForeground(Theme.PRIMARY_COLOR);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(registerBtn);

        add(mainPanel);

        // 事件监听
        confirmBtn.addActionListener(e -> login());

        clearBtn.addActionListener(e -> clearFields());

        cancelBtn.addActionListener(e -> System.exit(0));

        registerBtn.addActionListener(e -> openRegisterFrame());

        // Enter键登录
        KeyAdapter enterKeyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    login();
                }
            }
        };
        usernameField.addKeyListener(enterKeyAdapter);
        passwordField.addKeyListener(enterKeyAdapter);
    }

    /**
     * 登录验证
     */
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 禁用按钮防止重复点击
        confirmBtn.setEnabled(false);
        confirmBtn.setText("登录中...");

        // 异步执行登录验证
        ThreadPoolManager.getInstance().execute(() -> {
            // 尝试以用户或管理员身份登录
            UserInfo user = userDao.login(username, password, "用户");
            if (user == null) {
                user = userDao.login(username, password, "管理员");
            }

            final UserInfo loggedUser = user;

            SwingUtilities.invokeLater(() -> {
                confirmBtn.setEnabled(true);
                confirmBtn.setText("登录");

                if (loggedUser != null) {
                    // 根据角色跳转到对应的主界面
                    this.dispose(); // 关闭登录窗口

                    if ("管理员".equals(loggedUser.getRole())) {
                        AdminMainFrame adminFrame = new AdminMainFrame(loggedUser);
                        adminFrame.setVisible(true);
                    } else {
                        UserMainFrame userFrame = new UserMainFrame(loggedUser);
                        userFrame.setVisible(true);
                    }
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "用户名或密码错误", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }

    /**
     * 清空输入框
     */
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }

    /**
     * 打开注册界面
     */
    private void openRegisterFrame() {
        this.setVisible(false);
        RegisterFrame registerFrame = new RegisterFrame(this);
        registerFrame.setVisible(true);
    }
}
