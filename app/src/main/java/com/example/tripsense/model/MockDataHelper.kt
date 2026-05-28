package com.example.tripsense.model

class MockDataHelper(private val repository: FirestoreRepository) {

    suspend fun insertMockDataIfEmpty() {
        val existingLocations = repository.getLocations()
        if (existingLocations.isEmpty()) {
            // Insert Locations
            val kurukshetra = Location(name = "Kurukshetra")
            val delhi = Location(name = "Delhi")
            val chandigarh = Location(name = "Chandigarh")

            repository.addLocation(kurukshetra)
            repository.addLocation(delhi)
            repository.addLocation(chandigarh)

            // Re-fetch to get IDs
            val locations = repository.getLocations()
            
            val kId = locations.find { it.name == "Kurukshetra" }?.id ?: ""
            val dId = locations.find { it.name == "Delhi" }?.id ?: ""
            val cId = locations.find { it.name == "Chandigarh" }?.id ?: ""

            // Insert Outages using HH:mm format to match App logic
            repository.addOutage(
                Outage(
                    locationId = kId,
                    locationName = "Kurukshetra",
                    date = "2026-04-02",
                    startTime = "10:00",
                    endTime = "12:00",
                    description = "Maintenance work"
                )
            )

            repository.addOutage(
                Outage(
                    locationId = dId,
                    locationName = "Delhi",
                    date = "2026-04-01",
                    startTime = "14:00",
                    endTime = "16:00",
                    description = "Line fault"
                )
            )

            repository.addOutage(
                Outage(
                    locationId = cId,
                    locationName = "Chandigarh",
                    date = "2026-03-30",
                    startTime = "09:00",
                    endTime = "11:00",
                    description = "Scheduled upgrade"
                )
            )
        }
    }
}