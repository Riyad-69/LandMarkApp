package com.cse489.landmarkapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecordsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LandmarkAdapter
    private lateinit var statusPanel: View
    private lateinit var statusText: TextView
    private lateinit var retryButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_records, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewLandmarks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = LandmarkAdapter()
        recyclerView.adapter = adapter

        statusPanel = view.findViewById(R.id.recordsStatusPanel)
        statusText = view.findViewById(R.id.recordsStatusText)
        retryButton = view.findViewById(R.id.retryRecordsButton)
        retryButton.setOnClickListener { loadDataFromApi() }
        loadDataFromApi()
    }

    private fun loadDataFromApi() {
        if (view == null) return
        showStatus(getString(R.string.loading_landmarks), showRetry = false)

        ApiClient.api.getLandmarks().enqueue(object : Callback<List<Landmark>> {
            override fun onResponse(
                call: Call<List<Landmark>>,
                response: Response<List<Landmark>>
            ) {
                if (!isAdded || view == null) return
                val data = response.body()
                if (response.isSuccessful && data != null) {
                    adapter.submitList(data.toList())
                    if (data.isEmpty()) {
                        showStatus(getString(R.string.no_landmarks), showRetry = false)
                    } else {
                        statusPanel.visibility = View.GONE
                    }
                } else {
                    showStatus(getString(R.string.error_loading_landmarks), showRetry = true)
                }
            }

            override fun onFailure(call: Call<List<Landmark>>, throwable: Throwable) {
                if (!isAdded || view == null) return
                showStatus(getString(R.string.error_loading_landmarks), showRetry = true)
            }
        })
    }

    private fun showStatus(message: String, showRetry: Boolean) {
        statusText.text = message
        retryButton.visibility = if (showRetry) View.VISIBLE else View.GONE
        statusPanel.visibility = View.VISIBLE
    }
}
