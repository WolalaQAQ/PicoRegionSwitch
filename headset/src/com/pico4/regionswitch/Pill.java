package com.pico4.regionswitch;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Capsule with a tone dot; neutral pills keep the inset surface and only tint the dot. */
final class Pill extends LinearLayout {

    private final StatusDot dot;
    private final TextView label;

    Pill(Context c, float textSp, int dotDp, int minHeightDp) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(Ui.dp(c, minHeightDp));
        setPadding(Ui.dp(c, 10), Ui.dp(c, 6), Ui.dp(c, 16), Ui.dp(c, 6));
        dot = new StatusDot(c, dotDp);
        addView(dot);
        label = Ui.text(c, "", textSp, Ui.TEXT_2, Ui.MEDIUM);
        label.setSingleLine(true);
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(c, 6);
        addView(label, lp);
        set("", Ui.NEUTRAL, false);
    }

    void set(CharSequence text, int color, boolean pulsing) {
        label.setText(text);
        boolean neutral = color == Ui.NEUTRAL;
        label.setTextColor(neutral ? Ui.TEXT_2 : Ui.soft(color, 0.35f));
        dot.setState(color, pulsing);
        setBackground(Ui.rounded(neutral ? Ui.INSET : Ui.alpha(color, 0x14),
                neutral ? Ui.INSET_STROKE : Ui.alpha(color, 0x3A),
                Ui.dpf(getContext(), 22), Ui.hair(getContext())));
    }
}
