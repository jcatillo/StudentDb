package com.example.studentdb

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddStudent : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var spinnerCourse: Spinner
    private lateinit var imageViewStudent: ImageView
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private var selectedImageUri: String? = null

    // ✅ Modern image picker with persistent URI permission
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Persist permission across app restarts
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            selectedImageUri = uri.toString()
            imageViewStudent.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_student)

        etName = findViewById(R.id.etName)
        spinnerCourse = findViewById(R.id.spinnerCourse)
        imageViewStudent = findViewById(R.id.imageViewStudent)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)

        // 🔹 Populate Spinner
        val courses = arrayOf("BSCS", "BSIT", "BSCpE", "BSBA",  "BSED")
        spinnerCourse.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, courses)

        // 🔹 Default placeholder image
        selectedImageUri = Uri.parse("android.resource://${packageName}/${R.drawable.profile_circle_svgrepo_com}").toString()

        // 🔹 Pick Image using modern contract
        imageViewStudent.setOnClickListener {
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        // 🔹 Save button
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val course = spinnerCourse.selectedItem.toString()

            if (name.isEmpty() || selectedImageUri.isNullOrEmpty()) {
                Toast.makeText(this, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Send data back to MainActivity
            val resultIntent = Intent().apply {
                putExtra("name", name)
                putExtra("course", course)
                putExtra("imageUri", selectedImageUri)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        // 🔹 Cancel button
        btnCancel.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        // 🔹 Handle system insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
