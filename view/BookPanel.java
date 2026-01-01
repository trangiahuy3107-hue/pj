package view;

import dao.BookDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtId, txtTitle, txtAuthor, txtQty;
    private JButton btnAdd, btnUpdate, btnDelete;

    public BookPanel() {
        setLayout(new BorderLayout(10, 10));

        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"Mã sách", "Tên sách", "Tác giả", "Số lượng"}, 0
        );
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== INPUT PANEL =====
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        txtId = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtQty = new JTextField();

        inputPanel.add(new JLabel("Mã sách:"));
        inputPanel.add(txtId);
        inputPanel.add(new JLabel("Tên sách:"));
        inputPanel.add(txtTitle);
        inputPanel.add(new JLabel("Tác giả:"));
        inputPanel.add(txtAuthor);
        inputPanel.add(new JLabel("Số lượng:"));
        inputPanel.add(txtQty);

        btnAdd = new JButton("➕ Thêm sách");
        btnUpdate = new JButton("✏️ Cập nhật SL");
        btnDelete = new JButton("🗑 Xóa sách");

        inputPanel.add(btnAdd);
        inputPanel.add(btnUpdate);
        inputPanel.add(btnDelete);

        add(inputPanel, BorderLayout.SOUTH);

        // ===== LOAD DATA =====
        BookDAO.load(model);

        // ===== CLICK TABLE → ĐỔ DỮ LIỆU LÊN FORM =====
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtTitle.setText(model.getValueAt(row, 1).toString());
                txtAuthor.setText(model.getValueAt(row, 2).toString());
                txtQty.setText(model.getValueAt(row, 3).toString());

                txtId.setEnabled(false); // không cho sửa mã
            }
        });

        // ===== ADD BOOK =====
        btnAdd.addActionListener(e -> {
            String id = txtId.getText().trim();
            String title = txtTitle.getText().trim();
            String author = txtAuthor.getText().trim();

            int qty;
            try {
                qty = Integer.parseInt(txtQty.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
                return;
            }

            if (id.isEmpty() || title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không được để trống mã hoặc tên sách!");
                return;
            }

            BookDAO.insert(id, title, author, qty);
            BookDAO.load(model);
            clearInput();
        });

        // ===== UPDATE QUANTITY =====
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn sách để cập nhật!");
                return;
            }

            String bookId = model.getValueAt(row, 0).toString();
            int qty;

            try {
                qty = Integer.parseInt(txtQty.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
                return;
            }

            BookDAO.updateQuantity(bookId, qty);
            BookDAO.load(model);
            clearInput();
        });

        // ===== DELETE BOOK =====
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Chọn sách để xóa!");
                return;
            }

            String bookId = model.getValueAt(row, 0).toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc muốn xóa sách " + bookId + " ?",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            if (BookDAO.delete(bookId)) {
                JOptionPane.showMessageDialog(this, "✅ Xóa sách thành công!");
                BookDAO.load(model);
                clearInput();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "❌ Sách đang được mượn, không thể xóa!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    // ===== CLEAR INPUT =====
    private void clearInput() {
        txtId.setEnabled(true);
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtQty.setText("");
        table.clearSelection();
    }

    // ===== GET MODEL =====
    public DefaultTableModel getModel() {
        return model;
    }
}
