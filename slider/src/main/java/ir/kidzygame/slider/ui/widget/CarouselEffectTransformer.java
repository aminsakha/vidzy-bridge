package ir.kidzygame.slider.ui.widget;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;

import androidx.core.view.ViewCompat;
import androidx.viewpager.widget.ViewPager;

import ir.kidzygame.sliderlibrary.R;

public class CarouselEffectTransformer implements ViewPager.PageTransformer {

    private final int maxTranslateOffsetX;
    private final float offRateRatio;
    private ViewPager viewPager;

    public CarouselEffectTransformer(Context context) {
        this.maxTranslateOffsetX = context.getResources().getDimensionPixelSize(R.dimen.slider_translate_x_offset);
        TypedValue outValue = new TypedValue();
        context.getResources().getValue(R.dimen.pager_off_rate_ratio, outValue, true);
        offRateRatio = outValue.getFloat();
    }

    public void transformPage(View view, float position) {
        if (viewPager == null) {
            viewPager = (ViewPager) view.getParent();
        }

        int leftInScreen = view.getLeft() - viewPager.getScrollX();
        int centerXInViewPager = leftInScreen + view.getMeasuredWidth() / 2;
        int offsetX = centerXInViewPager - viewPager.getMeasuredWidth() / 2;
        float offsetRate = (float) offsetX * offRateRatio / viewPager.getMeasuredWidth();
        float scaleFactor = 1 - Math.abs(offsetRate);

        if (scaleFactor > 0) {
            view.setScaleX(scaleFactor);
            view.setScaleY(scaleFactor);
            view.setTranslationX(-maxTranslateOffsetX * offsetRate);
        }
        ViewCompat.setElevation(view, scaleFactor);

    }
}
