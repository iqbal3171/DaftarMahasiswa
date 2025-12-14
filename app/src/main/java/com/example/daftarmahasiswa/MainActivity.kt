package com.example.daftarmahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.data.database.AppDatabase
import com.example.daftarmahasiswa.data.entity.Student
import com.example.daftarmahasiswa.ui.adapter.StudentAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: StudentAdapter
    private var selectedStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etNim = findViewById<EditText>(R.id.etNim)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val rvStudent = findViewById<RecyclerView>(R.id.rvStudent)

        db = AppDatabase.getDatabase(this)

        adapter = StudentAdapter(
            listOf(),
            onDeleteClick = { student ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus")
                    .setMessage("Hapus ${student.nama}?")
                    .setPositiveButton("Ya") { _, _ ->
                        lifecycleScope.launch {
                            db.studentDao().deleteStudent(student)
                            loadData()
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            },
            onItemClick = { student ->
                selectedStudent = student
                etNama.setText(student.nama)
                etNim.setText(student.nim)
                btnSave.text = "Update"
            }
        )

        rvStudent.layoutManager = LinearLayoutManager(this)
        rvStudent.adapter = adapter

        loadData()

        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            lifecycleScope.launch {
                if (selectedStudent == null) {
                    db.studentDao().insertStudent(Student(nama = nama, nim = nim))
                } else {
                    db.studentDao().updateStudent(
                        selectedStudent!!.copy(nama = nama, nim = nim)
                    )
                    selectedStudent = null
                    btnSave.text = "Simpan"
                }
                etNama.text.clear()
                etNim.text.clear()
                loadData()
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            adapter.setData(db.studentDao().getAllStudents())
            adapter.notifyDataSetChanged()
        }
    }
}
