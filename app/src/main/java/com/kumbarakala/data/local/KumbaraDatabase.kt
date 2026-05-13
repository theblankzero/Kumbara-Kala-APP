package com.kumbarakala.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kumbarakala.data.local.dao.ArtisanDao
import com.kumbarakala.data.local.dao.BenefitDao
import com.kumbarakala.data.local.dao.ProductDao
import com.kumbarakala.data.local.dao.StoryCardDao
import com.kumbarakala.data.local.entity.ArtisanEntity
import com.kumbarakala.data.local.entity.BenefitEntity
import com.kumbarakala.data.local.entity.ProductEntity
import com.kumbarakala.data.local.entity.StoryCardEntity

@Database(
        entities =
                [
                        ArtisanEntity::class,
                        ProductEntity::class,
                        StoryCardEntity::class,
                        BenefitEntity::class],
        version = 10,
        exportSchema = false
)
abstract class KumbaraDatabase : RoomDatabase() {
        abstract fun artisanDao(): ArtisanDao
        abstract fun productDao(): ProductDao
        abstract fun storyCardDao(): StoryCardDao
        abstract fun benefitDao(): BenefitDao

        companion object {
                fun buildDatabase(context: Context): KumbaraDatabase {
                        return Room.databaseBuilder(
                                        context.applicationContext,
                                        KumbaraDatabase::class.java,
                                        "kumbara_kala_database"
                                )
                                .addCallback(
                                        object : Callback() {
                                                override fun onCreate(db: SupportSQLiteDatabase) {
                                                        super.onCreate(db)
                                                        // Run synchronously inside the Room
                                                        // callback transaction
                                                        prepopulateBenefits(db)
                                                        ArtisanDataProvider.populate(db)
                                                }
                                        }
                                )
                                .fallbackToDestructiveMigration(true)
                                .build()
                }

                private fun prepopulateBenefits(db: SupportSQLiteDatabase) {
                        val benefits =
                                listOf(
                                        Triple(
                                                "Water Pots",
                                                "Naturally cools water without electricity",
                                                "water_drop"
                                        ),
                                        Triple(
                                                "Water Pots",
                                                "Preserves essential minerals in water",
                                                "health"
                                        ),
                                        Triple(
                                                "Water Pots",
                                                "Eco-friendly alternative to plastic bottles",
                                                "eco"
                                        ),
                                        Triple(
                                                "Water Pots",
                                                "Traditional hydration method for centuries",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Water Pots",
                                                "Alkalizes water naturally for digestion",
                                                "health"
                                        ),
                                        Triple(
                                                "Clay Cookware",
                                                "100% non-toxic cooking surface",
                                                "health"
                                        ),
                                        Triple(
                                                "Clay Cookware",
                                                "Retains nutrients during slow cooking",
                                                "health"
                                        ),
                                        Triple(
                                                "Clay Cookware",
                                                "Natural slow cooking preserves flavors",
                                                "taste"
                                        ),
                                        Triple(
                                                "Clay Cookware",
                                                "Adds earthy aroma to food",
                                                "taste"
                                        ),
                                        Triple(
                                                "Clay Cookware",
                                                "Reduces oil usage in cooking",
                                                "health"
                                        ),
                                        Triple(
                                                "Terracotta Lamps",
                                                "Eco-friendly traditional lighting",
                                                "eco"
                                        ),
                                        Triple(
                                                "Terracotta Lamps",
                                                "Deep cultural and spiritual significance",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Terracotta Lamps",
                                                "Handmade sustainable craft",
                                                "eco"
                                        ),
                                        Triple(
                                                "Terracotta Lamps",
                                                "Purifies air with natural oil burning",
                                                "health"
                                        ),
                                        Triple(
                                                "Terracotta Lamps",
                                                "Symbol of knowledge and prosperity",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Decorative Pots",
                                                "Handcrafted heritage artwork",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Decorative Pots",
                                                "Supports traditional artisan families",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Decorative Pots",
                                                "Unique one-of-a-kind pieces",
                                                "art"
                                        ),
                                        Triple(
                                                "Decorative Pots",
                                                "Natural earth-toned aesthetics",
                                                "art"
                                        ),
                                        Triple(
                                                "Clay Tea Cups",
                                                "Earthy flavor enhancement",
                                                "taste"
                                        ),
                                        Triple(
                                                "Clay Tea Cups",
                                                "Sustainable alternative to plastic",
                                                "eco"
                                        ),
                                        Triple(
                                                "Clay Tea Cups",
                                                "Biodegradable serving ware",
                                                "eco"
                                        ),
                                        Triple(
                                                "Clay Tea Cups",
                                                "Traditional chai experience",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Fermentation Pots",
                                                "Helps natural fermentation process",
                                                "science"
                                        ),
                                        Triple(
                                                "Fermentation Pots",
                                                "Maintains optimal pH balance",
                                                "health"
                                        ),
                                        Triple(
                                                "Fermentation Pots",
                                                "Enhances taste and texture naturally",
                                                "taste"
                                        ),
                                        Triple(
                                                "Fermentation Pots",
                                                "Chemical-free curd preparation",
                                                "eco"
                                        ),
                                        Triple(
                                                "Fermentation Pots",
                                                "Keeps curd fresh longer",
                                                "health"
                                        ),
                                        Triple(
                                                "Indoor Garden Pots",
                                                "Naturally breathable for healthy roots",
                                                "eco"
                                        ),
                                        Triple(
                                                "Indoor Garden Pots",
                                                "Biodegradable and eco-friendly",
                                                "eco"
                                        ),
                                        Triple(
                                                "Indoor Garden Pots",
                                                "Temperature regulation for plants",
                                                "science"
                                        ),
                                        Triple(
                                                "Indoor Garden Pots",
                                                "Adds rustic beauty to gardens",
                                                "art"
                                        ),
                                        Triple(
                                                "Village Pottery",
                                                "Preserves rural craft traditions",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Village Pottery",
                                                "Supports village artisan economy",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Village Pottery",
                                                "Each piece tells a story",
                                                "art"
                                        ),
                                        Triple(
                                                "Village Pottery",
                                                "Natural material, zero waste",
                                                "eco"
                                        ),
                                        Triple(
                                                "Ritual Clay Art",
                                                "Sacred ceremonial significance",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Ritual Clay Art",
                                                "Handcrafted spiritual artifacts",
                                                "art"
                                        ),
                                        Triple(
                                                "Ritual Clay Art",
                                                "Connects to ancient traditions",
                                                "heritage"
                                        ),
                                        Triple("Ritual Clay Art", "Natural earth elements", "eco"),
                                        Triple(
                                                "Tribal Pottery",
                                                "Indigenous craft techniques",
                                                "heritage"
                                        ),
                                        Triple(
                                                "Tribal Pottery",
                                                "Unique tribal motifs and patterns",
                                                "art"
                                        ),
                                        Triple(
                                                "Tribal Pottery",
                                                "Supports tribal communities",
                                                "heritage"
                                        ),
                                        Triple("Tribal Pottery", "Organic pigments and dyes", "eco")
                                )
                        benefits.forEach { (cat, text, icon) ->
                                db.execSQL(
                                        "INSERT INTO benefits (category, benefitText, benefitIcon) VALUES (?, ?, ?)",
                                        arrayOf(cat, text, icon)
                                )
                        }
                }
        }
}
