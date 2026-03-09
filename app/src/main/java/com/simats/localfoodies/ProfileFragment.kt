package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private var rootView: View? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_profile, container, false)
        setupClickListeners()
        return rootView
    }

    override fun onResume() {
        super.onResume()
        // Reload profile data every time the fragment becomes visible
        // so edits from EditProfileActivity are reflected immediately
        loadProfileData()
    }

    private fun loadProfileData() {
        val view = rootView ?: return
        val sharedPrefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
        val isChef = sharedPrefs.getBoolean("is_chef_logged_in", false)

        // For chefs, show kitchen_name as the display name; fall back to user_name
        val displayName = if (isChef) {
            sharedPrefs.getString("kitchen_name", null)
                ?: sharedPrefs.getString("user_name", "User")
                ?: "User"
        } else {
            sharedPrefs.getString("user_name", "User") ?: "User"
        }
        val userEmail = sharedPrefs.getString("user_email", "") ?: ""
        val userPhone = sharedPrefs.getString("user_phone", "") ?: ""

        view.findViewById<TextView>(R.id.tvUserName).text = displayName
        view.findViewById<TextView>(R.id.tvUserEmail).text = userEmail
        view.findViewById<TextView>(R.id.tvUserPhone).text = userPhone

        // Load profile picture
        val userImage = sharedPrefs.getString("user_image", "") ?: ""
        val fullImageUrl = com.simats.localfoodies.utils.ImageUtils.getFullUrl(userImage)
        val ivProfile = view.findViewById<android.widget.ImageView?>(R.id.ivProfileImage)
        val tvInitials = view.findViewById<TextView?>(R.id.tvProfileInitials)
        if (ivProfile != null) {
            if (!fullImageUrl.isNullOrEmpty()) {
                com.bumptech.glide.Glide.with(requireContext())
                    .load(fullImageUrl)
                    .placeholder(R.drawable.ic_user_profile)
                    .circleCrop()
                    .into(ivProfile)
                ivProfile.visibility = View.VISIBLE
                tvInitials?.visibility = View.GONE
            } else {
                ivProfile.visibility = View.GONE
                val initials = displayName.take(1).uppercase()
                tvInitials?.text = initials
                tvInitials?.visibility = View.VISIBLE
            }
        }

        val favoriteCount = com.simats.localfoodies.models.FavoriteRepository.getFavoriteCount().toString()
        view.findViewById<TextView>(R.id.tvOrdersCount).text = com.simats.localfoodies.models.OrderRepository.getTotalCount().toString()
        view.findViewById<TextView>(R.id.tvFavoriteCountProfile).text = favoriteCount
        view.findViewById<TextView>(R.id.tvFavoriteBadge).text = favoriteCount

        view.findViewById<TextView>(R.id.tvWalletBalanceBadge).text = "₹${com.simats.localfoodies.models.WalletRepository.getBalance()}"

        view.findViewById<TextView>(R.id.tvNotificationBadgeProfile).apply {
            val count = com.simats.localfoodies.models.NotificationRepository.getUnreadCount()
            text = count.toString()
            visibility = if (count > 0) View.VISIBLE else View.GONE
        }
    }

    private fun setupClickListeners() {
        val view = rootView ?: return
        val sharedPrefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)

        view.findViewById<View>(R.id.cvEditProfile).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), EditProfileActivity::class.java))
        }

        view.findViewById<View>(R.id.cvSavedAddresses).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), SavedAddressesActivity::class.java))
        }

        view.findViewById<View>(R.id.cvFavorites).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), FavoriteFoodsActivity::class.java))
        }

        view.findViewById<View>(R.id.cvWallet).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), WalletActivity::class.java))
        }

        view.findViewById<View>(R.id.cvSettings).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), SettingsActivity::class.java))
        }

        view.findViewById<View>(R.id.cvNotifications).setOnClickListener {
            startActivity(android.content.Intent(requireContext(), NotificationActivity::class.java))
        }

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            // Clear all repositories and session data
            com.simats.localfoodies.models.FavoriteRepository.clear()
            com.simats.localfoodies.models.CartManager.clearCart()
            com.simats.localfoodies.models.NotificationRepository.clearAll()
            com.simats.localfoodies.models.OrderRepository.clear()
            com.simats.localfoodies.models.WalletRepository.clear()

            sharedPrefs.edit().clear().apply()
            val intent = android.content.Intent(requireContext(), RoleSelectionActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
