package com.example.daftarmahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.model.AppDatabase
import com.example.daftarmahasiswa.model.Student
import com.example.daftarmahasiswa.model.StudentAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private var selectedStudent: Student? = null   // 🔹 penanda edit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNama: EditText = findViewById(R.id.etNama)
        val etNim: EditText = findViewById(R.id.etNim)
        val btnSave: Button = findViewById(R.id.btnSave)
        val rvStudent: RecyclerView = findViewById(R.id.rvStudent)

        // 1. Database
        db = AppDatabase.getDatabase(this)

        // 2. RecyclerView & Adapter (DELETE + EDIT)
        studentAdapter = StudentAdapter(
            arrayListOf(),
            onDeleteClick = { student ->
                lifecycleScope.launch {
                    db.studentDao().deleteStudent(student)
                    loadData()
                }
            },
            onItemClick = { student ->
                // EDIT
                etNama.setText(student.nama)
                etNim.setText(student.nim)
                btnSave.text = "Update"
                selectedStudent = student
            }
        )

        rvStudent.layoutManager = LinearLayoutManager(this)
        rvStudent.adapter = studentAdapter

        // 3. Load Data
        loadData()

        // 4. Tombol Simpan / Update
        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            lifecycleScope.launch {
                if (selectedStudent == null) {
                    // INSERT
                    db.studentDao().insertStudent(
                        Student(nama = nama, nim = nim)
                    )
                } else {
                    // UPDATE
                    val updatedStudent = selectedStudent!!.copy(
                        nama = nama,
                        nim = nim
                    )
                    db.studentDao().updateStudent(updatedStudent)
                    selectedStudent = null
                    btnSave.text = "Simpan"
                }

                loadData()
                etNama.text.clear()
                etNim.text.clear()
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students)
        }
    }
}
