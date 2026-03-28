package org.example.hotel.view;

import org.example.hotel.controller.RoomController;
import org.example.hotel.model.entity.Room;
import org.example.hotel.model.entity.RoomType;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class RoomPanel extends JPanel {
    private final RoomController controller;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> statusFilter;
    private JComboBox<String> floorFilter;

    // Các nhãn Label để tự động cập nhật số lượng
    private JLabel lblTotalRooms;
    private JLabel lblAvailable;
    private JLabel lblOccupied;
    private JLabel lblCleaningMaint;

    private static final String S_ALL  = "Tat ca";
    private static final String S_NUM  = "So phong";
    private static final String S_TYPE = "Loai phong";
    private static final String S_ID   = "Ma phong";

    public RoomPanel(RoomController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Quan ly phong", "Danh sach tat ca phong — double-click de chinh sua"), BorderLayout.NORTH);
        northPanel.add(buildStatsRow(), BorderLayout.CENTER);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "So phong", "Loai phong", "Tang", "Gia/dem (VND)", "Suc chua", "Trang thai"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();
        table.setRowHeight(44);
        int[] widths = {50, 90, 160, 60, 140, 90, 130};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) showEditDialog(); }
        });

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(AppTheme.BG_CARD);
        tableCard.setBorder(new UIComponents.ShadowBorder());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        JLabel tip = new JLabel("  Double-click de chinh sua  |  Chon hang roi dung nut ben tren");
        tip.setFont(AppTheme.FONT_SMALL); tip.setForeground(AppTheme.TEXT_HINT); tip.setBorder(new EmptyBorder(4, 0, 0, 0));
        add(tip, BorderLayout.SOUTH);
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false); row.setPreferredSize(new Dimension(0, 68));
        
        // Khởi tạo các Label với giá trị mặc định là 0
        lblTotalRooms = new JLabel("0");
        lblAvailable = new JLabel("0");
        lblOccupied = new JLabel("0");
        lblCleaningMaint = new JLabel("0 / 0");

        // Truyền Label vào thẻ thống kê
        row.add(miniStatCard("Tong phong", lblTotalRooms, AppTheme.PRIMARY));
        row.add(miniStatCard("Trong", lblAvailable, AppTheme.SUCCESS));
        row.add(miniStatCard("Co khach", lblOccupied, AppTheme.DANGER));
        row.add(miniStatCard("Don / Bao tri", lblCleaningMaint, AppTheme.WARNING));
        return row;
    }

    private JPanel miniStatCard(String label, JLabel valLbl, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(accent); g2.fillRoundRect(0, 0, getWidth(), 3, 3, 3); g2.dispose();
            }
        };
        card.setOpaque(false); card.setBorder(new EmptyBorder(10, 14, 10, 14));
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 20)); valLbl.setForeground(accent);
        JLabel nameLbl = new JLabel(label); nameLbl.setFont(AppTheme.FONT_SMALL); nameLbl.setForeground(AppTheme.TEXT_SECONDARY);
        card.add(nameLbl, BorderLayout.NORTH); card.add(valLbl, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(S_ALL); searchTypeCombo.addItem(S_NUM);
        searchTypeCombo.addItem(S_TYPE); searchTypeCombo.addItem(S_ID);
        searchTypeCombo.setPreferredSize(new Dimension(130, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(190, 34));
        searchField.addActionListener(e -> applyFilter());

        statusFilter = UIComponents.styledComboBox();
        statusFilter.addItem("Tat ca trang thai"); statusFilter.addItem("available");
        statusFilter.addItem("occupied"); statusFilter.addItem("cleaning"); statusFilter.addItem("maintenance");
        statusFilter.setPreferredSize(new Dimension(155, 34));
        statusFilter.addActionListener(e -> applyFilter());

        floorFilter = UIComponents.styledComboBox();
        floorFilter.addItem("Tat ca tang");
        controller.getAllRooms().stream().map(Room::getFloor).filter(f -> f != null).distinct().sorted()
                .forEach(f -> floorFilter.addItem("Tang " + f));
        floorFilter.setPreferredSize(new Dimension(110, 34));
        floorFilter.addActionListener(e -> applyFilter());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        searchBtn.addActionListener(e  -> applyFilter());

        // Đã xóa nút "Làm mới" tại đây
        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn);
        searchRow.add(statusFilter); searchRow.add(floorFilter);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn    = UIComponents.successButton("+ Them phong");
        JButton editBtn   = UIComponents.primaryButton("Sua");
        JButton deleteBtn = UIComponents.dangerButton("Xoa");
        JButton statusBtn = UIComponents.ghostButton("Doi trang thai");
        JButton pdfBtn    = UIComponents.ghostButton("Xuat PDF");

        addBtn.addActionListener(e    -> showAddDialog());
        editBtn.addActionListener(e   -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        statusBtn.addActionListener(e -> changeStatus());
        pdfBtn.addActionListener(e    -> PdfExporter.exportTableToPdf(table, "DANH SACH PHONG"));

        actionRow.add(addBtn); actionRow.add(editBtn); actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(8)); actionRow.add(statusBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "So phong"   -> "Nhap so phong...";
            case "Loai phong" -> "Nhap ten loai phong...";
            case "Ma phong"   -> "Nhap ma phong...";
            default           -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint); searchField.repaint();
    }

    public void loadData() {
        // --- TỰ ĐỘNG CẬP NHẬT THỐNG KÊ ---
        if (lblTotalRooms != null) {
            List<Room> all = controller.getAllRooms();
            long available = all.stream().filter(r -> r.getStatus() == Room.RoomStatus.available).count();
            long occupied  = all.stream().filter(r -> r.getStatus() == Room.RoomStatus.occupied).count();
            long cleaning  = all.stream().filter(r -> r.getStatus() == Room.RoomStatus.cleaning).count();
            long maint     = all.stream().filter(r -> r.getStatus() == Room.RoomStatus.maintenance).count();
            
            lblTotalRooms.setText(String.valueOf(all.size()));
            lblAvailable.setText(String.valueOf(available));
            lblOccupied.setText(String.valueOf(occupied));
            lblCleaningMaint.setText(cleaning + " / " + maint);
        }

        String savedFloor = floorFilter != null ? (String) floorFilter.getSelectedItem() : "Tat ca tang";
        if (floorFilter != null) {
            floorFilter.removeAllItems(); floorFilter.addItem("Tat ca tang");
            controller.getAllRooms().stream().map(Room::getFloor).filter(f -> f != null).distinct().sorted()
                    .forEach(f -> floorFilter.addItem("Tang " + f));
            floorFilter.setSelectedItem(savedFloor);
        }
        applyFilter();
    }

    private void applyFilter() {
        String kw     = searchField != null ? searchField.getText().trim() : "";
        String type   = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;
        String status = statusFilter != null ? (String) statusFilter.getSelectedItem() : "Tat ca trang thai";
        String floor  = floorFilter != null ? (String) floorFilter.getSelectedItem() : "Tat ca tang";

        List<Room> rooms;
        if (kw.isEmpty() || S_ALL.equals(type)) { rooms = controller.getAllRooms(); }
        else {
            rooms = switch (type) {
                case "Ma phong" -> { try { int id = Integer.parseInt(kw); yield controller.getAllRooms().stream().filter(r -> r.getRoomId() == id).toList(); } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Ma phong phai la so!", "Canh bao", JOptionPane.WARNING_MESSAGE); yield List.of(); } }
                case "So phong"   -> controller.searchByNumber(kw);
                case "Loai phong" -> controller.searchByType(kw);
                default           -> controller.getAllRooms();
            };
        }
        final String s = status; final String f = floor;
        rooms = rooms.stream()
                .filter(r -> "Tat ca trang thai".equals(s) || r.getStatus().name().equals(s))
                .filter(r -> { if ("Tat ca tang".equals(f) || f == null) return true; try { return r.getFloor() != null && r.getFloor() == Integer.parseInt(f.replace("Tang ", "")); } catch (NumberFormatException e) { return true; } })
                .toList();

        tableModel.setRowCount(0);
        for (Room r : rooms) {
            tableModel.addRow(new Object[]{ r.getRoomId(), r.getRoomNumber(), r.getRoomType().getTypeName(),
                    r.getFloor() != null ? r.getFloor() : "—",
                    String.format("%,.0f", r.getRoomType().getPricePerNight()),
                    r.getRoomType().getMaxPeople() + " nguoi", r.getStatus().name() });
        }
    }

    private Room getSelectedRoom() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon mot phong!", "Chua chon phong", JOptionPane.WARNING_MESSAGE); return null; }
        
        // --- FIX LỖI ÉP KIỂU VÀ CHỌN SAI DÒNG ---
        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());
        // ---------------------------------------
        
        return controller.findById(id);
    }

    private void showAddDialog() {
        List<RoomType> rt = controller.getAllRoomTypes();
        if (rt.isEmpty()) { JOptionPane.showMessageDialog(this, "Chua co loai phong!\nHay them loai phong truoc.", "Thieu loai phong", JOptionPane.WARNING_MESSAGE); return; }
        RoomDialog dialog = new RoomDialog((Frame) SwingUtilities.getWindowAncestor(this), null, rt);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) { try { controller.addRoom(dialog.getRoom()); loadData(); JOptionPane.showMessageDialog(this, "Them phong " + dialog.getRoom().getRoomNumber() + " thanh cong!"); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
    }

    private void showEditDialog() {
        Room room = getSelectedRoom(); if (room == null) return;
        RoomDialog dialog = new RoomDialog((Frame) SwingUtilities.getWindowAncestor(this), room, controller.getAllRoomTypes());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) { try { controller.updateRoom(dialog.getRoom()); loadData(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
    }

    private void deleteSelected() {
        Room room = getSelectedRoom(); if (room == null) return;
        boolean isOccupied = room.getStatus() == Room.RoomStatus.occupied;
        DeleteDialog.Choice choice = DeleteDialog.showForRoom((Frame) SwingUtilities.getWindowAncestor(this), isOccupied);
        switch (choice) {
            case SOFT -> { room.setStatus(Room.RoomStatus.maintenance); controller.updateRoom(room); loadData(); JOptionPane.showMessageDialog(this, "Phong da chuyen sang trang thai bao tri."); }
            case HARD -> { try { controller.deleteRoom(room); loadData(); JOptionPane.showMessageDialog(this, "Da xoa phong hoan toan."); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
            case CANCEL -> {}
        }
    }

    private void changeStatus() {
        Room room = getSelectedRoom(); if (room == null) return;
        JComboBox<Room.RoomStatus> combo = new JComboBox<>(Room.RoomStatus.values());
        combo.setSelectedItem(room.getStatus());
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Phong: " + room.getRoomNumber(), "Chon trang thai moi:", combo}, "Doi trang thai", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Room.RoomStatus newStatus = (Room.RoomStatus) combo.getSelectedItem();
            if (newStatus != room.getStatus()) { controller.updateStatus(room, newStatus); loadData(); JOptionPane.showMessageDialog(this, "Da doi sang: " + newStatus.name()); }
        }
    }

    private static class StatusBadgeRenderer implements TableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String status = v != null ? v.toString() : "";
            Color bg, fg; String display;
            switch (status) {
                case "available"   -> { bg = new Color(0xD1FAE5); fg = AppTheme.SUCCESS;            display = "Trong"; }
                case "occupied"    -> { bg = new Color(0xFEE2E2); fg = AppTheme.DANGER;             display = "Co khach"; }
                case "cleaning"    -> { bg = new Color(0xFEF3C7); fg = new Color(0xD97706);         display = "Dang don"; }
                case "maintenance" -> { bg = new Color(0xEDE9FE); fg = AppTheme.STATUS_MAINTENANCE; display = "Bao tri"; }
                default            -> { bg = new Color(0xF1F5F9); fg = AppTheme.TEXT_SECONDARY;     display = status; }
            }
            JLabel label = new JLabel(display, SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground()); g2.fillRoundRect(4, 4, getWidth()-8, getHeight()-8, getHeight()-8, getHeight()-8); g2.dispose(); super.paintComponent(g);
                }
            };
            label.setFont(new Font("Segoe UI", Font.BOLD, 12)); label.setOpaque(false);
            label.setBackground(sel ? AppTheme.TABLE_SELECT_BG : bg);
            label.setForeground(sel ? AppTheme.TABLE_SELECT_FG : fg);
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(sel ? AppTheme.TABLE_SELECT_BG : r % 2 == 0 ? AppTheme.TABLE_ROW_ODD : AppTheme.TABLE_ROW_EVEN);
            wrapper.add(label);
            return wrapper;
        }
    }
}