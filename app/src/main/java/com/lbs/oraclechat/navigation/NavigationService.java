package com.lbs.oraclechat.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.io.Serializable;

public class NavigationService {

    private final Context context;

    public NavigationService(Context context) {
        this.context = context;
    }

    public void navigateTo(AppRoute route) {
        context.startActivity(createIntent(route));
    }

    public void navigateWithExtras(AppRoute route, Bundle extras) {
        Intent intent = createIntent(route);
        if (extras != null) {
            intent.putExtras(extras);
        }
        context.startActivity(intent);
    }

    public void navigateWithString(AppRoute route, String key, String value) {
        Intent intent = createIntent(route);
        intent.putExtra(key, value);
        context.startActivity(intent);
    }

    public void navigateWithLong(AppRoute route, String key, long value) {
        Intent intent = createIntent(route);
        intent.putExtra(key, value);
        context.startActivity(intent);
    }

    public void navigateWithSerializable(AppRoute route, String key, Serializable value) {
        Intent intent = createIntent(route);
        intent.putExtra(key, value);
        context.startActivity(intent);
    }

    public void finishWithSuccess() {
        if (!(context instanceof Activity)) {
            return;
        }

        Activity activity = (Activity) context;
        activity.setResult(Activity.RESULT_OK);
        activity.finish();
    }

    public void finishWithResult(Intent resultIntent) {
        if (!(context instanceof Activity)) {
            return;
        }

        Activity activity = (Activity) context;
        activity.setResult(Activity.RESULT_OK, resultIntent);
        activity.finish();
    }

    private Intent createIntent(AppRoute route) {
        return new Intent(context, route.getActivityClass());
    }
}
