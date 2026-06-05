package com.neuedu.gui;

import com.neuedu.dao.BusinessDao;
import com.neuedu.dao.impl.BusinessDaoImplJDBC;
import com.neuedu.po.Business;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BusinessPanel extends JPanel {

    private final BusinessDao businessDao = new BusinessDaoImplJDBC();
    private JTextField businessNameField;
    private JTextField businessAddressField;
    private JTable businessTable;
    private DefaultTableModel tableModel;

    public BusinessPanel() {
        initComponents();
        loadBusinesses(null, null);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        Font font = new Font("微软雅黑", Font.PLAIN, 14);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        businessNameField = new JTextField(12);
        businessAddressField = new JTextField(12);
        businessNameField.setFont(font);
        businessAddressField.setFont(font);

        JButton searchButton = new JButton("查询");
        JButton refreshButton = new JButton("刷新");
        JButton addButton = new JButton("新增商家");
        JButton updateButton = new JButton("修改商家");
        JButton deleteButton = new JButton("删除商家");

        searchButton.addActionListener(e -> searchBusinesses());
        refreshButton.addActionListener(e -> refreshBusinesses());
        addButton.addActionListener(e -> addBusiness());
        updateButton.addActionListener(e -> updateBusiness());
        deleteButton.addActionListener(e -> deleteBusiness());

        searchPanel.add(new JLabel("商家名称："));
        searchPanel.add(businessNameField);
        searchPanel.add(new JLabel("商家地址："));
        searchPanel.add(businessAddressField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        searchPanel.add(addButton);
        searchPanel.add(updateButton);
        searchPanel.add(deleteButton);
        add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"商家ID", "密码", "商家名称", "商家地址", "商家介绍", "起送费", "配送费"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        businessTable = new JTable(tableModel);
        businessTable.setFont(font);
        businessTable.setRowHeight(26);
        businessTable.getTableHeader().setFont(font);
        businessTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(businessTable), BorderLayout.CENTER);
    }

    private void searchBusinesses() {
        String businessName = businessNameField.getText().trim();
        String businessAddress = businessAddressField.getText().trim();
        if (businessName.length() == 0 && businessAddress.length() == 0) {
            JOptionPane.showMessageDialog(this, "请输入商家名称或商家地址后再查询。", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        loadBusinesses(businessName, businessAddress);
    }

    private void refreshBusinesses() {
        businessNameField.setText("");
        businessAddressField.setText("");
        loadBusinesses(null, null);
    }

    private void loadBusinesses(String businessName, String businessAddress) {
        try {
            List<Business> list = businessDao.listBusinesses(businessName, businessAddress);
            tableModel.setRowCount(0);
            for (Business business : list) {
                tableModel.addRow(new Object[]{
                        business.getBusinessId(),
                        business.getPassword(),
                        business.getBusinessName(),
                        business.getBusinessAddress(),
                        business.getBusinessExplain(),
                        business.getStarPrice(),
                        business.getDeliveryPrice()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addBusiness() {
        Business business = showBusinessDialog(null);
        if (business == null) {
            return;
        }

        try {
            int businessId = businessDao.addBusiness(business.getBusinessName());
            if (businessId > 0) {
                business.setBusinessId(businessId);
                business.setPassword("123");
                businessDao.updateBusiness(business);
                JOptionPane.showMessageDialog(this, "新增商家成功，商家ID为：" + businessId + "，初始密码为：123", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshBusinesses();
            } else {
                JOptionPane.showMessageDialog(this, "新增商家失败。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBusiness() {
        Business selected = getSelectedBusiness();
        if (selected == null) {
            return;
        }

        Business updated = showBusinessDialog(selected);
        if (updated == null) {
            return;
        }

        try {
            int result = businessDao.updateBusiness(updated);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "修改商家成功。", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshBusinesses();
            } else {
                JOptionPane.showMessageDialog(this, "修改商家失败，可能商家ID不存在。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBusiness() {
        Business selected = getSelectedBusiness();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定删除商家 " + selected.getBusinessName() + " 吗？该商家的食品也会被删除。",
                "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int result = businessDao.deleteBusiness(selected.getBusinessId());
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除商家成功。", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshBusinesses();
            } else {
                JOptionPane.showMessageDialog(this, "删除商家失败，可能商家ID不存在。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Business getSelectedBusiness() {
        int row = businessTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一条商家数据。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int modelRow = businessTable.convertRowIndexToModel(row);
        Business business = new Business();
        business.setBusinessId((Integer) tableModel.getValueAt(modelRow, 0));
        business.setPassword(asString(tableModel.getValueAt(modelRow, 1)));
        business.setBusinessName(asString(tableModel.getValueAt(modelRow, 2)));
        business.setBusinessAddress(asString(tableModel.getValueAt(modelRow, 3)));
        business.setBusinessExplain(asString(tableModel.getValueAt(modelRow, 4)));
        business.setStarPrice(asDouble(tableModel.getValueAt(modelRow, 5)));
        business.setDeliveryPrice(asDouble(tableModel.getValueAt(modelRow, 6)));
        return business;
    }

    private Business showBusinessDialog(Business oldBusiness) {
        JTextField passwordField = new JTextField(oldBusiness == null ? "123" : asString(oldBusiness.getPassword()));
        JTextField nameField = new JTextField(oldBusiness == null ? "" : asString(oldBusiness.getBusinessName()));
        JTextField addressField = new JTextField(oldBusiness == null ? "" : asString(oldBusiness.getBusinessAddress()));
        JTextField explainField = new JTextField(oldBusiness == null ? "" : asString(oldBusiness.getBusinessExplain()));
        JTextField starPriceField = new JTextField(oldBusiness == null ? "0" : asString(oldBusiness.getStarPrice()));
        JTextField deliveryPriceField = new JTextField(oldBusiness == null ? "0" : asString(oldBusiness.getDeliveryPrice()));

        if (oldBusiness == null) {
            passwordField.setEditable(false);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("密码："));
        panel.add(passwordField);
        panel.add(new JLabel("商家名称："));
        panel.add(nameField);
        panel.add(new JLabel("商家地址："));
        panel.add(addressField);
        panel.add(new JLabel("商家介绍："));
        panel.add(explainField);
        panel.add(new JLabel("起送费："));
        panel.add(starPriceField);
        panel.add(new JLabel("配送费："));
        panel.add(deliveryPriceField);

        int option = JOptionPane.showConfirmDialog(this, panel, oldBusiness == null ? "新增商家" : "修改商家", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        String password = passwordField.getText().trim();
        String businessName = nameField.getText().trim();
        if (password.length() == 0) {
            JOptionPane.showMessageDialog(this, "密码不能为空。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (businessName.length() == 0) {
            JOptionPane.showMessageDialog(this, "商家名称不能为空。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try {
            Business business = new Business();
            if (oldBusiness != null) {
                business.setBusinessId(oldBusiness.getBusinessId());
            }
            business.setPassword(password);
            business.setBusinessName(businessName);
            business.setBusinessAddress(addressField.getText().trim());
            business.setBusinessExplain(explainField.getText().trim());
            business.setStarPrice(Double.parseDouble(starPriceField.getText().trim()));
            business.setDeliveryPrice(Double.parseDouble(deliveryPriceField.getText().trim()));
            return business;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "起送费和配送费必须是数字。", "输入错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private Double asDouble(Object value) {
        if (value == null || asString(value).length() == 0) {
            return 0.0;
        }
        return Double.valueOf(asString(value));
    }
}
