package com.custom.pixelboard.data

/**
 * Regions 7–10 of the sequential 10-region NORAD-modeled westward flight corridor,
 * plus the combined [RouteDatabase] helper with cumulative great-circle telemetry.
 */
internal object RouteDatabasePart2 {
    val checkpoints: List<Checkpoint> = listOf(
        // =====================================================================
        // REGION 7: AFRICA (38 checkpoints — North, East, Islands, South, Central, West)
        // =====================================================================
        Checkpoint("cairo", "Cairo", "Egypt", RegionId.AFRICA, 30.0444, 31.2357, 120, isMajorHub = true),
        Checkpoint("alexandria", "Alexandria", "Egypt", RegionId.AFRICA, 31.2001, 29.9187, 120),
        Checkpoint("khartoum", "Khartoum", "Sudan", RegionId.AFRICA, 15.5007, 32.5599, 120),
        Checkpoint("asmara", "Asmara", "Eritrea", RegionId.AFRICA, 15.3229, 38.9251, 180),
        Checkpoint("djibouti", "Djibouti City", "Djibouti", RegionId.AFRICA, 11.8251, 42.5903, 180),
        Checkpoint("addis_ababa", "Addis Ababa", "Ethiopia", RegionId.AFRICA, 9.0320, 38.7469, 180, isMajorHub = true),
        Checkpoint("mogadishu", "Mogadishu", "Somalia", RegionId.AFRICA, 2.0469, 45.3182, 180),
        Checkpoint("nairobi", "Nairobi", "Kenya", RegionId.AFRICA, -1.2921, 36.8219, 180, isMajorHub = true),
        Checkpoint("kampala", "Kampala", "Uganda", RegionId.AFRICA, 0.3476, 32.5825, 180),
        Checkpoint("kigali", "Kigali", "Rwanda", RegionId.AFRICA, -1.9441, 30.0619, 120),
        Checkpoint("dar_es_salaam", "Dar es Salaam", "Tanzania", RegionId.AFRICA, -6.7924, 39.2083, 180),
        Checkpoint("victoria_sc", "Victoria", "Seychelles", RegionId.AFRICA, -4.6191, 55.4513, 240),
        Checkpoint("port_louis", "Port Louis", "Mauritius", RegionId.AFRICA, -20.1609, 57.5012, 240),
        Checkpoint("antananarivo", "Antananarivo", "Madagascar", RegionId.AFRICA, -18.8792, 47.5079, 180),
        Checkpoint("lilongwe", "Lilongwe", "Malawi", RegionId.AFRICA, -13.9626, 33.7741, 120),
        Checkpoint("lusaka", "Lusaka", "Zambia", RegionId.AFRICA, -15.3875, 28.3228, 120),
        Checkpoint("harare", "Harare", "Zimbabwe", RegionId.AFRICA, -17.8252, 31.0335, 120),
        Checkpoint("maputo", "Maputo", "Mozambique", RegionId.AFRICA, -25.9692, 32.5732, 120),
        Checkpoint("mbabane", "Mbabane", "Eswatini", RegionId.AFRICA, -26.3054, 31.1367, 120),
        Checkpoint("maseru", "Maseru", "Lesotho", RegionId.AFRICA, -29.3167, 27.4833, 120),
        Checkpoint("johannesburg", "Johannesburg", "South Africa", RegionId.AFRICA, -26.2041, 28.0473, 120, isMajorHub = true),
        Checkpoint("cape_town", "Cape Town", "South Africa", RegionId.AFRICA, -33.9249, 18.4241, 120, isMajorHub = true),
        Checkpoint("windhoek", "Windhoek", "Namibia", RegionId.AFRICA, -22.5609, 17.0658, 120),
        Checkpoint("gaborone", "Gaborone", "Botswana", RegionId.AFRICA, -24.6282, 25.9231, 120),
        Checkpoint("luanda", "Luanda", "Angola", RegionId.AFRICA, -8.8390, 13.2894, 60),
        Checkpoint("kinshasa", "Kinshasa", "DR Congo", RegionId.AFRICA, -4.4419, 15.2663, 60),
        Checkpoint("libreville", "Libreville", "Gabon", RegionId.AFRICA, 0.4162, 9.4673, 60),
        Checkpoint("yaounde", "Yaoundé", "Cameroon", RegionId.AFRICA, 3.8480, 11.5021, 60),
        Checkpoint("lagos", "Lagos", "Nigeria", RegionId.AFRICA, 6.5244, 3.3792, 60, isMajorHub = true),
        Checkpoint("abuja", "Abuja", "Nigeria", RegionId.AFRICA, 9.0765, 7.3986, 60),
        Checkpoint("accra", "Accra", "Ghana", RegionId.AFRICA, 5.6037, -0.1870, 0),
        Checkpoint("abidjan", "Abidjan", "Côte d'Ivoire", RegionId.AFRICA, 5.3600, -4.0083, 0),
        Checkpoint("dakar", "Dakar", "Senegal", RegionId.AFRICA, 14.7167, -17.4677, 0, isMajorHub = true),
        Checkpoint("praia", "Praia", "Cabo Verde", RegionId.AFRICA, 14.9331, -23.5133, -60),
        Checkpoint("tripoli", "Tripoli", "Libya", RegionId.AFRICA, 32.8872, 13.1913, 120),
        Checkpoint("tunis", "Tunis", "Tunisia", RegionId.AFRICA, 36.8065, 10.1815, 60),
        Checkpoint("algiers", "Algiers", "Algeria", RegionId.AFRICA, 36.7538, 3.0588, 60),
        Checkpoint("casablanca", "Casablanca", "Morocco", RegionId.AFRICA, 33.5731, -7.5898, 60),

        // =====================================================================
        // REGION 8: EUROPE (40 checkpoints — South, East, North, West, British Isles)
        // =====================================================================
        Checkpoint("athens", "Athens", "Greece", RegionId.EUROPE, 37.9838, 23.7275, 120, isMajorHub = true),
        Checkpoint("sofia", "Sofia", "Bulgaria", RegionId.EUROPE, 42.6977, 23.3219, 120),
        Checkpoint("bucharest", "Bucharest", "Romania", RegionId.EUROPE, 44.4268, 26.1025, 120),
        Checkpoint("chisinau", "Chișinău", "Moldova", RegionId.EUROPE, 47.0105, 28.8638, 120),
        Checkpoint("kyiv", "Kyiv", "Ukraine", RegionId.EUROPE, 50.4501, 30.5234, 120),
        Checkpoint("minsk", "Minsk", "Belarus", RegionId.EUROPE, 53.9006, 27.5590, 180),
        Checkpoint("vilnius", "Vilnius", "Lithuania", RegionId.EUROPE, 54.6872, 25.2797, 120),
        Checkpoint("riga", "Riga", "Latvia", RegionId.EUROPE, 56.9496, 24.1052, 120),
        Checkpoint("tallinn", "Tallinn", "Estonia", RegionId.EUROPE, 59.4370, 24.7536, 120),
        Checkpoint("helsinki", "Helsinki", "Finland", RegionId.EUROPE, 60.1699, 24.9384, 120, isMajorHub = true),
        Checkpoint("stockholm", "Stockholm", "Sweden", RegionId.EUROPE, 59.3293, 18.0686, 60, isMajorHub = true),
        Checkpoint("oslo", "Oslo", "Norway", RegionId.EUROPE, 59.9139, 10.7522, 60),
        Checkpoint("copenhagen", "Copenhagen", "Denmark", RegionId.EUROPE, 55.6761, 12.5683, 60),
        Checkpoint("warsaw", "Warsaw", "Poland", RegionId.EUROPE, 52.2297, 21.0122, 60),
        Checkpoint("prague", "Prague", "Czechia", RegionId.EUROPE, 50.0755, 14.4378, 60),
        Checkpoint("bratislava", "Bratislava", "Slovakia", RegionId.EUROPE, 48.1486, 17.1077, 60),
        Checkpoint("budapest", "Budapest", "Hungary", RegionId.EUROPE, 47.4979, 19.0402, 60),
        Checkpoint("belgrade", "Belgrade", "Serbia", RegionId.EUROPE, 44.7866, 20.4489, 60),
        Checkpoint("sarajevo", "Sarajevo", "Bosnia & Herzegovina", RegionId.EUROPE, 43.8563, 18.4131, 60),
        Checkpoint("tirana", "Tirana", "Albania", RegionId.EUROPE, 41.3275, 19.8187, 60),
        Checkpoint("zagreb", "Zagreb", "Croatia", RegionId.EUROPE, 45.8150, 15.9819, 60),
        Checkpoint("ljubljana", "Ljubljana", "Slovenia", RegionId.EUROPE, 46.0569, 14.5058, 60),
        Checkpoint("vienna", "Vienna", "Austria", RegionId.EUROPE, 48.2082, 16.3738, 60, isMajorHub = true),
        Checkpoint("berlin", "Berlin", "Germany", RegionId.EUROPE, 52.5200, 13.4050, 60, isMajorHub = true),
        Checkpoint("munich", "Munich", "Germany", RegionId.EUROPE, 48.1351, 11.5820, 60),
        Checkpoint("zurich", "Zurich", "Switzerland", RegionId.EUROPE, 47.3769, 8.5417, 60),
        Checkpoint("rome", "Rome", "Italy", RegionId.EUROPE, 41.9028, 12.4964, 60, isMajorHub = true),
        Checkpoint("milan", "Milan", "Italy", RegionId.EUROPE, 45.4642, 9.1900, 60),
        Checkpoint("valletta", "Valletta", "Malta", RegionId.EUROPE, 35.8989, 14.5146, 60),
        Checkpoint("amsterdam", "Amsterdam", "Netherlands", RegionId.EUROPE, 52.3676, 4.9041, 60),
        Checkpoint("brussels", "Brussels", "Belgium", RegionId.EUROPE, 50.8503, 4.3517, 60),
        Checkpoint("luxembourg", "Luxembourg City", "Luxembourg", RegionId.EUROPE, 49.6116, 6.1319, 60),
        Checkpoint("paris", "Paris", "France", RegionId.EUROPE, 48.8566, 2.3522, 60, isMajorHub = true),
        Checkpoint("madrid", "Madrid", "Spain", RegionId.EUROPE, 40.4168, -3.7038, 60, isMajorHub = true),
        Checkpoint("barcelona", "Barcelona", "Spain", RegionId.EUROPE, 41.3874, 2.1686, 60),
        Checkpoint("lisbon", "Lisbon", "Portugal", RegionId.EUROPE, 38.7223, -9.1393, 0),
        Checkpoint("london", "London", "United Kingdom", RegionId.EUROPE, 51.5072, -0.1276, 0, isMajorHub = true),
        Checkpoint("edinburgh", "Edinburgh", "United Kingdom", RegionId.EUROPE, 55.9533, -3.1883, 0),
        Checkpoint("belfast", "Belfast", "United Kingdom", RegionId.EUROPE, 54.5973, -5.9301, 0),
        Checkpoint("dublin", "Dublin", "Ireland", RegionId.EUROPE, 53.3498, -6.2603, 0, isMajorHub = true),

        // =====================================================================
        // REGION 9: NORTH AMERICA, CENTRAL AMERICA & CARIBBEAN (52 checkpoints)
        // =====================================================================
        Checkpoint("reykjavik", "Reykjavík", "Iceland", RegionId.NORTH_AMERICA, 64.1466, -21.9426, 0, isMajorHub = true),
        Checkpoint("nuuk", "Nuuk", "Greenland", RegionId.NORTH_AMERICA, 64.1814, -51.6941, -120),
        Checkpoint("st_johns", "St. John's (Newfoundland & Labrador)", "Canada", RegionId.NORTH_AMERICA, 47.5615, -52.7126, -210, isMajorHub = true),
        Checkpoint("halifax", "Halifax", "Canada", RegionId.NORTH_AMERICA, 44.6488, -63.5752, -240),
        Checkpoint("quebec_city", "Québec City", "Canada", RegionId.NORTH_AMERICA, 46.8139, -71.2080, -300),
        Checkpoint("montreal", "Montréal", "Canada", RegionId.NORTH_AMERICA, 45.5017, -73.5673, -300),
        Checkpoint("ottawa", "Ottawa", "Canada", RegionId.NORTH_AMERICA, 45.4215, -75.6972, -300),
        Checkpoint("toronto", "Toronto", "Canada", RegionId.NORTH_AMERICA, 43.6532, -79.3832, -300, isMajorHub = true),
        Checkpoint("iqaluit", "Iqaluit", "Canada", RegionId.NORTH_AMERICA, 63.7467, -68.5170, -300),
        Checkpoint("portland_me", "Portland", "United States", RegionId.NORTH_AMERICA, 43.6591, -70.2568, -300),
        Checkpoint("boston", "Boston", "United States", RegionId.NORTH_AMERICA, 42.3601, -71.0589, -300),
        Checkpoint("albany", "Albany", "United States", RegionId.NORTH_AMERICA, 42.6526, -73.7562, -300),
        Checkpoint("kingston_ny", "Kingston, NY", "United States", RegionId.NORTH_AMERICA, 41.9270, -73.9974, -300, isBookmarkedLocal = true, isMajorHub = true),
        Checkpoint("nyc", "New York City", "United States", RegionId.NORTH_AMERICA, 40.7128, -74.0060, -300, isMajorHub = true),
        Checkpoint("philadelphia", "Philadelphia", "United States", RegionId.NORTH_AMERICA, 39.9526, -75.1652, -300),
        Checkpoint("washington_dc", "Washington, D.C.", "United States", RegionId.NORTH_AMERICA, 38.9072, -77.0369, -300, isMajorHub = true),
        Checkpoint("atlanta", "Atlanta", "United States", RegionId.NORTH_AMERICA, 33.7490, -84.3880, -300),
        Checkpoint("miami", "Miami", "United States", RegionId.NORTH_AMERICA, 25.7617, -80.1918, -300),
        Checkpoint("nassau", "Nassau", "Bahamas", RegionId.NORTH_AMERICA, 25.0443, -77.3504, -300),
        Checkpoint("san_juan", "San Juan", "Puerto Rico", RegionId.NORTH_AMERICA, 18.4655, -66.1057, -240),
        Checkpoint("santo_domingo", "Santo Domingo", "Dominican Republic", RegionId.NORTH_AMERICA, 18.4861, -69.9312, -240),
        Checkpoint("port_au_prince", "Port-au-Prince", "Haiti", RegionId.NORTH_AMERICA, 18.5944, -72.3074, -300),
        Checkpoint("kingston_jm", "Kingston", "Jamaica", RegionId.NORTH_AMERICA, 17.9712, -76.7936, -300),
        Checkpoint("havana", "Havana", "Cuba", RegionId.NORTH_AMERICA, 23.1136, -82.3666, -300),
        Checkpoint("bridgetown", "Bridgetown", "Barbados", RegionId.NORTH_AMERICA, 13.0969, -59.6145, -240),
        Checkpoint("port_of_spain", "Port of Spain", "Trinidad and Tobago", RegionId.NORTH_AMERICA, 10.6549, -61.5019, -240),
        Checkpoint("nashville", "Nashville", "United States", RegionId.NORTH_AMERICA, 36.1627, -86.7816, -360),
        Checkpoint("new_orleans", "New Orleans", "United States", RegionId.NORTH_AMERICA, 29.9511, -90.0715, -360),
        Checkpoint("chicago", "Chicago", "United States", RegionId.NORTH_AMERICA, 41.8781, -87.6298, -360, isMajorHub = true),
        Checkpoint("winnipeg", "Winnipeg", "Canada", RegionId.NORTH_AMERICA, 49.8951, -97.1384, -360),
        Checkpoint("dallas", "Dallas", "United States", RegionId.NORTH_AMERICA, 32.7767, -96.7970, -360),
        Checkpoint("houston", "Houston", "United States", RegionId.NORTH_AMERICA, 29.7604, -95.3698, -360),
        Checkpoint("mexico_city", "Mexico City", "Mexico", RegionId.NORTH_AMERICA, 19.4326, -99.1332, -360, isMajorHub = true),
        Checkpoint("belize_city", "Belize City", "Belize", RegionId.NORTH_AMERICA, 17.5046, -88.1962, -360),
        Checkpoint("guatemala_city", "Guatemala City", "Guatemala", RegionId.NORTH_AMERICA, 14.6349, -90.5069, -360),
        Checkpoint("san_salvador", "San Salvador", "El Salvador", RegionId.NORTH_AMERICA, 13.6929, -89.2182, -360),
        Checkpoint("tegucigalpa", "Tegucigalpa", "Honduras", RegionId.NORTH_AMERICA, 14.0723, -87.1921, -360),
        Checkpoint("managua", "Managua", "Nicaragua", RegionId.NORTH_AMERICA, 12.1150, -86.2362, -360),
        Checkpoint("san_jose_cr", "San José", "Costa Rica", RegionId.NORTH_AMERICA, 9.9281, -84.0907, -360),
        Checkpoint("panama_city", "Panama City", "Panama", RegionId.NORTH_AMERICA, 8.9824, -79.5199, -300, isMajorHub = true),
        Checkpoint("denver", "Denver", "United States", RegionId.NORTH_AMERICA, 39.7392, -104.9903, -420),
        Checkpoint("calgary", "Calgary", "Canada", RegionId.NORTH_AMERICA, 51.0447, -114.0719, -420),
        Checkpoint("edmonton", "Edmonton", "Canada", RegionId.NORTH_AMERICA, 53.5461, -113.4938, -420),
        Checkpoint("yellowknife", "Yellowknife", "Canada", RegionId.NORTH_AMERICA, 62.4540, -114.3718, -420),
        Checkpoint("phoenix", "Phoenix", "United States", RegionId.NORTH_AMERICA, 33.4484, -112.0740, -420),
        Checkpoint("los_angeles", "Los Angeles", "United States", RegionId.NORTH_AMERICA, 34.0522, -118.2437, -480, isMajorHub = true),
        Checkpoint("san_francisco", "San Francisco", "United States", RegionId.NORTH_AMERICA, 37.7749, -122.4194, -480, isMajorHub = true),
        Checkpoint("portland_or", "Portland, OR", "United States", RegionId.NORTH_AMERICA, 45.5152, -122.6784, -480),
        Checkpoint("seattle", "Seattle", "United States", RegionId.NORTH_AMERICA, 47.6062, -122.3321, -480),
        Checkpoint("vancouver", "Vancouver", "Canada", RegionId.NORTH_AMERICA, 49.2827, -123.1207, -480),
        Checkpoint("anchorage", "Anchorage", "United States", RegionId.NORTH_AMERICA, 61.2181, -149.9003, -540, isMajorHub = true),
        Checkpoint("honolulu", "Honolulu", "United States", RegionId.NORTH_AMERICA, 21.3069, -157.8583, -600, isMajorHub = true),

        // =====================================================================
        // REGION 10: SOUTH AMERICA -> RETURN TO NORTH POLE (22 checkpoints)
        // =====================================================================
        Checkpoint("bogota", "Bogotá", "Colombia", RegionId.SOUTH_AMERICA, 4.7110, -74.0721, -300, isMajorHub = true),
        Checkpoint("caracas", "Caracas", "Venezuela", RegionId.SOUTH_AMERICA, 10.4806, -66.9036, -240),
        Checkpoint("georgetown", "Georgetown", "Guyana", RegionId.SOUTH_AMERICA, 6.8013, -58.1551, -240),
        Checkpoint("paramaribo", "Paramaribo", "Suriname", RegionId.SOUTH_AMERICA, 5.8520, -55.2038, -180),
        Checkpoint("cayenne", "Cayenne", "French Guiana", RegionId.SOUTH_AMERICA, 4.9224, -52.3135, -180),
        Checkpoint("manaus", "Manaus", "Brazil", RegionId.SOUTH_AMERICA, -3.1190, -60.0217, -240),
        Checkpoint("brasilia", "Brasília", "Brazil", RegionId.SOUTH_AMERICA, -15.7975, -47.8919, -180),
        Checkpoint("rio_de_janeiro", "Rio de Janeiro", "Brazil", RegionId.SOUTH_AMERICA, -22.9068, -43.1729, -180, isMajorHub = true),
        Checkpoint("sao_paulo", "São Paulo", "Brazil", RegionId.SOUTH_AMERICA, -23.5505, -46.6333, -180, isMajorHub = true),
        Checkpoint("asuncion", "Asunción", "Paraguay", RegionId.SOUTH_AMERICA, -25.2637, -57.5759, -180),
        Checkpoint("montevideo", "Montevideo", "Uruguay", RegionId.SOUTH_AMERICA, -34.9011, -56.1645, -180),
        Checkpoint("buenos_aires", "Buenos Aires", "Argentina", RegionId.SOUTH_AMERICA, -34.6037, -58.3816, -180, isMajorHub = true),
        Checkpoint("ushuaia", "Ushuaia", "Argentina", RegionId.SOUTH_AMERICA, -54.8019, -68.3030, -180),
        Checkpoint("santiago", "Santiago", "Chile", RegionId.SOUTH_AMERICA, -33.4489, -70.6693, -180, isMajorHub = true),
        Checkpoint("la_paz", "La Paz", "Bolivia", RegionId.SOUTH_AMERICA, -16.4897, -68.1193, -240),
        Checkpoint("lima", "Lima", "Peru", RegionId.SOUTH_AMERICA, -12.0464, -77.0428, -300, isMajorHub = true),
        Checkpoint("cusco", "Cusco", "Peru", RegionId.SOUTH_AMERICA, -13.5319, -71.9675, -300),
        Checkpoint("quito", "Quito", "Ecuador", RegionId.SOUTH_AMERICA, -0.1807, -78.4678, -300),
        Checkpoint("guayaquil", "Guayaquil", "Ecuador", RegionId.SOUTH_AMERICA, -2.1894, -79.8891, -300),
        Checkpoint("galapagos", "Puerto Ayora", "Galápagos Islands", RegionId.SOUTH_AMERICA, -0.7438, -90.3125, -360),
        Checkpoint("easter_island", "Hanga Roa", "Easter Island", RegionId.SOUTH_AMERICA, -27.1482, -109.4278, -300),
        Checkpoint("np_return", "Return to North Pole", "Arctic Circle", RegionId.SOUTH_AMERICA, 89.5, 0.0, 0, isMajorHub = true)
    )
}

object RouteDatabase {
    val baseCheckpoints: List<Checkpoint> = RouteDatabasePart1.checkpoints + RouteDatabasePart2.checkpoints

    /**
     * Generates realistic NORAD-inspired regional weather advisories when
     * "Dynamic Weather Conditions" is enabled. Also applies minor local stop
     * reordering on affected adjacent corridor pairs to simulate active rerouting.
     */
    val dynamicWeatherAdvisories: List<WeatherAdvisory> = listOf(
        WeatherAdvisory(
            id = "adv_pacific",
            checkpointId = "suva",
            checkpointName = "Suva",
            region = RegionId.PACIFIC,
            headline = "Weather Hold — Slight Reroute",
            detail = "Tropical trough crosswinds (38 kt) south of Fiji; corridor sequenced via Nouméa before Port Vila.",
            altitudeFeet = 41500,
            speedKnots = 1820,
            rerouteNote = "Swapped local sequence: Nouméa -> Port Vila"
        ),
        WeatherAdvisory(
            id = "adv_east_asia",
            checkpointId = "tokyo",
            checkpointName = "Tokyo",
            region = RegionId.EAST_ASIA,
            headline = "Weather Hold — Slight Reroute",
            detail = "High-altitude Pacific jet stream shear off Honshu; sleigh climbing to FL440 for smooth entry.",
            altitudeFeet = 44000,
            speedKnots = 1760,
            rerouteNote = "Climb +2,500 ft above jet shear corridor"
        ),
        WeatherAdvisory(
            id = "adv_europe",
            checkpointId = "london",
            checkpointName = "London",
            region = RegionId.EUROPE,
            headline = "Weather Hold — Slight Reroute",
            detail = "Dense North Sea marine fog over Thames estuary; sequencing Edinburgh ahead of Belfast.",
            altitudeFeet = 39000,
            speedKnots = 1690,
            rerouteNote = "Local fog bypass via northern UK corridor"
        ),
        WeatherAdvisory(
            id = "adv_hudson",
            checkpointId = "kingston_ny",
            checkpointName = "Kingston, NY",
            region = RegionId.NORTH_AMERICA,
            headline = "Weather Hold — Slight Reroute",
            detail = "Lake-effect snow squall band crossing Catskills; slight western dogleg before Hudson Valley descent.",
            altitudeFeet = 36500,
            speedKnots = 1710,
            rerouteNote = "Hudson Valley snow squall bypass (+4 min buffer)"
        ),
        WeatherAdvisory(
            id = "adv_andes",
            checkpointId = "santiago",
            checkpointName = "Santiago",
            region = RegionId.SOUTH_AMERICA,
            headline = "Weather Hold — Slight Reroute",
            detail = "Andean mountain wave turbulence reported; ascending to FL450 for trans-cordillera clearance.",
            altitudeFeet = 45000,
            speedKnots = 1880,
            rerouteNote = "High-altitude Andean ridge clearance"
        )
    )

    fun buildActiveRoute(dynamicWeatherEnabled: Boolean): List<Checkpoint> {
        if (!dynamicWeatherEnabled) return baseCheckpoints
        val list = baseCheckpoints.toMutableList()
        // Subtle realistic local reroutes when Dynamic Weather is active
        swapByIds(list, "noumea", "port_vila")
        swapByIds(list, "osaka", "kyoto")
        swapByIds(list, "edinburgh", "belfast")
        swapByIds(list, "albany", "kingston_ny")
        return list
    }

    private fun swapByIds(list: MutableList<Checkpoint>, idA: String, idB: String) {
        val idxA = list.indexOfFirst { it.id == idA }
        val idxB = list.indexOfFirst { it.id == idB }
        if (idxA >= 0 && idxB >= 0) {
            val tmp = list[idxA]
            list[idxA] = list[idxB]
            list[idxB] = tmp
        }
    }

    /**
     * Precomputes cumulative great-circle distance (km) from North Pole Departure
     * for every checkpoint index in [route].
     */
    fun computeCumulativeDistancesKm(route: List<Checkpoint>): List<Double> {
        val cum = ArrayList<Double>(route.size)
        var acc = 0.0
        if (route.isNotEmpty()) cum.add(0.0)
        for (i in 1 until route.size) {
            val prev = route[i - 1]
            val curr = route[i]
            acc += GeoMath.haversineKm(LatLon(prev.lat, prev.lon), LatLon(curr.lat, curr.lon))
            cum.add(acc)
        }
        return cum
    }

    /**
     * Builds the master 24-hour (86,400s) pre-scheduled UTC westward timetable starting at
     * Dec 24, 2026 11:00:00 UTC. Leg durations blend great-circle distance and stop service
     * pacing so Santa consistently glides inside the local nighttime corridor.
     */
    fun computeTimetableOffsetsSec(route: List<Checkpoint>, totalDurationSec: Double = 86_400.0): List<Double> {
        if (route.isEmpty()) return emptyList()
        if (route.size == 1) return listOf(0.0)

        val legWeights = DoubleArray(route.size - 1)
        var totalWeight = 0.0
        for (i in 0 until route.size - 1) {
            val a = route[i]
            val b = route[i + 1]
            val distKm = GeoMath.haversineKm(LatLon(a.lat, a.lon), LatLon(b.lat, b.lon))
            val hubWeight = if (b.isMajorHub) 1.35 else 1.0
            val w = (distKm * 0.65 + 420.0 * hubWeight).coerceAtLeast(180.0)
            legWeights[i] = w
            totalWeight += w
        }

        val offsets = ArrayList<Double>(route.size)
        offsets.add(0.0)
        var acc = 0.0
        for (i in legWeights.indices) {
            acc += (legWeights[i] / totalWeight) * totalDurationSec
            offsets.add(acc.coerceAtMost(totalDurationSec))
        }
        offsets[offsets.lastIndex] = totalDurationSec
        return offsets
    }
}
