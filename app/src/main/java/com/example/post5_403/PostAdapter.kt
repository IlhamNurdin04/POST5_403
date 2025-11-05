package com.example.post5_403

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : ListAdapter<Post, PostAdapter.VH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Post>() {
            override fun areItemsTheSame(old: Post, new: Post) = old.id == new.id
            override fun areContentsTheSame(old: Post, new: Post) = old == new
        }
    }

    inner class VH(val view: View) : RecyclerView.ViewHolder(view) {
        val tvUser: TextView = view.findViewById(R.id.tvUser)
        val tvCaption: TextView = view.findViewById(R.id.tvCaption)
        val imgPost: ImageView = view.findViewById(R.id.imgPost)
        val btnMenu: ImageButton = view.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val post = getItem(position)
        holder.tvUser.text = post.username
        holder.tvCaption.text = post.caption
        // tampilkan first image kalau ada
        val firstUri = post.imageUris.firstOrNull()
        if (firstUri != null) {
            Glide.with(holder.view).load(Uri.parse(firstUri)).into(holder.imgPost)
        } else {
            holder.imgPost.setImageResource(R.drawable.ic_placeholder)
        }

        holder.btnMenu.setOnClickListener {
            PopupMenu(holder.view.context, holder.btnMenu).apply {
                inflate(R.menu.menu_post) // menu with edit & delete
                setOnMenuItemClickListener {
                    when (it.itemId) {
                        R.id.action_edit -> { onEdit(post); true }
                        R.id.action_delete -> { onDelete(post); true }
                        else -> false
                    }
                }
            }.show()
        }
    }
}
