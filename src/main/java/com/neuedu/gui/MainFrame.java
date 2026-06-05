package com.neuedu.gui;

import com.neuedu.po.Admin;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Admin admin;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public MainFrame(Admin admin) {
        this.admin = admin;
        initFrame();
        initComponents();
    }

    private void initFrame() {
        setTitle("饿了么商家管理系统 - 后台管理");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        Font titleFont = new Font("微软雅黑", Font.BOLD, 20);
        Font menuFont = new Font("微软雅黑", Font.PLAIN, 15);

        JPanel rootPanel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("饿了么商家管理系统    当前管理员：" + admin.getAdminName());
        titleLabel.setFont(titleFont);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        rootPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        menuPanel.setPreferredSize(new Dimension(150, 0));

        JButton businessButton = new JButton("商家管理");
        JButton foodButton = new JButton("食品管理");
        JButton exitButton = new JButton("退出系统");
        businessButton.setFont(menuFont);
        foodButton.setFont(menuFont);
        exitButton.setFont(menuFont);

        businessButton.addActionListener(e -> cardLayout.show(contentPanel, "business"));
        foodButton.addActionListener(e -> cardLayout.show(contentPanel, "food"));
        exitButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, "确定退出系统吗？", "确认", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });

        menuPanel.add(businessButton);
        menuPanel.add(foodButton);
        menuPanel.add(exitButton);
        rootPanel.add(menuPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(new BusinessPanel(), "business");
        contentPanel.add(new FoodPanel(), "food");
        rootPanel.add(contentPanel, BorderLayout.CENTER);

        add(rootPanel);
        cardLayout.show(contentPanel, "business");
    }
}
