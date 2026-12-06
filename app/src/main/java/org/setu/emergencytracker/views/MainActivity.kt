
package org.setu.emergencytracker.views

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.content.Intent
import org.setu.emergencytracker.R
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        AppData.initialize(this)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val viewServicesButton =
            findViewById<Button>(R.id.ViewServicesbutton)

        val addServiceButton =
            findViewById<Button>(R.id.addServicesbutton)

        viewServicesButton.setOnClickListener {
            startActivity(
                Intent(this, ServiceListActivity::class.java)
            )
        }

        addServiceButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        findViewById<Button>(R.id.viewMapButton).setOnClickListener {
            val intent = Intent(this, MapListActivity::class.java)
            startActivity(intent)
        }
    }
}
