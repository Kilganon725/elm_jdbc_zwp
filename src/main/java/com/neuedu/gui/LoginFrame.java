package com.neuedu.gui;

import com.neuedu.dao.AdminDao;
import com.neuedu.dao.impl.AdminDaoImplJDBC;
import com.neuedu.po.Admin;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AdminDao adminDao = new AdminDaoImplJDBC();
    private JTextField adminNameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        initFrame();
        initComponents();
    }

    private void initFrame() {
        setTitle("饿了么商家管理系统 - 管理员登录");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initComponents() {
        Font font = new Font("微软雅黑", Font.PLAIN, 15);

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel titleLabel = new JLabel("饿了么商家管理系统 - 管理员登录", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        rootPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 14));
        JLabel adminNameLabel = new JLabel("管理员用户名：");
        JLabel passwordLabel = new JLabel("管理员密码：");
        adminNameLabel.setFont(font);
        passwordLabel.setFont(font);

        adminNameField = new JTextField();
        passwordField = new JPasswordField();
        adminNameField.setFont(font);
        passwordField.setFont(font);

        formPanel.add(adminNameLabel);
        formPanel.add(adminNameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        rootPanel.add(formPanel, BorderLayout.CENTER);

        JButton loginButton = new JButton("登录");
        loginButton.setFont(font);
        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(loginButton);
        rootPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(rootPanel);
    }

    private void login() {
        String adminName = adminNameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (adminName.length() == 0) {
            JOptionPane.showMessageDialog(this, "请输入管理员用户名。", "提示", JOptionPane.WARNING_MESSAGE);
            adminNameField.requestFocus();
            return;
        }

        if (password.length() == 0) {
            JOptionPane.showMessageDialog(this, "请输入管理员密码。", "提示", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return;
        }

        try {
            Admin admin = adminDao.getAdminByNameAndPass(adminName, password);
            if (admin != null) {
                JOptionPane.showMessageDialog(this, "登录成功，欢迎你：" + admin.getAdminName(), "成功", JOptionPane.INFORMATION_MESSAGE);
                new MainFrame(admin).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "登录失败，用户名或密码错误。", "登录失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
