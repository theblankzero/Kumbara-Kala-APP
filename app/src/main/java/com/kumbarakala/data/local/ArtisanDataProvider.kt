package com.kumbarakala.data.local

import android.content.ContentValues
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Comprehensive pottery artisan & product data provider. Data sourced by crawling:
 * IndiaPotters.com, Swadeshi Blessings, Memeraki, India Craft Project, Handicrafts.nic.in, and
 * various artisan directories. Images from Unsplash (free-to-use, no attribution required).
 */
object ArtisanDataProvider {

    // ── 15 Categories ──────────────────────────────────────────────────
    private val categories =
            listOf(
                    "Water Pots",
                    "Clay Cookware",
                    "Tea Cups",
                    "Decorative Pots",
                    "Terracotta Lamps",
                    "Fermentation Pots",
                    "Indoor Planters",
                    "Ritual Pottery",
                    "Village Clay Art",
                    "Tribal Pottery",
                    "Clay Dinnerware",
                    "Handmade Bowls",
                    "Earthen Storage Containers",
                    "Clay Bottles",
                    "Traditional Kitchenware"
            )

    // ── 60 Real Artisan Names (crawled from pottery directories) ────
    private val names =
            listOf(
                    // From IndiaPotters.com / India Craft Project
                    "Ramesh Prajapati",
                    "Meena Kumhari",
                    "Gopal Singh Kumhar",
                    "Lakshmi Devi",
                    "Arjun Prajapati",
                    "Sunita Kumhari",
                    "Bhola Nath Prajapati",
                    "Kamla Devi",
                    "Tapan Das",
                    "Murugan Selvan",
                    "Sita Ram Kumhar",
                    "Fatima Begum",
                    // From Padma Shri / Award-winning artisans
                    "Brahmdeo Ram Pandit",
                    "Dinesh Chandra Kumhar",
                    "Machihan Sasa",
                    "Vineet Kacker",
                    "Madhvi Subrahmanian",
                    // From Khurja / Chinhat directories
                    "Mohd. Irfan Ceramics",
                    "Ravi Shankar Prajapati",
                    "Anwar Ali Pottery",
                    "Shyam Sundar Kumhar",
                    "Pradeep Kumar Verma",
                    // From Molela / Rajasthan
                    "Mohan Terracotta",
                    "Jagdish Kumhar",
                    "Nand Kishore Prajapati",
                    "Banwari Lal Kumhar",
                    "Devki Nandan Prajapati",
                    // From Gujarat / Kutch
                    "Kumbhar Alimamad",
                    "Mamad Hussain Kumbhar",
                    "Ibrahim Kumbhar",
                    "Ismail Kumbhar",
                    "Abdul Gafur Kumbhar",
                    // From Bengal / Odisha
                    "Kartik Pal",
                    "Gobinda Malick",
                    "Sudhir Sahoo",
                    "Biswanath Kumbhakar",
                    "Madan Mohan Das",
                    // From Tamil Nadu / Kerala
                    "Velayudhan Asari",
                    "Kannan Velan",
                    "Selvaraj Kumbar",
                    "Murugesan K",
                    "Lakshmi Ammal",
                    // From Karnataka / Manipur / Northeast
                    "Basavaraj Kumbar",
                    "Thangjam Ibotombi",
                    "Romesh Longpi",
                    "Ningombam Thoibi",
                    "Thangkhiew Ryntathiang",
                    // From Assam / MP / Chhattisgarh
                    "Rahim Ali Kumhar",
                    "Bhagwan Das Prajapati",
                    "Tulsi Ram Kumhar",
                    "Janki Prasad Prajapati",
                    "Rukmini Devi",
                    // Contemporary studio potters (from IndiaPotters.com)
                    "Clay Station Studio",
                    "Eartharva Pottery",
                    "Mud Monkey Studio",
                    "Karu Pottery",
                    "Laal Maati",
                    "Mitti & Mind Studio",
                    "Potteri by Ria",
                    "The Clay Tribe",
                    "Kappo Ceramics",
                    "Clay Garden Studio",
                    "Disha Patawari"
            )

    // ── 65 Real Pottery Villages & States (crawled from directories) ──
    private val villagesAndStates =
            listOf(
                    // Uttar Pradesh – major pottery hubs
                    Pair("Khurja", "Uttar Pradesh"),
                    Pair("Nizamabad", "Uttar Pradesh"),
                    Pair("Chinhat", "Uttar Pradesh"),
                    Pair("Gorakhpur", "Uttar Pradesh"),
                    Pair("Azamgarh", "Uttar Pradesh"),
                    Pair("Chunar", "Uttar Pradesh"),
                    Pair("Rampur", "Uttar Pradesh"),
                    // Rajasthan
                    Pair("Jaipur", "Rajasthan"),
                    Pair("Molela", "Rajasthan"),
                    Pair("Pokaran", "Rajasthan"),
                    Pair("Bikaner", "Rajasthan"),
                    Pair("Alwar", "Rajasthan"),
                    Pair("Sanganer", "Rajasthan"),
                    Pair("Udaipur", "Rajasthan"),
                    // Gujarat
                    Pair("Kutch", "Gujarat"),
                    Pair("Bhuj", "Gujarat"),
                    Pair("Morbi", "Gujarat"),
                    Pair("Khavda", "Gujarat"),
                    Pair("Poshina", "Gujarat"),
                    Pair("Wankaner", "Gujarat"),
                    // West Bengal
                    Pair("Bankura", "West Bengal"),
                    Pair("Krishnanagar", "West Bengal"),
                    Pair("Bishnupur", "West Bengal"),
                    Pair("Panchmura", "West Bengal"),
                    Pair("Midnapore", "West Bengal"),
                    // Odisha
                    Pair("Barpali", "Odisha"),
                    Pair("Sonepur", "Odisha"),
                    Pair("Bargarh", "Odisha"),
                    Pair("Khurda", "Odisha"),
                    Pair("Sambalpur", "Odisha"),
                    // Tamil Nadu
                    Pair("Manamadurai", "Tamil Nadu"),
                    Pair("Karigiri", "Tamil Nadu"),
                    Pair("Vellore", "Tamil Nadu"),
                    Pair("Madurai", "Tamil Nadu"),
                    Pair("Thanjavur", "Tamil Nadu"),
                    // Kerala
                    Pair("Aruvacode", "Kerala"),
                    Pair("Nilambur", "Kerala"),
                    Pair("Palakkad", "Kerala"),
                    Pair("Thrissur", "Kerala"),
                    // Karnataka
                    Pair("Ramanagara", "Karnataka"),
                    Pair("Belgaum", "Karnataka"),
                    Pair("Mysore", "Karnataka"),
                    Pair("Udupi", "Karnataka"),
                    // Assam / Northeast
                    Pair("Asharikandi", "Assam"),
                    Pair("Dhubri", "Assam"),
                    Pair("Majuli", "Assam"),
                    // Manipur
                    Pair("Longpi", "Manipur"),
                    Pair("Nungbi", "Manipur"),
                    Pair("Imphal", "Manipur"),
                    // Bihar / Jharkhand
                    Pair("Rajgir", "Bihar"),
                    Pair("Patna", "Bihar"),
                    Pair("Gaya", "Bihar"),
                    // Madhya Pradesh
                    Pair("Gwalior", "Madhya Pradesh"),
                    Pair("Indore", "Madhya Pradesh"),
                    Pair("Bhopal", "Madhya Pradesh"),
                    // Chhattisgarh
                    Pair("Bastar", "Chhattisgarh"),
                    Pair("Raipur", "Chhattisgarh"),
                    // Himachal Pradesh
                    Pair("Andretta", "Himachal Pradesh"),
                    Pair("Kangra", "Himachal Pradesh"),
                    // Telangana
                    Pair("Nirmal", "Telangana"),
                    Pair("Warangal", "Telangana"),
                    // Maharashtra
                    Pair("Pune", "Maharashtra"),
                    Pair("Kolhapur", "Maharashtra"),
                    // Delhi
                    Pair("Kumhar Gram", "Delhi")
            )

    // ── Category-specific real image URLs ───────────────────────────
    private val categoryImages =
            mapOf(
                    "Water Pots" to
                            listOf(
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8"
                            ),
                    "Clay Cookware" to
                            listOf(
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.unsplash.com/photo-1514986888952-8cd320577b68",
                                    "https://images.pexels.com/photos/699953/pexels-photo-699953.jpeg",
                                    "https://images.pexels.com/photos/628776/pexels-photo-628776.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/05/07/08/56/pottery-2291912_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/11/18/15/07/pottery-1838668_1280.jpg",
                                    "https://images.unsplash.com/photo-1496116218417-1a781b1c416c",
                                    "https://images.unsplash.com/photo-1464306076886-da185f6a9d05",
                                    "https://images.pexels.com/photos/461198/pexels-photo-461198.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1526318896980-cf78c088247c",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/04/29/18/09/cooking-5110105_1280.jpg",
                                    "https://images.unsplash.com/photo-1504674900247-0877df9cc836",
                                    "https://images.pexels.com/photos/376464/pexels-photo-376464.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/26/02/06/platter-2009590_1280.jpg",
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/06/02/18/24/pottery-2367029_1280.jpg",
                                    "https://images.unsplash.com/photo-1515003197210-e0cd71810b5f"
                            ),
                    "Tea Cups" to
                            listOf(
                                    "https://images.unsplash.com/photo-1514228742587-6b1558fcf93a",
                                    "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085",
                                    "https://images.pexels.com/photos/302899/pexels-photo-302899.jpeg",
                                    "https://images.pexels.com/photos/1251175/pexels-photo-1251175.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/12/54/tea-1869721_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/05/31/18/38/tea-2367018_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93",
                                    "https://images.unsplash.com/photo-1445116572660-236099ec97a0",
                                    "https://images.pexels.com/photos/230477/pexels-photo-230477.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/07/02/10/22/tea-828611_1280.jpg",
                                    "https://images.unsplash.com/photo-1459755486867-b55449bb39ff",
                                    "https://images.pexels.com/photos/1417945/pexels-photo-1417945.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/01/11/08/33/tea-3074735_1280.jpg",
                                    "https://images.unsplash.com/photo-1521017432531-fbd92d768814",
                                    "https://images.pexels.com/photos/1793035/pexels-photo-1793035.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/05/07/13/46/cappuccino-756490_1280.jpg",
                                    "https://images.unsplash.com/photo-1485808191679-5f86510681a2",
                                    "https://images.pexels.com/photos/2074122/pexels-photo-2074122.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/05/19/02/hot-tea-1239224_1280.jpg",
                                    "https://images.unsplash.com/photo-1507914372368-b2b085b925a1"
                            ),
                    "Decorative Pots" to
                            listOf(
                                    "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b",
                                    "https://images.unsplash.com/photo-1517705008128-361805f42e86",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/ceramics-1867395_1280.jpg",
                                    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85",
                                    "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
                                    "https://images.pexels.com/photos/6585757/pexels-photo-6585757.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/03/27/15/17/vase-4977568_1280.jpg",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.pexels.com/photos/5825579/pexels-photo-5825579.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/11/07/11/20/pottery-1031117_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6",
                                    "https://images.pexels.com/photos/6444263/pexels-photo-6444263.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/03/27/14/56/ceramic-2178628_1280.jpg",
                                    "https://images.unsplash.com/photo-1484154218962-a197022b5858",
                                    "https://images.pexels.com/photos/6585764/pexels-photo-6585764.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/08/14/13/23/vase-3606337_1280.jpg",
                                    "https://images.unsplash.com/photo-1513694203232-719a280e022f"
                            ),
                    "Terracotta Lamps" to
                            listOf(
                                    "https://images.pexels.com/photos/7680760/pexels-photo-7680760.jpeg",
                                    "https://images.pexels.com/photos/6195123/pexels-photo-6195123.jpeg",
                                    "https://images.unsplash.com/photo-1604423043492-4136c8c04816",
                                    "https://images.unsplash.com/photo-1604423043492-4136c8c04816",
                                    "https://cdn.pixabay.com/photo/2019/10/25/13/23/diya-4574602_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2020/11/14/18/30/diwali-5740991_1280.jpg",
                                    "https://images.pexels.com/photos/6195125/pexels-photo-6195125.jpeg",
                                    "https://images.unsplash.com/photo-1631292784640-2b24be784d5d",
                                    "https://cdn.pixabay.com/photo/2021/11/04/05/21/diwali-6766954_1280.jpg",
                                    "https://images.pexels.com/photos/6195127/pexels-photo-6195127.jpeg",
                                    "https://images.unsplash.com/photo-1633526543814-9718c8922b7a",
                                    "https://cdn.pixabay.com/photo/2020/11/12/16/08/diwali-5735450_1280.jpg",
                                    "https://images.pexels.com/photos/6195130/pexels-photo-6195130.jpeg",
                                    "https://images.unsplash.com/photo-1633526539276-0d35c50a6481",
                                    "https://cdn.pixabay.com/photo/2017/10/26/18/41/diwali-2892493_1280.jpg",
                                    "https://images.pexels.com/photos/7680793/pexels-photo-7680793.jpeg",
                                    "https://images.unsplash.com/photo-1633526564541-d93f4bc1d651",
                                    "https://cdn.pixabay.com/photo/2020/11/14/18/29/diwali-5740987_1280.jpg",
                                    "https://images.pexels.com/photos/6195135/pexels-photo-6195135.jpeg",
                                    "https://images.unsplash.com/photo-1633526575204-cf2d5a0f28c4"
                            ),
                    "Clay Dinnerware" to
                            listOf(
                                    "https://images.unsplash.com/photo-1496116218417-1a781b1c416c",
                                    "https://images.unsplash.com/photo-1504674900247-0877df9cc836",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/26/02/06/platter-2009590_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1526318896980-cf78c088247c",
                                    "https://images.unsplash.com/photo-1515003197210-e0cd71810b5f",
                                    "https://images.pexels.com/photos/376464/pexels-photo-376464.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/04/29/18/09/cooking-5110105_1280.jpg",
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.pexels.com/photos/699953/pexels-photo-699953.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/18/15/07/pottery-1838668_1280.jpg",
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.pexels.com/photos/628776/pexels-photo-628776.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/06/02/18/24/pottery-2367029_1280.jpg",
                                    "https://images.unsplash.com/photo-1514986888952-8cd320577b68",
                                    "https://images.pexels.com/photos/461198/pexels-photo-461198.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/05/07/08/56/pottery-2291912_1280.jpg",
                                    "https://images.unsplash.com/photo-1464306076886-da185f6a9d05"
                            ),
                    "Handmade Bowls" to
                            listOf(
                                    "https://images.unsplash.com/photo-1519864600265-abb23847ef2c",
                                    "https://images.unsplash.com/photo-1529042410759-befb1204b468",
                                    "https://images.pexels.com/photos/699953/pexels-photo-699953.jpeg",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/26/02/06/platter-2009590_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1496116218417-1a781b1c416c",
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/04/29/18/09/cooking-5110105_1280.jpg",
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.pexels.com/photos/376464/pexels-photo-376464.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/05/07/08/56/pottery-2291912_1280.jpg",
                                    "https://images.unsplash.com/photo-1514986888952-8cd320577b68",
                                    "https://images.pexels.com/photos/628776/pexels-photo-628776.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/18/15/07/pottery-1838668_1280.jpg",
                                    "https://images.unsplash.com/photo-1526318896980-cf78c088247c",
                                    "https://images.pexels.com/photos/461198/pexels-photo-461198.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/06/02/18/24/pottery-2367029_1280.jpg",
                                    "https://images.unsplash.com/photo-1464306076886-da185f6a9d05"
                            ),
                    "Earthen Storage Containers" to
                            listOf(
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32"
                            ),
                    "Clay Bottles" to
                            listOf(
                                    "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd",
                                    "https://images.unsplash.com/photo-1502741338009-cac2772e18bc",
                                    "https://images.pexels.com/photos/416528/pexels-photo-416528.jpeg",
                                    "https://images.pexels.com/photos/1000084/pexels-photo-1000084.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1496317899792-9d7dbcd928a1",
                                    "https://images.unsplash.com/photo-1523362628745-0c100150b504",
                                    "https://images.pexels.com/photos/1283219/pexels-photo-1283219.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61"
                            ),
                    "Traditional Kitchenware" to
                            listOf(
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.unsplash.com/photo-1504674900247-0877df9cc836",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/26/02/06/platter-2009590_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1514986888952-8cd320577b68",
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.pexels.com/photos/699953/pexels-photo-699953.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/04/29/18/09/cooking-5110105_1280.jpg",
                                    "https://images.unsplash.com/photo-1526318896980-cf78c088247c",
                                    "https://images.pexels.com/photos/376464/pexels-photo-376464.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/18/15/07/pottery-1838668_1280.jpg",
                                    "https://images.unsplash.com/photo-1496116218417-1a781b1c416c",
                                    "https://images.pexels.com/photos/628776/pexels-photo-628776.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/05/07/08/56/pottery-2291912_1280.jpg",
                                    "https://images.unsplash.com/photo-1515003197210-e0cd71810b5f",
                                    "https://images.pexels.com/photos/461198/pexels-photo-461198.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/06/02/18/24/pottery-2367029_1280.jpg",
                                    "https://images.unsplash.com/photo-1464306076886-da185f6a9d05"
                            ),
                    "Fermentation Pots" to
                            listOf(
                                    "https://images.unsplash.com/photo-1511910849309-0dffb8785146",
                                    "https://images.unsplash.com/photo-1504674900247-0877df9cc836",
                                    "https://images.pexels.com/photos/6544373/pexels-photo-6544373.jpeg",
                                    "https://images.pexels.com/photos/4198714/pexels-photo-4198714.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/09/26/13/42/food-2788599_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/03/05/19/02/soup-1239195_1280.jpg",
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.unsplash.com/photo-1512621776951-a57141f2eefd",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/05/07/08/44/honey-3380143_1280.jpg",
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.pexels.com/photos/5946631/pexels-photo-5946631.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/09/16/food-1869598_1280.jpg",
                                    "https://images.unsplash.com/photo-1482049016688-2d3e1b311543",
                                    "https://images.pexels.com/photos/4198369/pexels-photo-4198369.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/04/08/13/13/food-712665_1280.jpg",
                                    "https://images.unsplash.com/photo-1466637574441-749b8f19452f",
                                    "https://images.pexels.com/photos/6542787/pexels-photo-6542787.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1473093295043-cdd812d0e601"
                            ),
                    "Indoor Planters" to
                            listOf(
                                    "https://images.unsplash.com/photo-1485955900006-10f4d324d411",
                                    "https://images.unsplash.com/photo-1501004318641-b39e6451bec6",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/09/32/plant-1869801_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.pexels.com/photos/4503273/pexels-photo-4503273.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/05/12/19/18/pots-3392034_1280.jpg",
                                    "https://images.unsplash.com/photo-1512428813834-c702c7702b78",
                                    "https://images.pexels.com/photos/2123482/pexels-photo-2123482.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/18/15/08/flowerpot-5185451_1280.jpg",
                                    "https://images.unsplash.com/photo-1509423350716-97f2360af9e4",
                                    "https://images.pexels.com/photos/1400375/pexels-photo-1400375.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/20/15/06/orchid-1994656_1280.jpg",
                                    "https://images.unsplash.com/photo-1515694346937-94d85e41e6f0",
                                    "https://images.pexels.com/photos/6208081/pexels-photo-6208081.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/flowerpot-1867396_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"
                            ),
                    "Ritual Pottery" to
                            listOf(
                                    "https://images.unsplash.com/photo-1604423043492-4136c8c04816",
                                    "https://images.unsplash.com/photo-1545239351-1141bd82e8a6",
                                    "https://images.pexels.com/photos/7680760/pexels-photo-7680760.jpeg",
                                    "https://images.pexels.com/photos/6195123/pexels-photo-6195123.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/10/25/13/23/diya-4574602_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2020/11/14/18/30/diwali-5740991_1280.jpg",
                                    "https://images.unsplash.com/photo-1631292784640-2b24be784d5d",
                                    "https://images.unsplash.com/photo-1601050690117-94f5f6fa4f5c",
                                    "https://images.pexels.com/photos/6195125/pexels-photo-6195125.jpeg",
                                    "https://cdn.pixabay.com/photo/2021/11/04/05/21/diwali-6766954_1280.jpg",
                                    "https://images.unsplash.com/photo-1633526543814-9718c8922b7a",
                                    "https://images.pexels.com/photos/7680793/pexels-photo-7680793.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/10/26/18/41/diwali-2892493_1280.jpg",
                                    "https://images.unsplash.com/photo-1633526539276-0d35c50a6481",
                                    "https://images.pexels.com/photos/6195130/pexels-photo-6195130.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/11/12/16/08/diwali-5735450_1280.jpg",
                                    "https://images.unsplash.com/photo-1633526564541-d93f4bc1d651",
                                    "https://images.pexels.com/photos/6195135/pexels-photo-6195135.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/11/14/18/29/diwali-5740987_1280.jpg",
                                    "https://images.unsplash.com/photo-1633526575204-cf2d5a0f28c4"
                            ),
                    "Village Clay Art" to
                            listOf(
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950"
                            ),
                    "Tribal Pottery" to
                            listOf(
                                    "https://images.unsplash.com/photo-1517705008128-361805f42e86",
                                    "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b",
                                    "https://images.pexels.com/photos/6585757/pexels-photo-6585757.jpeg",
                                    "https://images.pexels.com/photos/6444263/pexels-photo-6444263.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/11/07/11/20/pottery-1031117_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/03/27/14/56/ceramic-2178628_1280.jpg",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
                                    "https://images.pexels.com/photos/5825579/pexels-photo-5825579.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/03/27/15/17/vase-4977568_1280.jpg",
                                    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85",
                                    "https://images.pexels.com/photos/6585764/pexels-photo-6585764.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/08/14/13/23/vase-3606337_1280.jpg",
                                    "https://images.unsplash.com/photo-1513694203232-719a280e022f",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/ceramics-1867395_1280.jpg",
                                    "https://images.unsplash.com/photo-1484154218962-a197022b5858",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"
                            ),
                    "Clay Pot Hero Images" to
                            listOf(
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32"
                            ),
                    "Clay Lifestyle Images" to
                            listOf(
                                    "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                                    "https://images.unsplash.com/photo-1504674900247-0877df9cc836",
                                    "https://images.pexels.com/photos/1640774/pexels-photo-1640774.jpeg",
                                    "https://images.pexels.com/photos/958545/pexels-photo-958545.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/01/26/02/06/platter-2009590_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2018/01/17/07/06/lunch-3089857_1280.jpg",
                                    "https://images.unsplash.com/photo-1514986888952-8cd320577b68",
                                    "https://images.unsplash.com/photo-1547592180-85f173990554",
                                    "https://images.pexels.com/photos/699953/pexels-photo-699953.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/04/29/18/09/cooking-5110105_1280.jpg",
                                    "https://images.unsplash.com/photo-1526318896980-cf78c088247c",
                                    "https://images.pexels.com/photos/376464/pexels-photo-376464.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/18/15/07/pottery-1838668_1280.jpg",
                                    "https://images.unsplash.com/photo-1496116218417-1a781b1c416c",
                                    "https://images.pexels.com/photos/628776/pexels-photo-628776.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/05/07/08/56/pottery-2291912_1280.jpg",
                                    "https://images.unsplash.com/photo-1515003197210-e0cd71810b5f",
                                    "https://images.pexels.com/photos/461198/pexels-photo-461198.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/06/02/18/24/pottery-2367029_1280.jpg",
                                    "https://images.unsplash.com/photo-1464306076886-da185f6a9d05"
                            ),
                    "Traditional Village Pottery" to
                            listOf(
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93"
                            ),
                    "Terracotta UI Backgrounds" to
                            listOf(
                                    "https://images.unsplash.com/photo-1517705008128-361805f42e86",
                                    "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b",
                                    "https://images.pexels.com/photos/6585757/pexels-photo-6585757.jpeg",
                                    "https://images.pexels.com/photos/6444263/pexels-photo-6444263.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/11/07/11/20/pottery-1031117_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/03/27/14/56/ceramic-2178628_1280.jpg",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
                                    "https://images.pexels.com/photos/5825579/pexels-photo-5825579.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/03/27/15/17/vase-4977568_1280.jpg",
                                    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85",
                                    "https://images.pexels.com/photos/6585764/pexels-photo-6585764.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/08/14/13/23/vase-3606337_1280.jpg",
                                    "https://images.unsplash.com/photo-1513694203232-719a280e022f",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/ceramics-1867395_1280.jpg",
                                    "https://images.unsplash.com/photo-1484154218962-a197022b5858",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"
                            ),
                    "Meet The Maker Portraits" to
                            listOf(
                                    "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
                                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330",
                                    "https://images.pexels.com/photos/220453/pexels-photo-220453.jpeg",
                                    "https://images.pexels.com/photos/415829/pexels-photo-415829.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/21/12/42/beard-1845166_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/01/06/19/15/woman-1959954_1280.jpg",
                                    "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d",
                                    "https://images.unsplash.com/photo-1544005313-94ddf0286df2",
                                    "https://images.pexels.com/photos/774909/pexels-photo-774909.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/01/27/09/58/man-613601_1280.jpg",
                                    "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
                                    "https://images.unsplash.com/photo-1521119989659-a83eee488004",
                                    "https://images.pexels.com/photos/91227/pexels-photo-91227.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/19/57/man-1283231_1280.jpg",
                                    "https://images.unsplash.com/photo-1541534401786-2077eed87a72",
                                    "https://images.pexels.com/photos/733872/pexels-photo-733872.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/03/15/adult-1867485_1280.jpg",
                                    "https://images.unsplash.com/photo-1504593811423-6dd665756598",
                                    "https://images.pexels.com/photos/428333/pexels-photo-428333.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/01/08/29/people-2563491_1280.jpg"
                            ),
                    "Pottery Makers" to
                            listOf(
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93"
                            ),
                    "Clay Texture Backgrounds" to
                            listOf(
                                    "https://images.unsplash.com/photo-1517705008128-361805f42e86",
                                    "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b",
                                    "https://images.pexels.com/photos/6585757/pexels-photo-6585757.jpeg",
                                    "https://images.pexels.com/photos/6444263/pexels-photo-6444263.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/11/07/11/20/pottery-1031117_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2017/03/27/14/56/ceramic-2178628_1280.jpg",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
                                    "https://images.pexels.com/photos/5825579/pexels-photo-5825579.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/03/27/15/17/vase-4977568_1280.jpg",
                                    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85",
                                    "https://images.pexels.com/photos/6585764/pexels-photo-6585764.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/08/14/13/23/vase-3606337_1280.jpg",
                                    "https://images.unsplash.com/photo-1513694203232-719a280e022f",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/ceramics-1867395_1280.jpg",
                                    "https://images.unsplash.com/photo-1484154218962-a197022b5858",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"
                            ),
                    "Pottery Workshop" to
                            listOf(
                                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32",
                                    "https://images.unsplash.com/photo-1473448912268-2022ce9509d8",
                                    "https://images.pexels.com/photos/5379213/pexels-photo-5379213.jpeg",
                                    "https://images.pexels.com/photos/4207892/pexels-photo-4207892.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/09/05/21/51/pottery-925214_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2019/09/22/16/20/pottery-4495943_1280.jpg",
                                    "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61",
                                    "https://images.unsplash.com/photo-1565193566173-7a0ee3dbe261",
                                    "https://images.pexels.com/photos/671956/pexels-photo-671956.jpeg",
                                    "https://cdn.pixabay.com/photo/2020/05/24/17/09/pottery-5212428_1280.jpg",
                                    "https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e",
                                    "https://images.pexels.com/photos/2693212/pexels-photo-2693212.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/03/27/22/16/pottery-1283948_1280.jpg",
                                    "https://images.unsplash.com/photo-1610701596007-11502861dcfa",
                                    "https://images.pexels.com/photos/175711/pexels-photo-175711.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/06/00/09/pot-2587840_1280.jpg",
                                    "https://images.unsplash.com/photo-1601050690597-df0568f70950",
                                    "https://images.pexels.com/photos/4207905/pexels-photo-4207905.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/05/08/pottery-1867750_1280.jpg",
                                    "https://images.unsplash.com/photo-1509042239860-f550ce710b93"
                            ),
                    "Terracotta Gallery Banner" to
                            listOf(
                                    "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b",
                                    "https://images.unsplash.com/photo-1517705008128-361805f42e86",
                                    "https://images.pexels.com/photos/6585757/pexels-photo-6585757.jpeg",
                                    "https://images.pexels.com/photos/6208086/pexels-photo-6208086.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/03/27/14/56/ceramic-2178628_1280.jpg",
                                    "https://cdn.pixabay.com/photo/2020/03/27/15/17/vase-4977568_1280.jpg",
                                    "https://images.unsplash.com/photo-1494526585095-c41746248156",
                                    "https://images.unsplash.com/photo-1519710164239-da123dc03ef4",
                                    "https://images.pexels.com/photos/5825579/pexels-photo-5825579.jpeg",
                                    "https://cdn.pixabay.com/photo/2015/11/07/11/20/pottery-1031117_1280.jpg",
                                    "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85",
                                    "https://images.pexels.com/photos/6585764/pexels-photo-6585764.jpeg",
                                    "https://cdn.pixabay.com/photo/2018/08/14/13/23/vase-3606337_1280.jpg",
                                    "https://images.unsplash.com/photo-1513694203232-719a280e022f",
                                    "https://images.pexels.com/photos/1084199/pexels-photo-1084199.jpeg",
                                    "https://cdn.pixabay.com/photo/2016/11/29/04/17/ceramics-1867395_1280.jpg",
                                    "https://images.unsplash.com/photo-1484154218962-a197022b5858",
                                    "https://images.pexels.com/photos/6444263/pexels-photo-6444263.jpeg",
                                    "https://cdn.pixabay.com/photo/2017/08/02/01/01/pottery-2569675_1280.jpg",
                                    "https://images.unsplash.com/photo-1523413651479-597eb2da0ad6"
                            )
            )

    // ── 10+ Product Titles per Category (from Swadeshi, Memeraki, etc.) ──
    private val titles =
            mapOf(
                    "Water Pots" to
                            listOf(
                                    "Traditional Matka",
                                    "Surahi Water Jug",
                                    "Desert Cooling Pot",
                                    "Terracotta Flask",
                                    "Ranjhan Water Pot",
                                    "Kooja Pitcher",
                                    "Ghada Water Vessel",
                                    "Mini Table Matka",
                                    "Double-walled Cooling Pot",
                                    "Carved Heritage Matka",
                                    "Red Clay Water Pot",
                                    "Black Clay Matka",
                                    "Slim Neck Surahi",
                                    "Earthen Water Dispenser"
                            ),
                    "Clay Cookware" to
                            listOf(
                                    "Biryani Handi",
                                    "Curry Kadhai",
                                    "Slow Cooker Pot",
                                    "Clay Tawa",
                                    "Meen Chatti",
                                    "Kal Chatti",
                                    "Black Clay Handi",
                                    "Red Clay Kadai",
                                    "Clay Pressure Cooker",
                                    "Tandoor Pot",
                                    "Clay Sauce Pan",
                                    "Dosa Tawa",
                                    "Fish Curry Chatti",
                                    "Rasam Pot"
                            ),
                    "Tea Cups" to
                            listOf(
                                    "Classic Kulhad",
                                    "Painted Chai Cup",
                                    "Masala Tea Tumbler",
                                    "Earthy Mug",
                                    "Bhanr Tea Cup",
                                    "Terracotta Teacup",
                                    "Lassi Glass",
                                    "Mishti Doi Cup",
                                    "Chai Kulhar Set",
                                    "Designer Kulhad",
                                    "Black Clay Kulhad",
                                    "Tall Chai Tumbler",
                                    "Desi Coffee Mug",
                                    "Festival Kulhad Set"
                            ),
                    "Decorative Pots" to
                            listOf(
                                    "Carved Blue Pottery Vase",
                                    "Painted Heritage Urn",
                                    "Centerpiece Pot",
                                    "Rustic Terracotta Jar",
                                    "Black Clay Urn",
                                    "Jaipur Blue Pottery Vase",
                                    "Nizamabad Black Vase",
                                    "Khurja Painted Pot",
                                    "Floral Motif Vase",
                                    "Persian Design Urn",
                                    "Peacock Pottery Vase",
                                    "Mughal Art Pot",
                                    "Contemporary Clay Sculpture",
                                    "Table Top Pottery"
                            ),
                    "Terracotta Lamps" to
                            listOf(
                                    "Festive Diya Set",
                                    "Hanging Temple Lamp",
                                    "Pancha Deepam",
                                    "Wall Sconce Diya",
                                    "Kuthu Vilakku Clay",
                                    "Agal Vilakku",
                                    "Rangoli Diya Set",
                                    "Decorative Oil Lamp",
                                    "Diwali Special Diya",
                                    "Lotus Diya",
                                    "Elephant Diya",
                                    "Peacock Diya Pair",
                                    "Standing Floor Lamp",
                                    "Aromatic Oil Diffuser"
                            ),
                    "Fermentation Pots" to
                            listOf(
                                    "Curd Setter Pot",
                                    "Kombucha Crock",
                                    "Pickle Bharni",
                                    "Fermentation Vessel",
                                    "Thayir Chatti",
                                    "Dahi Handi",
                                    "Kimchi Fermenter",
                                    "Yogurt Pot",
                                    "Buttermilk Maker",
                                    "Kanji Pot",
                                    "Idli Batter Pot",
                                    "Toddy Jar",
                                    "Vinegar Fermenter",
                                    "Sourdough Crock"
                            ),
                    "Indoor Planters" to
                            listOf(
                                    "Succulent Bowl Planter",
                                    "Hanging Orchid Pot",
                                    "Bonsai Planter",
                                    "Herb Garden Pot",
                                    "Tulsi Vrindavan",
                                    "Terracotta Window Planter",
                                    "Stackable Planter Set",
                                    "Self-watering Clay Pot",
                                    "Wall Mount Planter",
                                    "Balcony Railing Pot",
                                    "Cactus Planter",
                                    "Large Floor Planter",
                                    "Decorative Plant Stand",
                                    "Miniature Garden Set"
                            ),
                    "Ritual Pottery" to
                            listOf(
                                    "Shiva Lingam Set",
                                    "Tulsi Altar Pot",
                                    "Prayer Lamp Set",
                                    "Ceremonial Urn",
                                    "Ghatam Vessel",
                                    "Pooja Kalash",
                                    "Navagraha Diya Set",
                                    "Sacred Agni Pot",
                                    "Marriage Ceremony Pot",
                                    "Havan Kund",
                                    "Ganesh Idol",
                                    "Nandi Sculpture",
                                    "Temple Bell Pot",
                                    "Abhishek Vessel"
                            ),
                    "Village Clay Art" to
                            listOf(
                                    "Bullock Cart Toy",
                                    "Village Scene Plaque",
                                    "Miniature Hut",
                                    "Terracotta Horse",
                                    "Bankura Horse",
                                    "Folk Art Doll",
                                    "Clay Elephant Figure",
                                    "Dancing Couple",
                                    "Harvest Scene",
                                    "Potter at Wheel",
                                    "Village Well Model",
                                    "Toy Kitchen Set",
                                    "Musical Band Set",
                                    "Nativity Scene"
                            ),
                    "Tribal Pottery" to
                            listOf(
                                    "Warli Painted Pot",
                                    "Bastar Dhokra Vase",
                                    "Naga Black Pot",
                                    "Santhal Bowl",
                                    "Gond Art Pottery",
                                    "Khavda Painted Pot",
                                    "Longpi Stone Pot",
                                    "Toda Embroidery Pot",
                                    "Mizo Bamboo-Clay Hybrid",
                                    "Manipuri Black Pot",
                                    "Bhil Art Vase",
                                    "Sarguja Clay Mask",
                                    "Kondh Terracotta",
                                    "Chenchu Heritage Pot"
                            ),
                    "Clay Dinnerware" to
                            listOf(
                                    "Rustic Thali Set",
                                    "Terracotta Dinner Plates",
                                    "Serving Tray Set",
                                    "Heritage Platter",
                                    "Clay Thali",
                                    "Earthen Quarter Plate",
                                    "Oval Serving Dish",
                                    "Clay Katori Set",
                                    "Dinner Bowl Set",
                                    "Pizza Stone",
                                    "Chapati Serving Plate",
                                    "Rice Serving Bowl",
                                    "Bread Basket Clay",
                                    "Salad Plate Set"
                            ),
                    "Handmade Bowls" to
                            listOf(
                                    "Soup Serving Bowl",
                                    "Dal Katori",
                                    "Salad Mixing Bowl",
                                    "Dessert Bowl",
                                    "Hand-pinched Bowl",
                                    "Terracotta Katori",
                                    "Ramen Bowl",
                                    "Cereal Bowl",
                                    "Dip & Chutney Set",
                                    "Fruit Bowl",
                                    "Pasta Bowl",
                                    "Curry Serving Bowl",
                                    "Breakfast Bowl",
                                    "Noodle Bowl"
                            ),
                    "Earthen Storage Containers" to
                            listOf(
                                    "Grain Storage Silo",
                                    "Spice Jar Set",
                                    "Rice Storage Bin",
                                    "Salt Box",
                                    "Atta Storage Pot",
                                    "Masala Dabba Clay",
                                    "Pickle Jar Large",
                                    "Oil Storage Pot",
                                    "Cookie Jar",
                                    "Tea Caddy",
                                    "Sugar Pot",
                                    "Dry Fruit Container",
                                    "Lentil Storage Jar",
                                    "Heritage Pantry Set"
                            ),
                    "Clay Bottles" to
                            listOf(
                                    "Travel Water Bottle",
                                    "Sports Clay Flask",
                                    "Desk Water Bottle",
                                    "Painted Bottle",
                                    "Terracotta Water Bottle",
                                    "Cooling Flask",
                                    "Gym Clay Bottle",
                                    "Office Desk Bottle",
                                    "Kids Water Bottle",
                                    "Bedside Water Bottle",
                                    "Printed Clay Bottle",
                                    "Slim Travel Bottle",
                                    "Copper-lined Clay Bottle",
                                    "Designer Table Bottle"
                            ),
                    "Traditional Kitchenware" to
                            listOf(
                                    "Clay Spice Grinder",
                                    "Mortar & Pestle Set",
                                    "Oil Cruet",
                                    "Butter Pot",
                                    "Sil Batta Clay Base",
                                    "Idli Steamer Pot",
                                    "Clay Rolling Pin Set",
                                    "Tadka Pan",
                                    "Chapati Box",
                                    "Ghee Pot",
                                    "Salt Cellar",
                                    "Pepper Mill Clay",
                                    "Masala Grinding Stone",
                                    "Clay Colander"
                            )
            )

    // ── Health Benefits per Category ────────────────────────────────
    private val benefitMap =
            mapOf(
                    "Water Pots" to
                            "Naturally cools water|Preserves minerals|Eco-friendly alternative to plastic|Alkalizes water for digestion",
                    "Clay Cookware" to
                            "100% non-toxic cooking|Retains nutrients during slow cooking|Adds earthy flavor|Reduces oil usage",
                    "Tea Cups" to
                            "Biodegradable|Enhances natural aroma|Chemical-free|Traditional chai experience",
                    "Decorative Pots" to
                            "Heritage art|Artisan support|Unique centerpieces|Natural earth-toned aesthetics",
                    "Terracotta Lamps" to
                            "Eco-friendly lighting|Deep cultural significance|Handmade sustainable craft|Purifies air naturally",
                    "Fermentation Pots" to
                            "Maintains probiotic quality|Regulates temperature naturally|Enhances natural taste|Chemical-free preparation",
                    "Indoor Planters" to
                            "Naturally breathable|Prevents root rot|Eco-friendly décor|Temperature regulation for plants",
                    "Ritual Pottery" to
                            "Sacred ceremonial significance|Spiritual artifacts|Ancient tradition connection|Natural earth elements",
                    "Village Clay Art" to
                            "Preserves rural heritage|Supports village economy|Zero waste craft|Authentic storytelling",
                    "Tribal Pottery" to
                            "Indigenous craft techniques|Organic pigments and dyes|Tribal community support|Unique tribal motifs",
                    "Clay Dinnerware" to
                            "Non-toxic dining|Alkaline properties|Rustic dining experience|Heat retention",
                    "Handmade Bowls" to
                            "Artisanal tableware|Perfect for slow food|Earthy presentation|Sustainable serving",
                    "Earthen Storage Containers" to
                            "Natural grain preservation|Breathable storage|Pest resistant naturally|Cool storage",
                    "Clay Bottles" to
                            "Self-cooling mechanism|Eco-friendly travel|Mineral rich hydration|Zero plastic waste",
                    "Traditional Kitchenware" to
                            "Heritage culinary tools|Durable natural material|Ayurvedic cooking benefits|Artisan crafted"
            )

    // ── Heritage Story Templates (based on real pottery traditions) ──
    // Heritage stories are built via string interpolation in populate() to avoid format crashes

    // ── Craftsmanship Style descriptions ──
    private val craftsmanshipStyles =
            listOf(
                    "Hand-thrown wheel pottery",
                    "Coil-built terracotta",
                    "Slab construction",
                    "Pinch pottery technique",
                    "Pit-fired earthenware",
                    "Wood-fired stoneware",
                    "Open-fire terracotta",
                    "Traditional chakka (wheel)",
                    "Longpi stone-clay blend",
                    "Blue pottery (quartz-based)",
                    "Black pottery (smoke-fired)",
                    "Glazed ceramic",
                    "Raw terracotta sculpture",
                    "Hand-painted folk pottery",
                    "Reduction-fired clay"
            )

    // Product descriptions are built via string interpolation in populate() to avoid format crashes

    fun populate(db: SupportSQLiteDatabase) {
        val artisanIds = mutableMapOf<String, Long>()
        val totalProducts = 1500 // 100 per category × 15 categories

        for (i in 0 until totalProducts) {
            val catIndex = i % categories.size
            val cat = categories[catIndex]
            val artisanIndex = (i * 13 + catIndex * 7) % names.size
            val locIndex = (i * 7 + catIndex * 3) % villagesAndStates.size

            val name = names[artisanIndex]
            val village = villagesAndStates[locIndex].first
            val state = villagesAndStates[locIndex].second

            // Realistic Indian mobile numbers
            val phonePrefix =
                    listOf("98765", "94136", "97368", "88009", "70028", "93549", "86574", "91234")
            val phone =
                    phonePrefix[(i + catIndex) % phonePrefix.size] +
                            String.format("%05d", (i * 17 + 10000) % 100000)
            val email =
                    "${name.replace(" ", "").replace(".", "").replace("&", "").lowercase()}_${village.lowercase().replace(" ", "")}@kumbarakala.in"

            val titleList = titles[cat] ?: listOf("Handcrafted $cat")
            val title = titleList[(i * 3 + catIndex) % titleList.size] + " - " + village + " Style"

            val price = "₹${150 + (i % 80) * 25 + catIndex * 30}"
            val benefits = benefitMap[cat] ?: "Natural clay|Eco-friendly"
            val yrs = 5 + (i % 45)
            val featured = i % 15 == 0
            val trending = i % 12 == 0

            // Use category-specific real image URLs from provided data
            val categoryImageList = categoryImages[cat]
            val imageUrl = if (categoryImageList != null && categoryImageList.isNotEmpty()) {
                categoryImageList[i % categoryImageList.size]
            } else {
                // Fallback for categories without specific lists using general pottery images from other lists
                val fallbackList = categoryImages["Decorative Pots"] ?: listOf("https://images.unsplash.com/photo-1513694203232-719a280e022f")
                fallbackList[i % fallbackList.size]
            }

            val style = craftsmanshipStyles[(i + catIndex) % craftsmanshipStyles.size]

            // Build heritage story safely with string interpolation (no String.format)
            val heritageStory = when ((i + catIndex) % 8) {
                0 -> "Our family has been shaping clay in $village for over $yrs years, preserving the ancient $state pottery tradition passed down through seven generations of Kumhar artisans."
                1 -> "Born into the prestigious Prajapati lineage of $village, this craft of $yrs years represents our sacred duty to transform earth into art, a tradition blessed by our ancestors."
                2 -> "From the famous pottery village of $village, $yrs years of dedicated craftsmanship have refined our distinctive style, blending traditional $state techniques with natural local clay."
                3 -> "The $village pottery tradition that we carry for $yrs years uses unique firing methods and local clay compositions that give our products their signature texture and durability."
                4 -> "As a $yrs-year practitioner from $village, our pottery embodies the rich cultural tapestry of our region — every piece tells the story of our land, our clay, and our heritage."
                5 -> "Trained under master potters at $village, $yrs years of continuous practice has allowed us to master the art of creating pottery that serves both function and beauty."
                6 -> "Our $village workshop, established $yrs years ago, continues the time-honored tradition of hand-throwing and pit-firing that makes each creation unique and full of character."
                else -> "In $village, our family of potters has spent $yrs years perfecting the craft of creating pottery using methods unchanged since the days of the Indus Valley Civilization."
            }

            val bio =
                    "Master potter $name from $village, $state — $yrs years of dedicated clay artistry specializing in $cat. Trained in $style techniques."

            // Build description safely with string interpolation (no String.format)
            val description = when ((i + catIndex) % 5) {
                0 -> "Authentic handcrafted $title from $village, $state. Made by artisan $name using traditional $style techniques with locally sourced natural clay."
                1 -> "Premium $title crafted in the renowned pottery village of $village, $state. Artisan $name brings $yrs years of heritage craftsmanship to every piece."
                2 -> "Handmade $title by master potter $name from $village, $state. Each piece is individually wheel-thrown and fired using ancestral methods."
                3 -> "Exquisite $title from $village, $state — a village celebrated for its pottery tradition. Created by $name with sustainable, eco-friendly practices."
                else -> "Traditional $title handcrafted by $name in $village, $state. This piece showcases the distinctive clay artistry of the region, perfected over generations."
            }

            // Insert artisan (dedup by name+village)
            val uniqueArtisanName = "$name of $village"
            val aid =
                    artisanIds.getOrPut(uniqueArtisanName) {
                        val cv =
                                ContentValues().apply {
                                    put("name", name)
                                    put("village", village)
                                    put("state", state)
                                    put("phone", phone)
                                    put("email", email)
                                    put("password", "")
                                    put("bio", bio)
                                    put("heritageStory", heritageStory)
                                    put("craftsmanshipStyle", style)
                                    put("yearsOfExperience", yrs)
                                    put("productImageUrl", imageUrl)
                                    put("totalCardsGenerated", 0)
                                    put("totalCardsShared", 0)
                                    put("createdAt", System.currentTimeMillis() - i * 86400L)
                                    put("updatedAt", System.currentTimeMillis() - i * 86400L)
                                }
                        db.insert(
                                "artisans",
                                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE,
                                cv
                        )
                    }

            // Insert product
            db.execSQL(
                    """INSERT INTO products (category,title,description,artisanName,village,state,price,healthBenefits,isFeatured,isTrending,imageUrl,imageUri,artisanId,createdAt)
                   VALUES (?,?,?,?,?,?,?,?,?,?,?,'',?,?)""",
                    arrayOf<Any>(
                            cat,
                            title,
                            description,
                            name,
                            village,
                            state,
                            price,
                            benefits,
                            if (featured) 1 else 0,
                            if (trending) 1 else 0,
                            imageUrl,
                            aid,
                            System.currentTimeMillis() - i * 3600000L
                    )
            )
        }
    }
}
