package com.neuedu.gui;

import com.neuedu.dao.FoodDao;
import com.neuedu.dao.impl.FoodDaoImplJDBC;
import com.neuedu.po.Food;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class FoodPanel extends JPanel {

    private final FoodDao foodDao = new FoodDaoImplJDBC();
    private JTextField businessIdField;
    private JTable foodTable;
    private DefaultTableModel tableModel;

    public FoodPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        Font font = new Font("微软雅黑", Font.PLAIN, 14);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        businessIdField = new JTextField(10);
        businessIdField.setFont(font);

        JButton searchButton = new JButton("查询食品");
        JButton addButton = new JButton("新增食品");
        JButton updateButton = new JButton("修改食品");
        JButton deleteButton = new JButton("删除食品");

        searchButton.addActionListener(e -> searchFoods());
        addButton.addActionListener(e -> addFood());
        updateButton.addActionListener(e -> updateFood());
        deleteButton.addActionListener(e -> deleteFood());

        topPanel.add(new JLabel("商家ID："));
        topPanel.add(businessIdField);
        topPanel.add(searchButton);
        topPanel.add(addButton);
        topPanel.add(updateButton);
        topPanel.add(deleteButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"食品ID", "食品名称", "食品介绍", "食品价格", "所属商家ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        foodTable = new JTable(tableModel);
        foodTable.setFont(font);
        foodTable.setRowHeight(26);
        foodTable.getTableHeader().setFont(font);
        foodTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(foodTable), BorderLayout.CENTER);
    }

    private void searchFoods() {
        Integer businessId = getInputBusinessId();
        if (businessId == null) {
            return;
        }
        loadFoods(businessId);
    }

    private void loadFoods(int businessId) {
        try {
            List<Food> list = foodDao.listFoodsByBusinessId(businessId);
            tableModel.setRowCount(0);
            for (Food food : list) {
                tableModel.addRow(new Object[]{
                        food.getFoodId(),
                        food.getFoodName(),
                        food.getFoodExplain(),
                        food.getFoodPrice(),
                        food.getBusinessId()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addFood() {
        Integer businessId = getInputBusinessId();
        if (businessId == null) {
            return;
        }

        Food food = showFoodDialog(null, businessId);
        if (food == null) {
            return;
        }

        try {
            int result = foodDao.addFood(food);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "新增食品成功。", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadFoods(businessId);
            } else {
                JOptionPane.showMessageDialog(this, "新增食品失败，可能商家ID不存在。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateFood() {
        Food selected = getSelectedFood();
        if (selected == null) {
            return;
        }

        Food updated = showFoodDialog(selected, selected.getBusinessId());
        if (updated == null) {
            return;
        }

        try {
            int result = foodDao.updateFood(updated);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "修改食品成功。", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadFoods(updated.getBusinessId());
            } else {
                JOptionPane.showMessageDialog(this, "修改食品失败，可能食品ID不存在。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteFood() {
        Food selected = getSelectedFood();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定删除食品 " + selected.getFoodName() + " 吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int result = foodDao.deleteFood(selected.getFoodId());
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "删除食品成功。", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadFoods(selected.getBusinessId());
            } else {
                JOptionPane.showMessageDialog(this, "删除食品失败，可能食品ID不存在。", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "数据库操作失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer getInputBusinessId() {
        String text = businessIdField.getText().trim();
        if (text.length() == 0) {
            JOptionPane.showMessageDialog(this, "请输入商家ID。", "提示", JOptionPane.WARNING_MESSAGE);
            businessIdField.requestFocus();
            return null;
        }

        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "商家ID必须是整数。", "输入错误", JOptionPane.ERROR_MESSAGE);
            businessIdField.requestFocus();
            return null;
        }
    }

    private Food getSelectedFood() {
        int row = foodTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择一条食品数据。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        int modelRow = foodTable.convertRowIndexToModel(row);
        Food food = new Food();
        food.setFoodId((Integer) tableModel.getValueAt(modelRow, 0));
        food.setFoodName(asString(tableModel.getValueAt(modelRow, 1)));
        food.setFoodExplain(asString(tableModel.getValueAt(modelRow, 2)));
        food.setFoodPrice(new BigDecimal(asString(tableModel.getValueAt(modelRow, 3))));
        food.setBusinessId((Integer) tableModel.getValueAt(modelRow, 4));
        return food;
    }

    private Food showFoodDialog(Food oldFood, int businessId) {
        JTextField nameField = new JTextField(oldFood == null ? "" : asString(oldFood.getFoodName()));
        JTextField explainField = new JTextField(oldFood == null ? "" : asString(oldFood.getFoodExplain()));
        JTextField priceField = new JTextField(oldFood == null ? "" : asString(oldFood.getFoodPrice()));
        JTextField businessIdDisplayField = new JTextField(String.valueOf(businessId));
        businessIdDisplayField.setEditable(false);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("食品名称："));
        panel.add(nameField);
        panel.add(new JLabel("食品介绍："));
        panel.add(explainField);
        panel.add(new JLabel("食品价格："));
        panel.add(priceField);
        panel.add(new JLabel("所属商家ID："));
        panel.add(businessIdDisplayField);

        int option = JOptionPane.showConfirmDialog(this, panel, oldFood == null ? "新增食品" : "修改食品", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        String foodName = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        if (foodName.length() == 0) {
            JOptionPane.showMessageDialog(this, "食品名称不能为空。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (priceText.length() == 0) {
            JOptionPane.showMessageDialog(this, "食品价格不能为空。", "提示", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        try {
            Food food = new Food();
            if (oldFood != null) {
                food.setFoodId(oldFood.getFoodId());
            }
            food.setFoodName(foodName);
            food.setFoodExplain(explainField.getText().trim());
            food.setFoodPrice(new BigDecimal(priceText));
            food.setBusinessId(businessId);
            return food;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "食品价格必须是数字。", "输入错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
