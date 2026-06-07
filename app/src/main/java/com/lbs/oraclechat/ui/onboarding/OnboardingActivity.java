package com.lbs.oraclechat.ui.onboarding;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;

import java.util.Arrays;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsContainer;
    private Button nextButton;
    private NavigationService navigationService;
    private List<OnboardingSlide> slides;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_onboarding);

        navigationService = new NavigationService(this);
        slides = Arrays.asList(
                new OnboardingSlide("DM", getString(R.string.onboarding_title_1), getString(R.string.onboarding_body_1)),
                new OnboardingSlide("GP", getString(R.string.onboarding_title_2), getString(R.string.onboarding_body_2)),
                new OnboardingSlide("PB", getString(R.string.onboarding_title_3), getString(R.string.onboarding_body_3))
        );

        viewPager = findViewById(R.id.onboardingViewPager);
        dotsContainer = findViewById(R.id.dotsContainer);
        nextButton = findViewById(R.id.botaoProximo);

        viewPager.setAdapter(new OnboardingAdapter(slides));
        setupDots();
        updateDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
                nextButton.setText(position == slides.size() - 1 ? R.string.onboarding_start : R.string.onboarding_next);
            }
        });

        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        findViewById(R.id.botaoPular).setOnClickListener(view -> navigationService.navigateTo(AppRoute.REGISTER));
        nextButton.setOnClickListener(view -> {
            int nextPosition = viewPager.getCurrentItem() + 1;
            if (nextPosition < slides.size()) {
                viewPager.setCurrentItem(nextPosition, true);
                return;
            }
            navigationService.navigateTo(AppRoute.REGISTER);
        });
    }

    private void setupDots() {
        dotsContainer.removeAllViews();
        for (int index = 0; index < slides.size(); index++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(10, 10);
            params.setMargins(8, 0, 8, 0);
            dot.setLayoutParams(params);
            dotsContainer.addView(dot);
        }
    }

    private void updateDots(int activePosition) {
        for (int index = 0; index < dotsContainer.getChildCount(); index++) {
            int drawable = index == activePosition
                    ? R.drawable.bg_onboarding_dot_active
                    : R.drawable.bg_onboarding_dot_inactive;
            dotsContainer.getChildAt(index).setBackground(ContextCompat.getDrawable(this, drawable));
        }
    }
}
