package data.model
import android.annotation.SuppressLint
import com.example.prakpm_2457052003.R
import android.content.Context


object Source {
    @SuppressLint("DiscouragedApi")
    fun getInventory(context: Context, imageName: String): Int {
        return context.resources.getIdentifier(imageName, "drawable", context.packageName)
    }
}
