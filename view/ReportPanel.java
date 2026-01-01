package view;

import dao.BorrowReport;
import dao.ReportDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class ReportPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private ReportDAO dao;

    private JTextField txtSearch;
    private JButton btnSearch, btnRefresh, btnDelete;

    public ReportPanel() {

        dao = new ReportDAO();
        setLayout(new BorderLayout(5,5));

        // ================= PANEL TÌM KIẾM =================
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(15);
        btnSearch = new JButton("Tìm kiếm");
        btnRefresh = new JButton("Làm mới");
        btnDelete = new JButton("Xóa đã chọn");

        topPanel.add(new JLabel("Tìm theo ID:"));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnRefresh);
        topPanel.add(btnDelete);

        add(topPanel, BorderLayout.NORTH);

        // ================= TABLE =================
        model = new DefaultTableModel(
                new String[]{
                        "Mã SV", "Mã sách",
                        "Ngày mượn", "Hạn trả", "Ngày trả",
                        "Số lượng", "Số ngày mượn"
                }, 0
        );

        table = new JTable(model) {
            @Override
            public Component prepareRenderer(
                    javax.swing.table.TableCellRenderer renderer,
                    int row, int column) {

                Component c = super.prepareRenderer(renderer, row, column);

                Date dueDate = (Date) getValueAt(row, 3);     // Hạn trả
                Date returnDate = (Date) getValueAt(row, 4);  // Ngày trả

                if (returnDate == null && dueDate != null && dueDate.before(new Date())) {
                    c.setForeground(Color.RED); // quá hạn
                } else {
                    c.setForeground(Color.BLACK);
                }

                return c;
            }
        };

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= SỰ KIỆN =================
        btnSearch.addActionListener(e -> searchReport());
        btnRefresh.addActionListener(e -> refreshReport());
        btnDelete.addActionListener(e -> deleteSelected());

        refreshReport();
    }

    // ================= LOAD TOÀN BỘ =================
    public void refreshReport() {

        model.setRowCount(0);
        List<BorrowReport> reports = dao.getBorrowReport();

        for (BorrowReport br : reports) {
            model.addRow(new Object[]{
                    br.getStudentId(),
                    br.getBookId(),
                    br.getBorrowDate(),
                    br.getDueDate(),
                    br.getReturnDate(),
                    br.getQuantity(),
                    br.getBorrowDays()
            });
        }
    }

    // ================= TÌM KIẾM =================
    private void searchReport() {

        String keyword = txtSearch.getText().trim();
        model.setRowCount(0);

        List<BorrowReport> reports = dao.searchBorrowReport(keyword);

        for (BorrowReport br : reports) {
            model.addRow(new Object[]{
                    br.getStudentId(),
                    br.getBookId(),
                    br.getBorrowDate(),
                    br.getDueDate(),
                    br.getReturnDate(),
                    br.getQuantity(),
                    br.getBorrowDays()
            });
        }
    }

    // ================= XÓA BÁO CÁO =================
    private void deleteSelected() {

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!");
            return;
        }

        String studentId = model.getValueAt(row, 0).toString();
        String bookId = model.getValueAt(row, 1).toString();
        java.sql.Date borrowDate =
                new java.sql.Date(((Date) model.getValueAt(row, 2)).getTime());

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa báo cáo này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteBorrow(studentId, bookId, borrowDate)) {
                JOptionPane.showMessageDialog(this, "✅ Xóa thành công!");
                refreshReport();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Xóa thất bại!");
            }
        }
    }
}
