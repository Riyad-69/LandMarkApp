package com.cse489.landmarkapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecordsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: LandmarkAdapter
    private val landmarks = mutableListOf<Landmark>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_records, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewLandmarks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = LandmarkAdapter(landmarks)
        recyclerView.adapter = adapter

        loadDataFromApi()
    }

    private fun loadDataFromApi() {
        ApiClient.api.getLandmarks().enqueue(object : Callback<List<Landmark>> {
            override fun onResponse(
                call: Call<List<Landmark>>,
                response: Response<List<Landmark>>
            ) {
                Log.d("API_DEBUG", "Response code: ${response.code()}")
                Log.d("API_DEBUG", "Raw body: ${response.body()}")

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    if (data.isEmpty()) {
                        Toast.makeText(requireContext(), "No records found on server", Toast.LENGTH_SHORT).show()
                    }

                    landmarks.clear()
                    landmarks.addAll(data)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(requireContext(), "Failed to load data (server error)", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Landmark>>, t: Throwable) {
                Log.e("API_DEBUG", "Error calling API", t)
                Toast.makeText(requireContext(), "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
