package com.bookmanage.view;

import com.bookmanage.dao.UserDao;
import com.bookmanage.model.UserInfo;
import com.bookmanage.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 用户列表面板（管理员使用）
 */
public class UserListPanel extends JPanel {

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton addBtn;
    private JButton editBtn;
    private JButton deleteBtn;
    private JButton refreshBtn;

    private UserDao userDao;

    public UserListPanel() {
        this.userDao = new UserDao();
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.WHITE_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 顶部工具栏
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbarPanel.setOpaque(false);

        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, 35));
        Theme.styleTextField(searchField);

        JLabel searchLabel = new JLabel("搜索:");
        searchLabel.setFont(Theme.NORMAL_FONT);
        toolbarPanel.add(searchLabel);
        toolbarPanel.add(searchField);

        searchBtn = new JButton("🔍 搜索");
        Theme.styleButton(searchBtn, "PRIMARY");
        toolbarPanel.add(searchBtn);

        refreshBtn = new JButton("🔄 刷新");
        Theme.styleButton(refreshBtn, "INFO");
        toolbarPanel.add(refreshBtn);

        toolbarPanel.add(Box.createHorizontalStrut(20));
        addBtn = new JButton("➕ 新增");
        Theme.styleButton(addBtn, "SUCCESS");

        editBtn = new JButton("✏️ 编辑");
        Theme.styleButton(editBtn, "WARNING");

        deleteBtn = new JButton("🗑️ 删除");
        Theme.styleButton(deleteBtn, "DANGER");

        toolbarPanel.add(addBtn);
        toolbarPanel.add(editBtn);
        toolbarPanel.add(deleteBtn);

        add(toolbarPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = { "ID", "用户名", "昵称", "角色", "自我介绍" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        Theme.styleTable(userTable);

        // 设置列宽
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(250);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        // 事件绑定
        searchBtn.addActionListener(e -> search());
        refreshBtn.addActionListener(e -> loadData());
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    search();
                }
            }
        });

        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteUser());
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showEditDialog();
                }
            }
        });
    }

    private void loadData() {
        refreshBtn.setEnabled(false);
        searchBtn.setEnabled(false);

        ThreadPoolManager.getInstance().execute(() -> {
            List<UserInfo> users = userDao.findAll();

            SwingUtilities.invokeLater(() -> {
                tableModel.setRowCount(0);
                for (UserInfo user : users) {
                    tableModel.addRow(new Object[] {
                            user.getId(),
                            user.getUsername(),
                            user.getNickname(),
                            user.getRole(),
                            user.getIntroduce()
                    });
                }
                refreshBtn.setEnabled(true);
                searchBtn.setEnabled(true);
            });
        });
    }

    private void search() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        searchBtn.setEnabled(false);
        refreshBtn.setEnabled(false);

        ThreadPoolManager.getInstance().execute(() -> {
            List<UserInfo> users = userDao.search(keyword);

            SwingUtilities.invokeLater(() -> {
                tableModel.setRowCount(0);
                for (UserInfo user : users) {
                    tableModel.addRow(new Object[] {
                            user.getId(),
                            user.getUsername(),
                            user.getNickname(),
                            user.getRole(),
                            user.getIntroduce()
                    });
                }
                searchBtn.setEnabled(true);
                refreshBtn.setEnabled(true);
            });
        });
    }

    private void showAddDialog() {
        UserEditDialog dialog = new UserEditDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
        }
    }

    private void showEditDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        editBtn.setEnabled(false);

        ThreadPoolManager.getInstance().execute(() -> {
            UserInfo user = userDao.findById(userId);

            SwingUtilities.invokeLater(() -> {
                editBtn.setEnabled(true);

                if (user != null) {
                    UserEditDialog dialog = new UserEditDialog(
                            (Frame) SwingUtilities.getWindowAncestor(this), user);
                    dialog.setVisible(true);
                    if (dialog.isSaved()) {
                        loadData();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "未找到该用户", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);

        int option = JOptionPane.showConfirmDialog(this,
                "确定要删除用户 \"" + username + "\" 吗？", "确认删除",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            deleteBtn.setEnabled(false);

            ThreadPoolManager.getInstance().execute(() -> {
                boolean success = userDao.delete(userId);

                SwingUtilities.invokeLater(() -> {
                    deleteBtn.setEnabled(true);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                        loadData();
                    } else {
                        JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                });
            });
        }
    }
}
