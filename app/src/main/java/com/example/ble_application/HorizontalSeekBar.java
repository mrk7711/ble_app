
package com.example.ble_application;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatSeekBar;

public class HorizontalSeekBar extends AppCompatSeekBar {

    public HorizontalSeekBar(Context context) {
        super(context);
        init();
    }

    public HorizontalSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HorizontalSeekBar(Context context,
                             AttributeSet attrs,
                             int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
    }
}
