package collabhub.ui;

import javax.swing.*;
import java.awt.*;

/** Colors, fonts and global look-and-feel defaults. */
public final class Theme {
    public static final Color BG = new Color(0xF3F5F9);
    public static final Color CARD = Color.WHITE;
    public static final Color INK = new Color(0x1F2430);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color FAINT = new Color(0x9CA3AF);
    public static final Color LINE = new Color(0xE5E7EB);

    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_DARK = new Color(0x4338CA);
    public static final Color PRIMARY_SOFT = new Color(0xEEF2FF);
    public static final Color SIDEBAR = new Color(0x161A2E);
    public static final Color SIDEBAR_HOVER = new Color(0x232849);
    public static final Color SIDEBAR_TEXT = new Color(0xA5ACC8);

    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color SUCCESS_SOFT = new Color(0xDCFCE7);
    public static final Color WARNING = new Color(0xD97706);
    public static final Color WARNING_SOFT = new Color(0xFEF3C7);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_SOFT = new Color(0xFEE2E2);
    public static final Color INFO_SOFT = new Color(0xE0F2FE);
    public static final Color INFO = new Color(0x0284C7);

    public static final Font H1 = font(Font.BOLD, 22);
    public static final Font H2 = font(Font.BOLD, 16);
    public static final Font H3 = font(Font.BOLD, 14);
    public static final Font BODY = font(Font.PLAIN, 13);
    public static final Font BODY_BOLD = font(Font.BOLD, 13);
    public static final Font SMALL = font(Font.PLAIN, 12);
    public static final Font SMALL_BOLD = font(Font.BOLD, 12);
    public static final Font TINY = font(Font.PLAIN, 11);

    private static final Color[] AVATAR_COLORS = {
            new Color(0x4F46E5), new Color(0x0891B2), new Color(0x16A34A),
            new Color(0xD97706), new Color(0xDC2626), new Color(0x9333EA),
            new Color(0x0D9488), new Color(0xDB2777)
    };

    private Theme() {}

    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static Color avatarColor(String seed) {
        int h = 0;
        for (char c : seed.toCharArray()) h = 31 * h + c;
        return AVATAR_COLORS[Math.abs(h) % AVATAR_COLORS.length];
    }

    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY_BOLD);
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("TextArea.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Spinner.font", BODY);
        UIManager.put("CheckBox.font", BODY);
        UIManager.put("TabbedPane.font", BODY_BOLD);
        UIManager.put("List.font", BODY);
        UIManager.put("ScrollPane.background", BG);
        UIManager.put("Viewport.background", BG);
        UIManager.put("ToolTip.background", INK);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", SMALL);
    }
}
