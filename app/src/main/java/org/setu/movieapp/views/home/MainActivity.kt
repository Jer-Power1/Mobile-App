package org.setu.movieapp.views.home

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.google.android.material.switchmaterial.SwitchMaterial
import org.setu.movieapp.R
import org.setu.movieapp.views.addedit.AddEditView
import org.setu.movieapp.views.maplist.MapListView
import org.setu.movieapp.views.movielist.MovieListView
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    override fun onCreate(savedInstanceState: Bundle?) {

        // Display the splash screen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        // Keep content clear of the system bars
        configureSystemBars()

        val toolbar =
            findViewById<MaterialToolbar>(R.id.mainToolbar)

        setSupportActionBar(toolbar)

        // Connect the hamburger button to the drawer
        val toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.drawer_open,
            R.string.drawer_close
        )

        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Match the hamburger icon to the current theme
        toggle.drawerArrowDrawable.color =
            getColor(R.color.app_text)

        // Apply the navigation drawer colours
        navigationView.itemTextColor =
            getColorStateList(R.color.drawer_item_text)

        navigationView.itemIconTintList =
            getColorStateList(R.color.drawer_item_icon)

        navigationView.setItemBackgroundResource(
            R.drawable.drawer_item_background
        )

        // Set up the dark mode switch
        configureThemeSwitch()

        // Handle navigation drawer selections
        navigationView.setNavigationItemSelectedListener { item ->

            if (item.itemId == R.id.nav_dark_mode) {

                val themeSwitch =
                    item.actionView as SwitchMaterial

                themeSwitch.isChecked = !themeSwitch.isChecked

                true

            } else {

                drawerLayout.closeDrawer(GravityCompat.START)

                when (item.itemId) {

                    R.id.nav_home -> true

                    R.id.nav_movies -> {
                        openMovieList()
                        true
                    }

                    R.id.nav_add_movie -> {
                        openAddMovie()
                        true
                    }

                    R.id.nav_cinema_map -> {
                        openCinemaMap()
                        true
                    }

                    else -> false
                }
            }
        }

        // Connect the existing home screen buttons
        findViewById<Button>(R.id.viewMoviesButton)
            .setOnClickListener {
                openMovieList()
            }

        findViewById<Button>(R.id.addMovieButton)
            .setOnClickListener {
                openAddMovie()
            }

        findViewById<Button>(R.id.viewCinemaMapButton)
            .setOnClickListener {
                openCinemaMap()
            }

        // Close the drawer before leaving the home screen
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (drawerLayout.isDrawerVisible(GravityCompat.START)) {

                        drawerLayout.closeDrawer(GravityCompat.START)

                    } else {

                        isEnabled = false

                        try {
                            onBackPressedDispatcher.onBackPressed()
                        } finally {
                            isEnabled = true
                        }
                    }
                }
            }
        )

        Timber.i("Movie App started")
    }

    // Check whether dark mode is active
    private fun isDarkMode(): Boolean {

        return (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    // Set up the dark mode switch
    private fun configureThemeSwitch() {

        val themeSwitch =
            navigationView.menu
                .findItem(R.id.nav_dark_mode)
                .actionView as SwitchMaterial

        // Display the current theme setting
        themeSwitch.isChecked = isDarkMode()

        // Change the application theme
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->

            drawerLayout.closeDrawer(GravityCompat.START)

            val nightMode = if (isChecked) {

                AppCompatDelegate.MODE_NIGHT_YES

            } else {

                AppCompatDelegate.MODE_NIGHT_NO
            }

            Timber.i("Dark mode enabled: $isChecked")

            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }

    // Add spacing for the status bar and navigation bar
    private fun configureSystemBars() {

        drawerLayout.setBackgroundColor(
            getColor(R.color.app_background)
        )

        ViewCompat.setOnApplyWindowInsetsListener(
            drawerLayout
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        // Match the system bar icons to the current theme
        val controller = WindowInsetsControllerCompat(
            window,
            window.decorView
        )

        controller.isAppearanceLightStatusBars = !isDarkMode()
        controller.isAppearanceLightNavigationBars = !isDarkMode()

        ViewCompat.requestApplyInsets(drawerLayout)
    }

    override fun onResume() {

        super.onResume()

        // Highlight Home when returning to the main screen
        navigationView.setCheckedItem(R.id.nav_home)
    }

    // Open the movie list
    private fun openMovieList() {

        startActivity(
            Intent(this, MovieListView::class.java)
        )
    }

    // Open the add movie screen
    private fun openAddMovie() {

        startActivity(
            Intent(this, AddEditView::class.java)
        )
    }

    // Open the cinema map
    private fun openCinemaMap() {

        startActivity(
            Intent(this, MapListView::class.java)
        )
    }
}