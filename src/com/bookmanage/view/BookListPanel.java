package com.bookmanage.view;

import com.bookmanage.dao.BookDao;
import com.bookmanage.model.Book;
import com.bookmanage.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 图书列表面板
 */
public class BookListPanel extends JPanel {

    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchBtn;
    private JButton addBtn;
    private JButton editBtn;
    private JButton deleteBtn;
    private JButton refreshBtn;

    private BookDao bookDao;
    private boolean isAdminMode;

    public BookListPanel(boolean isAdminMode) {
        this.isAdminMode = isAdminMode;
        this.bookDao = new BookDao();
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

        if (isAdminMode) {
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
        }

        add(toolbarPanel, BorderLayout.NORTH);

        // 表格
        String[] columns = { "ID", "书名", "作者", "价格", "ISBN", "出版社", "库存", "简介" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        Theme.styleTable(bookTable);

        // 设置列宽
        bookTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        bookTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        bookTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        bookTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        bookTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        bookTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        bookTable.getColumnModel().getColumn(6).setPreferredWidth(50);
        bookTable.getColumnModel().getColumn(7).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(bookTable);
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

        if (isAdminMode) {
            addBtn.addActionListener(e -> showAddDialog());
            editBtn.addActionListener(e -> showEditDialog());
            deleteBtn.addActionListener(e -> deleteBook());
            bookTable.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        showEditDialog();
                    }
                }
            });
        }
    }

    private void loadData() {
        refreshBtn.setEnabled(false);
        searchBtn.setEnabled(false);

        ThreadPoolManager.getInstance().execute(() -> {
            List<Book> books = bookDao.findAll();

            SwingUtilities.invokeLater(() -> {
                tableModel.setRowCount(0);
                for (Book book : books) {
                    tableModel.addRow(new Object[] {
                            book.getId(),
                            book.getBookname(),
                            book.getAuthor(),
                            book.getPrice(),
                            book.getIsbn(),
                            book.getCompany(),
                            book.getNum(),
                            book.getComment()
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
            List<Book> books = bookDao.search(keyword);

            SwingUtilities.invokeLater(() -> {
                tableModel.setRowCount(0);
                for (Book book : books) {
                    tableModel.addRow(new Object[] {
                            book.getId(),
                            book.getBookname(),
                            book.getAuthor(),
                            book.getPrice(),
                            book.getIsbn(),
                            book.getCompany(),
                            book.getNum(),
                            book.getComment()
                    });
                }
                searchBtn.setEnabled(true);
                refreshBtn.setEnabled(true);
            });
        });
    }

    private void showAddDialog() {
        BookEditDialog dialog = new BookEditDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadData();
        }
    }

    private void showEditDialog() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一本图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);

        if (isAdminMode) {
            editBtn.setEnabled(false);
        }

        ThreadPoolManager.getInstance().execute(() -> {
            Book book = bookDao.findById(bookId);

            SwingUtilities.invokeLater(() -> {
                if (isAdminMode) {
                    editBtn.setEnabled(true);
                }

                if (book != null) {
                    BookEditDialog dialog = new BookEditDialog(
                            (Frame) SwingUtilities.getWindowAncestor(this), book);
                    dialog.setVisible(true);
                    if (dialog.isSaved()) {
                        loadData();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "未找到该图书", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }

    private void deleteBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的图书", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookId = (int) tableModel.getValueAt(selectedRow, 0);
        String bookName = (String) tableModel.getValueAt(selectedRow, 1);

        int option = JOptionPane.showConfirmDialog(this,
                "确定要删除图书《" + bookName + "》吗？", "确认删除",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            deleteBtn.setEnabled(false);

            ThreadPoolManager.getInstance().execute(() -> {
                boolean success = bookDao.delete(bookId);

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
