package com.example.apicachingwithokhttp

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

   // Your API key is: 4ce6140fc8824d7b8b24da6f8e375f8c
    private const val BASE_URL = "https://newsapi.org/" // **USE A REAL API FOR TESTING**

    // Utility function (from previous answer)
    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    fun createNewsApiService(context: Context): NewsApiService {
        // 1. Interceptors
        val onlineInterceptor = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            val maxAge = 60 // Cache for 60 seconds when online
            response.newBuilder()
                .header("Cache-Control", "public, max-age=$maxAge")
                .removeHeader("Pragma")
                .build()
        }

        val offlineInterceptor = Interceptor { chain ->
            var request = chain.request()
            if (!isNetworkAvailable(context)) {
                val maxStale = 60 * 60 * 24 * 7 // Tolerate 7 days stale data when offline
                request = request.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=$maxStale")
                    .build()
            }
            chain.proceed(request)
        }

        // 2. OkHttp Client
        val cacheSize = 10 * 1024 * 1024L // 10 MB
        val cache = Cache(context.cacheDir, cacheSize)

        val okHttpClient = OkHttpClient.Builder()
            .cache(cache)
            .addNetworkInterceptor(onlineInterceptor)
            .addInterceptor(offlineInterceptor)
            .build()

        // 3. Retrofit Instance
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(NewsApiService::class.java)
    }

}


// then basically interceptor is used to check the condition to store or retrieve cache right



/*
In my specific code,
the Interceptors act as the decision-makers for the caching process.
 They don't do the actual physical saving (OkHttp’s Cache object does that),
  but they set the rules for when to save and when to load.Here is the breakdown of your logic one last time:

  1. The "Retrieving" Rule (Offline Interceptor)•The Condition: "Is the internet working?" (isNetworkAvailable)
  •The Action: If NO, it forces the app to Retrieve from the cache.•How: By changing the request header to only-if-cached.
  2. The "Storing" Rule (Online Interceptor)•The Condition: "Did we just successfully get data from the server?"
  •The Action: It forces the app to Store that data for 60 seconds.
  •How: By changing the response header to Cache-Control: public, max-age=60.The "Manager" AnalogyThink of the Cache as a file cabinet.
  •The Interceptor is the Office Manager.•Storing: When a document arrives, the Manager stamps "FILE THIS" on it (Online Interceptor).
  •Retrieving: When you ask for a document, the Manager checks if the printer is broken (Offline).
   If it is, they tell you, "Go look in the file cabinet" (Offline Interceptor).

   A Quick Note on "Interceptors" in GeneralWhile you are using them for caching right now,
    just remember that Interceptors are generic tools. In the future, you might also use them to:
    •Log data: Print every URL you hit to the console (using HttpLoggingInterceptor).
    •Add Security: Automatically add an API Key or Authentication Token to every request so you don't have to write it in every function.

    /////////////////////////////////////


    1. The Boss (Interceptors)•Role: Sets the rules.
    •Action: They stick a post-it note on the data saying "Hey, keep this for 60 seconds" or "Hey, don't go online, check the cabinet."

    2. The Worker (OkHttp Client)•Role: Executes the work.•Action: It actually takes the data, converts it to a file, and writes it to your phone's disk.

    What OkHttp handles automatically for you:

    1.Disk Management: It writes the files to context.cacheDir.
    2.Housekeeping: If your cache gets bigger than 10MB (which you defined),
     OkHttp automatically deletes the oldest files to make room for new ones (LRU - Least Recently Used).
    3.Lookup: When the Offline Interceptor says "only-if-cached", OkHttp scans that folder to find the matching request.Summary
    •Retrofit: Makes the code look clean.
    •Interceptors: Manipulate the rules (headers).•OkHttp: Performs the action (downloading, saving to disk, reading from disk).

*/
