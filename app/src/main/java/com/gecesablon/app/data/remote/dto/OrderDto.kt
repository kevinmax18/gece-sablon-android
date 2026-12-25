package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

/**
 * Serializer fleksibel untuk nilai Boolean yang dapat berupa boolean (true/false),
 * integer (1/0), atau string ("1"/"0"/"true"/"false") dari Laravel/MySQL.
 */
object FlexibleBooleanSerializer : KSerializer<Boolean> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleBoolean", PrimitiveKind.BOOLEAN)

    override fun serialize(encoder: Encoder, value: Boolean) {
        encoder.encodeBoolean(value)
    }

    override fun deserialize(decoder: Decoder): Boolean {
        val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeBoolean()
        val element = jsonDecoder.decodeJsonElement()
        val primitive = element as? JsonPrimitive ?: return false
        primitive.booleanOrNull?.let { return it }
        primitive.intOrNull?.let { return it != 0 }
        return when (primitive.content.trim().lowercase()) {
            "1", "true", "yes" -> true
            else -> false
        }
    }
}

/**
 * Serializer fleksibel untuk nilai Long yang dapat berupa angka (150000 / 150000.0)
 * atau string ("150000" / "150000.00") dari Laravel/MySQL.
 */
object FlexibleLongSerializer : KSerializer<Long> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleLong", PrimitiveKind.LONG)

    override fun serialize(encoder: Encoder, value: Long) {
        encoder.encodeLong(value)
    }

    override fun deserialize(decoder: Decoder): Long {
        val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeLong()
        val element = jsonDecoder.decodeJsonElement()
        val primitive = element as? JsonPrimitive ?: return 0L
        primitive.longOrNull?.let { return it }
        primitive.doubleOrNull?.let { return it.toLong() }
        return primitive.content.trim().toDoubleOrNull()?.toLong() ?: 0L
    }
}

/**
 * DTO item dalam pesanan dari Laravel API.
 */
@Serializable
data class OrderItemDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("order_id") val orderId: Int? = null,
    @SerialName("product_id") val productId: Int = 0,
    @SerialName("product_name") val productName: String = "",
    @SerialName("material_name") val materialName: String? = null,
    @SerialName("color_name") val colorName: String = "",
    @SerialName("size_label") val sizeLabel: String = "",
    @SerialName("ukuran_sablon") val printSizeName: String? = null,
    @SerialName("quantity") val quantity: Int = 1,
    @SerialName("unit_price") @Serializable(with = FlexibleLongSerializer::class) val unitPrice: Long = 0L
)

/**
 * DTO tahapan produksi pesanan dari Laravel API.
 */
@Serializable
data class ProductionStageDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("order_id") val orderId: Int? = null,
    @SerialName("stage") val stage: String = "",
    @SerialName("seq") val seq: Int = 0,
    @SerialName("is_done") @Serializable(with = FlexibleBooleanSerializer::class) val isDone: Boolean = false,
    @SerialName("done_at") val doneAt: String? = null,
    @SerialName("updated_by") val updatedBy: Int? = null
)

/**
 * DTO log aktivitas pesanan dari Laravel API.
 */
@Serializable
data class ActivityLogDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("order_id") val orderId: Int? = null,
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("actor_name") val actorName: String = "",
    @SerialName("action") val action: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

/**
 * DTO pesanan lengkap dari Laravel API.
 */
@Serializable
data class OrderDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("code") val code: String = "",
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("created_via") val createdVia: String? = "customer",
    @SerialName("created_by") val createdBy: Int? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("customer_phone") val customerPhone: String? = null,
    @SerialName("status") val status: String = "DITERIMA",
    @SerialName("total_price") @Serializable(with = FlexibleLongSerializer::class) val totalPrice: Long = 0L,
    @SerialName("notes") val notes: String? = null,
    @SerialName("design_path") val designPath: String? = null,
    @SerialName("shirt_arrived") @Serializable(with = FlexibleBooleanSerializer::class) val shirtArrived: Boolean = false,
    @SerialName("dtf_arrived") @Serializable(with = FlexibleBooleanSerializer::class) val dtfArrived: Boolean = false,
    @SerialName("ready_to_press") @Serializable(with = FlexibleBooleanSerializer::class) val readyToPress: Boolean = false,
    @SerialName("production_updated_at") val productionUpdatedAt: String? = null,
    @SerialName("production_updated_by") val productionUpdatedBy: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("items") val items: List<OrderItemDto> = emptyList(),
    @SerialName("stages") val stages: List<ProductionStageDto> = emptyList(),
    @SerialName("logs") val logs: List<ActivityLogDto> = emptyList()
)

/**
 * DTO request untuk pembaruan status pesanan.
 */
@Serializable
data class UpdateOrderStatusRequestDto(
    @SerialName("status") val status: String
)

/**
 * Item tahap untuk request pembaruan produksi.
 */
@Serializable
data class ProductionStageItemRequestDto(
    @SerialName("stage") val stage: String,
    @SerialName("is_done") val isDone: Boolean
)

/**
 * DTO request untuk pembaruan tahapan produksi pesanan.
 */
@Serializable
data class UpdateProductionRequestDto(
    @SerialName("stages") val stages: List<ProductionStageItemRequestDto>? = null,
    @SerialName("shirt_arrived") val shirtArrived: Boolean? = null,
    @SerialName("dtf_arrived") val dtfArrived: Boolean? = null,
    @SerialName("ready_to_press") val readyToPress: Boolean? = null
)
