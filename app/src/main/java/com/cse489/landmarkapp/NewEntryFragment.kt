package com.cse489.landmarkapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.android.material.snackbar.Snackbar


class NewEntryFragment : Fragment() {

    private lateinit var editTitle: EditText
    private lateinit var editLat: EditText
    private lateinit var editLon: EditText
    private lateinit var btnPickImage: Button
    private lateinit var imagePreview: ImageView
    private lateinit var btnSave: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_new_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editTitle = view.findViewById(R.id.editTitle)
        editLat = view.findViewById(R.id.editLat)
        editLon = view.findViewById(R.id.editLon)
        btnPickImage = view.findViewById(R.id.btnPickImage)
        imagePreview = view.findViewById(R.id.imagePreview)
        btnSave = view.findViewById(R.id.btnSave)

        // Image picker not implemented yet
        btnPickImage.setOnClickListener {
            Toast.makeText(requireContext(), "Image picker not implemented yet", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val title = editTitle.text.toString().trim()
            val lat = editLat.text.toString().trim()
            val lon = editLon.text.toString().trim()

            if (title.isEmpty() || lat.isEmpty() || lon.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createLandmarkOnServer(title, lat, lon)
        }
    }

    private fun createLandmarkOnServer(title: String, lat: String, lon: String) {
        val mediaType = "text/plain".toMediaTypeOrNull()

        val titleBody: RequestBody = title.toRequestBody(mediaType)
        val latBody: RequestBody = lat.toRequestBody(mediaType)
        val lonBody: RequestBody = lon.toRequestBody(mediaType)

        // For now, no image file → send null
        ApiClient.api.createLandmark(titleBody, latBody, lonBody, null)
            .enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        // ✅ Success → use Snackbar
                        Snackbar.make(requireView(), "Landmark created!", Snackbar.LENGTH_SHORT).show()

                        // Clear fields after success
                        editTitle.text.clear()
                        editLat.text.clear()
                        editLon.text.clear()
                    } else {
                        Toast.makeText(requireContext(), "Failed to create landmark", Toast.LENGTH_SHORT).show()
                    }

                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
