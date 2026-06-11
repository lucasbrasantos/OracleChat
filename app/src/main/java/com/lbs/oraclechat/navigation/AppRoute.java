package com.lbs.oraclechat.navigation;

import android.app.Activity;

import com.lbs.oraclechat.ui.auth.LoginActivity;
import com.lbs.oraclechat.ui.auth.RegisterActivity;
import com.lbs.oraclechat.ui.chat.ChatActivity;
import com.lbs.oraclechat.ui.chat.ChatListActivity;
import com.lbs.oraclechat.ui.chat.SearchUserActivity;
import com.lbs.oraclechat.ui.group.ConvidarMembroActivity;
import com.lbs.oraclechat.ui.group.CriarGrupoActivity;
import com.lbs.oraclechat.ui.group.GrupoMembrosActivity;
import com.lbs.oraclechat.ui.group.GruposActivity;
import com.lbs.oraclechat.ui.feed.FeedActivity;
import com.lbs.oraclechat.ui.feed.PublicacaoDetailActivity;
import com.lbs.oraclechat.ui.home.HomeActivity;
import com.lbs.oraclechat.ui.profile.PerfilActivity;
import com.lbs.oraclechat.ui.onboarding.OnboardingActivity;
import com.lbs.oraclechat.ui.test.TestNavigationActivity;
import com.lbs.oraclechat.ui.welcome.WelcomeActivity;

public enum AppRoute {
    WELCOME(WelcomeActivity.class),
    LOGIN(LoginActivity.class),
    REGISTER(RegisterActivity.class),
    ONBOARDING(OnboardingActivity.class),
    HOME(HomeActivity.class),
    FEED(FeedActivity.class),
    CHAT_LIST(ChatListActivity.class),
    CHAT(ChatActivity.class),
    SEARCH_USER(SearchUserActivity.class),
    GRUPOS(GruposActivity.class),
    CRIAR_GRUPO(CriarGrupoActivity.class),
    GRUPO_MEMBROS(GrupoMembrosActivity.class),
    CONVIDAR_MEMBRO_GRUPO(ConvidarMembroActivity.class),
    PERFIL(PerfilActivity.class),
    EDITAR_PERFIL(com.lbs.oraclechat.ui.profile.EditarPerfilActivity.class),
    OUTRO_PERFIL(com.lbs.oraclechat.ui.profile.OutroPerfilActivity.class),
    PUBLICACAO_DETAIL(PublicacaoDetailActivity.class),
    TEST(TestNavigationActivity.class);

    private final Class<? extends Activity> activityClass;

    AppRoute(Class<? extends Activity> activityClass) {
        this.activityClass = activityClass;
    }

    public Class<? extends Activity> getActivityClass() {
        return activityClass;
    }
}
