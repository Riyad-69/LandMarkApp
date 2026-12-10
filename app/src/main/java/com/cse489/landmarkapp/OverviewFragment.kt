package com.cse489.landmarkapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OverviewFragment : Fragment() {

    private lateinit var mapView: MapView
    private lateinit var mapStatusPanel: View
    private lateinit var mapStatusText: TextView
    private lateinit var retryButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_overview, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ctx = requireContext().applicationContext
        Configuration.getInstance().userAgentValue = ctx.packageName

        mapView = view.findViewById(R.id.mapView)
        mapStatusPanel = view.findViewById(R.id.mapStatusPanel)
        mapStatusText = view.findViewById(R.id.mapStatusText)
        retryButton = view.findViewById(R.id.retryMapButton)
        retryButton.setOnClickListener { loadMarkersFromApi() }

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        mapView.controller.setZoom(7.0)
        mapView.controller.setCenter(GeoPoint(23.6850, 90.3563))

        loadMarkersFromApi()
    }

    private fun loadMarkersFromApi() {
        if (view == null) return
        showMapStatus(getString(R.string.loading_landmarks), showRetry = false)

        ApiClient.api.getLandmarks().enqueue(object : Callback<List<Landmark>> {
            override fun onResponse(
                call: Call<List<Landmark>>,
                response: Response<List<Landmark>>
            ) {
                if (!isAdded || view == null) return
                val landmarks = response.body()
                if (response.isSuccessful && landmarks != null) {
                    addMarkers(landmarks)
                    mapStatusPanel.visibility = View.GONE
                } else {
                    showMapStatus(getString(R.string.error_loading_landmarks), showRetry = true)
                }
            }

            override fun onFailure(call: Call<List<Landmark>>, throwable: Throwable) {
                if (!isAdded || view == null) return
                showMapStatus(getString(R.string.error_loading_landmarks), showRetry = true)
            }
        })
    }

    private fun showMapStatus(message: String, showRetry: Boolean) {
        mapStatusText.text = message
        retryButton.visibility = if (showRetry) View.VISIBLE else View.GONE
        mapStatusPanel.visibility = View.VISIBLE
    }

    private fun addMarkers(landmarks: List<Landmark>) {
        mapView.overlays.clear()

        for (item in landmarks) {
            val lat = item.lat?.toDoubleOrNull() ?: continue
            val lon = item.lon?.toDoubleOrNull() ?: continue
            if (!lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                continue
            }

            val marker = Marker(mapView)
            marker.position = GeoPoint(lat, lon)
            marker.title = item.title.ifBlank { getString(R.string.untitled_landmark) }
            marker.icon = ContextCompat.getDrawable(requireContext(), R.drawable.marker) ?: continue
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.setOnMarkerClickListener { _, _ ->
                showBottomSheet(item)
                true
            }
            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    private fun showBottomSheet(landmark: Landmark) {
        val dialog = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(
            R.layout.bottom_sheet_landmark,
            requireView() as ViewGroup,
            false
        )

        val titleText = sheetView.findViewById<TextView>(R.id.bottomTitle)
        val imageView = sheetView.findViewById<ImageView>(R.id.bottomImage)
        val btnEdit = sheetView.findViewById<Button>(R.id.btnEdit)
        val btnDelete = sheetView.findViewById<Button>(R.id.btnDelete)

        titleText.text = landmark.title.ifBlank { getString(R.string.untitled_landmark) }
        val imageUrl = LandmarkImageUrl.resolve(landmark.image)
        if (imageUrl == null) {
            imageView.setImageResource(R.mipmap.ic_launcher)
        } else {
            Glide.with(imageView)
                .load(imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(imageView)
        }

        btnEdit.setOnClickListener {
            dialog.dismiss()
            showEditDialog(landmark)
        }

        btnDelete.setOnClickListener {
            btnDelete.isEnabled = false
            ApiClient.api.deleteLandmark(landmark.id).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (!isAdded || this@OverviewFragment.view == null) return
                    if (response.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.landmark_deleted),
                            Toast.LENGTH_SHORT
                        ).show()
                        loadMarkersFromApi()
                    } else {
                        Snackbar.make(requireView(), R.string.error_deleting_landmark, Snackbar.LENGTH_LONG).show()
                    }
                    dialog.dismiss()
                }

                override fun onFailure(call: Call<Void>, throwable: Throwable) {
                    if (!isAdded || this@OverviewFragment.view == null) return
                    Snackbar.make(requireView(), R.string.error_network, Snackbar.LENGTH_LONG).show()
                    dialog.dismiss()
                }
            })
        }

        dialog.setContentView(sheetView)
        dialog.show()
    }

    private fun showEditDialog(landmark: Landmark) {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_edit_landmark,
            requireView() as ViewGroup,
            false
        )
        val editTitleDialog = dialogView.findViewById<EditText>(R.id.editTitleDialog)
        val editLatDialog = dialogView.findViewById<EditText>(R.id.editLatDialog)
        val editLonDialog = dialogView.findViewById<EditText>(R.id.editLonDialog)
        val btnSaveChanges = dialogView.findViewById<Button>(R.id.btnSaveChanges)
        val btnCancelEdit = dialogView.findViewById<Button>(R.id.btnCancelEdit)

        editTitleDialog.setText(landmark.title)
        editLatDialog.setText(landmark.lat.orEmpty())
        editLonDialog.setText(landmark.lon.orEmpty())

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        btnCancelEdit.setOnClickListener { alertDialog.dismiss() }
        btnSaveChanges.setOnClickListener {
            val newTitle = editTitleDialog.text.toString().trim()
            val newLat = editLatDialog.text.toString().trim()
            val newLon = editLonDialog.text.toString().trim()
            val validationError = LandmarkInputValidator.validate(newTitle, newLat, newLon)
            if (validationError != null) {
                Snackbar.make(dialogView, validationError.messageRes(), Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            btnSaveChanges.isEnabled = false
            ApiClient.api.updateLandmark(landmark.id, newTitle, newLat, newLon)
                .enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (!isAdded || view == null) return
                        if (response.isSuccessful) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.landmark_updated),
                                Toast.LENGTH_SHORT
                            ).show()
                            loadMarkersFromApi()
                            alertDialog.dismiss()
                        } else {
                            btnSaveChanges.isEnabled = true
                            Snackbar.make(dialogView, R.string.error_updating_landmark, Snackbar.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<Void>, throwable: Throwable) {
                        if (!isAdded || view == null) return
                        btnSaveChanges.isEnabled = true
                        Snackbar.make(dialogView, R.string.error_network, Snackbar.LENGTH_LONG).show()
                    }
                })
        }

        alertDialog.show()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }
}
