package com.example.studentdb

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.util.Collections
import java.util.Locale

class StudentAdapter(private var studentList: ArrayList<Student>) :
    RecyclerView.Adapter<StudentAdapter.ViewHolder>() {

    // ✅ Define the listener property INSIDE the class
    var onItemActionListener: OnItemActionListener? = null

    private var originalStudentList: ArrayList<Student> = ArrayList(studentList)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.student_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val student = studentList[position]
        holder.name.text = student.name
        holder.course.text = student.course

        // ✅ Load image from URI using Glide
        if (!student.image.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(Uri.parse(student.image))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.image)
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_foreground)
        }

        // ✅ Handle popup menu click
        holder.moreMenu.setOnClickListener { view ->
            val popupMenu = PopupMenu(view.context, view)
            popupMenu.inflate(R.menu.student_item_menu)
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_update -> {
                        onItemActionListener?.onUpdateClicked(student)
                        true
                    }
                    R.id.action_delete -> {
                        onItemActionListener?.onDeleteClicked(student)
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    override fun getItemCount(): Int = studentList.size

    fun filter(query: String) {
        val lowerCaseQuery = query.lowercase(Locale.getDefault())
        studentList.clear()
        if (lowerCaseQuery.isEmpty()) {
            studentList.addAll(originalStudentList)
        } else {
            for (student in originalStudentList) {
                if (student.name.lowercase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    studentList.add(student)
                }
            }
        }
        notifyDataSetChanged()
    }

    fun onItemMove(fromPosition: Int, toPosition: Int) {
        if (fromPosition < studentList.size && toPosition < studentList.size) {
            if (fromPosition < toPosition) {
                for (i in fromPosition until toPosition) {
                    Collections.swap(studentList, i, i + 1)
                }
            } else {
                for (i in fromPosition downTo toPosition + 1) {
                    Collections.swap(studentList, i, i - 1)
                }
            }
            notifyItemMoved(fromPosition, toPosition)
        }
    }

    fun removeItem(position: Int) {
        if (position in 0 until studentList.size) {
            val removedStudent = studentList.removeAt(position)
            originalStudentList.remove(removedStudent)
            notifyItemRemoved(position)
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvStudentName)
        val course: TextView = itemView.findViewById(R.id.tvStudentCourse)
        val image: ImageView = itemView.findViewById(R.id.ivStudentImage)
        val moreMenu: ImageView = itemView.findViewById(R.id.ibMoreMenu)
    }

    // ✅ IMPORTANT: Define this interface INSIDE the adapter class
    interface OnItemActionListener {
        fun onUpdateClicked(student: Student)
        fun onDeleteClicked(student: Student)
    }
}
