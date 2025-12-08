package com.cse489.landmarkapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog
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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_overview, container, false)
        mapView = view.findViewById(R.id.mapView)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ctx = requireContext().applicationContext
        Configuration.getInstance().userAgentValue = ctx.packageName

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        val bangladesh = GeoPoint(23.6850, 90.3563)
        val controller = mapView.controller
        controller.setZoom(7.0)
        controller.setCenter(bangladesh)

        loadMarkersFromApi()
    }

    private fun loadMarkersFromApi() {
        ApiClient.api.getLandmarks().enqueue(object : Callback<List<Landmark>> {
            override fun onResponse(
                call: Call<List<Landmark>>,
                response: Response<List<Landmark>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    addMarkers(response.body()!!)
                }
            }

            override fun onFailure(call: Call<List<Landmark>>, t: Throwable) {
                Log.e("MAP_API", "Failed to load markers: ${t.message}")
            }
        })
    }

    private fun addMarkers(landmarks: List<Landmark>) {
        for (item in landmarks) {

            // Skip invalid coordinates
            if (item.lat.isNullOrEmpty() || item.lon.isNullOrEmpty()) continue

            val lat = item.lat.toDoubleOrNull()
            val lon = item.lon.toDoubleOrNull()
            if (lat == null || lon == null) continue

            val marker = Marker(mapView)
            marker.position = GeoPoint(lat, lon)
            marker.title = item.title.ifBlank { "Untitled" }

            // ✅ Custom marker icon
            marker.icon = resources.getDrawable(R.drawable.marker, null)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            // ✅ Show bottom sheet when marker is tapped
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
        val view = layoutInflater.inflate(R.layout.bottom_sheet_landmark, null)

        val titleText = view.findViewById<TextView>(R.id.bottomTitle)
        val imageView = view.findViewById<ImageView>(R.id.bottomImage)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        // Set data
        titleText.text = if (landmark.title.isNotBlank()) landmark.title else "Untitled"
        // For now, just a placeholder image. Later we will load real image with Glide.
        imageView.setImageResource(R.mipmap.ic_launcher)

        btnEdit.setOnClickListener {
            Toast.makeText(requireContext(), "Edit ${landmark.title}", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            // Call DELETE /api.php?id=landmark.id
            ApiClient.api.deleteLandmark(landmark.id).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Deleted: ${landmark.title}", Toast.LENGTH_SHORT).show()

                        // Refresh markers on the map
                        mapView.overlays.clear()
                        loadMarkersFromApi()
                    } else {
                        Toast.makeText(requireContext(), "Failed to delete on server", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(requireContext(), "Delete error: ${t.message}", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            })
        }


        dialog.setContentView(view)
        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}
