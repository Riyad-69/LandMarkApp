package com.cse489.landmarkapp

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NewEntryFragment : Fragment() {

    private lateinit var editTitle: EditText
    private lateinit var editLat: EditText
    private lateinit var editLon: EditText
    private lateinit var btnPickImage: Button
    private lateinit var imagePreview: ImageView
    private lateinit var btnSave: Button
    private var selectedImageUri: Uri? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && view != null) {
            selectedImageUri = uri
            Glide.with(imagePreview).load(uri).into(imagePreview)
            btnPickImage.text = getString(R.string.change_image)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_new_entry, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editTitle = view.findViewById(R.id.editTitle)
        editLat = view.findViewById(R.id.editLat)
        editLon = view.findViewById(R.id.editLon)
        btnPickImage = view.findViewById(R.id.btnPickImage)
        imagePreview = view.findViewById(R.id.imagePreview)
        btnSave = view.findViewById(R.id.btnSave)

        btnPickImage.setOnClickListener {
            imagePicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        btnSave.setOnClickListener {
            val title = editTitle.text.toString().trim()
            val latitude = editLat.text.toString().trim()
            val longitude = editLon.text.toString().trim()
            val validationError = LandmarkInputValidator.validate(title, latitude, longitude)

            if (validationError != null) {
                Snackbar.make(view, validationError.messageRes(), Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            createLandmarkOnServer(title, latitude, longitude)
        }
    }

    private fun createLandmarkOnServer(title: String, latitude: String, longitude: String) {
        val textType = "text/plain".toMediaTypeOrNull()
        val imagePart = selectedImageUri?.let { uri ->
            val resolver = requireContext().contentResolver
            val fileName = getDisplayName(uri) ?: "landmark-image"
            val imageType = resolver.getType(uri)?.toMediaTypeOrNull()
            val body = UriImageRequestBody(resolver, uri, imageType)
            MultipartBody.Part.createFormData("image", fileName, body)
        }

        btnSave.isEnabled = false
        btnSave.text = getString(R.string.saving)
        ApiClient.api.createLandmark(
            title.toRequestBody(textType),
            latitude.toRequestBody(textType),
            longitude.toRequestBody(textType),
            imagePart
        ).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (!isAdded || view == null) return
                btnSave.isEnabled = true
                btnSave.text = getString(R.string.save_landmark)

                if (response.isSuccessful) {
                    Snackbar.make(requireView(), R.string.landmark_created, Snackbar.LENGTH_SHORT).show()
                    editTitle.text.clear()
                    editLat.text.clear()
                    editLon.text.clear()
                    selectedImageUri = null
                    imagePreview.setImageResource(R.mipmap.ic_launcher)
                    btnPickImage.text = getString(R.string.pick_image)
                } else {
                    Snackbar.make(requireView(), R.string.error_saving_landmark, Snackbar.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Void>, throwable: Throwable) {
                if (!isAdded || view == null) return
                btnSave.isEnabled = true
                btnSave.text = getString(R.string.save_landmark)
                Snackbar.make(requireView(), R.string.error_network, Snackbar.LENGTH_LONG).show()
            }
        })
    }

    private fun getDisplayName(uri: Uri): String? {
        val cursor = requireContext().contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        ) ?: return null

        return cursor.use {
            if (it.moveToFirst()) {
                it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
            } else {
                null
            }
        }
    }
}
