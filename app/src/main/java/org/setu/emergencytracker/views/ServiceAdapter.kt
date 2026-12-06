package org.setu.emergencytracker.views

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.net.Uri
import android.widget.ImageView
import org.setu.emergencytracker.R
import org.setu.emergencytracker.models.Service

class ServiceAdapter(
    private var marks: List<Service>,
    private val onEdit: (Service) -> Unit,
    private val onDelete: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.MarkViewHolder>() {

    class MarkViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val markImage: ImageView =
            itemView.findViewById(R.id.markImage)

        val mainTitle: TextView =
            itemView.findViewById(R.id.mainTitle)

        val descText: TextView =
            itemView.findViewById(R.id.descText)

        val coordinationText: TextView =
            itemView.findViewById(R.id.coordinationText)

        val editButton: Button =
            itemView.findViewById(R.id.editButton)

        val deleteButton: Button =
            itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MarkViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_placed_service,
                parent,
                false
            )

        return MarkViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MarkViewHolder,
        position: Int
    ) {

        val mark = marks[position]

        val imageUri = mark.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.markImage.setImageURI(imageUri)
        } else {
            holder.markImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        holder.mainTitle.text = mark.title

        holder.descText.text =
            mark.desc

        holder.coordinationText.text =
            "X: ${mark.x}, Y: ${mark.y}"

        holder.editButton.setOnClickListener {
            onEdit(mark)
        }

        holder.deleteButton.setOnClickListener {
            onDelete(mark)
        }
    }

    override fun getItemCount(): Int {
        return marks.size
    }

    fun updateMarks(newMarks: List<Service>) {
        marks = newMarks
        notifyDataSetChanged()
    }
}
