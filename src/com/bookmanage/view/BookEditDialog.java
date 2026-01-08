package com.bookmanage.view;

import com.bookmanage.dao.BookDao;
import com.bookmanage.model.Book;
import com.bookmanage.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import com.bookmanage.util.ThreadPoolManager;

/**
 * 图书编辑对话框（新增/修改）
 */
public class BookEditDialog extends JDialog {

    private JTextField booknameField;
    private JTextField authorField;
    private JTextField priceField;
    private JTextField isbnField;
    private JTextField companyField;
    private JTextField numField;
    private JTextArea commentArea;

    private JButton saveBtn;
    private JButton cancelBtn;

    private BookDao bookDao;
    private Book book;
    private boolean saved = false;

    public BookEditDialog(Frame owner, Book book) {
        super(owner, book == null ? "新增图书" : "编辑图书", true);
        this.book = book;
        this.bookDao = new BookDao();
        initUI();
        if (book != null) {
            fillData();
        }
    }

    private void initUI() {
        setSize(500, 500);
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

        String[] labels = { "书名 *", "作者 *", "价格 *", "ISBN *", "出版社 *", "库存 *", "图书介绍 *" };

        // 书名
        addFormRow(formPanel, gbc, 0, labels[0]);
        booknameField = new JTextField(25);
        addField(formPanel, gbc, 0, booknameField);

        // 作者
        addFormRow(formPanel, gbc, 1, labels[1]);
        authorField = new JTextField(25);
        addField(formPanel, gbc, 1, authorField);

        // 价格
        addFormRow(formPanel, gbc, 2, labels[2]);
        priceField = new JTextField(10);
        addField(formPanel, gbc, 2, priceField);

        // ISBN
        addFormRow(formPanel, gbc, 3, labels[3]);
        isbnField = new JTextField(20);
        addField(formPanel, gbc, 3, isbnField);

        // 出版社
        addFormRow(formPanel, gbc, 4, labels[4]);
        companyField = new JTextField(20);
        addField(formPanel, gbc, 4, companyField);

        // 库存
        addFormRow(formPanel, gbc, 5, labels[5]);
        numField = new JTextField(8);
        addField(formPanel, gbc, 5, numField);

        // 图书介绍
        addFormRow(formPanel, gbc, 6, labels[6]);
        commentArea = new JTextArea(4, 25);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setFont(Theme.NORMAL_FONT);
        commentArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        JScrollPane scrollPane = new JScrollPane(commentArea);
        scrollPane.setPreferredSize(new Dimension(250, 80));
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(scrollPane, gbc);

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
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText + ":");
        label.setFont(Theme.NORMAL_FONT);
        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, JTextField field) {
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        Theme.styleTextField(field);
        field.setPreferredSize(new Dimension(250, 35));
        panel.add(field, gbc);
    }

    private void fillData() {
        booknameField.setText(book.getBookname());
        authorField.setText(book.getAuthor());
        priceField.setText(book.getPrice() != null ? book.getPrice().toString() : "");
        isbnField.setText(book.getIsbn());
        companyField.setText(book.getCompany());
        numField.setText(String.valueOf(book.getNum()));
        commentArea.setText(book.getComment());
    }

    private void save() {
        // 校验
        String bookname = booknameField.getText().trim();
        String author = authorField.getText().trim();
        String priceStr = priceField.getText().trim();
        String isbn = isbnField.getText().trim();
        String company = companyField.getText().trim();
        String numStr = numField.getText().trim();
        String comment = commentArea.getText().trim();

        if (bookname.isEmpty() || author.isEmpty() || priceStr.isEmpty()
                || isbn.isEmpty() || company.isEmpty() || numStr.isEmpty() || comment.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有必填项", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal price;
        int num;
        try {
            price = new BigDecimal(priceStr);
            num = Integer.parseInt(numStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "价格和库存必须是有效数字", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this, "价格必须大于0", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (num < 0) {
            JOptionPane.showMessageDialog(this, "库存不能为负数", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 保存
        Book saveBook = book == null ? new Book() : book;
        saveBook.setBookname(bookname);
        saveBook.setAuthor(author);
        saveBook.setPrice(price);
        saveBook.setIsbn(isbn);
        saveBook.setCompany(company);
        saveBook.setNum(num);
        saveBook.setComment(comment);

        final boolean isNewBook = (book == null);

        // 禁用按钮防止重复点击
        saveBtn.setEnabled(false);
        saveBtn.setText("保存中...");

        // 异步执行保存
        ThreadPoolManager.getInstance().execute(() -> {
            boolean success;
            if (isNewBook) {
                success = bookDao.add(saveBook);
            } else {
                success = bookDao.update(saveBook);
            }

            SwingUtilities.invokeLater(() -> {
                saveBtn.setEnabled(true);
                saveBtn.setText("💾 保存");

                if (success) {
                    saved = true;
                    JOptionPane.showMessageDialog(BookEditDialog.this,
                            isNewBook ? "图书录入成功" : "图书修改成功",
                            "成功", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(BookEditDialog.this, "保存失败，请稍后重试", "错误", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }

    public boolean isSaved() {
        return saved;
    }
}
