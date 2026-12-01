package com.pico4.regionswitch;

import android.content.Context;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Ray-friendly button (>=48dp): filled terracotta primary, warm-surface secondary, or danger outline. */
final class ActionButton extends LinearLayout {

    static final int PRIMARY = 0;
    static final int SECONDARY = 1;
    static final int DANGER = 2;

    ActionButton(Context c, int glyph, CharSequence text, int style) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        setMinimumHeight(Ui.dp(c, 52));
        setPadding(Ui.dp(c, 20), Ui.dp(c, 10), Ui.dp(c, 22), Ui.dp(c, 10));
        setClickable(true);
        setFocusable(true);

        int fg;
        if (style == PRIMARY) {
            setBackground(Ui.interactive(c, Ui.ACCENT, Ui.ACCENT_PRESSED, Ui.ACCENT,
                    Ui.soft(Ui.ACCENT, 0.35f), 0x33FFFFFF, 14));
            fg = Ui.ON_ACCENT;
        } else if (style == DANGER) {
            setBackground(Ui.interactive(c, Ui.alpha(Ui.DANGER, 0x12), Ui.alpha(Ui.DANGER, 0x2A),
                    Ui.alpha(Ui.DANGER, 0x55), Ui.alpha(Ui.DANGER, 0xC0), Ui.alpha(Ui.DANGER, 0x30), 14));
            fg = Ui.soft(Ui.DANGER, 0.3f);
        } else {
            setBackground(Ui.interactive(c, Ui.RAISED, Ui.INSET, Ui.RAISED_STROKE, Ui.HOVER_STROKE,
                    Ui.ACCENT_TINT, 14));
            fg = Ui.TEXT_1;
        }

        if (glyph >= 0) {
            ImageView icon = new ImageView(c);
            icon.setImageDrawable(new Glyph(glyph, Ui.dp(c, 20), fg, style == SECONDARY ? Ui.ACCENT : fg));
            LayoutParams ilp = new LayoutParams(Ui.dp(c, 20), Ui.dp(c, 20));
            ilp.rightMargin = Ui.dp(c, 10);
            addView(icon, ilp);
        }
        TextView label = Ui.text(c, text, 16, fg, Ui.MEDIUM);
        label.setSingleLine(true);
        addView(label);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setAlpha(enabled ? 1f : 0.45f);
    }
}
