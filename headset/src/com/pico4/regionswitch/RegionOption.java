package com.pico4.regionswitch;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * One of the two region choice cards. Warm stone surface; the current region gains a terracotta
 * hairline, a soft tint and a radio mark, while the other card is the switch target.
 */
final class RegionOption extends LinearLayout {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint radioPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float radius;
    private final FrameLayout iconTile;
    private final TextView tag;
    private final TextView title;
    private final TextView action;

    private float selected = 0f;
    private float hover = 0f;
    private ValueAnimator selectAnim;
    private ValueAnimator hoverAnim;

    RegionOption(Context c, String titleText, String code, String description) {
        super(c);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        setClickable(true);
        setFocusable(true);
        setMinimumHeight(Ui.dp(c, 168));
        int pad = Ui.dp(c, 22);
        setPadding(pad, Ui.dp(c, 20), pad, Ui.dp(c, 20));
        radius = Ui.dpf(c, 18);
        strokePaint.setStyle(Paint.Style.STROKE);
        radioPaint.setStrokeWidth(Ui.dpf(c, 1.5f));
        setForeground(new RippleDrawable(ColorStateList.valueOf(Ui.ACCENT_TINT), null,
                Ui.rounded(0xFFFFFFFF, 0, radius, 0)));

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        addView(top, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        iconTile = new FrameLayout(c);
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(new Glyph(Glyph.GLOBE, Ui.dp(c, 24), Ui.TEXT_1, Ui.ACCENT));
        iconTile.addView(iv, new FrameLayout.LayoutParams(Ui.dp(c, 24), Ui.dp(c, 24), Gravity.CENTER));
        top.addView(iconTile, new LayoutParams(Ui.dp(c, 44), Ui.dp(c, 44)));
        top.addView(new LinearLayout(c), new LayoutParams(0, 1, 1f));

        tag = Ui.text(c, "", 13, Ui.TEXT_2, Ui.MEDIUM);
        tag.setSingleLine(true);
        tag.setPadding(Ui.dp(c, 12), Ui.dp(c, 4), Ui.dp(c, 12), Ui.dp(c, 4));
        LayoutParams taglp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        taglp.rightMargin = Ui.dp(c, 34);
        top.addView(tag, taglp);

        title = Ui.text(c, titleText, 24, Ui.TEXT_1, Ui.SERIF);
        LayoutParams tlp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(c, 14);
        addView(title, tlp);

        TextView mono = Ui.text(c, code, 13, Ui.TEXT_3, Ui.MONO);
        LayoutParams mlp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(c, 2);
        addView(mono, mlp);

        TextView desc = Ui.text(c, description, 14.5f, Ui.TEXT_2, Ui.REGULAR);
        desc.setLineSpacing(Ui.dpf(c, 2), 1f);
        LayoutParams dlp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        dlp.topMargin = Ui.dp(c, 10);
        addView(desc, dlp);

        action = Ui.text(c, "选择以切换到" + titleText + "  →", 14, Ui.ACCENT, Ui.MEDIUM);
        LayoutParams alp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        alp.topMargin = Ui.dp(c, 10);
        addView(action, alp);
        setEnabled(false);
        setCurrent(false);
    }

    private boolean current;

    void setCurrent(boolean value) {
        current = value;
        animateSelected(value ? 1f : 0f);
        update();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        update();
    }

    private void update() {
        boolean enabled = isEnabled();
        setAlpha(current || enabled ? 1f : 0.5f);
        tag.setText(current ? "当前区域" : enabled ? "可切换" : "暂不可用");
        tag.setTextColor(current ? Ui.soft(Ui.ACCENT, 0.3f) : Ui.TEXT_2);
        tag.setBackground(Ui.rounded(current ? Ui.alpha(Ui.ACCENT, 0x1A) : Ui.INSET,
                current ? Ui.alpha(Ui.ACCENT, 0x48) : Ui.INSET_STROKE,
                Ui.dpf(getContext(), 12), Ui.hair(getContext())));
        action.setVisibility(enabled ? VISIBLE : INVISIBLE);
        invalidate();
    }

    private void animateSelected(float target) {
        if (selectAnim != null) {
            selectAnim.cancel();
        }
        if (!isAttachedToWindow() || !isLaidOut()) {
            selected = target;
            applyColors();
            invalidate();
            return;
        }
        selectAnim = ValueAnimator.ofFloat(selected, target);
        selectAnim.setDuration(320);
        selectAnim.setInterpolator(new DecelerateInterpolator(1.6f));
        selectAnim.addUpdateListener(a -> {
            selected = (Float) a.getAnimatedValue();
            applyColors();
            invalidate();
        });
        selectAnim.start();
    }

    private void animateHover(float target) {
        if (hoverAnim != null) {
            hoverAnim.cancel();
        }
        hoverAnim = ValueAnimator.ofFloat(hover, target);
        hoverAnim.setDuration(160);
        hoverAnim.addUpdateListener(a -> {
            hover = (Float) a.getAnimatedValue();
            invalidate();
        });
        hoverAnim.start();
    }

    private void applyColors() {
        iconTile.setBackground(Ui.rounded(Ui.lerp(Ui.INSET, Ui.ACCENT_TINT, selected),
                Ui.lerp(Ui.INSET_STROKE, Ui.alpha(Ui.ACCENT, 0x55), selected),
                Ui.dpf(getContext(), 12), Ui.hair(getContext())));
        title.setTextColor(Ui.lerp(Ui.TEXT_2, Ui.TEXT_1, 0.55f + 0.45f * selected));
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        int a = event.getActionMasked();
        if (a == MotionEvent.ACTION_HOVER_ENTER) {
            animateHover(1f);
        } else if (a == MotionEvent.ACTION_HOVER_EXIT) {
            animateHover(0f);
        }
        return super.onHoverEvent(event);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float hair = Math.max(1f, Ui.dpf(getContext(), 1f));
        float sw = hair + hair * 0.5f * selected;
        float focusBoost = isEnabled() && (isFocused() || isPressed()) ? 1f : isEnabled() ? hover : 0f;
        rect.set(sw / 2f, sw / 2f, getWidth() - sw / 2f, getHeight() - sw / 2f);

        fillPaint.setColor(Ui.lerp(Ui.SURFACE, Ui.lerp(Ui.SURFACE, Ui.ACCENT, 0.07f), selected));
        canvas.drawRoundRect(rect, radius, radius, fillPaint);

        int idle = Ui.lerp(Ui.SURFACE_STROKE, Ui.HOVER_STROKE, focusBoost);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setColor(Ui.lerp(idle, Ui.alpha(Ui.ACCENT, 0xC0), selected));
        canvas.drawRoundRect(rect, radius, radius, strokePaint);

        float d = Ui.dpf(getContext(), 1);
        float rcx = getWidth() - getPaddingRight() - 10 * d;
        float rcy = getPaddingTop() + 22 * d;
        radioPaint.setStyle(Paint.Style.STROKE);
        radioPaint.setColor(Ui.lerp(Ui.lerp(Ui.RAISED_STROKE, Ui.HOVER_STROKE, focusBoost), Ui.ACCENT, selected));
        canvas.drawCircle(rcx, rcy, 9 * d, radioPaint);
        if (selected > 0.01f) {
            radioPaint.setStyle(Paint.Style.FILL);
            radioPaint.setColor(Ui.alpha(Ui.ACCENT, Math.round(255 * selected)));
            canvas.drawCircle(rcx, rcy, 4.5f * d * selected, radioPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        for (ValueAnimator a : new ValueAnimator[]{selectAnim, hoverAnim}) {
            if (a != null) {
                a.cancel();
            }
        }
        selectAnim = null;
        hoverAnim = null;
        super.onDetachedFromWindow();
    }
}
