import java.util.*;

public class Word {

    public static List<String> fruitList = Arrays.asList(
            "APPLE","MANGO","BANANA","JACKFRUIT","LEMON","ORANGE","PINEAPPLE",
            "MELON","PAPAYA","CHERRY","PEACH","LITCHI","GRAPES","BERRIES",
            "WATERMELON","CHEEKU","LIME","BLUEBERRY","STRAWBERRY","COCONUT"
    );

    public static List<String> vegList = Arrays.asList(
            "CARROT","BROCCOLI","ASPARAGUS","CAULIFLOWER","CORN","CUCUMBER",
            "LETTUCE","MUSHROOMS","PUMPKIN","BEETROOT","PEAS","ZUCCHINI",
            "RADISH","CABBAGE","CHILI","GARLIC","POTATO","TOMATO","ONION"
    );

    public static List<String> carList = Arrays.asList(
            "BALENO","SWIFT","ALTO","CIAZ","VENUE","CRETA","SANTRO",
            "VERNA","XUV500","NANO","TIAGO","HARRIER","FORTUNER",
            "KWID","SELTOS","AMAZE","JAZZ","MUSTANG","POLO"
    );

    public static List<String> cricketList = Arrays.asList(
            "SACHIN","KOHLI","DHONI","ROHIT","BUMRAH","JADEJA","ASHWIN",
            "GAYLE","PONTING","WARNE","STOKES","BABAR","WILLIAMSON",
            "SMITH","WARNER","CUMMINS","STARC","PANT","HARDIK","SHAMI"
    );

    public static Map<String, String> hintsMap = new HashMap<>();

    public static boolean isSolved(String answer, Set<Character> guessedLetters) {
        for (char character : answer.toCharArray()) {
            if (Character.isLetter(character)
                    && !guessedLetters.contains(Character.toUpperCase(character))) {
                return false;
            }
        }
        return true;
    }

    static {
        hintsMap.put("APPLE", "Keeps the doctor away");
        hintsMap.put("MANGO", "King of fruits in India");
        hintsMap.put("BANANA", "Long yellow fruit");
        hintsMap.put("JACKFRUIT", "Large spiky tropical fruit");
        hintsMap.put("LEMON", "Sour yellow citrus fruit");
        hintsMap.put("ORANGE", "Citrus fruit rich in vitamin C");
        hintsMap.put("PINEAPPLE", "Tropical fruit with a crown");
        hintsMap.put("MELON", "Sweet, juicy summer fruit");
        hintsMap.put("PAPAYA", "Orange flesh with black seeds");
        hintsMap.put("CHERRY", "Small red fruit, often on cakes");
        hintsMap.put("PEACH", "Soft fuzzy fruit with a pit");
        hintsMap.put("LITCHI", "Small juicy fruit with rough red skin");
        hintsMap.put("GRAPES", "Used to make raisins and wine");
        hintsMap.put("BERRIES", "Small juicy fruits in clusters");
        hintsMap.put("WATERMELON", "Big green fruit with red pulp");
        hintsMap.put("CHEEKU", "Brown sweet fruit also called sapodilla");
        hintsMap.put("LIME", "Small green citrus fruit");
        hintsMap.put("BLUEBERRY", "Tiny blue fruit rich in antioxidants");
        hintsMap.put("STRAWBERRY", "A red fruit with tiny seeds on its skin");
        hintsMap.put("COCONUT", "A tropical fruit with a hard shell");
        hintsMap.put("BALENO", "Popular premium hatchback by Maruti");
        hintsMap.put("SWIFT", "Sporty and famous Maruti hatchback");
        hintsMap.put("ALTO", "Budget-friendly small city car");
        hintsMap.put("CIAZ", "Maruti midsize sedan");
        hintsMap.put("VENUE", "Compact SUV from Hyundai");
        hintsMap.put("CRETA", "Best-selling Hyundai SUV");
        hintsMap.put("SANTRO", "Tall-boy hatchback from Hyundai");
        hintsMap.put("VERNA", "Hyundai sedan known for features");
        hintsMap.put("XUV500", "Mahindra SUV with bold design");
        hintsMap.put("NANO", "Tata's once most affordable car");
        hintsMap.put("TIAGO", "Tata hatchback with a 4-star safety image");
        hintsMap.put("HARRIER", "Tata SUV inspired by Land Rover platform");
        hintsMap.put("FORTUNER", "Toyota full-size premium SUV");
        hintsMap.put("KWID", "Renault compact crossover-style hatchback");
        hintsMap.put("SELTOS", "Feature-loaded compact SUV by Kia");
        hintsMap.put("AMAZE", "Honda compact sedan");
        hintsMap.put("JAZZ", "Honda hatchback known for cabin space");
        hintsMap.put("MUSTANG", "Iconic American muscle car by Ford");
        hintsMap.put("POLO", "Volkswagen hatchback known for build quality");
        hintsMap.put("CARROT", "Orange root vegetable good for eyes");
        hintsMap.put("BROCCOLI", "Green vegetable that looks like tiny trees");
        hintsMap.put("ASPARAGUS", "Long green spears often grilled");
        hintsMap.put("CAULIFLOWER", "White flower-like vegetable");
        hintsMap.put("CORN", "Yellow kernels on a cob");
        hintsMap.put("CUCUMBER", "Cool green vegetable used in salads");
        hintsMap.put("LETTUCE", "Leafy base of many salads");
        hintsMap.put("MUSHROOMS", "Fungi often used on pizza");
        hintsMap.put("PUMPKIN", "Large orange vegetable used at Halloween");
        hintsMap.put("BEETROOT", "Deep red root vegetable");
        hintsMap.put("PEAS", "Small green round seeds in pods");
        hintsMap.put("ZUCCHINI", "Green summer squash");
        hintsMap.put("RADISH", "Crunchy root, often red and white");
        hintsMap.put("CABBAGE", "Layered leafy vegetable used in slaw");
        hintsMap.put("CHILI", "Spicy pepper used to add heat");
        hintsMap.put("GARLIC", "Strong-smelling bulb used in seasoning");
        hintsMap.put("POTATO", "Starchy vegetable used for fries");
        hintsMap.put("TOMATO", "Red juicy salad ingredient");
        hintsMap.put("ONION", "Layered bulb that can make you cry");

        // Cricket Players
        hintsMap.put("SACHIN", "God of Cricket, Master Blaster");
        hintsMap.put("KOHLI", "Chase Master, former Indian captain");
        hintsMap.put("DHONI", "Captain Cool, famous for helicopter shot");
        hintsMap.put("ROHIT", "Hitman known for double centuries in ODIs");
        hintsMap.put("BUMRAH", "Indian fast bowler with unique action");
        hintsMap.put("JADEJA", "Sir in fielding, all-rounder from Saurashtra");
        hintsMap.put("ASHWIN", "Indian off-spinner with 500+ Test wickets");
        hintsMap.put("GAYLE", "Universe Boss, king of sixes");
        hintsMap.put("PONTING", "Australian captain, great batsman");
        hintsMap.put("WARNE", "Legendary Australian leg-spinner");
        hintsMap.put("STOKES", "English all-rounder, 2019 WC hero");
        hintsMap.put("BABAR", "Pakistan's modern-day batting king");
        hintsMap.put("WILLIAMSON", "New Zealand captain, classy batsman");
        hintsMap.put("SMITH", "Australian batsman, master of Ashes");
        hintsMap.put("WARNER", "Explosive Australian opener");
        hintsMap.put("CUMMINS", "Australian captain and fast bowler");
        hintsMap.put("STARC", "Left-arm fast bowler from Australia");
        hintsMap.put("PANT", "Young Indian keeper known for bold batting");
        hintsMap.put("HARDIK", "Indian all-rounder, big hitter");
        hintsMap.put("SHAMI", "Indian swing bowler with deadly yorkers");

    }
}
