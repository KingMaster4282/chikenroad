package com.vkdev.chikenroad2.presentation.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.databinding.ActivityRatingBinding
import com.vkdev.chikenroad2.core.audio.AudioEngine
import com.vkdev.chikenroad2.presentation.adapter.RatingAdapter
import com.vkdev.chikenroad2.presentation.ViewModel.RatingViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.getValue
@AndroidEntryPoint
class RatingActivity : AppCompatActivity() {

    private var _binding: ActivityRatingBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RatingAdapter

    @Inject
    lateinit var audio: AudioEngine
    private val vm: RatingViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityRatingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adapter = RatingAdapter()
        binding.rvRating.layoutManager = LinearLayoutManager(this@RatingActivity, LinearLayoutManager.VERTICAL,false)
        binding.rvRating.adapter = adapter

        binding.ivBack.setOnClickListener {
            audio.playSfx(R.raw.click)
            onBackPressedDispatcher.onBackPressed()
        }


        lifecycleScope.launchWhenStarted {
            vm.results.collect { list ->
                if(list.isEmpty()){
                    binding.tvNoRecords.visibility= View.VISIBLE
                    binding.rvRating.visibility= View.GONE
                }
                else{
                    adapter.submitList(list)
                    binding.tvNoRecords.visibility= View.GONE
                    binding.rvRating.visibility= View.VISIBLE
                }
            }
        }
    }
}