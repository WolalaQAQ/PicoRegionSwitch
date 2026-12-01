package com.pico4.regionswitch;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Calm warm-stone confirmation dialog with ray-friendly cancel / confirm actions. */
final class ConfirmDialog extends Dialog {

    ConfirmDialog(Context c, int glyph, int tone, String title, CharSequence message, String confirmText,
                  boolean danger, Runnable onConfirm) {
        super(c);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(c, 28);
        box.setPadding(pad, Ui.dp(c, 26), pad, Ui.dp(c, 24));
        box.setBackground(Ui.rounded(Ui.SURFACE, Ui.SURFACE_STROKE, Ui.dpf(c, 20), Ui.hair(c)));

        FrameLayout iconTile = new FrameLayout(c);
        iconTile.setBackground(Ui.tile(c, tone, 12));
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(new Glyph(glyph, Ui.dp(c, 22), Ui.soft(tone, 0.25f), tone));
        iconTile.addView(iv, new FrameLayout.LayoutParams(Ui.dp(c, 22), Ui.dp(c, 22), Gravity.CENTER));
        box.addView(iconTile, new LinearLayout.LayoutParams(Ui.dp(c, 44), Ui.dp(c, 44)));

        TextView tvTitle = Ui.text(c, title, 22, Ui.TEXT_1, Ui.SERIF);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.topMargin = Ui.dp(c, 18);
        box.addView(tvTitle, tlp);

        TextView tvMsg = Ui.text(c, message, 15, Ui.TEXT_2, Ui.REGULAR);
        tvMsg.setLineSpacing(Ui.dpf(c, 4), 1f);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-1, -2);
        mlp.topMargin = Ui.dp(c, 10);
        box.addView(tvMsg, mlp);

        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = Ui.dp(c, 26);
        box.addView(row, rlp);

        ActionButton cancel = new ActionButton(c, -1, "取消", ActionButton.SECONDARY);
        cancel.setOnClickListener(v -> dismiss());
        row.addView(cancel, new LinearLayout.LayoutParams(0, -2, 1f));

        ActionButton confirm = new ActionButton(c, -1, confirmText, danger ? ActionButton.DANGER : ActionButton.PRIMARY);
        confirm.setOnClickListener(v -> {
            dismiss();
            onConfirm.run();
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1f);
        clp.leftMargin = Ui.dp(c, 12);
        row.addView(confirm, clp);

        setContentView(box);
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            w.setLayout(Math.min(Ui.dp(c, 520), c.getResources().getDisplayMetrics().widthPixels - Ui.dp(c, 32)),
                    WindowManager.LayoutParams.WRAP_CONTENT);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(0.55f);
        }
        cancel.requestFocus();
    }
}
