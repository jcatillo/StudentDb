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

class UpdateStudent : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var spinnerCourse: Spinner
    private lateinit var imageViewStudent: ImageView
    private lateinit var btnUpdate: Button
    private lateinit var btnCancel: Button

    private var selectedImageUri: String? = null
    private var studentId: Long = -1

    private val dbManager by lazy { SQLiteManager(this) }

    // ✅ Modern image picker with persistable permissions
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Persist permission so URI stays valid even after restart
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
        setContentView(R.layout.activity_update_student)

        etName = findViewById(R.id.etName)
        spinnerCourse = findViewById(R.id.spinnerCourse)
        imageViewStudent = findViewById(R.id.imageViewStudent)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnCancel = findViewById(R.id.btnCancel)

        // 🔹 Populate Spinner
        val courses = arrayOf("BSCS", "BSIT", "BSCpE", "BSBA",  "BSED")
        spinnerCourse.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, courses)

        // 🔹 Get student data from Intent
        studentId = intent.getLongExtra("id", -1)
        etName.setText(intent.getStringExtra("name"))
        val course = intent.getStringExtra("course")
        selectedImageUri = intent.getStringExtra("imageUri")

        // 🔹 Validate and fallback if null
        if (selectedImageUri.isNullOrEmpty()) {
            selectedImageUri =
                Uri.parse("android.resource://${packageName}/${R.drawable.ic_launcher_foreground}")
                    .toString()
        }

        // 🔹 Pre-fill image safely
        try {
            imageViewStudent.setImageURI(Uri.parse(selectedImageUri))
        } catch (e: SecurityException) {
            imageViewStudent.setImageResource(R.drawable.ic_launcher_foreground)
        }

        // 🔹 Set spinner to current course
        val courseIndex = courses.indexOf(course)
        if (courseIndex != -1) spinnerCourse.setSelection(courseIndex)

        // 🔹 Open image picker
        imageViewStudent.setOnClickListener {
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        // 🔹 Update logic
        btnUpdate.setOnClickListener {
            val name = etName.text.toString().trim()
            val selectedCourse = spinnerCourse.selectedItem.toString()

            if (studentId == -1L) {
                Toast.makeText(this, "Error: Invalid student record.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a name.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dbManager.updateStudent(studentId, name, selectedCourse, selectedImageUri!!)
            Toast.makeText(this, "Student updated successfully!", Toast.LENGTH_SHORT).show()

            val resultIntent = Intent().apply {
                putExtra("updated", true)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        btnCancel.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        // Handle insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
