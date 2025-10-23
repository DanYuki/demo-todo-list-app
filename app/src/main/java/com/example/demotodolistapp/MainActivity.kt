package com.example.demotodolistapp

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time?.toLong()
    }
}

@Entity
data class Todo(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "name") val name: String?,
    @ColumnInfo(name = "added_on") val added_on: Date?,
    @ColumnInfo(name = "is_finished") val is_finished: Boolean,
)

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo")
    fun getAll(): List<Todo>

    @Query("SELECT * FROM todo WHERE uid IN (:userIds)")
    fun loadAllByIds(userIds: IntArray): List<Todo>

//    @Query("SELECT * FROM todo WHERE name LIKE :first AND " +
//            "last_name LIKE :last LIMIT 1")
//    fun findByName(first: String, last: String): Todo

    @Insert
    fun insertAll(vararg users: Todo)

    @Delete
    fun delete(user: Todo)
}

@Database(entities = [Todo::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

    }
}

class MainActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var todoAdapter: TodoAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "database-name"
        ).build()

        // Define adapter dulu disini
        todoAdapter = TodoAdapter(emptyList())

        // Ambil RecyclerView dari activity_main.xml layout
        recyclerView = findViewById<RecyclerView>(R.id.recycler_todo)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = todoAdapter

        // Setup FAB listener
        val fabAdd: FloatingActionButton = findViewById(R.id.fab_add)
        fabAdd.setOnClickListener {
            showAddTodoDialog()
        }

        loadData()
    }

    // Function to load data from the database on a background thread
    private fun loadData() {
        Thread {
            val todoList: List<Todo> = db.todoDao().getAll()
            runOnUiThread {
                todoAdapter.updateData(todoList)
            }
        }.start()
    }

    // Function to handle inserting new data
    private fun insertTodo(todo: Todo) {
        Thread {
            db.todoDao().insertAll(todo)
            runOnUiThread {
                Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show()
                loadData() // Refresh the list after insertion
            }
        }.start()
    }

    private fun showAddTodoDialog() {
        val dialogView = layoutInflater.inflate(R.layout.todo_input, null)
        val etTaskName = dialogView.findViewById<EditText>(R.id.edit_todo)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Todo Baru")
            .setView(dialogView)
            .setPositiveButton("Submit", null) // Set null listener initially
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        // Override the positive button click to prevent dismissal on validation failure
        dialog.setOnShowListener {
            val button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            button.setOnClickListener {
                val taskName = etTaskName.text.toString().trim()

                if (taskName.isEmpty()) {
                    etTaskName.error = "Nama tugas tidak boleh kosong"
                    return@setOnClickListener
                }

                // Create new Todo item
                val newTodo = Todo(
                    uid = System.currentTimeMillis().toInt(), // Simple unique ID
                    name = taskName,
                    added_on = Date(),
                    is_finished = false
                )

                insertTodo(newTodo)
                dialog.dismiss()
            }
        }
        dialog.show()
    }
}