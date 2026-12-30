package com.tripmate.config;

import com.tripmate.entity.Destination;
import com.tripmate.repository.DestinationRepository;
import java.util.Objects;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class DataSeeder {
    @Bean
    @Order(1)
    CommandLineRunner seedDestinations(DestinationRepository destinations) {
        return args -> {
                        var existing = destinations.findAll();
                        if (!existing.isEmpty()) {
                                for (Destination destination : existing) {
                                        if (destination.getImageUrl().contains("photo-1591798274312-8f6c3d7c2f2d")) {
                                                destination.setImageUrl("https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1200&q=85");
                                                destinations.save(destination);
                                        } else if (destination.getImageUrl().contains("photo-1600100397608-f010a1bde2e8")) {
                                                destination.setImageUrl("https://images.unsplash.com/photo-1764426382158-6085212267ee?auto=format&fit=crop&w=1200&q=85");
                                                destinations.save(destination);
                                        }
                                }
                return;
                        }
            Destination[] seed = {
                    new Destination("Coorg", "Karnataka", "Mountains",
                            "Misty coffee estates, forest trails, and slow mornings in the Western Ghats.",
                            "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 7800, 4.9, true, "Abbey Falls, Raja's Seat, Madikeri Fort"),
                    new Destination("Gokarna", "Karnataka", "Beaches",
                            "A soulful coastal escape where palm-lined coves meet laid-back café culture.",
                            "https://images.unsplash.com/photo-1519046904884-53103b34b206?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 6200, 4.8, true, "Om Beach, Kudle Beach, Mahabaleshwar Temple"),
                    new Destination("Hampi", "Karnataka", "Historical",
                            "A surreal landscape of ancient stone temples, boulder hills, and river sunsets.",
                            "https://images.unsplash.com/photo-1764426382158-6085212267ee?auto=format&fit=crop&w=1200&q=85",
                            "November – February", 5600, 4.9, false, "Virupaksha Temple, Vittala Temple, Matanga Hill"),
                    new Destination("Munnar", "Kerala", "Nature",
                            "Endless tea gardens and highland air make room for a beautifully unhurried reset.",
                            "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=85",
                            "September – March", 8900, 4.8, false,
                            "Eravikulam National Park, Mattupetty Dam, Top Station"),
                    new Destination("Jaipur", "Rajasthan", "Historical",
                            "Rose-colored palaces, lively bazaars, and bold Rajasthani flavors in the Pink City.",
                            "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 9600, 4.7, false, "Amber Fort, Hawa Mahal, City Palace"),
                    new Destination("Puducherry", "Puducherry", "Romantic",
                            "French-colonial lanes, sea-facing promenades, and a gentle cafe-hopping rhythm.",
                            "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 7400, 4.6, true, "White Town, Promenade Beach, Auroville"),
                    new Destination("Rishikesh", "Uttarakhand", "Adventure",
                            "River rapids, Himalayan foothills, and restorative evenings beside the Ganges.",
                            "https://images.unsplash.com/photo-1581793745862-99fde7fa73d2?auto=format&fit=crop&w=1200&q=85",
                            "September – April", 6800, 4.7, false, "Lakshman Jhula, Neer Garh Waterfall, Triveni Ghat"),
                    new Destination("Kochi", "Kerala", "Culture",
                            "A layered harbor city of spice markets, art spaces, and backwater day trips.",
                            "https://images.unsplash.com/photo-1593693397690-362cb9666fc2?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 8100, 4.6, true,
                            "Fort Kochi, Mattancherry Palace, Chinese Fishing Nets"),
                    new Destination("Amritsar", "Punjab", "Religious",
                            "A moving cultural visit centered on the Golden Temple and the old city's generous food traditions.",
                            "https://images.unsplash.com/photo-1514222134-b57cbb8ce073?auto=format&fit=crop&w=1200&q=85",
                            "October – March", 7200, 4.8, false, "Golden Temple, Jallianwala Bagh, Wagah Border"),
                    new Destination("Bandipur", "Karnataka", "Wildlife",
                            "A quiet wildlife escape through teak forests, open grasslands, and elephant country.",
                            "https://images.unsplash.com/photo-1511497584788-876760111969?auto=format&fit=crop&w=1200&q=85",
                            "October – May", 8500, 4.7, true,
                            "Bandipur Tiger Reserve, Himavad Gopalaswamy Betta, Moyar Gorge"),
                    new Destination("North Goa", "Goa", "Family",
                            "A lively coastal break with easy beaches, heritage walks, and activities for every age.",
                            "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?auto=format&fit=crop&w=1200&q=85",
                                                        "November – February", 10500, 4.5, false, "Fort Aguada, Candolim Beach, Reis Magos Fort")
                        };
                        for (Destination destination : seed) {
                                destinations.save(Objects.requireNonNull(destination));
                        }
        };
    }
}
