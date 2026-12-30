package com.tripmate.config;

import com.tripmate.entity.Accommodation;
import com.tripmate.entity.AccommodationImage;
import com.tripmate.entity.Destination;
import com.tripmate.entity.EmergencyContact;
import com.tripmate.entity.PlatformSetting;
import com.tripmate.entity.PointOfInterest;
import com.tripmate.entity.RoomAvailability;
import com.tripmate.entity.RoomType;
import com.tripmate.entity.Transportation;
import com.tripmate.repository.AccommodationImageRepository;
import com.tripmate.repository.AccommodationRepository;
import com.tripmate.repository.DestinationRepository;
import com.tripmate.repository.EmergencyContactRepository;
import com.tripmate.repository.PlatformSettingRepository;
import com.tripmate.repository.PointOfInterestRepository;
import com.tripmate.repository.RoomAvailabilityRepository;
import com.tripmate.repository.RoomTypeRepository;
import com.tripmate.repository.TransportationRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class SampleDataSeeder {
    private static final String IMG = "https://images.unsplash.com/";
    private static final String IMG_PARAMS = "?auto=format&fit=crop&w=1200&q=80";

    @Bean
    @Order(2)
    CommandLineRunner seedSampleData(DestinationRepository destinations, AccommodationRepository accommodations,
            AccommodationImageRepository images, RoomTypeRepository rooms, RoomAvailabilityRepository availability,
            TransportationRepository transport, PointOfInterestRepository pois, EmergencyContactRepository contacts,
            PlatformSettingRepository settings) {
        return args -> {
            enrichDestinations(destinations);
            if (settings.count() == 0) {
                settings.save(new PlatformSetting("SITE_NAME", "TripMate AI", "Platform display name"));
                settings.save(new PlatformSetting("CURRENCY", "INR", "Default currency for estimates"));
                settings.save(new PlatformSetting("SUPPORT_EMAIL", "support@tripmate.ai", "Support contact email"));
                settings.save(new PlatformSetting("REGISTRATION_OPEN", "true", "Allow new user registrations"));
                settings.save(new PlatformSetting("DEFAULT_BUDGET_PER_DAY", "2500", "Default daily budget (INR)"));
            }
            if (accommodations.count() == 0) {
                seedStays(destinations.findAll(), accommodations, images, rooms, availability);
            }
            if (transport.count() == 0) {
                seedTransport(destinations.findAll(), transport);
            }
            if (pois.count() == 0) {
                seedPointsOfInterest(destinations.findAll(), pois);
            }
            if (contacts.count() == 0) {
                seedEmergencyContacts(destinations.findAll(), contacts);
            }
        };
    }

    private void enrichDestinations(DestinationRepository destinations) {
        String[][] tags = {
                {"Coorg", "hill,coffee,nature,romantic", "92", "4", "12.3375", "75.8069"},
                {"Gokarna", "beach,budget,hidden", "78", "3", "14.5479", "74.3188"},
                {"Hampi", "history,heritage,budget", "84", "3", "15.3350", "76.4600"},
                {"Munnar", "hill,tea,nature,family", "88", "4", "10.0889", "77.0595"},
                {"Jaipur", "history,city,family", "90", "4", "26.9124", "75.7873"},
                {"Puducherry", "beach,romantic,cafe,hidden", "70", "3", "11.9416", "79.8083"},
                {"Rishikesh", "adventure,yoga,religious", "82", "3", "30.0869", "78.2676"},
                {"Kochi", "culture,city,food,hidden", "72", "3", "9.9312", "76.2673"},
                {"Amritsar", "religious,food,history", "80", "3", "31.6340", "74.8723"},
                {"Bandipur", "wildlife,nature,hidden", "52", "2", "11.6667", "76.6333"},
                {"North Goa", "beach,family,nightlife", "94", "4", "15.5181", "73.7623"}
        };
        for (String[] row : tags) {
            destinations.findByNameContainingIgnoreCaseOrRegionContainingIgnoreCase(row[0], row[0]).stream()
                    .filter(place -> place.getName().equalsIgnoreCase(row[0])).findFirst().ifPresent(place -> {
                        place.setTags(row[1]);
                        place.setPopularity(Integer.parseInt(row[2]));
                        place.setIdealDays(Integer.parseInt(row[3]));
                        place.setLatitude(Double.parseDouble(row[4]));
                        place.setLongitude(Double.parseDouble(row[5]));
                        destinations.save(place);
                    });
        }
    }

    private void seedStays(List<Destination> places, AccommodationRepository accommodations,
            AccommodationImageRepository images, RoomTypeRepository rooms, RoomAvailabilityRepository availability) {
        Destination coorg = findByName(places, "Coorg");
        Destination gokarna = findByName(places, "Gokarna");
        Destination hampi = findByName(places, "Hampi");
        Destination munnar = findByName(places, "Munnar");
        Destination jaipur = findByName(places, "Jaipur");
        Destination puducherry = findByName(places, "Puducherry");
        Destination rishikesh = findByName(places, "Rishikesh");
        Destination kochi = findByName(places, "Kochi");
        Destination amritsar = findByName(places, "Amritsar");
        Destination bandipur = findByName(places, "Bandipur");
        Destination goa = findByName(places, "North Goa");

        Accommodation coffeeResort = stay(accommodations, coorg, "Coffee Country Resort", "Resort",
                "A plantation resort with valley-view cottages, an infinity pool and guided estate walks.",
                "12th Mile, Madikeri–Mangaluru Road, Madikeri", "Madikeri", 12.4200, 75.7400, 6400, 5.0, 4.8,
                "wifi,breakfast,pool,restaurant,parking,family", "Free cancellation up to 72 hours before check-in.", true);
        images.save(new AccommodationImage(coffeeResort, IMG + "photo-1566073771259-6a8506099945" + IMG_PARAMS, "Resort entrance", 0));
        images.save(new AccommodationImage(coffeeResort, IMG + "photo-1542314831-068cd1dbfeeb" + IMG_PARAMS, "Valley-view cottage", 1));
        images.save(new AccommodationImage(coffeeResort, IMG + "photo-1571896349842-33c89424de2d" + IMG_PARAMS, "Poolside", 2));
        room(rooms, coffeeResort, "Garden View Cottage", 3, 12, 9, 6400, "AC, WiFi, Breakfast, Balcony", "King", 32);
        room(rooms, coffeeResort, "Valley View Suite", 4, 6, 4, 9200, "AC, WiFi, Breakfast, Bathtub, Balcony", "King", 48);

        Accommodation madikeriHomestay = stay(accommodations, coorg, "Madikeri Homestay", "Homestay",
                "A warm family-run homestay serving home-cooked Kodava meals near the town centre.",
                "Near Raja's Seat, Madikeri", "Madikeri", 12.4190, 75.7360, 2400, 4.0, 4.6,
                "wifi,breakfast,home-cooked,food,parking", "Free cancellation up to 48 hours before check-in.", false);
        images.save(new AccommodationImage(madikeriHomestay, IMG + "photo-1560448204-e02f11c3d0e2" + IMG_PARAMS, "Homestay exterior", 0));
        images.save(new AccommodationImage(madikeriHomestay, IMG + "photo-1505693416388-ac5ce068fe85" + IMG_PARAMS, "Cozy bedroom", 1));
        room(rooms, madikeriHomestay, "Standard Double", 2, 8, 6, 2400, "Ceiling fan, WiFi, Breakfast", "Double", 20);
        room(rooms, madikeriHomestay, "Family Room", 4, 4, 3, 3600, "Fan, WiFi, Breakfast, Extra bed", "Bunk + Double", 28);

        Accommodation coorgHostel = stay(accommodations, coorg, "Backpacker Hostel Coorg", "Hostel",
                "Budget-friendly dorm beds and private rooms with a campfire deck and traveller cafe.",
                "Kushalnagar Main Road, Coorg", "Kushalnagar", 12.4550, 75.9660, 850, 3.0, 4.2,
                "wifi,breakfast,cafe,budget", "Free cancellation up to 24 hours before check-in.", false);
        images.save(new AccommodationImage(coorgHostel, IMG + "photo-1555854877-bab0e564b8d5" + IMG_PARAMS, "Common lounge", 0));
        room(rooms, coorgHostel, "Dorm Bed", 1, 20, 16, 850, "WiFi, Locker, Shared bathroom", "Bunk", 4);
        room(rooms, coorgHostel, "Private Twin", 2, 6, 4, 1900, "WiFi, Private bathroom", "Twin", 14);

        Accommodation kudleVilla = stay(accommodations, gokarna, "Kudle Beach Villa", "Villa",
                "A private cliffside villa a short walk from Kudle beach, with an open-air shower and hammock deck.",
                "Kudle Beach Road, Gokarna", "Gokarna", 14.5460, 74.3160, 7200, 5.0, 4.7,
                "wifi,breakfast,beachfront,kitchen,parking", "Free cancellation up to 7 days before check-in.", true);
        images.save(new AccommodationImage(kudleVilla, IMG + "photo-1600585154340-be6161a56a0c" + IMG_PARAMS, "Villa exterior", 0));
        images.save(new AccommodationImage(kudleVilla, IMG + "photo-1600607687939-ce8a6c25118c" + IMG_PARAMS, "Living area", 1));
        room(rooms, kudleVilla, "Entire Villa (2 Bedrooms)", 4, 1, 1, 7200, "WiFi, Kitchen, Breakfast, Sea view", "2 King", 110);

        Accommodation omLodge = stay(accommodations, gokarna, "Om Beach Budget Lodge", "Budget Lodge",
                "Simple, clean rooms beside Om Beach with a rooftop cafe and beach shack access.",
                "Om Beach Road, Gokarna", "Gokarna", 14.5410, 74.3140, 1200, 2.0, 4.0,
                "wifi,budget,cafe,beachfront", "No refund within 48 hours of check-in.", false);
        images.save(new AccommodationImage(omLodge, IMG + "photo-1520250497591-112f2f40a3f4" + IMG_PARAMS, "Rooftop", 0));
        room(rooms, omLodge, "Basic Double", 2, 10, 8, 1200, "Fan, WiFi", "Double", 16);

        Accommodation hampiGuest = stay(accommodations, hampi, "Hampi Heritage Guest House", "Guest House",
                "Stone-walled guest house within walking distance of Virupaksha Temple and the bazaar.",
                "Hampi Bazaar, Hampi", "Hampi", 15.3350, 76.4600, 1800, 3.0, 4.4,
                "wifi,breakfast,family,parking", "Free cancellation up to 48 hours before check-in.", false);
        images.save(new AccommodationImage(hampiGuest, IMG + "photo-1618773928121-c32242e63f39" + IMG_PARAMS, "Guest house", 0));
        images.save(new AccommodationImage(hampiGuest, IMG + "photo-1611892440504-42a792e24d32" + IMG_PARAMS, "Room", 1));
        room(rooms, hampiGuest, "Heritage Double", 2, 8, 6, 1800, "AC, WiFi, Breakfast", "Double", 22);
        room(rooms, hampiGuest, "Temple View Family Room", 4, 4, 3, 2800, "AC, WiFi, Breakfast, Balcony", "Double + Bunk", 30);

        Accommodation munnarLuxury = stay(accommodations, munnar, "Tea Hills Luxury Stay", "Luxury Stay",
                "Cliff-edge luxury rooms overlooking tea estates, with spa service and a fine-dining restaurant.",
                "Chithirapuram, Munnar", "Munnar", 10.0889, 77.0595, 9800, 5.0, 4.9,
                "wifi,breakfast,spa,restaurant,pool,parking,family", "Free cancellation up to 72 hours before check-in.", true);
        images.save(new AccommodationImage(munnarLuxury, IMG + "photo-1582719478250-c89cae4dc85b" + IMG_PARAMS, "Suite", 0));
        images.save(new AccommodationImage(munnarLuxury, IMG + "photo-1590490360182-c33d57733427" + IMG_PARAMS, "Restaurant", 1));
        room(rooms, munnarLuxury, "Premier Tea View Room", 2, 8, 6, 9800, "AC, WiFi, Breakfast, Balcony", "King", 36);
        room(rooms, munnarLuxury, "Private Villa", 4, 3, 2, 14500, "AC, WiFi, Breakfast, Jacuzzi", "2 King", 70);

        Accommodation munnarHomestay = stay(accommodations, munnar, "Munnar Tea Garden Homestay", "Homestay",
                "A family-run homestay surrounded by cardamom and tea slopes, with home-cooked meals.",
                "Pothamedu, Munnar", "Munnar", 10.0830, 77.0440, 2200, 3.0, 4.5,
                "wifi,breakfast,home-cooked,food,parking,family", "Free cancellation up to 48 hours before check-in.", false);
        images.save(new AccommodationImage(munnarHomestay, IMG + "photo-1470770841072-f978cf4d019e" + IMG_PARAMS, "Homestay view", 0));
        room(rooms, munnarHomestay, "Garden Room", 2, 6, 5, 2200, "WiFi, Breakfast", "Double", 20);

        Accommodation jaipurHotel = stay(accommodations, jaipur, "Pink City Palace Hotel", "Hotel",
                "A heritage-style hotel in the Pink City with a rooftop restaurant and courtyard pool.",
                "MI Road, Jaipur", "Jaipur", 26.9124, 75.7873, 5600, 4.0, 4.7,
                "wifi,breakfast,restaurant,pool,family,parking", "Free cancellation up to 48 hours before check-in.", true);
        images.save(new AccommodationImage(jaipurHotel, IMG + "photo-1551882547-ff40c63fe5fa" + IMG_PARAMS, "Hotel facade", 0));
        images.save(new AccommodationImage(jaipurHotel, IMG + "photo-1445019980597-93fa8acb246c" + IMG_PARAMS, "Rooftop", 1));
        room(rooms, jaipurHotel, "Heritage Double", 2, 12, 9, 5600, "AC, WiFi, Breakfast", "Queen", 26);
        room(rooms, jaipurHotel, "Palace Suite", 3, 4, 3, 8900, "AC, WiFi, Breakfast, Bathtub", "King", 44);

        Accommodation pdyBoutique = stay(accommodations, puducherry, "White Town Boutique Hotel", "Hotel",
                "A French-colonial townhouse turned boutique hotel, a short walk from the Promenade.",
                "Rue Suffren, White Town, Puducherry", "White Town", 11.9416, 79.8083, 4800, 4.0, 4.6,
                "wifi,breakfast,cafe,romantic,restaurant", "Free cancellation up to 48 hours before check-in.", true);
        images.save(new AccommodationImage(pdyBoutique, IMG + "photo-1512917774080-9991f1c4c750" + IMG_PARAMS, "Hotel exterior", 0));
        images.save(new AccommodationImage(pdyBoutique, IMG + "photo-1560185007-cde436f6a4d0" + IMG_PARAMS, "Courtyard room", 1));
        room(rooms, pdyBoutique, "Colonial Double", 2, 8, 6, 4800, "AC, WiFi, Breakfast", "Queen", 24);

        Accommodation rishikeshResort = stay(accommodations, rishikesh, "Ganges Riverside Resort", "Resort",
                "A riverside resort offering river-view cottages and easy access to rafting pickups.",
                "Shivpuri, Rishikesh", "Rishikesh", 30.0869, 78.2676, 5200, 4.0, 4.5,
                "wifi,breakfast,restaurant,riverfront,adventure,parking", "Free cancellation up to 72 hours before check-in.", false);
        images.save(new AccommodationImage(rishikeshResort, IMG + "photo-1501117716987-c8e1ecb210d4" + IMG_PARAMS, "River view", 0));
        room(rooms, rishikeshResort, "River View Cottage", 2, 10, 7, 5200, "AC, WiFi, Breakfast", "Queen", 28);
        room(rooms, rishikeshResort, "Family Cottage", 4, 5, 4, 7200, "AC, WiFi, Breakfast, Extra bed", "2 Double", 42);

        Accommodation kochiHomestay = stay(accommodations, kochi, "Fort Kochi Homestay", "Homestay",
                "An art-filled homestay in Fort Kochi, minutes from the Chinese fishing nets and cafes.",
                "K.B. Jacob Road, Fort Kochi", "Fort Kochi", 9.9312, 76.2673, 2300, 3.0, 4.4,
                "wifi,breakfast,food,cafe", "Free cancellation up to 24 hours before check-in.", false);
        images.save(new AccommodationImage(kochiHomestay, IMG + "photo-1502005229762-cf1b2da7c5d6" + IMG_PARAMS, "Homestay", 0));
        room(rooms, kochiHomestay, "Standard Double", 2, 6, 5, 2300, "AC, WiFi, Breakfast", "Double", 22);

        Accommodation amritsarLodge = stay(accommodations, amritsar, "Golden Temple View Lodge", "Budget Lodge",
                "Simple rooms with a rooftop view of the Golden Temple and 24-hour check-in.",
                "Near Golden Temple, Amritsar", "Amritsar", 31.6340, 74.8723, 1100, 2.0, 4.1,
                "wifi,budget,temple-view,breakfast", "No refund within 24 hours of check-in.", false);
        images.save(new AccommodationImage(amritsarLodge, IMG + "photo-1522708323590-d24dbb6b0267" + IMG_PARAMS, "Lodge", 0));
        room(rooms, amritsarLodge, "Budget Double", 2, 12, 10, 1100, "Fan, WiFi", "Double", 16);

        Accommodation bandipurResort = stay(accommodations, bandipur, "Bandipur Jungle Resort", "Resort",
                "A forest resort near the tiger reserve with safari desk, bonfire nights and jungle-edge cottages.",
                "Mysuru–Ooty Road, Bandipur", "Bandipur", 11.6667, 76.6333, 7800, 4.0, 4.6,
                "wifi,breakfast,restaurant,safari,wildlife,pool,parking", "Free cancellation up to 7 days before check-in.", true);
        images.save(new AccommodationImage(bandipurResort, IMG + "photo-1520250497591-112f2f40a3f4" + IMG_PARAMS, "Jungle cottage", 0));
        images.save(new AccommodationImage(bandipurResort, IMG + "photo-1571896349842-33c89424de2d" + IMG_PARAMS, "Pool", 1));
        room(rooms, bandipurResort, "Jungle Cottage", 2, 8, 6, 7800, "AC, WiFi, Breakfast, Safari desk", "King", 34);

        Accommodation goaHotel = stay(accommodations, goa, "Candolim Family Hotel", "Hotel",
                "A family-friendly hotel a short walk from Candolim beach with a kids pool and buffet breakfast.",
                "Candolim Beach Road, North Goa", "Candolim", 15.5181, 73.7623, 5400, 4.0, 4.5,
                "wifi,breakfast,pool,family,restaurant,parking", "Free cancellation up to 48 hours before check-in.", true);
        images.save(new AccommodationImage(goaHotel, IMG + "photo-1571003123894-1f0594d2b5d9" + IMG_PARAMS, "Hotel pool", 0));
        images.save(new AccommodationImage(goaHotel, IMG + "photo-1566073771259-6a8506099945" + IMG_PARAMS, "Hotel", 1));
        room(rooms, goaHotel, "Deluxe Room", 2, 14, 11, 5400, "AC, WiFi, Breakfast, Balcony", "Queen", 30);
        room(rooms, goaHotel, "Family Suite", 4, 6, 5, 7900, "AC, WiFi, Breakfast, Kids pool access", "King + Sofa", 46);

        Accommodation pendingCamp = stay(accommodations, bandipur, "Riverside Eco Camp (Pending review)", "Budget Lodge",
                "A new eco-camp listing awaiting admin approval, with tents beside the Moyar river.",
                "Moyar Gorge Road, Bandipur", "Moyar", 11.6800, 76.6500, 1500, 2.0, 4.0,
                "tents,budget,nature,breakfast", "Free cancellation up to 24 hours before check-in.", false);
        pendingCamp.setStatus(Accommodation.STATUS_PENDING);
        accommodations.save(pendingCamp);

        for (Accommodation stay : accommodations.findAll()) {
            for (RoomType room : rooms.findByAccommodationId(stay.getId())) {
                for (int offset = 0; offset < 30; offset++) {
                    LocalDate date = LocalDate.now().plusDays(offset);
                    int free = room.getAvailableRooms();
                    if (date.getDayOfWeek() == DayOfWeek.SATURDAY && free > 0) free = free - 1;
                    availability.save(new RoomAvailability(room, date, free));
                }
            }
        }
    }

    private Accommodation stay(AccommodationRepository accommodations, Destination place, String name, String type,
            String description, String address, String locality, double lat, double lng, double price, double stars,
            double guestRating, String amenities, String cancellation, boolean featured) {
        return accommodations.save(new Accommodation(place, name, type, description, address, locality, lat, lng,
                price, stars, guestRating, amenities, "14:00", "11:00", cancellation, "+91-98765-43210",
                "stay@tripmate.ai", Accommodation.STATUS_APPROVED, featured));
    }

    private void room(RoomTypeRepository rooms, Accommodation stay, String name, int maxOccupancy, int totalRooms,
            int availableRooms, double price, String facilities, String bedType, Integer sizeSqm) {
        rooms.save(new RoomType(stay, name, maxOccupancy, totalRooms, availableRooms, price, facilities, bedType, sizeSqm));
    }

    private Destination findByName(List<Destination> places, String name) {
        return places.stream().filter(place -> place.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    private void seedTransport(List<Destination> places, TransportationRepository transport) {
        double originLat = 12.9716;
        double originLng = 77.5946;
        for (Destination place : places) {
            double lat = place.getLatitude() == null ? 20.0 : place.getLatitude();
            double lng = place.getLongitude() == null ? 78.0 : place.getLongitude();
            double distance = Math.max(40, Math.round(haversineKm(originLat, originLng, lat, lng)));
            transport.save(new Transportation(place, "Flight", "Bengaluru (BLR)", nearestAirport(place),
                    Math.max(2500, Math.round(distance * 8)), (int) Math.round(distance / 700 * 60 + 120),
                    distance, "Estimated flight time and fare from Bengaluru — confirm live schedules and fares."));
            transport.save(new Transportation(place, "Train", "Bengaluru City", nearestRail(place),
                    Math.max(300, Math.round(distance * 1.2)), (int) Math.round(distance / 55 * 60 + 30),
                    distance, "Typical rail estimate from Bengaluru; check IRCTC for actual trains and timings."));
            transport.save(new Transportation(place, "Bus", "Bengaluru (Majestic)", place.getName() + " Bus Stand",
                    Math.max(400, Math.round(distance * 2.2)), (int) Math.round(distance / 45 * 60),
                    distance, "Overnight or day bus estimate from Bengaluru; operators vary by season."));
            transport.save(new Transportation(place, "Car", "Bengaluru", place.getName(),
                    Math.max(1500, Math.round(distance * 12)), (int) Math.round(distance / 50 * 60),
                    distance, "Self-drive or cab estimate including fuel and tolls."));
        }
    }

    private String nearestAirport(Destination place) {
        String region = place.getRegion().toLowerCase();
        if (region.contains("kerala")) return "Kochi (COK)";
        if (region.contains("goa")) return "Goa (GOI)";
        if (region.contains("rajasthan")) return "Jaipur (JAI)";
        if (region.contains("punjab")) return "Amritsar (ATQ)";
        if (region.contains("uttarakhand")) return "Dehradun (DED)";
        if (region.contains("puducherry")) return "Chennai (MAA)";
        return "Mangaluru (IXE)";
    }

    private String nearestRail(Destination place) {
        String region = place.getRegion().toLowerCase();
        if (region.contains("kerala")) return "Ernakulam Junction";
        if (region.contains("goa")) return "Thivim";
        if (region.contains("rajasthan")) return "Jaipur Junction";
        if (region.contains("punjab")) return "Amritsar Junction";
        if (region.contains("uttarakhand")) return "Haridwar Junction";
        if (region.contains("puducherry")) return "Puducherry";
        if (place.getName().equalsIgnoreCase("Coorg")) return "Mysuru Junction";
        if (place.getName().equalsIgnoreCase("Gokarna") || place.getName().equalsIgnoreCase("Bandipur"))
            return "Kumta / Mysuru";
        return "Hosapete Junction";
    }

    private double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private void seedPointsOfInterest(List<Destination> places, PointOfInterestRepository pois) {
        for (Destination place : places) {
            double lat = place.getLatitude() == null ? 20.0 : place.getLatitude();
            double lng = place.getLongitude() == null ? 78.0 : place.getLongitude();
            String[] attractions = place.getAttractions().split(",");
            int index = 0;
            for (String attraction : attractions) {
                if (index >= 3) break;
                pois.save(new PointOfInterest(place, attraction.trim(), "Attraction",
                        place.getName() + ", " + place.getRegion(), lat + 0.01 * (index + 1), lng + 0.01 * (index + 1),
                        "Popular sightseeing spot in " + place.getName() + ".", null));
                index++;
            }
            pois.save(new PointOfInterest(place, place.getName() + " Local Kitchen", "Restaurant",
                    "Town centre, " + place.getName(), lat + 0.004, lng - 0.003,
                    "Regional thali and local specialties.", null));
            pois.save(new PointOfInterest(place, "Stay zone: " + place.getName(), "Hotel",
                    "Near " + place.getName() + " main market", lat - 0.002, lng + 0.002,
                    "Cluster of approved stays — see the Stays page for live availability.", null));
            pois.save(new PointOfInterest(place, place.getName() + " Main Market", "Shopping",
                    "Main bazaar, " + place.getName(), lat + 0.006, lng + 0.001,
                    "Local crafts, spices and souvenirs.", null));
            pois.save(new PointOfInterest(place, place.getName() + " Hospital", "Hospital",
                    "Hospital Road, " + place.getName(), lat - 0.01, lng - 0.01,
                    "Nearest 24-hour medical facility (confirm hours locally).", "108"));
            pois.save(new PointOfInterest(place, place.getName() + " Transport Stand", "Transport Station",
                    "Bus stand, " + place.getName(), lat + 0.008, lng - 0.006,
                    "Local buses and shared taxis.", null));
        }
    }

    private void seedEmergencyContacts(List<Destination> places, EmergencyContactRepository contacts) {
        for (Destination place : places) {
            contacts.save(new EmergencyContact(place, "Hospital", place.getName() + " District Hospital", "108",
                    "Hospital Road, " + place.getName(), "24-hour emergency care. Confirm nearest facility locally."));
            contacts.save(new EmergencyContact(place, "Police", place.getName() + " Police Station", "100",
                    "Station Road, " + place.getName(), "Report lost items or safety concerns."));
            contacts.save(new EmergencyContact(place, "Pharmacy", place.getName() + " City Pharmacy", null,
                    "Main bazaar, " + place.getName(), "Check opening hours locally."));
            contacts.save(new EmergencyContact(place, "Tourist Help", "National Tourist Helpline", "1363", null,
                    "National helpline for tourist assistance."));
        }
    }
}
