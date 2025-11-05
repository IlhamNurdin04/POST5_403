package com.example.post5_403

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class AddEditPostDialog : BottomSheetDialogFragment() {

    private var editPost: Post? = null
    private val PICK_IMAGES = 1001
    private val selectedUris = mutableListOf<Uri>()

    companion object {
        fun newInstance(editPost: Post?) = AddEditPostDialog().apply {
            arguments = Bundle().apply { putLong("editId", (editPost?.id ?: -1).toLong()) }

            this.editPost = editPost
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.layout_add_edit_post, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCaption = view.findViewById<EditText>(R.id.etCaption)
        val btnPick = view.findViewById<Button>(R.id.btnPickImages)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val imagesContainer = view.findViewById<LinearLayout>(R.id.selectedImagesContainer)

        // if editPost passed, prefill
        editPost?.let {
            etUsername.setText(it.username)
            etCaption.setText(it.caption)
            it.imageUris.forEach { uriStr -> selectedUris.add(Uri.parse(uriStr)) }
            showSelectedImages(imagesContainer)
        }

        btnPick.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
            startActivityForResult(Intent.createChooser(intent, "Pilih gambar dari perangkat"), PICK_IMAGES)
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()
            if (username.isEmpty() || caption.isEmpty() || selectedUris.isEmpty()) {
                Toast.makeText(requireContext(), "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = AppDatabase.getDatabase(requireContext())
            val postDao = db.postDao()
            lifecycleScope.launch {
                val post = Post(
                    id = editPost?.id ?: 0,
                    username = username,
                    caption = caption,
                    imageUris = selectedUris.map { it.toString() }
                )
                if (editPost == null) {
                    postDao.insert(post)
                    Toast.makeText(requireContext(), "Post ditambahkan", Toast.LENGTH_SHORT).show()
                } else {
                    postDao.update(post)
                    Toast.makeText(requireContext(), "Post diperbarui", Toast.LENGTH_SHORT).show()
                }
                dismiss()
            }
        }
    }

    private fun showSelectedImages(container: LinearLayout) {
        container.removeAllViews()
        selectedUris.forEach { uri ->
            val iv = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(180, 180).apply { setMargins(8,8,8,8) }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            Glide.with(this).load(uri).into(iv)
            container.addView(iv)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGES && resultCode == Activity.RESULT_OK) {
            selectedUris.clear()
            data?.let {
                val clip = it.clipData
                if (clip != null) {
                    for (i in 0 until clip.itemCount) {
                        selectedUris.add(clip.getItemAt(i).uri)
                    }
                } else {
                    it.data?.let { uri -> selectedUris.add(uri) }
                }
                // persist permission for chosen uri so you can read later
                selectedUris.forEach { uri ->
                    requireActivity().contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                view?.findViewById<LinearLayout>(R.id.selectedImagesContainer)?.let { showSelectedImages(it) }
            }
        }
    }
}
