package data.model

import com.google.gson.annotations.SerializedName
data class GameGear(
    @SerializedName("nama")
    val nama: String,

    @SerializedName("img_url")
    val imgurl: String,

    @SerializedName("desc")
    val deskripsi: String? = null
)

data class Product(
    @SerializedName("nama")
    val nama: String,
    @SerializedName("brand")
    val brand: String,
    @SerializedName("kategori")
    val kategori: String,
    @SerializedName("img_url")
    val imgUrl: String,
    @SerializedName("desc")
    val desc: String,
    @SerializedName("harga")
    val harga: String
)

data class GameGearResponse(
    @SerializedName("brands")
    val brands: List<GameGear>,

    @SerializedName("gear")
    val gear: List<GameGear>,

    @SerializedName("products")
    val product: List<Product>
)
