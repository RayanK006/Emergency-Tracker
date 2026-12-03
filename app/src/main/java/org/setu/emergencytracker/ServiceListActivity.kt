package org.setu.emergencytracker
import androidx.appcompat.widget.SearchView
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

    private lateinit var searchView: SearchView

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

        searchView = findViewById(R.id.searchView)

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    filterServices(query.orEmpty())
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    filterServices(newText.orEmpty())
                    return true
                }
            }
        )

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
            filterServices(searchView.query.toString())
        }
    }

    private fun filterServices(query: String) {
        val filteredServices = AppData.services.findAll().filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.desc.contains(query, ignoreCase = true)
        }
        adapter.updateMarks(filteredServices)
    }

    private fun editMark(mark: Service) {
        val intent =
            Intent(this, AddEditActivity::class.java)

        intent.putExtra("id", mark.id)
        startActivity(intent)
    }

    private fun deleteMark(mark: Service) {
        AppData.services.delete(mark.id)

        filterServices(searchView.query.toString())
    }

    private fun confirmDeleteAll() {
        AlertDialog.Builder(this)
            .setTitle("Delete All Services")
            .setMessage("Are you sure you want to delete all services?")
            .setPositiveButton("Delete") { _, _ ->
                AppData.services.deleteAll()

                filterServices(searchView.query.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
