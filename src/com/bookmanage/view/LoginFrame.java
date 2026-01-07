package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
        setTitle("用户登录");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(236, 233, 216));

        // 用户名标签和输入框
        JLabel usernameLabel = new JLabel("用户名:");
        usernameLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        usernameLabel.setBounds(100, 60, 60, 25);
        mainPanel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(170, 60, 150, 25);
        mainPanel.add(usernameField);

        // 密码标签和输入框
        JLabel passwordLabel = new JLabel("密  码:");
        passwordLabel.setFont(new Font("宋体", Font.PLAIN, 14));
        passwordLabel.setBounds(100, 110, 60, 25);
        mainPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(170, 110, 150, 25);
        mainPanel.add(passwordField);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(new Color(236, 233, 216));
        buttonPanel.setBounds(80, 170, 280, 40);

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

        // 注册链接
        registerBtn = new JButton("没有账号？点击注册");
        registerBtn.setBounds(145, 215, 150, 25);
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setForeground(Color.BLUE);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(registerBtn);

        add(mainPanel);

        // 事件监听
        confirmBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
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
                System.exit(0);
            }
        });

        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterFrame();
            }
        });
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

        // 尝试以用户或管理员身份登录
        UserInfo user = userDao.login(username, password, "用户");
        if (user == null) {
            user = userDao.login(username, password, "管理员");
        }

        if (user != null) {
            JOptionPane.showMessageDialog(this, "登录成功！欢迎 " + user.getNickname(), "成功", JOptionPane.INFORMATION_MESSAGE);

            // 根据角色跳转到对应的主界面
            this.dispose(); // 关闭登录窗口

            if ("管理员".equals(user.getRole())) {
                AdminMainFrame adminFrame = new AdminMainFrame(user);
                adminFrame.setVisible(true);
            } else {
                UserMainFrame userFrame = new UserMainFrame(user);
                userFrame.setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "错误", JOptionPane.ERROR_MESSAGE);
        }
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
