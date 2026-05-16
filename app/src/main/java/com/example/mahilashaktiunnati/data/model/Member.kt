package com.example.mahilashaktiunnati.data.model

import androidx.room.*

@Entity(
    tableName = "members",
    foreignKeys = [
        ForeignKey(
            entity = Group::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("groupId"),
        Index(value = ["phone"], unique = true) // Ensure phone number is unique
    ]
)
data class Member(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phone: String,
    val village: String,
    val occupation: String,
    val shgName: String,
    val groupId: Int,
    val age: Int = 0,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    val photo: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Member

        if (id != other.id) return false
        if (name != other.name) return false
        if (phone != other.phone) return false
        if (village != other.village) return false
        if (occupation != other.occupation) return false
        if (shgName != other.shgName) return false
        if (groupId != other.groupId) return false
        if (age != other.age) return false
        if (photo != null) {
            if (other.photo == null) return false
            if (!photo.contentEquals(other.photo)) return false
        } else if (other.photo != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + name.hashCode()
        result = 31 * result + phone.hashCode()
        result = 31 * result + village.hashCode()
        result = 31 * result + occupation.hashCode()
        result = 31 * result + shgName.hashCode()
        result = 31 * result + groupId
        result = 31 * result + age
        result = 31 * result + (photo?.contentHashCode() ?: 0)
        return result
    }
}