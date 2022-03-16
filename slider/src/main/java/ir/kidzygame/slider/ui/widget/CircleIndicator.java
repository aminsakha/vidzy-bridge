package ir.kidzygame.slider.ui.widget;

import android.content.Context;

import ir.kidzygame.sliderlibrary.R;


public class CircleIndicator extends IndicatorShape {

    public CircleIndicator(Context context, int indicatorSize, boolean mustAnimateChanges) {
        super(context, indicatorSize, mustAnimateChanges);
        setBackgroundResource(R.drawable.indicator_circle_unselected);
    }

    @Override
    public void onCheckedChange(boolean isChecked) {
        super.onCheckedChange(isChecked);
        if (isChecked) {
            setBackgroundResource(R.drawable.indicator_circle_selected);
        } else {
            setBackgroundResource(R.drawable.indicator_circle_unselected);
        }
    }
}
