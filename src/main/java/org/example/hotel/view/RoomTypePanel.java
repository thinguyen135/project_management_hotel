package org.example.hotel.view;

import org.example.hotel.controller.RoomController;
import org.example.hotel.model.entity.Room;
import org.example.hotel.model.entity.RoomType;
import org.example.hotel.service.RoomTypeService;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class RoomTypePanel extends JPanel {
    private final RoomTypeService roomTypeService;
    private final RoomController  roomController;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;

    private static final String S_ALL  = "Tat ca";
    private static final String S_NAME = "Ten loai phong";
    private static final String S_ID   = "Ma loai phong";

    public RoomTypePanel(RoomTypeService roomTypeService, RoomController roomController) {
        this.roomTypeService = roomTypeService;
        this.roomController  = roomController;
        setLayout(new BorderLayout(0, 12));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Loai phong", "Quan ly danh muc loai phong — them loai truoc khi them phong"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Ten loai phong", "Gia / dem (VND)", "Suc chua", "So phong hien co", "Mo ta"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();
        table.setRowHeight(44);
        int[] widths = {50, 160, 160, 100, 130, 280};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setCellRenderer(new PriceCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new RoomCountRenderer());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) showEditDialog(); }
        });

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(AppTheme.BG_CARD);
        tableCard.setBorder(new UIComponents.ShadowBorder());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        JLabel tip = new JLabel("  Double-click de chinh sua  |  Khong the xoa loai phong dang co phong su dung");
        tip.setFont(AppTheme.FONT_SMALL); tip.setForeground(AppTheme.TEXT_HINT); tip.setBorder(new EmptyBorder(4, 0, 0, 0));
        add(tip, BorderLayout.SOUTH);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(S_ALL); searchTypeCombo.addItem(S_NAME); searchTypeCombo.addItem(S_ID);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.addActionListener(e -> applySearch());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        JButton refreshBtn = UIComponents.ghostButton("Lam moi");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));
        searchBtn.addActionListener(e  -> applySearch());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); });

        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn); searchRow.add(refreshBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn    = UIComponents.successButton("+ Them loai phong");
        JButton editBtn   = UIComponents.primaryButton("Sua");
        JButton deleteBtn = UIComponents.dangerButton("Xoa");
        JButton pdfBtn    = UIComponents.ghostButton("Xuat PDF");

        addBtn.addActionListener(e     -> showAddDialog());
        editBtn.addActionListener(e    -> showEditDialog());
        deleteBtn.addActionListener(e  -> deleteSelected());
        pdfBtn.addActionListener(e     -> PdfExporter.exportTableToPdf(table, "DANH MUC LOAI PHONG"));

        actionRow.add(addBtn); actionRow.add(editBtn); actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow,  BorderLayout.NORTH);
        toolbar.add(actionRow,  BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "Ten loai phong" -> "Nhap ten loai phong...";
            case "Ma loai phong"  -> "Nhap ma loai phong...";
            default               -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint); searchField.repaint();
    }

    public void loadData() { applySearch(); }

    private void applySearch() {
        String kw   = searchField != null ? searchField.getText().trim() : "";
        String type = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;
        tableModel.setRowCount(0);
        List<RoomType> list     = roomTypeService.getAll();
        List<Room>     allRooms = roomController.getAllRooms();

        if (!kw.isEmpty() && !S_ALL.equals(type)) {
            list = switch (type) {
                case "Ma loai phong" -> { try { int id = Integer.parseInt(kw); yield list.stream().filter(rt -> rt.getRoomTypeId() == id).toList(); } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Ma loai phong phai la so!", "Canh bao", JOptionPane.WARNING_MESSAGE); yield List.of(); } }
                case "Ten loai phong" -> list.stream().filter(rt -> rt.getTypeName().toLowerCase().contains(kw.toLowerCase())).toList();
                default               -> list;
            };
        } else if (!kw.isEmpty()) {
            list = list.stream().filter(rt -> rt.getTypeName().toLowerCase().contains(kw.toLowerCase()) ||
                    (rt.getDescription() != null && rt.getDescription().toLowerCase().contains(kw.toLowerCase()))).toList();
        }

        for (RoomType rt : list) {
            long roomCount = allRooms.stream().filter(r -> r.getRoomType().getRoomTypeId().equals(rt.getRoomTypeId())).count();
            tableModel.addRow(new Object[]{ rt.getRoomTypeId(), rt.getTypeName(), rt.getPricePerNight(),
                    rt.getMaxPeople() + " nguoi", roomCount, rt.getDescription() != null ? rt.getDescription() : "—" });
        }
    }

    private RoomType getSelectedRoomType() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon mot loai phong!", "Chua chon", JOptionPane.WARNING_MESSAGE); return null; }
        return roomTypeService.findById(Integer.parseInt(tableModel.getValueAt(table.convertRowIndexToModel(row), 0).toString()));
    }

    private void showAddDialog() {
        RoomTypeDialog dialog = new RoomTypeDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) { try { roomTypeService.addRoomType(dialog.getRoomType()); loadData(); JOptionPane.showMessageDialog(this, "Da them loai phong: " + dialog.getRoomType().getTypeName()); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
    }

    private void showEditDialog() {
        RoomType rt = getSelectedRoomType(); if (rt == null) return;
        RoomTypeDialog dialog = new RoomTypeDialog((Frame) SwingUtilities.getWindowAncestor(this), rt);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) { try { roomTypeService.updateRoomType(dialog.getRoomType()); loadData(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon loai phong can xoa!"); return; }
        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());
        long roomCount = Long.parseLong(tableModel.getValueAt(modelRow, 4).toString());
        RoomType rt = roomTypeService.findById(id);
        DeleteDialog.Choice choice = DeleteDialog.showForRoomType((Frame) SwingUtilities.getWindowAncestor(this), roomCount > 0);
        if (choice == DeleteDialog.Choice.HARD) {
            try { roomTypeService.deleteRoomType(rt); loadData(); JOptionPane.showMessageDialog(this, "Da xoa loai phong hoan toan."); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private static class PriceCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String text = v instanceof BigDecimal bd ? String.format("%,.0f d", bd) : v != null ? v.toString() : "—";
            super.getTableCellRendererComponent(t, text, sel, foc, r, c);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            if (!sel) setForeground(AppTheme.SUCCESS);
            setBorder(new EmptyBorder(0, 8, 0, 16));
            return this;
        }
    }

    private static class RoomCountRenderer implements TableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            long count = v instanceof Long l ? l : 0L;
            Color bg, fg; String text;
            if (count == 0)      { bg = new Color(0xF1F5F9); fg = AppTheme.TEXT_HINT;    text = "Chua co phong"; }
            else if (count <= 5) { bg = AppTheme.INFO_LIGHT;  fg = AppTheme.INFO;        text = count + " phong"; }
            else                 { bg = AppTheme.SUCCESS_LIGHT;fg = AppTheme.SUCCESS;     text = count + " phong"; }
            JLabel badge = new JLabel(text, SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight()); g2.dispose(); super.paintComponent(g);
                }
            };
            badge.setFont(new Font("Segoe UI", Font.BOLD, 12)); badge.setOpaque(false);
            badge.setBackground(sel ? AppTheme.TABLE_SELECT_BG : bg);
            badge.setForeground(sel ? AppTheme.TABLE_SELECT_FG : fg);
            badge.setBorder(new EmptyBorder(4, 12, 4, 12));
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(sel ? AppTheme.TABLE_SELECT_BG : r % 2 == 0 ? AppTheme.TABLE_ROW_ODD : AppTheme.TABLE_ROW_EVEN);
            wrapper.add(badge);
            return wrapper;
        }
    }
}