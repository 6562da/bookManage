package com.bookmanage.util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class Theme {
    // Colors
    public static final Color PRIMARY_COLOR = new Color(0, 122, 255); // Bright Blue
    public static final Color SUCCESS_COLOR = new Color(40, 167, 69); // Green
    public static final Color WARNING_COLOR = new Color(255, 193, 7); // Yellow/Orange
    public static final Color DANGER_COLOR = new Color(220, 53, 69); // Red
    public static final Color INFO_COLOR = new Color(23, 162, 184); // Cyan/Blue

    public static final Color BACKGROUND_COLOR = new Color(245, 247, 250); // Very light grey/blue
    public static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Grey
    public static final Color WHITE_COLOR = Color.WHITE;

    // Admin & User specific header colors
    public static final Color ADMIN_HEADER_COLOR = new Color(52, 58, 64); // Dark background for Admin
    public static final Color USER_HEADER_COLOR = new Color(0, 122, 255); // Blue for User

    // Fonts
    public static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 18);
    public static final Font NORMAL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 12);
    public static final Font BUTTON_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);

    /**
     * Apply style to a button
     */
    public static void styleButton(JButton button, String type) {
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        switch (type.toUpperCase()) {
            case "PRIMARY":
                button.setBackground(PRIMARY_COLOR);
                break;
            case "SUCCESS":
                button.setBackground(SUCCESS_COLOR);
                break;
            case "WARNING":
                button.setBackground(WARNING_COLOR);
                break;
            case "DANGER":
                button.setBackground(DANGER_COLOR);
                break;
            case "INFO":
                button.setBackground(INFO_COLOR);
                break;
            default:
                button.setBackground(Color.GRAY);
        }
    }

    /**
     * Apply style to a table
     */
    public static void styleTable(JTable table) {
        table.setFont(NORMAL_FONT);
        table.setRowHeight(35);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(232, 240, 254));
        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(new Color(73, 80, 87));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
    }

    /**
     * Apply style to text field
     */
    public static void styleTextField(JTextField textField) {
        textField.setFont(NORMAL_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }
}
