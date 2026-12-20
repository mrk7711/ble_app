
package com.example.ble_application;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.widget.SeekBar;

import androidx.core.content.ContextCompat;

public class EqualizerBackgroundView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private SeekBar bassSeekBar;
    private SeekBar midSeekBar;
    private SeekBar trebleSeekBar;

    public EqualizerBackgroundView(Context context) {
        super(context);
        init();
    }

    public EqualizerBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint.setColor(ContextCompat.getColor(
                getContext(), R.color.arnica2));

        paint.setStyle(Paint.Style.FILL);
    }

    // اتصال نمودار به سه اسلایدر واقعی
    public void setSeekBars(
            SeekBar bass,
            SeekBar mid,
            SeekBar treble) {

        bassSeekBar = bass;
        midSeekBar = mid;
        trebleSeekBar = treble;

        invalidate();
    }

    public void setValues(int bass, int mid, int treble) {
        invalidate();
    }

    private float dp(float value) {
        return value *
                getResources().getDisplayMetrics().density;
    }

    private float[] getThumbPosition(SeekBar seekBar) {

        if (seekBar == null || seekBar.getHeight() == 0) {
            return null;
        }

        int[] backgroundLocation = new int[2];
        int[] sliderLocation = new int[2];

        getLocationInWindow(backgroundLocation);
        seekBar.getLocationInWindow(sliderLocation);

        float top = dp(12);
        float bottom = seekBar.getHeight() - dp(12);

        float range = seekBar.getMax() - seekBar.getMin();

        float progressRatio = range == 0 ? 0 :
                (seekBar.getProgress() - seekBar.getMin())
                        / (float) range;

        float thumbY = bottom -
                progressRatio * (bottom - top);

        float x = sliderLocation[0] +
                seekBar.getWidth() / 2f -
                backgroundLocation[0];

        float y = sliderLocation[1] +
                thumbY -
                backgroundLocation[1];

        return new float[]{x, y};
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (bassSeekBar == null ||
                midSeekBar == null ||
                trebleSeekBar == null) {
            return;
        }

        float[] bass = getThumbPosition(bassSeekBar);
        float[] mid = getThumbPosition(midSeekBar);
        float[] treble = getThumbPosition(trebleSeekBar);

        if (bass == null || mid == null || treble == null) {
            return;
        }

        Path path = new Path();

        path.moveTo(bass[0], bass[1]);
        path.lineTo(mid[0], mid[1]);
        path.lineTo(treble[0], treble[1]);

        // پایین نمودار
        float bassBottom = getThumbPositionBottom(bassSeekBar);
        float trebleBottom = getThumbPositionBottom(trebleSeekBar);

        path.lineTo(treble[0], trebleBottom);
        path.lineTo(bass[0], bassBottom);

        path.close();

        canvas.drawPath(path, paint);
    }

    private float getThumbPositionBottom(SeekBar seekBar) {

        int[] backgroundLocation = new int[2];
        int[] sliderLocation = new int[2];

        getLocationInWindow(backgroundLocation);
        seekBar.getLocationInWindow(sliderLocation);

        return sliderLocation[1] +
                seekBar.getHeight() -
                dp(12) -
                backgroundLocation[1];
    }
}
