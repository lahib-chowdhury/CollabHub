package collabhub.ui;

import java.awt.*;

/** A FlowLayout that reports a correct preferred size when wrapping inside scroll panes. */
public class WrapLayout extends FlowLayout {
    public WrapLayout() { super(LEFT, 6, 6); }
    public WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }

    @Override
    public Dimension preferredLayoutSize(Container target) { return layoutSize(target, true); }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension d = layoutSize(target, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth = target.getWidth();
            if (targetWidth <= 0) targetWidth = 400; // sane fallback before first layout
            Insets insets = target.getInsets();
            int hgap = getHgap();
            int vgap = getVgap();
            int maxWidth = targetWidth - (insets.left + insets.right + hgap * 2);
            int x = 0, y = insets.top + vgap, rowHeight = 0;
            int n = target.getComponentCount();
            for (int i = 0; i < n; i++) {
                Component c = target.getComponent(i);
                if (!c.isVisible()) continue;
                Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                if (x == 0 || x + d.width <= maxWidth) {
                    if (x > 0) x += hgap;
                    x += d.width;
                    rowHeight = Math.max(rowHeight, d.height);
                } else {
                    y += rowHeight + vgap;
                    x = d.width;
                    rowHeight = d.height;
                }
            }
            return new Dimension(maxWidth + hgap * 2 + insets.left + insets.right,
                    y + rowHeight + vgap + insets.bottom);
        }
    }
}
