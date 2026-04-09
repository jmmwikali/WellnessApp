package com.example.wellnessapp

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class NutritionActivity : AppCompatActivity() {

    var rewardedAd: RewardedAd? = null
    var rewardAd: RewardedAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nutrition)

//        Invoke the function to load the reward add
        loadRewardAd(this)

//        Find the button by use of its id
        val rewardAdButton = findViewById<Button>(R.id.rewardAd)
        rewardAdButton.setOnClickListener {
            showRewardAd(this)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        Load rewarded ads
        loadRewardedAd(this)

//        Show rewarded ad on Button Click
        val reward = findViewById<Button>(R.id.reward)
        reward.setOnClickListener{
            showRewardedAd(this)
        }
    }

    fun loadRewardedAd(context: Context) {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(context,
            "ca-app-pub-8749788922776704/3250035396",
            adRequest,
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                }
            })
    }

    fun showRewardedAd(activity: Activity) {
        if (rewardedAd != null) {
            rewardedAd?.show(activity) { rewardItem ->

//                 Generate tip
                val tip = getPersonalizedTip()

//                Update UI
                val tipCard = activity.findViewById<androidx.cardview.widget.CardView>(R.id.personalTipCard)
                val tipText = activity.findViewById<TextView>(R.id.personalTipText)

                tipText.text = tip
                tipCard.visibility = View.VISIBLE

//                 Load next ad
                loadRewardedAd(activity)
            }
        } else {
            println("Ad not ready")
        }
    }

    fun getPersonalizedTip(): String {
        val tips = listOf(
            "Eat more protein to support muscle recovery.",
            "Reduce sugar intake to improve energy levels.",
            "Drink water before meals to control hunger.",
            "Add more vegetables to increase fiber intake.",
            "Choose whole grains over refined carbs."
        )

        return tips.random()
    }

    fun loadRewardAd(context: Context) {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(context,
            "ca-app-pub-3940256099942544/5224354917",
            adRequest,
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardAd = null
                }
            })
    }

    fun showRewardAd(activity: Activity) {
        if (rewardAd != null) {
            rewardAd?.show(activity) { rewardItem ->
                // Give reward to user
                val rewardAmount = rewardItem.amount
                val rewardType = rewardItem.type

                println("User earned: $rewardAmount $rewardType")
            }
        } else {
            println("Ad not ready")
        }
    }
}