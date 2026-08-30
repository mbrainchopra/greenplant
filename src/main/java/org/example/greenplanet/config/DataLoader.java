package org.example.greenplanet.config;

import org.example.greenplanet.entity.Plant;
import org.example.greenplanet.repository.PlantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final PlantRepository plantRepository;

    public DataLoader(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        if (plantRepository.count() >= 100) {
            return;
        }

        Path imageDirectory =
                Paths.get("uploads", "plants");

        Files.createDirectories(imageDirectory);

        String[][] plants = {

                {"Neem", "Azadirachta indica", "Chennai", "3 Years", "Air purification and medicinal benefits", "A useful evergreen tree known for its medicinal properties.", "500", "120"},
                {"Mango", "Mangifera indica", "Madurai", "4 Years", "Provides nutritious fruits and shade", "A popular tropical fruit tree with delicious mangoes.", "750", "150"},
                {"Banyan", "Ficus benghalensis", "Coimbatore", "8 Years", "Provides shade and supports biodiversity", "A large native tree with extensive aerial roots.", "1200", "300"},
                {"Peepal", "Ficus religiosa", "Trichy", "6 Years", "Improves air quality and supports wildlife", "A sacred and long-lived tree with heart-shaped leaves.", "900", "250"},
                {"Guava", "Psidium guajava", "Salem", "3 Years", "Produces vitamin-rich fruits", "A small tropical fruit tree that grows quickly.", "600", "130"},
                {"Coconut", "Cocos nucifera", "Kanyakumari", "5 Years", "Provides food and useful natural products", "A tropical palm producing coconuts throughout the year.", "1000", "250"},
                {"Jackfruit", "Artocarpus heterophyllus", "Thanjavur", "5 Years", "Produces nutritious fruits", "A large tropical tree producing one of the world's largest fruits.", "900", "200"},
                {"Drumstick", "Moringa oleifera", "Dindigul", "2 Years", "Nutritional and medicinal benefits", "A fast-growing tree with highly nutritious leaves and pods.", "450", "100"},
                {"Amla", "Phyllanthus emblica", "Erode", "4 Years", "Rich in vitamin C", "A medicinal fruit tree commonly used in traditional remedies.", "650", "140"},
                {"Tamarind", "Tamarindus indica", "Karur", "7 Years", "Provides fruits and shade", "A long-lived tree producing sour and nutritious fruits.", "850", "220"},

                {"Teak", "Tectona grandis", "Salem", "10 Years", "Provides valuable timber and shade", "A large deciduous tree famous for high-quality timber.", "1500", "350"},
                {"Rosewood", "Dalbergia latifolia", "Nilgiris", "9 Years", "Supports biodiversity and provides timber", "A valuable hardwood tree native to the Indian subcontinent.", "1400", "320"},
                {"Indian Gooseberry", "Phyllanthus emblica", "Chennai", "3 Years", "Medicinal and nutritional benefits", "A small tree producing antioxidant-rich fruits.", "550", "110"},
                {"Pomegranate", "Punica granatum", "Madurai", "3 Years", "Produces antioxidant-rich fruits", "A fruit-bearing shrub adapted to warm climates.", "700", "100"},
                {"Lemon", "Citrus limon", "Tirunelveli", "2 Years", "Provides vitamin C and fresh fruits", "A small evergreen citrus tree producing aromatic fruits.", "450", "90"},
                {"Orange", "Citrus sinensis", "Dindigul", "3 Years", "Produces vitamin-rich fruits", "A popular citrus tree producing sweet oranges.", "650", "120"},
                {"Papaya", "Carica papaya", "Coimbatore", "1 Year", "Produces nutritious fruits", "A fast-growing tropical plant with nutritious fruits.", "400", "90"},
                {"Banana", "Musa acuminata", "Thanjavur", "1 Year", "Provides nutritious fruits", "A tropical plant widely cultivated for its edible fruit.", "350", "80"},
                {"Custard Apple", "Annona squamosa", "Madurai", "3 Years", "Produces sweet nutritious fruits", "A small tropical tree producing sweet custard apples.", "600", "110"},
                {"Sapota", "Manilkara zapota", "Salem", "4 Years", "Produces sweet fruits", "An evergreen fruit tree producing sweet sapodilla fruits.", "700", "130"},

                {"Ashoka", "Saraca asoca", "Chennai", "5 Years", "Medicinal and ornamental benefits", "A beautiful evergreen tree with attractive flowers.", "800", "180"},
                {"Gulmohar", "Delonix regia", "Coimbatore", "5 Years", "Provides shade and beautiful flowers", "A striking ornamental tree famous for bright red flowers.", "850", "190"},
                {"Rain Tree", "Samanea saman", "Chennai", "8 Years", "Provides extensive shade", "A large canopy tree commonly planted along roads.", "1100", "280"},
                {"Copperpod", "Peltophorum pterocarpum", "Madurai", "6 Years", "Provides shade and supports biodiversity", "A flowering avenue tree with yellow blossoms.", "900", "230"},
                {"Indian Beech", "Pongamia pinnata", "Trichy", "6 Years", "Supports soil health and biodiversity", "A hardy native tree with useful seeds and flowers.", "800", "200"},
                {"Arjun", "Terminalia arjuna", "Thanjavur", "7 Years", "Medicinal and ecological benefits", "A large tree commonly found near rivers and wetlands.", "950", "240"},
                {"Mahogany", "Swietenia mahagoni", "Salem", "9 Years", "Provides timber and shade", "A large evergreen tree valued for its durable wood.", "1300", "300"},
                {"Silver Oak", "Grevillea robusta", "Nilgiris", "8 Years", "Provides shade and supports biodiversity", "A tall evergreen tree with attractive fern-like foliage.", "1100", "280"},
                {"Eucalyptus", "Eucalyptus globulus", "Nilgiris", "7 Years", "Supports soil and environmental health", "A fast-growing evergreen tree with aromatic leaves.", "900", "260"},
                {"Acacia", "Acacia nilotica", "Ramanathapuram", "6 Years", "Supports soil conservation", "A hardy tree adapted to dry regions.", "750", "180"},

                {"Tecoma", "Tecoma stans", "Chennai", "3 Years", "Ornamental and pollinator benefits", "A flowering shrub with bright yellow trumpet-shaped flowers.", "450", "100"},
                {"Hibiscus", "Hibiscus rosa-sinensis", "Madurai", "2 Years", "Supports pollinators and has ornamental value", "A flowering plant with large colorful flowers.", "300", "70"},
                {"Bougainvillea", "Bougainvillea glabra", "Coimbatore", "3 Years", "Ornamental and drought tolerant", "A colorful climbing plant suitable for warm climates.", "350", "100"},
                {"Jasmine", "Jasminum sambac", "Madurai", "2 Years", "Fragrant flowers and ornamental value", "A fragrant flowering plant widely grown in South India.", "300", "60"},
                {"Rose", "Rosa indica", "Ooty", "2 Years", "Supports pollinators and beautifies gardens", "A popular flowering plant with fragrant colorful flowers.", "300", "70"},
                {"Marigold", "Tagetes erecta", "Coimbatore", "1 Year", "Supports pollinators and ornamental value", "A bright flowering plant commonly grown in gardens.", "250", "50"},
                {"Sunflower", "Helianthus annuus", "Salem", "1 Year", "Supports pollinators and produces seeds", "A fast-growing flowering plant known for large yellow flowers.", "250", "80"},
                {"Lotus", "Nelumbo nucifera", "Thanjavur", "2 Years", "Supports aquatic ecosystems", "A beautiful aquatic plant with large flowers.", "400", "60"},
                {"Water Lily", "Nymphaea alba", "Chennai", "2 Years", "Supports aquatic biodiversity", "An aquatic flowering plant with floating leaves.", "350", "50"},
                {"Plumeria", "Plumeria rubra", "Puducherry", "4 Years", "Ornamental and fragrant flowers", "A tropical flowering tree with fragrant flowers.", "550", "130"},

                {"Tecoma Yellow", "Tecoma stans", "Trichy", "3 Years", "Pollinator friendly flowering plant", "A hardy flowering ornamental shrub.", "400", "90"},
                {"Crape Myrtle", "Lagerstroemia indica", "Chennai", "4 Years", "Provides flowers and shade", "A small ornamental tree with colorful flowers.", "600", "120"},
                {"Golden Shower", "Cassia fistula", "Madurai", "6 Years", "Supports pollinators and biodiversity", "India's famous flowering tree with golden flower clusters.", "850", "200"},
                {"Indian Coral Tree", "Erythrina variegata", "Coimbatore", "7 Years", "Supports birds and pollinators", "A flowering tree with bright red blossoms.", "800", "220"},
                {"Flame Tree", "Brachychiton acerifolius", "Chennai", "8 Years", "Provides shade and ornamental value", "A large ornamental tree with striking flowers.", "1200", "260"},
                {"African Tulip", "Spathodea campanulata", "Salem", "7 Years", "Provides shade and flowers", "A tropical ornamental tree with large orange flowers.", "1000", "240"},
                {"Bottlebrush", "Callistemon citrinus", "Ooty", "3 Years", "Supports nectar-feeding birds", "A flowering shrub with distinctive brush-like flowers.", "500", "100"},
                {"Tabebuia", "Handroanthus heptaphyllus", "Coimbatore", "6 Years", "Beautiful flowering and shade", "An ornamental flowering tree with vibrant blooms.", "900", "200"},
                {"Jacaranda", "Jacaranda mimosifolia", "Bangalore", "7 Years", "Provides shade and flowers", "A beautiful tree with purple-blue flowers.", "1000", "240"},
                {"Cassia", "Cassia siamea", "Chennai", "6 Years", "Shade and biodiversity benefits", "A hardy flowering tree suitable for tropical climates.", "750", "190"},

                {"Bamboo", "Bambusa vulgaris", "Coimbatore", "3 Years", "Carbon absorption and soil conservation", "A fast-growing grass useful for many environmental purposes.", "500", "180"},
                {"Sandalwood", "Santalum album", "Mysore", "8 Years", "Aromatic and ecological value", "A valuable aromatic tree native to India.", "1800", "220"},
                {"Indian Laurel", "Terminalia elliptica", "Salem", "8 Years", "Provides shade and supports wildlife", "A large native tree with broad leaves.", "1000", "270"},
                {"Karanja", "Pongamia pinnata", "Chennai", "5 Years", "Supports soil and biodiversity", "A hardy native tree suitable for roadside planting.", "700", "180"},
                {"Neem Mini", "Azadirachta indica", "Trichy", "2 Years", "Air purification and medicinal value", "A young neem plant suitable for home gardens.", "400", "80"},
                {"Mango Mini", "Mangifera indica", "Salem", "2 Years", "Fruit production and shade", "A young mango plant ready for long-term growth.", "550", "90"},
                {"Guava Mini", "Psidium guajava", "Madurai", "2 Years", "Fruit production and nutrition", "A young guava plant suitable for gardens.", "450", "80"},
                {"Amla Mini", "Phyllanthus emblica", "Chennai", "2 Years", "Vitamin-rich fruit production", "A young medicinal fruit plant.", "450", "75"},
                {"Tamarind Mini", "Tamarindus indica", "Karur", "3 Years", "Fruit and shade benefits", "A young tamarind tree with long-term growth potential.", "550", "100"},
                {"Jackfruit Mini", "Artocarpus heterophyllus", "Thanjavur", "3 Years", "Fruit and biodiversity benefits", "A young jackfruit tree suitable for tropical gardens.", "600", "110"},

                {"Fig", "Ficus carica", "Ooty", "3 Years", "Produces nutritious fruits", "A fruit-bearing tree adapted to suitable climates.", "650", "120"},
                {"Mulberry", "Morus alba", "Coimbatore", "3 Years", "Supports silkworm cultivation and biodiversity", "A useful fruit and foliage-producing tree.", "500", "110"},
                {"Ber", "Ziziphus mauritiana", "Ramanathapuram", "4 Years", "Fruit and drought tolerance", "A hardy fruit tree suitable for dry regions.", "550", "130"},
                {"Karonda", "Carissa carandas", "Madurai", "3 Years", "Produces edible fruits and supports wildlife", "A thorny evergreen shrub producing small fruits.", "400", "90"},
                {"Star Fruit", "Averrhoa carambola", "Coimbatore", "3 Years", "Produces nutritious fruits", "A tropical fruit tree producing star-shaped fruits.", "600", "110"},
                {"Avocado", "Persea americana", "Ooty", "4 Years", "Produces nutritious fruits", "A fruit tree valued for nutrient-rich avocado fruits.", "900", "150"},
                {"Papaya Red", "Carica papaya", "Salem", "1 Year", "Nutritious fruit production", "A fast-growing papaya variety.", "400", "90"},
                {"Banana Grand", "Musa paradisiaca", "Thanjavur", "1 Year", "Food production and soil cover", "A productive tropical banana plant.", "350", "100"},
                {"Dragon Fruit", "Selenicereus undatus", "Coimbatore", "2 Years", "Produces nutritious fruits", "A climbing cactus producing colorful dragon fruits.", "700", "90"},
                {"Passion Fruit", "Passiflora edulis", "Ooty", "2 Years", "Fruit production and pollinator support", "A climbing vine producing aromatic fruits.", "550", "80"},

                {"Curry Leaf", "Murraya koenigii", "Chennai", "2 Years", "Culinary and medicinal benefits", "An aromatic plant widely used in Indian cuisine.", "300", "70"},
                {"Tulsi", "Ocimum tenuiflorum", "Madurai", "1 Year", "Medicinal and aromatic benefits", "A popular medicinal herb traditionally grown in homes.", "200", "40"},
                {"Aloe Vera", "Aloe vera", "Chennai", "1 Year", "Skin and medicinal benefits", "A succulent plant widely used for traditional remedies.", "250", "45"},
                {"Mint", "Mentha spicata", "Coimbatore", "1 Year", "Culinary and aromatic benefits", "A fragrant herb commonly used in food and beverages.", "180", "30"},
                {"Lemongrass", "Cymbopogon citratus", "Madurai", "1 Year", "Aromatic and culinary benefits", "An aromatic grass used in food and herbal preparations.", "200", "50"},
                {"Ginger", "Zingiber officinale", "Erode", "1 Year", "Culinary and medicinal benefits", "A popular spice plant with medicinal uses.", "220", "45"},
                {"Turmeric", "Curcuma longa", "Erode", "1 Year", "Medicinal and culinary benefits", "A rhizomatous plant producing turmeric used in cooking.", "220", "40"},
                {"Ashwagandha", "Withania somnifera", "Madurai", "1 Year", "Traditional medicinal benefits", "A medicinal herb used in traditional wellness practices.", "250", "50"},
                {"Brahmi", "Bacopa monnieri", "Chennai", "1 Year", "Traditional medicinal benefits", "A small medicinal herb commonly grown in moist areas.", "220", "30"},
                {"Vetiver", "Chrysopogon zizanioides", "Trichy", "2 Years", "Soil conservation and aromatic benefits", "A grass with deep roots useful for soil conservation.", "300", "80"},

                {"Areca Palm", "Areca catechu", "Coimbatore", "4 Years", "Ornamental and environmental benefits", "A tropical palm commonly grown in gardens.", "700", "180"},
                {"Date Palm", "Phoenix dactylifera", "Ramanathapuram", "5 Years", "Fruit production and shade", "A palm tree adapted to warm and dry climates.", "900", "200"},
                {"Palmyra Palm", "Borassus flabellifer", "Thoothukudi", "8 Years", "Supports rural livelihoods and biodiversity", "A culturally important palm native to South India.", "1000", "280"},
                {"Royal Palm", "Roystonea regia", "Chennai", "6 Years", "Ornamental and shade benefits", "A tall ornamental palm used in landscapes.", "1100", "300"},
                {"Foxtail Palm", "Wodyetia bifurcata", "Coimbatore", "5 Years", "Ornamental landscape value", "An attractive palm with distinctive foliage.", "900", "220"},
                {"Fan Palm", "Livistona chinensis", "Chennai", "4 Years", "Ornamental and environmental value", "A decorative palm with fan-shaped leaves.", "650", "170"},
                {"Bamboo Palm", "Chamaedorea seifrizii", "Bangalore", "3 Years", "Indoor air quality and ornamental value", "A compact palm suitable for indoor and outdoor spaces.", "500", "100"},
                {"Areca Golden", "Dypsis lutescens", "Chennai", "3 Years", "Air purification and ornamental value", "A popular ornamental palm with golden-green stems.", "550", "120"},
                {"Date Palm Mini", "Phoenix dactylifera", "Madurai", "3 Years", "Fruit and ornamental benefits", "A young date palm suitable for gardens.", "650", "100"},
                {"Coconut Mini", "Cocos nucifera", "Kanyakumari", "2 Years", "Food and environmental benefits", "A young coconut palm suitable for tropical regions.", "550", "100"},

                {"Christmas Tree", "Araucaria heterophylla", "Ooty", "4 Years", "Ornamental and air quality benefits", "An attractive evergreen ornamental tree.", "750", "160"},
                {"Norfolk Pine", "Araucaria heterophylla", "Kodaikanal", "5 Years", "Ornamental environmental value", "A symmetrical evergreen tree used as an ornamental plant.", "850", "190"},
                {"Cypress", "Cupressus sempervirens", "Ooty", "6 Years", "Wind protection and ornamental value", "A narrow evergreen tree used in landscapes.", "900", "220"},
                {"Pine", "Pinus roxburghii", "Ooty", "7 Years", "Supports mountain ecosystems", "A coniferous tree found in Indian hill regions.", "1000", "250"},
                {"Deodar", "Cedrus deodara", "Kodaikanal", "8 Years", "Supports biodiversity and soil conservation", "A majestic evergreen conifer.", "1200", "280"},
                {"Silver Fir", "Abies pindrow", "Ooty", "7 Years", "Supports mountain biodiversity", "An evergreen conifer found in Himalayan regions.", "1100", "250"},
                {"Spruce", "Picea smithiana", "Ooty", "7 Years", "Supports forest ecosystems", "A coniferous evergreen tree.", "1050", "240"},
                {"Juniper", "Juniperus indica", "Ooty", "5 Years", "Supports mountain biodiversity", "An evergreen shrub or small tree.", "800", "150"},
                {"Cedar", "Cedrus libani", "Kodaikanal", "8 Years", "Provides habitat and shade", "A long-lived evergreen conifer.", "1200", "270"},
                {"Fir", "Abies spectabilis", "Ooty", "7 Years", "Supports forest ecosystems", "A high-altitude evergreen conifer.", "1100", "250"}

        };

        int inserted = 0;

        for (String[] data : plants) {

            if (plantRepository.count() >= 100) {
                break;
            }

            Plant plant = new Plant();

            plant.setName(data[0]);
            plant.setScientificName(data[1]);
            plant.setLocation(data[2]);
            plant.setAge(data[3]);
            plant.setBenefits(data[4]);
            plant.setDescription(data[5]);
            plant.setAdoptionAmount(
                    Double.parseDouble(data[6])
            );
            plant.setHeight(
                    Double.parseDouble(data[7])
            );
            plant.setStatus("AVAILABLE");

            String safeName =
                    data[0]
                            .toLowerCase()
                            .replaceAll("[^a-z0-9]+", "-");

            String fileName =
                    safeName + "-" + (inserted + 1) + ".svg";

            String imagePath =
                    "plants/" + fileName;

            Path imageFile =
                    imageDirectory.resolve(fileName);

            createPlantImage(
                    imageFile,
                    data[0]
            );

            plant.setImage(imagePath);

            plantRepository.save(plant);

            inserted++;
        }

        System.out.println(
                "======================================"
        );

        System.out.println(
                "GREEN PLANET SAMPLE DATA"
        );

        System.out.println(
                "Plants inserted: " + inserted
        );

        System.out.println(
                "Plant images created: " + inserted
        );

        System.out.println(
                "======================================"
        );
    }

    private void createPlantImage(
            Path file,
            String plantName) throws Exception {

        String svg =
                """
                <svg xmlns="http://www.w3.org/2000/svg"
                     width="800"
                     height="500"
                     viewBox="0 0 800 500">
    
                    <defs>
                        <linearGradient id="bg"
                                        x1="0"
                                        y1="0"
                                        x2="1"
                                        y2="1">
    
                            <stop offset="0%%"
                                  stop-color="#dcfce7"/>
    
                            <stop offset="100%%"
                                  stop-color="#bbf7d0"/>
    
                        </linearGradient>
                    </defs>
    
                    <rect width="800"
                          height="500"
                          fill="url(#bg)"/>
    
                    <circle cx="400"
                            cy="205"
                            r="125"
                            fill="#86efac"
                            opacity="0.35"/>
    
                    <rect x="370"
                          y="260"
                          width="60"
                          height="150"
                          rx="12"
                          fill="#92400e"/>
    
                    <ellipse cx="330"
                             cy="230"
                             rx="85"
                             ry="45"
                             fill="#15803d"/>
    
                    <ellipse cx="470"
                             cy="230"
                             rx="85"
                             ry="45"
                             fill="#16a34a"/>
    
                    <ellipse cx="400"
                             cy="175"
                             rx="90"
                             ry="50"
                             fill="#22c55e"/>
    
                    <ellipse cx="350"
                             cy="145"
                             rx="65"
                             ry="40"
                             fill="#4ade80"/>
    
                    <ellipse cx="450"
                             cy="145"
                             rx="65"
                             ry="40"
                             fill="#4ade80"/>
    
                    <text x="400"
                          y="465"
                          text-anchor="middle"
                          font-family="Arial"
                          font-size="32"
                          font-weight="bold"
                          fill="#14532d">
                        PLANT_NAME
                    </text>
    
                </svg>
                """
                        .replace("%%", "%")
                        .replace("PLANT_NAME", plantName);

        Files.write(
                file,
                svg.getBytes(StandardCharsets.UTF_8)
        );
    }
}