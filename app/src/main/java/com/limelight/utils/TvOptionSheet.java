package com.limelight.utils;

import com.limelight.R;

import android.app.Activity;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Full-screen in-app option sheet using plain Views and Buttons.
 * Avoids system AlertDialog and list menus, which misbehave on some TV/projector ROMs.
 */
public final class TvOptionSheet {

    private static final Object OVERLAY_TAG = new Object();

    public static void dismiss(Activity activity) {
        if (activity == null) {
            return;
        }
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View child = root.getChildAt(i);
            if (OVERLAY_TAG.equals(child.getTag())) {
                root.removeViewAt(i);
                break;
            }
        }
    }

    /**
     * @param titleOrNull optional heading (hidden if null/empty)
     * @param messageOrNull optional body text (hidden if null/empty)
     * @param cancelTextOrNull optional cancel row (hidden if null/empty)
     * @param onDismiss invoked after the overlay is removed (cancel, back, or after an option runs)
     * @param consumeBackWithoutClosing when true, BACK is eaten and does not dismiss (matches non-cancelable dialogs)
     * @param highlightOptionIndex option row to mark as current selection ({@code >= 0}); {@code -1} for none
     */
    public static void show(final Activity activity,
            final CharSequence titleOrNull,
            final CharSequence messageOrNull,
            final CharSequence[] labels,
            final Runnable[] actions,
            final CharSequence cancelTextOrNull,
            final Runnable onDismiss,
            final boolean consumeBackWithoutClosing,
            final int highlightOptionIndex) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (labels == null || actions == null || labels.length != actions.length) {
            throw new IllegalArgumentException("labels and actions must be non-null and same length");
        }

        dismiss(activity);

        final ViewGroup content = activity.findViewById(android.R.id.content);
        final View overlay = LayoutInflater.from(activity).inflate(R.layout.overlay_tv_option_sheet, content, false);
        overlay.setTag(OVERLAY_TAG);

        final TextView titleView = overlay.findViewById(R.id.tv_option_sheet_title);
        final TextView messageView = overlay.findViewById(R.id.tv_option_sheet_message);
        final LinearLayout container = overlay.findViewById(R.id.tv_option_sheet_button_container);
        final Button cancel = overlay.findViewById(R.id.tv_option_sheet_cancel);

        if (titleOrNull != null && titleOrNull.length() > 0) {
            titleView.setVisibility(View.VISIBLE);
            titleView.setText(titleOrNull);
        } else {
            titleView.setVisibility(View.GONE);
        }

        if (messageOrNull != null && messageOrNull.length() > 0) {
            messageView.setVisibility(View.VISIBLE);
            messageView.setText(messageOrNull);
        } else {
            messageView.setVisibility(View.GONE);
        }

        final float density = activity.getResources().getDisplayMetrics().density;
        final int gap = (int) (10 * density + 0.5f);

        final Runnable dismissAndNotify = new Runnable() {
            @Override
            public void run() {
                dismiss(activity);
                if (onDismiss != null) {
                    onDismiss.run();
                }
            }
        };

        final View.OnKeyListener backDismissesSheet = new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_BACK) {
                    dismissAndNotify.run();
                    return true;
                }
                return false;
            }
        };

        final View.OnKeyListener backConsumedOnly = new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                return event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_BACK;
            }
        };

        final View.OnKeyListener backListener = consumeBackWithoutClosing ? backConsumedOnly : backDismissesSheet;

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(activity);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            b.setTextColor(0xFFFFFFFF);
            b.setMinHeight((int) (52 * density + 0.5f));
            if (highlightOptionIndex == i) {
                b.setBackgroundResource(R.drawable.tv_option_sheet_button_selected);
            } else {
                b.setBackgroundResource(R.drawable.tv_option_sheet_button);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                lp.topMargin = gap;
            }
            b.setLayoutParams(lp);
            b.setFocusable(true);
            b.setOnKeyListener(backListener);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss(activity);
                    actions[idx].run();
                    if (onDismiss != null) {
                        onDismiss.run();
                    }
                }
            });
            container.addView(b);
        }

        final boolean showCancel = cancelTextOrNull != null && cancelTextOrNull.length() > 0;
        if (showCancel) {
            cancel.setVisibility(View.VISIBLE);
            cancel.setText(cancelTextOrNull);
            cancel.setFocusable(true);
            cancel.setOnKeyListener(backListener);
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismissAndNotify.run();
                }
            });
        } else {
            cancel.setVisibility(View.GONE);
            cancel.setOnClickListener(null);
            cancel.setOnKeyListener(null);
        }

        overlay.setOnKeyListener(backListener);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        content.addView(overlay, params);

        final int safeHighlight = (highlightOptionIndex >= 0 && highlightOptionIndex < labels.length)
                ? highlightOptionIndex : -1;

        overlay.post(new Runnable() {
            @Override
            public void run() {
                overlay.requestFocus();
                if (container.getChildCount() > 0) {
                    int focusIdx = safeHighlight >= 0 ? safeHighlight : 0;
                    container.getChildAt(focusIdx).requestFocus();
                } else if (showCancel) {
                    cancel.requestFocus();
                }
            }
        });
    }

    public static void show(final Activity activity,
            final CharSequence titleOrNull,
            final CharSequence messageOrNull,
            final CharSequence[] labels,
            final Runnable[] actions,
            final CharSequence cancelTextOrNull,
            final Runnable onDismiss,
            final boolean consumeBackWithoutClosing) {
        show(activity, titleOrNull, messageOrNull, labels, actions, cancelTextOrNull, onDismiss,
                consumeBackWithoutClosing, -1);
    }

    /** Same as {@link #show(Activity, CharSequence, CharSequence, CharSequence[], Runnable[], CharSequence, Runnable, boolean, int)} with {@code consumeBackWithoutClosing == false} and no highlight. */
    public static void show(final Activity activity,
            final CharSequence titleOrNull,
            final CharSequence messageOrNull,
            final CharSequence[] labels,
            final Runnable[] actions,
            final CharSequence cancelTextOrNull,
            final Runnable onDismiss) {
        show(activity, titleOrNull, messageOrNull, labels, actions, cancelTextOrNull, onDismiss, false, -1);
    }
}
