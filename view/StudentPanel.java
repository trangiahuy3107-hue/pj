package view;

import dao.StudentDAO;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPanel extends JPanel {

    private JTextField txtId = new JTextField();
    private JTextField txtName = new JTextField();
    private JTextField txtClass = new JTextField();

    private JButton btnAdd = new JButton("➕ Thêm sinh viên");
    private JButton btnDelete = new JButton("🗑 Xóa sinh viên");

    private JTable table;
    private DefaultTableModel model;

    public StudentPanel() {

        setLayout(new BorderLayout(10,10));

        // ===== FORM =====
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));

        form.add(new JLabel("Mã sinh viên:"));
        form.add(txtId);
        form.add(new JLabel("Tên sinh viên:"));
        form.add(txtName);
        form.add(new JLabel("Lớp:"));
        form.add(txtClass);

        JPanel top = new JPanel(new BorderLayout(10,10));
        top.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        top.add(btnPanel, BorderLayout.SOUTH);

        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"Mã SV", "Tên SV", "Lớp"}, 0
        );
        table = new JTable(model);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== ACTION =====
        btnAdd.addActionListener(e -> addStudent());
        btnDelete.addActionListener(e -> deleteStudent());

        // click table → đổ dữ liệu lên form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtClass.setText(model.getValueAt(row, 2).toString());
                txtId.setEnabled(false); // không cho sửa mã
            }
        });

        loadData();
    }

    // LOAD DATA
    private void loadData() {
        model.setRowCount(0);
        List<Student> list = StudentDAO.getAll();

        for (Student s : list) {
            model.addRow(new Object[]{
                    s.getId(), s.getName(), s.getClazz()
            });
        }
    }

    // ADD STUDENT
    private void addStudent() {
        if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống mã và tên!");
            return;
        }

        if (StudentDAO.insert(
                txtId.getText().trim(),
                txtName.getText().trim(),
                txtClass.getText().trim())) {

            JOptionPane.showMessageDialog(this, "✅ Thêm thành công");
            loadData();
            clearForm();
        }
    }

    // DELETE STUDENT
    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn sinh viên để xóa!");
            return;
        }

        String studentId = model.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sinh viên " + studentId + " ?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        if (StudentDAO.delete(studentId)) {
            JOptionPane.showMessageDialog(this, "✅ Xóa sinh viên thành công!");
            loadData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "❌ Sinh viên đang mượn sách, không thể xóa!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CLEAR FORM
    private void clearForm() {
        txtId.setEnabled(true);
        txtId.setText("");
        txtName.setText("");
        txtClass.setText("");
        table.clearSelection();
    }
}
