package com.lbs.oraclechat.ui.group;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.Grupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

public class GruposActivity extends AppCompatActivity implements MeusGruposFragment.Host, ConvitesGruposFragment.Host {

    private static final String TAG = "OracleChatGrupos";
    private Usuario usuario;
    private NavigationService navigationService;
    private GruposPagerAdapter pagerAdapter;
    private ActivityResultLauncher<Intent> criarGrupoLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grupos);
        Log.d(TAG, "onCreate");

        navigationService = new NavigationService(this);
        carregarUsuario();
        if (usuario == null) {
            Log.w(TAG, "Usuario logado ausente no intent");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d(TAG, "Usuario carregado id=" + usuario.getId() + " nome=" + usuario.getNome());

        configurarViewPager();
        configurarBottomNavigation();
        configurarCriacaoGrupo();
        configurarLauncherCriarGrupo();
    }

    private void carregarUsuario() {
        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }
    }

    private void configurarViewPager() {
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        pagerAdapter = new GruposPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText(R.string.groups_meus);
            } else {
                tab.setText(R.string.groups_convites);
            }
        }).attach();
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_groups);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_groups) {
                return true;
            }
            if (item.getItemId() == R.id.nav_feed) {
                Intent intent = navigationService.createIntent(AppRoute.FEED);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_chat) {
                Intent intent = navigationService.createIntent(AppRoute.CHAT_LIST);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                Intent intent = navigationService.createIntent(AppRoute.PERFIL);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void configurarCriacaoGrupo() {
        FloatingActionButton fab = findViewById(R.id.botaoCriarGrupoFab);
        fab.setOnClickListener(view -> {
            Intent intent = navigationService.createIntent(AppRoute.CRIAR_GRUPO);
            intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
            criarGrupoLauncher.launch(intent);
        });
    }

    private void configurarLauncherCriarGrupo() {
        criarGrupoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        recarregarListas();
                    }
                }
        );
    }

    private void recarregarListas() {
        Log.d(TAG, "recarregarListas");
        pagerAdapter.getMeusGruposFragment().carregarGrupos();
        pagerAdapter.getConvitesGruposFragment().carregarConvites();
    }

    @Override
    public void onAbrirMembrosGrupo(Grupo grupo) {
        Log.d(TAG, "onAbrirMembrosGrupo id_grupo=" + grupo.getId() + " nome=" + grupo.getNome());
        Intent intent = navigationService.createIntent(AppRoute.GRUPO_MEMBROS);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(GrupoMembrosActivity.EXTRA_ID_GRUPO, grupo.getId());
        intent.putExtra(GrupoMembrosActivity.EXTRA_NOME_GRUPO, grupo.getNome());
        startActivity(intent);
    }

    @Override
    public void onConvitesAlterados() {
        Log.d(TAG, "onConvitesAlterados");
        recarregarListas();
    }
}
