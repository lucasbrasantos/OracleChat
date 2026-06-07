package com.lbs.oraclechat.ui.welcome;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;

public class WelcomeActivity extends AppCompatActivity {

    private NavigationService navigationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        navigationService = new NavigationService(this);
        findViewById(R.id.botaoLogar).setOnClickListener(view -> navigationService.navigateTo(AppRoute.LOGIN));
        findViewById(R.id.botaoCadastrar).setOnClickListener(view -> navigationService.navigateTo(AppRoute.ONBOARDING));
    }
}
