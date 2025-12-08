package com.cse489.landmarkapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class OverviewFragment : Fragment() {

    private lateinit var mapView: MapView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_overview, container, false)

        // Find the MapView from the layout
        mapView = view.findViewById(R.id.mapView)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ctx = requireContext().applicationContext

        // Required by osmdroid (identify your app)
        Configuration.getInstance().userAgentValue = ctx.packageName

        // Basic map setup
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Center on Bangladesh
        val bangladesh = GeoPoint(23.6850, 90.3563)
        val controller = mapView.controller
        controller.setZoom(7.0)
        controller.setCenter(bangladesh)

        // Add a marker on Bangladesh
        val marker = Marker(mapView)
        marker.position = bangladesh
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = "Bangladesh"

        // ⭐ Custom icon (marker.png in drawable folder)
        marker.icon = resources.getDrawable(R.drawable.marker, null)

        mapView.overlays.add(marker)
        mapView.invalidate()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()  // needed for osmdroid
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()   // needed for osmdroid
    }
}
