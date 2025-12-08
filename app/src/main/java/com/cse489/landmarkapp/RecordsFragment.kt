package com.cse489.landmarkapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RecordsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_records, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewLandmarks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Temporary sample data (we will replace with API data later)
        val sampleData = listOf(
            Landmark(1, "Cox's Bazar", 21.4272, 92.0058, ""),
            Landmark(2, "Sundarbans", 21.9497, 89.1833, ""),
            Landmark(3, "Lalbagh Fort", 23.7188, 90.3880, "")
        )

        recyclerView.adapter = LandmarkAdapter(sampleData)
    }
}
