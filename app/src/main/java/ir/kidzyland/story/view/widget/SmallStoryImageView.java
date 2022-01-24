package ir.kidzyland.story.view.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.DrawableRes;
import androidx.appcompat.widget.AppCompatImageView;

import ir.kidzyland.story.R;

public class SmallStoryImageView extends FrameLayout {

    private AppCompatImageView storyImage;
    private OnClickListener buttonClickListener;
    private int id ;


    public int getId() {
        return id;
    }

    public SmallStoryImageView (Context context) {
        super(context);
        if (!isInEditMode())
            init();
    }

    public SmallStoryImageView (Context context, AttributeSet attrs) {
        super(context, attrs);
        if (!isInEditMode())
            init();
    }

    public SmallStoryImageView (Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (!isInEditMode())
            init();
    }

    private void init() {
        View rootLayout = inflate (getContext(), R.layout.widget_small_story, null);
        storyImage = rootLayout.findViewById(R.id.storyImage);
        storyImage.setOnClickListener(view -> {
            if (buttonClickListener != null)
                buttonClickListener.onClick(view);
        });
        addView(rootLayout);
    }

    /**
     *
     * @param image
     * @param storyId
     * @param buttonClickListener
     */
    public void setData(
            @DrawableRes int image,
            int storyId,
            OnClickListener buttonClickListener
    ) {
        storyImage.setVisibility(VISIBLE);
        storyImage.setImageResource(image);
        id = storyId;
        this.buttonClickListener = buttonClickListener;
    }


}

