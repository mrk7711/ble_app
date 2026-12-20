
package com.example.ble_application;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.content.ContextCompat;

public class VerticalSeekBar extends AppCompatSeekBar {

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private OnSeekBarChangeListener externalListener;

    public VerticalSeekBar(Context context) {
        super(context);
    }

    public VerticalSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public VerticalSeekBar(Context context, AttributeSet attrs,
                           int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void setOnSeekBarChangeListener(
            OnSeekBarChangeListener listener) {

        externalListener = listener;

        super.setOnSeekBarChangeListener(
                new OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            android.widget.SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (externalListener != null) {
                            externalListener.onProgressChanged(
                                    seekBar, progress, fromUser);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            android.widget.SeekBar seekBar) {

                        if (externalListener != null) {
                            externalListener.onStartTrackingTouch(seekBar);
                        }
                    }

                    @Override
                    public void onStopTrackingTouch(
                            android.widget.SeekBar seekBar) {

                        if (externalListener != null) {
                            externalListener.onStopTrackingTouch(seekBar);
                        }
                    }
                }
        );
    }

    private float dp(float value) {
        return value *
                getResources().getDisplayMetrics().density;
    }

    private float getTrackTop() {
        return dp(12);
    }

    private float getTrackBottom() {
        return getHeight() - dp(12);
    }

    @Override
    protected synchronized void onDraw(Canvas canvas) {

        float centerX = getWidth() / 2f;
        float top = getTrackTop();
        float bottom = getTrackBottom();

        if (bottom <= top) return;

        int activeColor = ContextCompat.getColor(
                getContext(), R.color.arnica2);

        float range = getMax() - getMin();

        float ratio = range == 0 ? 0 :
                (getProgress() - getMin()) / (float) range;

        float thumbY = bottom - ratio * (bottom - top);

        // Background track
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(5));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Color.LTGRAY);

        canvas.drawLine(centerX, top, centerX, bottom, paint);

        // Active track
        paint.setColor(activeColor);

        canvas.drawLine(centerX, thumbY, centerX, bottom, paint);

        // Thumb
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(activeColor);

        canvas.drawCircle(centerX, thumbY, dp(10), paint);

        // Thumb border
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(Color.WHITE);

        canvas.drawCircle(centerX, thumbY, dp(10), paint);

        paint.setStyle(Paint.Style.FILL);
    }

    private void updateProgress(float y) {

        float top = getTrackTop();
        float bottom = getTrackBottom();

        if (bottom <= top) return;

        float ratio = (bottom - y) / (bottom - top);

        ratio = Math.max(0f, Math.min(1f, ratio));

        int progress = getMin() +
                Math.round(ratio * (getMax() - getMin()));

        setProgress(progress);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (!isEnabled()) return false;

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }

                setPressed(true);

                if (externalListener != null) {
                    externalListener.onStartTrackingTouch(this);
                }

                updateProgress(event.getY());
                return true;

            case MotionEvent.ACTION_MOVE:

                updateProgress(event.getY());
                return true;

            case MotionEvent.ACTION_UP:

                updateProgress(event.getY());
                setPressed(false);

                if (externalListener != null) {
                    externalListener.onStopTrackingTouch(this);
                }

                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }

                performClick();
                return true;

            case MotionEvent.ACTION_CANCEL:

                setPressed(false);

                if (externalListener != null) {
                    externalListener.onStopTrackingTouch(this);
                }

                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }

                return true;
        }

        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
