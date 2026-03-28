package org.example.hotel.view.theme;
import java.awt.*;

public class AppTheme {
    // === Primary palette ===
    public static final Color PRIMARY        = new Color(0x4361EE);
    public static final Color PRIMARY_DARK   = new Color(0x3A56D4);
    public static final Color PRIMARY_LIGHT  = new Color(0xEEF2FF);
    public static final Color SECONDARY      = new Color(0x7209B7);
    public static final Color ACCENT         = new Color(0xF72585);

    // === Semantic ===
    public static final Color SUCCESS        = new Color(0x2D9A5F);
    public static final Color SUCCESS_LIGHT  = new Color(0xD1FAE5);
    public static final Color DANGER         = new Color(0xE63946);
    public static final Color DANGER_LIGHT   = new Color(0xFEE2E2);
    public static final Color WARNING        = new Color(0xF4A261);
    public static final Color WARNING_LIGHT  = new Color(0xFEF3C7);
    public static final Color INFO           = new Color(0x4895EF);
    public static final Color INFO_LIGHT     = new Color(0xDBEAFE);

    // === Neutrals ===
    public static final Color BG_MAIN        = new Color(0xF0F2F5);
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color BG_SIDEBAR     = new Color(0x1A1F36);
    public static final Color BG_SIDEBAR_SEC = new Color(0x252B42);
    public static final Color SIDEBAR_TEXT   = new Color(0xFFFFFFFF, true);
    public static final Color SIDEBAR_ACTIVE_BG = new Color(0x4361EE);
    public static final Color SIDEBAR_HOVER  = new Color(0xB4D5DD);

    public static final Color TEXT_PRIMARY   = new Color(0x1A202C);
    public static final Color TEXT_SECONDARY = new Color(0x718096);
    public static final Color TEXT_HINT      = new Color(0xA0AEC0);
    public static final Color BORDER         = new Color(0xE2E8F0);
    public static final Color BORDER_FOCUS   = new Color(0x4361EE);

    // === Star / Review colors ===
    public static final Color STAR_FILLED    = new Color(0xFBBF24);
    public static final Color STAR_EMPTY     = new Color(0xE2E8F0);

    // === Status colors ===
    public static final Color STATUS_AVAILABLE   = new Color(0x2D9A5F);
    public static final Color STATUS_OCCUPIED    = new Color(0xE63946);
    public static final Color STATUS_CLEANING    = new Color(0xF4A261);
    public static final Color STATUS_MAINTENANCE = new Color(0x7209B7);

    // === Typography ===
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO     = new Font("Consolas", Font.PLAIN, 13);

    // === Table ===
    public static final Color TABLE_HEADER_BG  = new Color(0x4361EE);
    public static final Color TABLE_HEADER_FG  = Color.WHITE;
    public static final Color TABLE_ROW_ODD    = Color.WHITE;
    public static final Color TABLE_ROW_EVEN   = new Color(0xF8FAFC);
    public static final Color TABLE_SELECT_BG  = new Color(0xEEF2FF);
    public static final Color TABLE_SELECT_FG  = new Color(0x2C3E8C);
    public static final Color TABLE_HOVER_BG   = new Color(0xF5F7FF);

    // === Card shadow simulation ===
    public static final Color CARD_BORDER     = new Color(0xE8ECF0);
    public static final Color CARD_BORDER_TOP = new Color(0x4361EE);
}