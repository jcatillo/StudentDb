package com.example.studentdb

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var search: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: StudentAdapter
    private lateinit var studentList: ArrayList<Student>

    private val dbManager by lazy { SQLiteManager(this) }

    private val addStudentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            if (data != null) {
                val name = data.getStringExtra("name") ?: ""
                val course = data.getStringExtra("course") ?: ""
                val imageUri = data.getStringExtra("imageUri") ?: ""
                val position = studentList.size

                val newStudent = dbManager.addStudent(name, course, imageUri, position)

                // Update list and notify adapter
                studentList.add(newStudent)
                adapter.notifyItemInserted(studentList.size - 1)
                Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ✅ Launcher for updating student
    private val updateStudentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data?.getBooleanExtra("updated", false) == true) {
            studentList.clear()
            studentList.addAll(dbManager.getAllStudents())
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Student updated successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        search = findViewById(R.id.searchView)
        recyclerView = findViewById(R.id.recyclerView)

        // ✅ Load students from DB
        studentList = dbManager.getAllStudents()

        // If empty, insert sample data
        val defaultImageUri = Uri.parse("android.resource://${packageName}/${R.drawable.ic_launcher_foreground}").toString()

        // ✅ RecyclerView setup
        adapter = StudentAdapter(studentList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // ✅ Menu actions for each student
        adapter.onItemActionListener = object : StudentAdapter.OnItemActionListener {
            override fun onUpdateClicked(student: Student) {
                val intent = Intent(this@MainActivity, UpdateStudent::class.java).apply {
                    putExtra("id", student.id)
                    putExtra("name", student.name)
                    putExtra("course", student.course)
                    putExtra("imageUri", student.image)
                }
                updateStudentLauncher.launch(intent)
            }

            override fun onDeleteClicked(student: Student) {
                dbManager.deleteStudent(student.id)
                studentList.remove(student)
                adapter.notifyDataSetChanged()
                Toast.makeText(this@MainActivity, "Deleted ${student.name}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ Search filter
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // ✅ Drag & swipe
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPosition = viewHolder.adapterPosition
                val toPosition = target.adapterPosition
                adapter.onItemMove(fromPosition, toPosition)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val studentId = studentList[position].id
                dbManager.deleteStudent(studentId)
                adapter.removeItem(position)

                if (studentList.isEmpty()) {
                    Toast.makeText(this@MainActivity, "All students deleted!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                dbManager.updateStudentPositions(studentList)
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recyclerView)

        // ✅ Handle safe area insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.add_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add -> {
                val intent = Intent(this, AddStudent::class.java)
                addStudentLauncher.launch(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
