package com.lbs.oraclechat.ui.onboarding;

public class OnboardingSlide {

    private final String icon;
    private final String title;
    private final String body;

    public OnboardingSlide(String icon, String title, String body) {
        this.icon = icon;
        this.title = title;
        this.body = body;
    }

    public String getIcon() { return icon; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
}
