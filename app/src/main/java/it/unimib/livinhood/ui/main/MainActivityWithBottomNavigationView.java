package it.unimib.livinhood.ui.main;

import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.color.DynamicColors;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.elevation.SurfaceColors;

import it.unimib.livinhood.R;
import it.unimib.livinhood.databinding.ActivityMainWithBottomNavigationViewBinding;

public class MainActivityWithBottomNavigationView extends AppCompatActivity {
    private static final String TAG = MainActivityWithBottomNavigationView.class.getSimpleName();

    private ActivityMainWithBottomNavigationViewBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context context = getApplicationContext();
        UiModeManager uiModeManager = (UiModeManager) context.getSystemService(Context.UI_MODE_SERVICE);
        int mode = uiModeManager.getNightMode();
        if (mode == UiModeManager.MODE_NIGHT_YES) {
            getWindow().setNavigationBarColor(getResources().getColor(R.color.md_theme_light_onSecondaryContainer));
        } else if (mode == UiModeManager.MODE_NIGHT_NO) {
            getWindow().setNavigationBarColor(SurfaceColors.SURFACE_2.getColor(this));
        }

        binding = ActivityMainWithBottomNavigationViewBinding.inflate(getLayoutInflater());

        View view = binding.getRoot();
        setContentView(view);

        setSupportActionBar(binding.topAppbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().
                findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.fragment_home, R.id.fragment_discover,
                R.id.fragment_video, R.id.fragment_account).build();

        // For the Toolbar
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // For the BottomNavigationView
        NavigationUI.setupWithNavController(bottomNav, navController);
        Intent intent = getIntent();

    }

}