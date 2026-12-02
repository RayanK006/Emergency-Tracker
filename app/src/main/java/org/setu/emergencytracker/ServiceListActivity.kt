package org.setu.emergencytracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
class ServiceListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_service_list)

        recyclerView =
            findViewById(R.id.serviceRecyclerView)

        adapter = ServiceAdapter(
            marks = AppData.services.findAll(),

            onEdit = { mark ->
                editMark(mark)
            },

            onDelete = { mark ->
                deleteMark(mark)
            }
        )

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        val returnButton =
            findViewById<Button>(R.id.returnButton)

        val deleteAllButton =
            findViewById<Button>(R.id.deleteAllButton)

        deleteAllButton.setOnClickListener {
            confirmDeleteAll()
        }

        returnButton.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
            )
        }
    }
    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            adapter.updateMarks(
                AppData.services.findAll()
            )
        }
    }

    private fun editMark(mark: Service) {
        val intent =
            Intent(this, AddEditActivity::class.java)

        intent.putExtra("id", mark.id)
        startActivity(intent)
    }

    private fun deleteMark(mark: Service) {
        AppData.services.delete(mark.id)

        adapter.updateMarks(
            AppData.services.findAll()
        )
    }

    private fun confirmDeleteAll() {
        AlertDialog.Builder(this)
            .setTitle("Delete All Services")
            .setMessage("Are you sure you want to delete all services?")
            .setPositiveButton("Delete") { _, _ ->
                AppData.services.deleteAll()

                adapter.updateMarks(
                    AppData.services.findAll()
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
