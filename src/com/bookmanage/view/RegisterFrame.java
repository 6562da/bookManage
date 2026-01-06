package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
        setSize(450, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(236, 233, 216));

        int labelX = 100;
        int fieldX = 180;
        int fieldWidth = 150;
        int fieldHeight = 25;
        int startY = 40;
        int gap = 40;

        // 用户名
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        usernameLabel.setBounds(labelX, startY, 70, fieldHeight);
        mainPanel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(fieldX, startY, fieldWidth, fieldHeight);
        mainPanel.add(usernameField);

        // 密码
        JLabel passwordLabel = new JLabel("密    码:");
        passwordLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        passwordLabel.setBounds(labelX, startY + gap, 70, fieldHeight);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(fieldX, startY + gap, fieldWidth, fieldHeight);
        mainPanel.add(passwordField);

        // 确认密码
        JLabel confirmLabel = new JLabel("密码确认:");
        confirmLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        confirmLabel.setBounds(labelX, startY + gap * 2, 70, fieldHeight);
        mainPanel.add(confirmLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(fieldX, startY + gap * 2, fieldWidth, fieldHeight);
        mainPanel.add(confirmPasswordField);

        // 昵称
        JLabel nicknameLabel = new JLabel("昵    称:");
        nicknameLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        nicknameLabel.setBounds(labelX, startY + gap * 3, 70, fieldHeight);
        mainPanel.add(nicknameLabel);

        nicknameField = new JTextField();
        nicknameField.setBounds(fieldX, startY + gap * 3, fieldWidth, fieldHeight);
        mainPanel.add(nicknameField);

        // 自我介绍
        JLabel introduceLabel = new JLabel("自我介绍:");
        introduceLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        introduceLabel.setBounds(labelX, startY + gap * 4, 70, fieldHeight);
        mainPanel.add(introduceLabel);

        introduceField = new JTextField();
        introduceField.setBounds(fieldX, startY + gap * 4, fieldWidth, fieldHeight);
        mainPanel.add(introduceField);

        // 角色选择
        JLabel roleLabel = new JLabel("角    色:");
        roleLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        roleLabel.setBounds(labelX, startY + gap * 5, 70, fieldHeight);
        mainPanel.add(roleLabel);

        roleComboBox = new JComboBox<>(new String[] { "用户", "管理员" });
        roleComboBox.setBounds(fieldX, startY + gap * 5, 80, fieldHeight);
        mainPanel.add(roleComboBox);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(236, 233, 216));
        buttonPanel.setBounds(80, startY + gap * 6 + 10, 280, 40);

        confirmBtn = new JButton("确定");
        confirmBtn.setPreferredSize(new Dimension(70, 28));

        clearBtn = new JButton("清空");
        clearBtn.setPreferredSize(new Dimension(70, 28));

        cancelBtn = new JButton("放弃");
        cancelBtn.setPreferredSize(new Dimension(70, 28));

        buttonPanel.add(confirmBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel);

        add(mainPanel);

        // 事件监听
        confirmBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backToLogin();
            }
        });

        // 关闭窗口时返回登录界面
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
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

        // 检查用户名是否存在
        if (userDao.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "用户名已存在", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 注册
        UserInfo userInfo = new UserInfo(username, password, role, nickname, introduce);
        boolean success = userDao.register(userInfo);

        if (success) {
            JOptionPane.showMessageDialog(this, "注册成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            backToLogin();
        } else {
            JOptionPane.showMessageDialog(this, "注册失败，请稍后重试", "错误", JOptionPane.ERROR_MESSAGE);
        }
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
