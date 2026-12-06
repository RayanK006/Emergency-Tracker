package org.setu.emergencytracker.views

import androidx.appcompat.widget.SearchView
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import org.setu.emergencytracker.R
import org.setu.emergencytracker.models.Service

class ServiceListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ServiceAdapter
    private lateinit var searchView: SearchView

    private lateinit var presenter: ServiceListPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_service_list)

        presenter = ServiceListPresenter(this)

        recyclerView =
            findViewById(R.id.serviceRecyclerView)

        searchView = findViewById(R.id.searchView)

        adapter = ServiceAdapter(
            marks = emptyList(),

            onEdit = { mark ->
                presenter.doEdit(mark)
            },

            onDelete = { mark ->
                presenter.doDelete(
                    mark,
                    searchView.query.toString()
                )
            }
        )

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    presenter.doLoad(query.orEmpty())
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    presenter.doLoad(newText.orEmpty())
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
            presenter.doReturn()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            presenter.doLoad(searchView.query.toString())
        }
    }

    fun showServices(services: List<Service>) {
        adapter.updateMarks(services)
    }

    fun openEdit(id: Long) {
        val intent =
            Intent(this, AddEditActivity::class.java)

        intent.putExtra("id", id)
        startActivity(intent)
    }

    private fun confirmDeleteAll() {
        AlertDialog.Builder(this)
            .setTitle("Delete All Services")
            .setMessage("Are you sure you want to delete all services?")
            .setPositiveButton("Delete") { _, _ ->
                presenter.doDeleteAll(
                    searchView.query.toString()
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
