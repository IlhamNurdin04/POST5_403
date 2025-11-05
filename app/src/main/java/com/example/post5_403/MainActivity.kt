package com.example.post5_403

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var postDao: PostDao
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- Inisialisasi database ---
        db = AppDatabase.getDatabase(this)
        postDao = db.postDao()

        // --- Setup Story RecyclerView ---
        val rvStories = findViewById<RecyclerView>(R.id.rvStories)
        rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val stories = listOf(
            Story("Adit44", R.drawable.ham1),
            Story("Irfan6", R.drawable.ham2),
            Story("RizkyN8", R.drawable.ham3),
            Story("Fuadz22", R.drawable.ham4),
            Story("Hamz14", R.drawable.ham5),
            Story("Jack33", R.drawable.ham6),
            Story("Hary12", R.drawable.ham7),
            Story("Sigit88",R.drawable.ham8)

        )


        storyAdapter = StoryAdapter(stories)
        rvStories.adapter = storyAdapter

        // --- Setup Post RecyclerView ---
        val rvPosts = findViewById<RecyclerView>(R.id.rvPosts)
        rvPosts.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(
            onEdit = { post -> showAddEditDialog(post) },
            onDelete = { post -> confirmDelete(post) }
        )
        rvPosts.adapter = postAdapter

        // --- Observe database perubahan post ---
        lifecycleScope.launch {
            postDao.getAllPosts().collect { posts ->
                postAdapter.submitList(posts)
            }
        }

        // --- Tombol tambah postingan ---
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun showAddEditDialog(editPost: Post?) {
        val dlg = AddEditPostDialog.newInstance(editPost)
        dlg.show(supportFragmentManager, "AddEdit")
    }

    private fun confirmDelete(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Hapus ${post.username}?")
            .setMessage("Yakin ingin menghapus postingan ${post.username}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    postDao.delete(post)
                    Toast.makeText(this@MainActivity, "Postingan dihapus", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
