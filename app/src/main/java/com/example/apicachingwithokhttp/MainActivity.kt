package com.example.apicachingwithokhttp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.apicachingwithokhttp.databinding.ActivityMainBinding
import com.kwabenaberko.newsapilib.NewsApiClient
import com.kwabenaberko.newsapilib.models.request.TopHeadlinesRequest
import com.kwabenaberko.newsapilib.models.response.ArticleResponse

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var newsApiClient: NewsApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize NewsApiClient with your API Key
        // I retrieved this key from your RetrofitClient.kt file
        newsApiClient = NewsApiClient("4ce6140fc8824d7b8b24da6f8e375f8c")

        binding.fetchButton.setOnClickListener {
            fetchNews()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun fetchNews() {
        binding.statusText.text = "Status: Fetching..."
        binding.resultText.text = "Loading..."

        // Use the library to fetch top headlines
        newsApiClient.getTopHeadlines(
            TopHeadlinesRequest.Builder()
                .language("en")
                .build(),
            object : NewsApiClient.ArticlesResponseCallback {
                override fun onSuccess(response: ArticleResponse) {
                    // The library runs on a background thread, so we must update UI on the main thread
                    runOnUiThread {
                        val data = response.articles.joinToString(separator = "\n\n") { article ->
                            "TITLE: ${article.title}\nSOURCE: ${article.source.name}"
                        }
                        binding.statusText.text = "Status: SUCCESS"
                        binding.resultText.text = data
                    }
                }

                override fun onFailure(throwable: Throwable) {
                    runOnUiThread {
                        binding.statusText.text = "Status: ERROR - ${throwable.message}"
                        binding.resultText.text = "Could not fetch data."
                        Log.e("NewsAPI", "Error: ${throwable.message}")
                    }
                }
            }
        )
    }
}
