package ir.kidzyland.story.view.widget;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.airbnb.lottie.LottieAnimationView;

import ir.kidzyland.story.R;
import ir.kidzyland.story.view.activity.DownloadActivity;

public class NoData extends FrameLayout {

    private AppCompatImageView background;
    private AppCompatImageView iconImage;
    private RelativeLayout iconContainer;

    private LottieAnimationView noInternetAnimationView;
    private LottieAnimationView serverErrorAnimationView;
    private TextView txtTitle;
    private TextView button;

    private TextView buttonDownload;
    private ConstraintLayout rootParent;

    private LinearLayout buttonsParent;


    private OnClickListener buttonClickListener;

    public NoData(Context context) {
        super(context);
        if (!isInEditMode())
            init();
    }

    public NoData(Context context, AttributeSet attrs) {
        super(context, attrs);
        if (!isInEditMode())
            init();
    }

    public NoData(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (!isInEditMode())
            init();
    }

    private void init() {
        View rootLayout = inflate(getContext(), R.layout.widget_no_data, null);
        background = rootLayout.findViewById(R.id.bg_no_data);
        iconImage = rootLayout.findViewById(R.id.icon);
        iconContainer = rootLayout.findViewById(R.id.iconContainer);
        noInternetAnimationView = rootLayout.findViewById(R.id.noInternetError);
        serverErrorAnimationView = rootLayout.findViewById(R.id.serverError);
        txtTitle = rootLayout.findViewById(R.id.title);
        button = rootLayout.findViewById(R.id.btnNoDataAction);
        buttonDownload = rootLayout.findViewById(R.id.btnDownload);
        rootParent = rootLayout.findViewById(R.id.rootParent);
        buttonsParent = rootLayout.findViewById(R.id.buttonParent);

        button.setOnClickListener(view -> {
            if (buttonClickListener != null)
                buttonClickListener.onClick(view);
        });

        buttonDownload.setOnClickListener(
                v -> getContext().startActivity(new Intent(getContext(), DownloadActivity.class))
        );

        addView(rootLayout);
    }

    /**
     * Initialize NoData Component
     *
     * @param icon                txtIcon from material txtIcon font
     * @param title               text
     * @param buttonText          button text
     * @param buttonClickListener button click listener
     */
    public void setData(@DrawableRes int bg, @DrawableRes int icon, @StringRes int title, @StringRes int buttonText, OnClickListener buttonClickListener) {
        iconImage.setVisibility(VISIBLE);
        iconImage.setImageResource(icon);
        background.setImageResource(bg);

        txtTitle.setText(getContext().getString(title));
        txtTitle.setVisibility(VISIBLE);

        button.setText(getContext().getString(buttonText));
        button.setVisibility(VISIBLE);

        this.buttonClickListener = buttonClickListener;
    }


    /**
     * @param icon  txtIcon from material txtIcon font
     * @param title text
     */
    public void setData(@DrawableRes int icon, @StringRes int title) {
        background.setVisibility(INVISIBLE);
        iconImage.setVisibility(VISIBLE);
        iconImage.setImageResource(icon);
        noInternetAnimationView.setVisibility(GONE);
        serverErrorAnimationView.setVisibility(GONE);

        txtTitle.setText(getContext().getString(title));
        txtTitle.setVisibility(VISIBLE);

        updateVerticalBias(txtTitle, 0.3f);
        updateVerticalBias(iconContainer, 0.8f);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            txtTitle.setTextAppearance(R.style.Text_Medium_White);
        }

        buttonsParent.setVisibility(GONE);
        this.buttonClickListener = null;
    }

    public void updateVerticalBias(View view, float bias) {

        if (view != null) {
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) view.getLayoutParams();
            params.verticalBias = bias;
            view.setLayoutParams(params);
        }
    }

    public void setIconParentSize(int width, int height) {
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(width, height);
        params.rightToRight = rootParent.getId();
        params.leftToLeft = rootParent.getId();
        iconImage.setLayoutParams(params);
    }

    /**
     * @param title               text
     * @param buttonText          button's text
     * @param buttonClickListener Click listener
     */
    public void setData(@DrawableRes int bg, @StringRes int title, @StringRes int buttonText, OnClickListener buttonClickListener) {
        background.setImageResource(bg);
        background.setVisibility(VISIBLE);
        iconImage.setVisibility(GONE);
        noInternetAnimationView.setVisibility(GONE);
        serverErrorAnimationView.setVisibility(GONE);

        txtTitle.setText(getContext().getString(title));
        txtTitle.setVisibility(VISIBLE);

        button.setText(getContext().getString(buttonText));
        buttonsParent.setVisibility(VISIBLE);

        this.buttonClickListener = buttonClickListener;
    }

    public void setData(@DrawableRes int bg, ErrorType errorType, @StringRes int title,
                        @StringRes int buttonText, OnClickListener buttonClickListener) {
        iconImage.setVisibility(INVISIBLE);
        background.setImageResource(bg);
        noInternetAnimationView.setVisibility(ErrorType.INTERNET_ERROR == errorType ? VISIBLE : GONE);
        serverErrorAnimationView.setVisibility(ErrorType.SERVER_ERROR == errorType ? VISIBLE : GONE);

        txtTitle.setText(getContext().getString(title));
        txtTitle.setVisibility(VISIBLE);

        button.setText(getContext().getString(buttonText));
        buttonsParent.setVisibility(VISIBLE);

        this.buttonClickListener = buttonClickListener;
    }

    public enum ErrorType {
        SERVER_ERROR,
        INTERNET_ERROR,
    }
}