package com.custom.pixelboard.data

/**
 * Regions 1–6 of the sequential 10-region NORAD-modeled westward flight corridor.
 * Combined with [RouteDatabasePart2] (Regions 7–10), provides 252 verified worldwide checkpoints.
 */
internal object RouteDatabasePart1 {
    val checkpoints: List<Checkpoint> = listOf(
        // =====================================================================
        // REGION 1: NORTH POLE DEPARTURE & SOUTH PACIFIC (22 checkpoints)
        // =====================================================================
        Checkpoint("np_depart", "North Pole", "Arctic Circle", RegionId.PACIFIC, 89.5, 0.0, 0, isMajorHub = true),
        Checkpoint("idl_crossing", "International Date Line", "Central Pacific", RegionId.PACIFIC, 65.0, 179.5, 720, isMajorHub = true),
        Checkpoint("anadyr", "Anadyr", "Russia", RegionId.PACIFIC, 64.7337, 177.5103, 720),
        Checkpoint("petropavlovsk", "Petropavlovsk-Kamchatsky", "Russia", RegionId.PACIFIC, 53.0245, 158.6435, 720),
        Checkpoint("kiritimati", "Kiritimati", "Kiribati", RegionId.PACIFIC, 1.8721, -157.4278, 840, isMajorHub = true),
        Checkpoint("tarawa", "Tarawa", "Kiribati", RegionId.PACIFIC, 1.3291, 172.9790, 720),
        Checkpoint("majuro", "Majuro", "Marshall Islands", RegionId.PACIFIC, 7.0897, 171.3803, 720),
        Checkpoint("nauru", "Yaren", "Nauru", RegionId.PACIFIC, -0.5477, 166.9209, 720),
        Checkpoint("funafuti", "Funafuti", "Tuvalu", RegionId.PACIFIC, -8.5211, 179.1962, 720),
        Checkpoint("apia", "Apia", "Samoa", RegionId.PACIFIC, -13.8507, -171.7514, 780),
        Checkpoint("pago_pago", "Pago Pago", "American Samoa", RegionId.PACIFIC, -14.2756, -170.7020, -660),
        Checkpoint("alofi", "Alofi", "Niue", RegionId.PACIFIC, -19.0554, -169.9179, -660),
        Checkpoint("avarua", "Avarua", "Cook Islands", RegionId.PACIFIC, -21.2070, -159.7750, -600),
        Checkpoint("papeete", "Papeete", "French Polynesia", RegionId.PACIFIC, -17.5516, -149.5585, -600),
        Checkpoint("nukualofa", "Nuku'alofa", "Tonga", RegionId.PACIFIC, -21.1393, -175.2049, 780),
        Checkpoint("mata_utu", "Mata-Utu", "Wallis and Futuna", RegionId.PACIFIC, -13.2825, -176.1736, 720),
        Checkpoint("suva", "Suva", "Fiji", RegionId.PACIFIC, -18.1416, 178.4419, 720, isMajorHub = true),
        Checkpoint("noumea", "Nouméa", "New Caledonia", RegionId.PACIFIC, -22.2758, 166.4580, 660),
        Checkpoint("port_vila", "Port Vila", "Vanuatu", RegionId.PACIFIC, -17.7333, 168.3273, 660),
        Checkpoint("honiara", "Honiara", "Solomon Islands", RegionId.PACIFIC, -9.4456, 159.9729, 660),
        Checkpoint("port_moresby", "Port Moresby", "Papua New Guinea", RegionId.PACIFIC, -9.4438, 147.1803, 600, isMajorHub = true),
        Checkpoint("palikir", "Palikir", "Micronesia", RegionId.PACIFIC, 6.9248, 158.1611, 660),

        // =====================================================================
        // REGION 2: NEW ZEALAND & AUSTRALIA (15 checkpoints)
        // =====================================================================
        Checkpoint("chatham", "Waitangi", "Chatham Islands", RegionId.OCEANIA, -43.9535, -176.5597, 825),
        Checkpoint("auckland", "Auckland", "New Zealand", RegionId.OCEANIA, -36.8485, 174.7633, 780, isMajorHub = true),
        Checkpoint("wellington", "Wellington", "New Zealand", RegionId.OCEANIA, -41.2865, 174.7762, 780),
        Checkpoint("christchurch", "Christchurch", "New Zealand", RegionId.OCEANIA, -43.5321, 172.6362, 780),
        Checkpoint("queenstown", "Queenstown", "New Zealand", RegionId.OCEANIA, -45.0312, 168.6626, 780),
        Checkpoint("hobart", "Hobart (Tasmania)", "Australia", RegionId.OCEANIA, -42.8821, 147.3272, 660),
        Checkpoint("melbourne", "Melbourne", "Australia", RegionId.OCEANIA, -37.8136, 144.9631, 660, isMajorHub = true),
        Checkpoint("canberra", "Canberra", "Australia", RegionId.OCEANIA, -35.2809, 149.1300, 660),
        Checkpoint("sydney", "Sydney", "Australia", RegionId.OCEANIA, -33.8688, 151.2093, 660, isMajorHub = true),
        Checkpoint("brisbane", "Brisbane", "Australia", RegionId.OCEANIA, -27.4698, 153.0251, 600),
        Checkpoint("cairns", "Cairns", "Australia", RegionId.OCEANIA, -16.9186, 145.7781, 600),
        Checkpoint("adelaide", "Adelaide", "Australia", RegionId.OCEANIA, -34.9285, 138.6007, 630),
        Checkpoint("alice_springs", "Alice Springs", "Australia", RegionId.OCEANIA, -23.6980, 133.8807, 570),
        Checkpoint("darwin", "Darwin", "Australia", RegionId.OCEANIA, -12.4634, 130.8456, 570),
        Checkpoint("perth", "Perth", "Australia", RegionId.OCEANIA, -31.9505, 115.8605, 480, isMajorHub = true),

        // =====================================================================
        // REGION 3: EAST ASIA (25 checkpoints)
        // =====================================================================
        Checkpoint("hagatna", "Hagåtña", "Guam", RegionId.EAST_ASIA, 13.4757, 144.7489, 600),
        Checkpoint("saipan", "Saipan", "Northern Mariana Islands", RegionId.EAST_ASIA, 15.1850, 145.7467, 600),
        Checkpoint("ngerulmud", "Ngerulmud", "Palau", RegionId.EAST_ASIA, 7.5004, 134.6243, 540),
        Checkpoint("okinawa", "Okinawa (Naha)", "Japan", RegionId.EAST_ASIA, 26.2124, 127.6809, 540),
        Checkpoint("fukuoka", "Fukuoka", "Japan", RegionId.EAST_ASIA, 33.5904, 130.4017, 540),
        Checkpoint("osaka", "Osaka", "Japan", RegionId.EAST_ASIA, 34.6937, 135.5023, 540),
        Checkpoint("kyoto", "Kyoto", "Japan", RegionId.EAST_ASIA, 35.0116, 135.7681, 540),
        Checkpoint("nagoya", "Nagoya", "Japan", RegionId.EAST_ASIA, 35.1815, 136.9066, 540),
        Checkpoint("tokyo", "Tokyo", "Japan", RegionId.EAST_ASIA, 35.6762, 139.6503, 540, isMajorHub = true),
        Checkpoint("sapporo", "Sapporo", "Japan", RegionId.EAST_ASIA, 43.0618, 141.3545, 540),
        Checkpoint("vladivostok", "Vladivostok", "Russia", RegionId.EAST_ASIA, 43.1155, 131.8855, 600),
        Checkpoint("busan", "Busan", "South Korea", RegionId.EAST_ASIA, 35.1796, 129.0756, 540),
        Checkpoint("seoul", "Seoul", "South Korea", RegionId.EAST_ASIA, 37.5665, 126.9780, 540, isMajorHub = true),
        Checkpoint("pyongyang", "Pyongyang", "North Korea", RegionId.EAST_ASIA, 39.0392, 125.7625, 540),
        Checkpoint("taipei", "Taipei", "Taiwan", RegionId.EAST_ASIA, 25.0330, 121.5654, 480, isMajorHub = true),
        Checkpoint("kaohsiung", "Kaohsiung", "Taiwan", RegionId.EAST_ASIA, 22.6273, 120.3014, 480),
        Checkpoint("hong_kong", "Hong Kong", "Hong Kong SAR", RegionId.EAST_ASIA, 22.3193, 114.1694, 480, isMajorHub = true),
        Checkpoint("macau", "Macau", "Macau SAR", RegionId.EAST_ASIA, 22.1987, 113.5439, 480),
        Checkpoint("guangzhou", "Guangzhou", "China", RegionId.EAST_ASIA, 23.1291, 113.2644, 480),
        Checkpoint("shanghai", "Shanghai", "China", RegionId.EAST_ASIA, 31.2304, 121.4737, 480, isMajorHub = true),
        Checkpoint("nanjing", "Nanjing", "China", RegionId.EAST_ASIA, 32.0603, 118.7969, 480),
        Checkpoint("beijing", "Beijing", "China", RegionId.EAST_ASIA, 39.9042, 116.4074, 480, isMajorHub = true),
        Checkpoint("xian", "Xi'an", "China", RegionId.EAST_ASIA, 34.3416, 108.9398, 480),
        Checkpoint("chengdu", "Chengdu", "China", RegionId.EAST_ASIA, 30.5728, 104.0668, 480),
        Checkpoint("ulaanbaatar", "Ulaanbaatar", "Mongolia", RegionId.EAST_ASIA, 47.8864, 106.9057, 480),

        // =====================================================================
        // REGION 4: SOUTHEAST ASIA (20 checkpoints)
        // =====================================================================
        Checkpoint("manila", "Manila", "Philippines", RegionId.SE_ASIA, 14.5995, 120.9842, 480, isMajorHub = true),
        Checkpoint("cebu", "Cebu", "Philippines", RegionId.SE_ASIA, 10.3157, 123.8854, 480),
        Checkpoint("davao", "Davao", "Philippines", RegionId.SE_ASIA, 7.1907, 125.4553, 480),
        Checkpoint("dili", "Dili", "Timor-Leste", RegionId.SE_ASIA, -8.5569, 125.5603, 540),
        Checkpoint("bali", "Bali (Denpasar)", "Indonesia", RegionId.SE_ASIA, -8.6705, 115.2126, 480),
        Checkpoint("surabaya", "Surabaya", "Indonesia", RegionId.SE_ASIA, -7.2575, 112.7521, 420),
        Checkpoint("jakarta", "Jakarta", "Indonesia", RegionId.SE_ASIA, -6.2088, 106.8456, 420, isMajorHub = true),
        Checkpoint("bandar_seri_begawan", "Bandar Seri Begawan", "Brunei", RegionId.SE_ASIA, 4.9031, 114.9398, 480),
        Checkpoint("kota_kinabalu", "Kota Kinabalu", "Malaysia", RegionId.SE_ASIA, 5.9804, 116.0735, 480),
        Checkpoint("singapore", "Singapore", "Singapore", RegionId.SE_ASIA, 1.3521, 103.8198, 480, isMajorHub = true),
        Checkpoint("kuala_lumpur", "Kuala Lumpur", "Malaysia", RegionId.SE_ASIA, 3.1390, 101.6869, 480),
        Checkpoint("penang", "George Town", "Malaysia", RegionId.SE_ASIA, 5.4164, 100.3327, 480),
        Checkpoint("ho_chi_minh", "Ho Chi Minh City", "Vietnam", RegionId.SE_ASIA, 10.8231, 106.6297, 420, isMajorHub = true),
        Checkpoint("da_nang", "Da Nang", "Vietnam", RegionId.SE_ASIA, 16.0544, 108.2022, 420),
        Checkpoint("hanoi", "Hanoi", "Vietnam", RegionId.SE_ASIA, 21.0278, 105.8342, 420),
        Checkpoint("phnom_penh", "Phnom Penh", "Cambodia", RegionId.SE_ASIA, 11.5564, 104.9282, 420),
        Checkpoint("vientiane", "Vientiane", "Laos", RegionId.SE_ASIA, 17.9757, 102.6331, 420),
        Checkpoint("bangkok", "Bangkok", "Thailand", RegionId.SE_ASIA, 13.7563, 100.5018, 420, isMajorHub = true),
        Checkpoint("chiang_mai", "Chiang Mai", "Thailand", RegionId.SE_ASIA, 18.7883, 98.9853, 420),
        Checkpoint("yangon", "Yangon", "Myanmar", RegionId.SE_ASIA, 16.8661, 96.1951, 390),

        // =====================================================================
        // REGION 5: SOUTH ASIA (20 checkpoints)
        // =====================================================================
        Checkpoint("dhaka", "Dhaka", "Bangladesh", RegionId.SOUTH_ASIA, 23.8103, 90.4125, 360, isMajorHub = true),
        Checkpoint("chittagong", "Chittagong", "Bangladesh", RegionId.SOUTH_ASIA, 22.3569, 91.7832, 360),
        Checkpoint("thimphu", "Thimphu", "Bhutan", RegionId.SOUTH_ASIA, 27.4728, 89.6390, 360),
        Checkpoint("kathmandu", "Kathmandu", "Nepal", RegionId.SOUTH_ASIA, 27.7172, 85.3240, 345),
        Checkpoint("kolkata", "Kolkata", "India", RegionId.SOUTH_ASIA, 22.5726, 88.3639, 330),
        Checkpoint("chennai", "Chennai", "India", RegionId.SOUTH_ASIA, 13.0827, 80.2707, 330),
        Checkpoint("bengaluru", "Bengaluru", "India", RegionId.SOUTH_ASIA, 12.9716, 77.5946, 330, isMajorHub = true),
        Checkpoint("hyderabad", "Hyderabad", "India", RegionId.SOUTH_ASIA, 17.3850, 78.4867, 330),
        Checkpoint("colombo", "Colombo", "Sri Lanka", RegionId.SOUTH_ASIA, 6.9271, 79.8612, 330),
        Checkpoint("male", "Malé", "Maldives", RegionId.SOUTH_ASIA, 4.1755, 73.5093, 300),
        Checkpoint("kochi", "Kochi", "India", RegionId.SOUTH_ASIA, 9.9312, 76.2673, 330),
        Checkpoint("mumbai", "Mumbai", "India", RegionId.SOUTH_ASIA, 19.0760, 72.8777, 330, isMajorHub = true),
        Checkpoint("ahmedabad", "Ahmedabad", "India", RegionId.SOUTH_ASIA, 23.0225, 72.5714, 330),
        Checkpoint("jaipur", "Jaipur", "India", RegionId.SOUTH_ASIA, 26.9124, 75.7873, 330),
        Checkpoint("new_delhi", "New Delhi", "India", RegionId.SOUTH_ASIA, 28.6139, 77.2090, 330, isMajorHub = true),
        Checkpoint("lucknow", "Lucknow", "India", RegionId.SOUTH_ASIA, 26.8467, 80.9462, 330),
        Checkpoint("karachi", "Karachi", "Pakistan", RegionId.SOUTH_ASIA, 24.8607, 67.0011, 300),
        Checkpoint("lahore", "Lahore", "Pakistan", RegionId.SOUTH_ASIA, 31.5204, 74.3587, 300),
        Checkpoint("islamabad", "Islamabad", "Pakistan", RegionId.SOUTH_ASIA, 33.6844, 73.0479, 300),
        Checkpoint("kabul", "Kabul", "Afghanistan", RegionId.SOUTH_ASIA, 34.5553, 69.2075, 270),

        // =====================================================================
        // REGION 6: CENTRAL ASIA & MIDDLE EAST (28 checkpoints)
        // =====================================================================
        Checkpoint("almaty", "Almaty", "Kazakhstan", RegionId.MIDDLE_EAST, 43.2220, 76.8512, 300),
        Checkpoint("astana", "Astana", "Kazakhstan", RegionId.MIDDLE_EAST, 51.1694, 71.4491, 300),
        Checkpoint("bishkek", "Bishkek", "Kyrgyzstan", RegionId.MIDDLE_EAST, 42.8746, 74.5698, 360),
        Checkpoint("tashkent", "Tashkent", "Uzbekistan", RegionId.MIDDLE_EAST, 41.2995, 69.2401, 300),
        Checkpoint("dushanbe", "Dushanbe", "Tajikistan", RegionId.MIDDLE_EAST, 38.5598, 68.7870, 300),
        Checkpoint("ashgabat", "Ashgabat", "Turkmenistan", RegionId.MIDDLE_EAST, 37.9601, 58.3261, 300),
        Checkpoint("tehran", "Tehran", "Iran", RegionId.MIDDLE_EAST, 35.6892, 51.3890, 210, isMajorHub = true),
        Checkpoint("baku", "Baku", "Azerbaijan", RegionId.MIDDLE_EAST, 40.4093, 49.8671, 240),
        Checkpoint("yerevan", "Yerevan", "Armenia", RegionId.MIDDLE_EAST, 40.1872, 44.5152, 240),
        Checkpoint("tbilisi", "Tbilisi", "Georgia", RegionId.MIDDLE_EAST, 41.7151, 44.8271, 240),
        Checkpoint("muscat", "Muscat", "Oman", RegionId.MIDDLE_EAST, 23.5880, 58.3829, 240),
        Checkpoint("dubai", "Dubai", "United Arab Emirates", RegionId.MIDDLE_EAST, 25.2048, 55.2708, 240, isMajorHub = true),
        Checkpoint("abu_dhabi", "Abu Dhabi", "United Arab Emirates", RegionId.MIDDLE_EAST, 24.4539, 54.3773, 240),
        Checkpoint("doha", "Doha", "Qatar", RegionId.MIDDLE_EAST, 25.2854, 51.5310, 180),
        Checkpoint("manama", "Manama", "Bahrain", RegionId.MIDDLE_EAST, 26.2285, 50.5860, 180),
        Checkpoint("kuwait_city", "Kuwait City", "Kuwait", RegionId.MIDDLE_EAST, 29.3759, 47.9774, 180),
        Checkpoint("baghdad", "Baghdad", "Iraq", RegionId.MIDDLE_EAST, 33.3152, 44.3661, 180),
        Checkpoint("riyadh", "Riyadh", "Saudi Arabia", RegionId.MIDDLE_EAST, 24.7136, 46.6753, 180, isMajorHub = true),
        Checkpoint("jeddah", "Jeddah", "Saudi Arabia", RegionId.MIDDLE_EAST, 21.4858, 39.1925, 180),
        Checkpoint("sanaa", "Sana'a", "Yemen", RegionId.MIDDLE_EAST, 15.3694, 44.1910, 180),
        Checkpoint("amman", "Amman", "Jordan", RegionId.MIDDLE_EAST, 31.9454, 35.9284, 180),
        Checkpoint("jerusalem", "Jerusalem", "Israel", RegionId.MIDDLE_EAST, 31.7683, 35.2137, 120),
        Checkpoint("tel_aviv", "Tel Aviv", "Israel", RegionId.MIDDLE_EAST, 32.0853, 34.7818, 120),
        Checkpoint("beirut", "Beirut", "Lebanon", RegionId.MIDDLE_EAST, 33.8938, 35.5018, 120),
        Checkpoint("damascus", "Damascus", "Syria", RegionId.MIDDLE_EAST, 33.5138, 36.2765, 180),
        Checkpoint("nicosia", "Nicosia", "Cyprus", RegionId.MIDDLE_EAST, 35.1856, 33.3823, 120),
        Checkpoint("ankara", "Ankara", "Turkey", RegionId.MIDDLE_EAST, 39.9334, 32.8597, 180),
        Checkpoint("istanbul", "Istanbul", "Turkey", RegionId.MIDDLE_EAST, 41.0082, 28.9784, 180, isMajorHub = true)
    )
}
