package com.example.demotodolistapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListAdapter
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class TodoAdapter(private var dataSet: List<Todo>) :
    RecyclerView.Adapter<TodoAdapter.ViewHolder>() {

    /**
     * Provide a reference to the type of views that you are using
     * (custom ViewHolder)
     */
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tv_todo_name: TextView
        val tv_added_on: TextView
        val btn_finish: MaterialButton

        init {
            // Define click listener for the ViewHolder's View
            tv_todo_name = view.findViewById(R.id.tv_todo_name)
            tv_added_on = view.findViewById(R.id.tv_added_on)
            btn_finish = view.findViewById(R.id.btn_finish)
        }
    }

    // Create new views (invoked by the layout manager)
    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        // Create a new view, which defines the UI of the list item
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.todo_item, viewGroup, false)

        return ViewHolder(view)
    }

    // Replace the contents of a view (invoked by the layout manager)
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val todoItem = dataSet[position]

        // Get element from your dataset at this position and replace the
        // contents of the view with that element
        viewHolder.tv_todo_name.text = todoItem.name
        viewHolder.tv_added_on.text = todoItem.added_on.toString()

        // Ubah button finish tergantung dari task sudah selesai atau belum
        if (todoItem.is_finished) {
            viewHolder.tv_todo_name.alpha = 0.5f // Dim the text
            viewHolder.btn_finish.text = "Finished"
            viewHolder.btn_finish.isEnabled = false
        } else {
            viewHolder.tv_todo_name.alpha = 1.0f // Normal text
            viewHolder.btn_finish.text = "Finish"
            viewHolder.btn_finish.isEnabled = true
        }
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size

    fun updateData(newList: List<Todo>) {
        dataSet = newList
        notifyDataSetChanged()
    }

}
