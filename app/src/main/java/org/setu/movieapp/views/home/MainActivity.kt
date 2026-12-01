package org.setu.movieapp.views.home

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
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

        val toolbar = findViewById<MaterialToolbar>(R.id.mainToolbar)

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

        toggle.drawerArrowDrawable.color = android.graphics.Color.WHITE

        // Handle navigation drawer selections
        navigationView.setNavigationItemSelectedListener { item ->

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

        // Connect the existing home screen buttons
        findViewById<Button>(R.id.viewMoviesButton).setOnClickListener {
            openMovieList()
        }

        findViewById<Button>(R.id.addMovieButton).setOnClickListener {
            openAddMovie()
        }

        findViewById<Button>(R.id.viewCinemaMapButton).setOnClickListener {
            openCinemaMap()
        }

        // Close the drawer before leaving the home screen
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START)
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

        Timber.i("Movie App started")
    }

    override fun onResume() {
        super.onResume()

        // Highlight Home when returning to the main screen
        navigationView.setCheckedItem(R.id.nav_home)
    }

    // Open the movie list
    private fun openMovieList() {
        startActivity(Intent(this, MovieListView::class.java))
    }

    // Open the add movie screen
    private fun openAddMovie() {
        startActivity(Intent(this, AddEditView::class.java))
    }

    // Open the cinema map
    private fun openCinemaMap() {
        startActivity(Intent(this, MapListView::class.java))
    }
}