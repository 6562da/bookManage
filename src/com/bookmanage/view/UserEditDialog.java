package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;
import com.bookmanage.util.Theme;

import javax.swing.*;
import java.awt.*;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 用户编辑对话框（新增/修改）
 */
public class UserEditDialog extends JDialog {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nicknameField;
    private JTextField introduceField;
    private JComboBox<String> roleComboBox;

    private JButton saveBtn;
    private JButton cancelBtn;

    private UserDao userDao;
    private UserInfo user;
    private boolean saved = false;
    private boolean isEditMode;

    public UserEditDialog(Frame owner, UserInfo user) {
        super(owner, user == null ? "新增用户" : "编辑用户", true);
        this.user = user;
        this.isEditMode = (user != null);
        this.userDao = new UserDao();
        initUI();
        if (user != null) {
            fillData();
        }
    }

    private void initUI() {
        setSize(450, 420);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Theme.WHITE_COLOR);

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // 用户名
        addFormRow(formPanel, gbc, row, "用户名 *");
        usernameField = new JTextField(20);
        usernameField.setEnabled(!isEditMode); // 编辑模式下用户名不可修改
        addField(formPanel, gbc, row++, usernameField);

        // 密码
        String pwdLabel = isEditMode ? "新密码" : "密码 *";
        addFormRow(formPanel, gbc, row, pwdLabel);
        passwordField = new JPasswordField(20);
        addField(formPanel, gbc, row++, passwordField);

        // 确认密码
        String confirmLabel = isEditMode ? "确认新密码" : "确认密码 *";
        addFormRow(formPanel, gbc, row, confirmLabel);
        confirmPasswordField = new JPasswordField(20);
        addField(formPanel, gbc, row++, confirmPasswordField);

        // 昵称
        addFormRow(formPanel, gbc, row, "昵称 *");
        nicknameField = new JTextField(20);
        addField(formPanel, gbc, row++, nicknameField);

        // 角色
        addFormRow(formPanel, gbc, row, "角色 *");
        roleComboBox = new JComboBox<>(new String[] { "用户", "管理员" });
        roleComboBox.setFont(Theme.NORMAL_FONT);
        roleComboBox.setBackground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(roleComboBox, gbc);

        // 自我介绍
        addFormRow(formPanel, gbc, row, "自我介绍");
        introduceField = new JTextField(20);
        addField(formPanel, gbc, row++, introduceField);

        if (isEditMode) {
            // 编辑模式提示
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            JLabel tipLabel = new JLabel("提示：密码留空则不修改");
            tipLabel.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
            tipLabel.setForeground(Color.GRAY);
            formPanel.add(tipLabel, gbc);
        }

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        saveBtn = new JButton("💾 保存");
        Theme.styleButton(saveBtn, "SUCCESS");
        saveBtn.setPreferredSize(new Dimension(100, 35));

        cancelBtn = new JButton("取消");
        Theme.styleButton(cancelBtn, "INFO");
        cancelBtn.setPreferredSize(new Dimension(100, 35));

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 事件
        saveBtn.addActionListener(e -> save());

        cancelBtn.addActionListener(e -> dispose());
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        JLabel label = new JLabel(labelText + ":");
        label.setFont(Theme.NORMAL_FONT);
        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, JTextField field) {
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Theme.styleTextField(field);
        panel.add(field, gbc);
    }

    private void fillData() {
        usernameField.setText(user.getUsername());
        nicknameField.setText(user.getNickname());
        roleComboBox.setSelectedItem(user.getRole());
        introduceField.setText(user.getIntroduce());
    }

    private void save() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String nickname = nicknameField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();
        String introduce = introduceField.getText().trim();

        // 校验
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入昵称", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 新增模式必须输入密码
        if (!isEditMode && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 如果输入了密码，检查两次是否一致
        if (!password.isEmpty() && !password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 禁用按钮防止重复点击
        saveBtn.setEnabled(false);
        saveBtn.setText("保存中...");

        if (isEditMode) {
            // 编辑模式
            user.setNickname(nickname);
            user.setRole(role);
            user.setIntroduce(introduce);

            final String newPassword = password;

            ThreadPoolManager.getInstance().execute(() -> {
                boolean success;
                if (!newPassword.isEmpty()) {
                    success = userDao.updateWithPassword(user, newPassword);
                } else {
                    success = userDao.update(user);
                }

                SwingUtilities.invokeLater(() -> {
                    saveBtn.setEnabled(true);
                    saveBtn.setText("💾 保存");

                    if (success) {
                        saved = true;
                        JOptionPane.showMessageDialog(UserEditDialog.this, "用户信息修改成功", "成功",
                                JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(UserEditDialog.this, "保存失败，请稍后重试", "错误",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });
            });
        } else {
            // 新增模式
            ThreadPoolManager.getInstance().execute(() -> {
                // 检查用户名是否存在
                if (userDao.isUsernameExists(username)) {
                    SwingUtilities.invokeLater(() -> {
                        saveBtn.setEnabled(true);
                        saveBtn.setText("💾 保存");
                        JOptionPane.showMessageDialog(UserEditDialog.this, "用户名已存在", "提示", JOptionPane.WARNING_MESSAGE);
                    });
                    return;
                }

                UserInfo newUser = new UserInfo(username, password, role, nickname, introduce);
                boolean success = userDao.register(newUser);

                SwingUtilities.invokeLater(() -> {
                    saveBtn.setEnabled(true);
                    saveBtn.setText("💾 保存");

                    if (success) {
                        saved = true;
                        JOptionPane.showMessageDialog(UserEditDialog.this, "用户添加成功", "成功",
                                JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(UserEditDialog.this, "保存失败，请稍后重试", "错误",
                                JOptionPane.ERROR_MESSAGE);
                    }
                });
            });
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
