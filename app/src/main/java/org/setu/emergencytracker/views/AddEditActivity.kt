package org.setu.emergencytracker.views

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.setu.emergencytracker.R
import org.setu.emergencytracker.models.Service

class AddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText

    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    private lateinit var presenter: AddEditPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        xInput = findViewById(R.id.xInput)
        yInput = findViewById(R.id.yInput)

        imagePreview = findViewById(R.id.imageViewAdd)

        val imagePicker =
            registerForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some providers may not grant persistable access.
                    }

                    presenter.doImageSelected(uri)
                }
            }

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data
                        ?: return@registerForActivityResult

                    presenter.doLocationSelected(
                        data.getDoubleExtra("latitude", 0.0),
                        data.getDoubleExtra("longitude", 0.0)
                    )
                }
            }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)

            val latitude = xInput.text.toString().toDoubleOrNull()
            val longitude = yInput.text.toString().toDoubleOrNull()

            if (latitude != null && longitude != null &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
            ) {
                intent.putExtra("latitude", latitude)
                intent.putExtra("longitude", longitude)
            }
            intent.putExtra("title", titleInput.text.toString())
            mapPicker.launch(intent)
        }

        val saveButton = findViewById<Button>(R.id.saveButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        presenter = AddEditPresenter(this)

        presenter.doLoad(intent.getLongExtra("id", -1L))

        saveButton.setOnClickListener {
            saveMark()
        }

        cancelButton.setOnClickListener {
            presenter.doCancel()
        }
    }
    fun showLocation(latitude: Double, longitude: Double) {
        xInput.setText(latitude.toString())
        yInput.setText(longitude.toString())
    }

    fun showImage(uri: Uri) {
        selectedImageUri = uri
        imagePreview.setImageURI(uri)
    }
        fun showService(service: Service) {

            findViewById<TextView>(R.id.formTitle).text = "Edit Service"

            titleInput.setText(service.title)
            descriptionInput.setText(service.desc)
            xInput.setText(service.x.toString())
            yInput.setText(service.y.toString())

            selectedImageUri = service.imageUri?.let {
                Uri.parse(it)
            }

            if (selectedImageUri != null) {
                imagePreview.setImageURI(selectedImageUri)
            } else {
                imagePreview.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
        }
        fun showMessage(message: String) {
            Toast.makeText(
                this, message, Toast.LENGTH_SHORT
            ).show()
        }

        private fun saveMark() {

            val title = titleInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()

            if (title.isEmpty()) {
                titleInput.error = "Title is required"
                return
            }

            val x = xInput.text.toString().toDoubleOrNull()

            if (x == null) {
                xInput.error = "Enter a valid number"
                return
            }

            val y = yInput.text.toString().toDoubleOrNull()

            if (y == null) {
                yInput.error = "Enter a valid number"
                return
            }

            presenter.doSave(
                title,
                description,
                x,
                y,
                selectedImageUri?.toString()
            )
        }
}