package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;
import com.bookmanage.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 注册界面
 */
public class RegisterFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nicknameField;
    private JTextField introduceField;
    private JComboBox<String> roleComboBox;
    private JButton confirmBtn;
    private JButton clearBtn;
    private JButton cancelBtn;

    private UserDao userDao;
    private LoginFrame loginFrame;

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        userDao = new UserDao();
        initUI();
    }

    private void initUI() {
        setTitle("注册用户");
        setSize(450, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(Theme.BACKGROUND_COLOR);

        int labelX = 60;
        int fieldX = 140;
        int fieldWidth = 200;
        int fieldHeight = 30;
        int startY = 30;
        int gap = 45;

        // 用户名
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(Theme.NORMAL_FONT);
        usernameLabel.setBounds(labelX, startY, 70, fieldHeight);
        mainPanel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(fieldX, startY, fieldWidth, fieldHeight);
        Theme.styleTextField(usernameField);
        mainPanel.add(usernameField);

        // 密码
        JLabel passwordLabel = new JLabel("密    码:");
        passwordLabel.setFont(Theme.NORMAL_FONT);
        passwordLabel.setBounds(labelX, startY + gap, 70, fieldHeight);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(fieldX, startY + gap, fieldWidth, fieldHeight);
        Theme.styleTextField(passwordField);
        mainPanel.add(passwordField);

        // 确认密码
        JLabel confirmLabel = new JLabel("密码确认:");
        confirmLabel.setFont(Theme.NORMAL_FONT);
        confirmLabel.setBounds(labelX, startY + gap * 2, 70, fieldHeight);
        mainPanel.add(confirmLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(fieldX, startY + gap * 2, fieldWidth, fieldHeight);
        Theme.styleTextField(confirmPasswordField);
        mainPanel.add(confirmPasswordField);

        // 昵称
        JLabel nicknameLabel = new JLabel("昵    称:");
        nicknameLabel.setFont(Theme.NORMAL_FONT);
        nicknameLabel.setBounds(labelX, startY + gap * 3, 70, fieldHeight);
        mainPanel.add(nicknameLabel);

        nicknameField = new JTextField();
        nicknameField.setBounds(fieldX, startY + gap * 3, fieldWidth, fieldHeight);
        Theme.styleTextField(nicknameField);
        mainPanel.add(nicknameField);

        // 自我介绍
        JLabel introduceLabel = new JLabel("自我介绍:");
        introduceLabel.setFont(Theme.NORMAL_FONT);
        introduceLabel.setBounds(labelX, startY + gap * 4, 70, fieldHeight);
        mainPanel.add(introduceLabel);

        introduceField = new JTextField();
        introduceField.setBounds(fieldX, startY + gap * 4, fieldWidth, fieldHeight);
        Theme.styleTextField(introduceField);
        mainPanel.add(introduceField);

        // 角色选择
        JLabel roleLabel = new JLabel("角    色:");
        roleLabel.setFont(Theme.NORMAL_FONT);
        roleLabel.setBounds(labelX, startY + gap * 5, 70, fieldHeight);
        mainPanel.add(roleLabel);

        roleComboBox = new JComboBox<>(new String[] { "用户", "管理员" });
        roleComboBox.setBounds(fieldX, startY + gap * 5, 100, fieldHeight);
        roleComboBox.setFont(Theme.NORMAL_FONT);
        roleComboBox.setBackground(Color.WHITE);
        mainPanel.add(roleComboBox);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Theme.BACKGROUND_COLOR);
        buttonPanel.setBounds(50, startY + gap * 6 + 15, 350, 40);

        confirmBtn = new JButton("注册");
        confirmBtn.setPreferredSize(new Dimension(80, 35));
        Theme.styleButton(confirmBtn, "PRIMARY");

        clearBtn = new JButton("清空");
        clearBtn.setPreferredSize(new Dimension(80, 35));
        Theme.styleButton(clearBtn, "WARNING");

        cancelBtn = new JButton("返回");
        cancelBtn.setPreferredSize(new Dimension(80, 35));
        Theme.styleButton(cancelBtn, "INFO");

        buttonPanel.add(confirmBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel);

        add(mainPanel);

        // 事件监听
        confirmBtn.addActionListener(e -> register());

        clearBtn.addActionListener(e -> clearFields());

        cancelBtn.addActionListener(e -> backToLogin());

        // 关闭窗口时返回登录界面
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                backToLogin();
            }
        });
    }

    /**
     * 注册操作
     */
    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String nickname = nicknameField.getText().trim();
        String introduce = introduceField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();

        // 校验
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入昵称", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 禁用按钮防止重复点击
        confirmBtn.setEnabled(false);
        confirmBtn.setText("注册中...");

        // 异步执行注册
        ThreadPoolManager.getInstance().execute(() -> {
            // 检查用户名是否存在
            boolean exists = userDao.isUsernameExists(username);

            if (exists) {
                SwingUtilities.invokeLater(() -> {
                    confirmBtn.setEnabled(true);
                    confirmBtn.setText("注册");
                    JOptionPane.showMessageDialog(RegisterFrame.this, "用户名已存在", "提示", JOptionPane.WARNING_MESSAGE);
                });
                return;
            }

            // 注册
            UserInfo userInfo = new UserInfo(username, password, role, nickname, introduce);
            boolean success = userDao.register(userInfo);

            SwingUtilities.invokeLater(() -> {
                confirmBtn.setEnabled(true);
                confirmBtn.setText("注册");

                if (success) {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "注册成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    backToLogin();
                } else {
                    JOptionPane.showMessageDialog(RegisterFrame.this, "注册失败，请稍后重试", "错误", JOptionPane.ERROR_MESSAGE);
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
        confirmPasswordField.setText("");
        nicknameField.setText("");
        introduceField.setText("");
        roleComboBox.setSelectedIndex(0);
        usernameField.requestFocus();
    }

    /**
     * 返回登录界面
     */
    private void backToLogin() {
        this.dispose();
        if (loginFrame != null) {
            loginFrame.setVisible(true);
        }
    }
}
