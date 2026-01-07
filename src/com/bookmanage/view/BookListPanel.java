package com.bookmanage.view;

import com.bookmanage.dao.BookDao;
import com.bookmanage.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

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
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 顶部工具栏
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbarPanel.setOpaque(false);

        searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(200, 30));
        toolbarPanel.add(new JLabel("搜索:"));
        toolbarPanel.add(searchField);

        searchBtn = createButton("🔍 搜索", new Color(70, 130, 180));
        toolbarPanel.add(searchBtn);

        refreshBtn = createButton("🔄 刷新", new Color(100, 149, 237));
        toolbarPanel.add(refreshBtn);

        if (isAdminMode) {
            toolbarPanel.add(Box.createHorizontalStrut(20));
            addBtn = createButton("➕ 新增", new Color(46, 139, 87));
            editBtn = createButton("✏️ 编辑", new Color(255, 165, 0));
            deleteBtn = createButton("🗑️ 删除", new Color(220, 53, 69));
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
        bookTable.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        bookTable.setRowHeight(28);
        bookTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        bookTable.getTableHeader().setBackground(new Color(240, 240, 240));
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setGridColor(new Color(230, 230, 230));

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

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Book> books = bookDao.findAll();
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
    }

    private void search() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }

        tableModel.setRowCount(0);
        List<Book> books = bookDao.search(keyword);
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
        Book book = bookDao.findById(bookId);
        if (book != null) {
            BookEditDialog dialog = new BookEditDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), book);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadData();
            }
        }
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
            if (bookDao.delete(bookId)) {
                JOptionPane.showMessageDialog(this, "删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
