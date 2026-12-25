const WORDS = {
  fruits: [
    ['APPLE', 'Keeps the doctor away'], ['MANGO', 'King of fruits in India'], ['BANANA', 'Long yellow fruit'],
    ['JACKFRUIT', 'Large spiky tropical fruit'], ['LEMON', 'Sour yellow citrus fruit'], ['ORANGE', 'Citrus fruit rich in vitamin C'],
    ['PINEAPPLE', 'Tropical fruit with a crown'], ['MELON', 'Sweet, juicy summer fruit'], ['PAPAYA', 'Orange flesh with black seeds'],
    ['CHERRY', 'Small red fruit, often on cakes'], ['PEACH', 'Soft fuzzy fruit with a pit'], ['LITCHI', 'Small juicy fruit with rough red skin'],
    ['GRAPES', 'Used to make raisins and wine'], ['BERRIES', 'Small juicy fruits in clusters'], ['WATERMELON', 'Big green fruit with red pulp'],
    ['CHEEKU', 'Brown sweet fruit also called sapodilla'], ['LIME', 'Small green citrus fruit'], ['BLUEBERRY', 'Tiny blue fruit rich in antioxidants'],
    ['STRAWBERRY', 'A red fruit with tiny seeds on its skin'], ['COCONUT', 'A tropical fruit with a hard shell']
  ],
  vegetables: [
    ['CARROT', 'Orange root vegetable good for eyes'], ['BROCCOLI', 'Green vegetable that looks like tiny trees'], ['ASPARAGUS', 'Long green spears often grilled'],
    ['CAULIFLOWER', 'White flower-like vegetable'], ['CORN', 'Yellow kernels on a cob'], ['CUCUMBER', 'Cool green vegetable used in salads'],
    ['LETTUCE', 'Leafy base of many salads'], ['MUSHROOMS', 'Fungi often used on pizza'], ['PUMPKIN', 'Large orange vegetable used at Halloween'],
    ['BEETROOT', 'Deep red root vegetable'], ['PEAS', 'Small green round seeds in pods'], ['ZUCCHINI', 'Green summer squash'],
    ['RADISH', 'Crunchy root, often red and white'], ['CABBAGE', 'Layered leafy vegetable used in slaw'], ['CHILI', 'Spicy pepper used to add heat'],
    ['GARLIC', 'Strong-smelling bulb used in seasoning'], ['POTATO', 'Starchy vegetable used for fries'], ['TOMATO', 'Red juicy salad ingredient'], ['ONION', 'Layered bulb that can make you cry']
  ],
  cars: [
    ['BALENO', 'Popular premium hatchback by Maruti'], ['SWIFT', 'Sporty and famous Maruti hatchback'], ['ALTO', 'Budget-friendly small city car'], ['CIAZ', 'Maruti midsize sedan'],
    ['VENUE', 'Compact SUV from Hyundai'], ['CRETA', 'Best-selling Hyundai SUV'], ['SANTRO', 'Tall-boy hatchback from Hyundai'], ['VERNA', 'Hyundai sedan known for features'],
    ['XUV500', 'Mahindra SUV with bold design'], ['NANO', "Tata's once most affordable car"], ['TIAGO', 'Tata hatchback with a 4-star safety image'], ['HARRIER', 'Tata SUV inspired by Land Rover platform'],
    ['FORTUNER', 'Toyota full-size premium SUV'], ['KWID', 'Renault compact crossover-style hatchback'], ['SELTOS', 'Feature-loaded compact SUV by Kia'], ['AMAZE', 'Honda compact sedan'],
    ['JAZZ', 'Honda hatchback known for cabin space'], ['MUSTANG', 'Iconic American muscle car by Ford'], ['POLO', 'Volkswagen hatchback known for build quality']
  ],
  cricket: [
    ['SACHIN', 'God of Cricket, Master Blaster'], ['KOHLI', 'Chase Master, former Indian captain'], ['DHONI', 'Captain Cool, famous for helicopter shot'],
    ['ROHIT', 'Hitman known for double centuries in ODIs'], ['BUMRAH', 'Indian fast bowler with unique action'], ['JADEJA', 'Sir in fielding, all-rounder from Saurashtra'],
    ['ASHWIN', 'Indian off-spinner with 500+ Test wickets'], ['GAYLE', 'Universe Boss, king of sixes'], ['PONTING', 'Australian captain, great batsman'],
    ['WARNE', 'Legendary Australian leg-spinner'], ['STOKES', 'English all-rounder, 2019 WC hero'], ['BABAR', "Pakistan's modern-day batting king"],
    ['WILLIAMSON', 'New Zealand captain, classy batsman'], ['SMITH', 'Australian batsman, master of Ashes'], ['WARNER', 'Explosive Australian opener'],
    ['CUMMINS', 'Australian captain and fast bowler'], ['STARC', 'Left-arm fast bowler from Australia'], ['PANT', 'Young Indian keeper known for bold batting'],
    ['HARDIK', 'Indian all-rounder, big hitter'], ['SHAMI', 'Indian swing bowler with deadly yorkers']
  ]
};

const CATEGORY_NAMES = { fruits: 'Fruits', vegetables: 'Vegetables', cars: 'Cars', cricket: 'Cricket' };
const MAX_MISSES = 7;
const ROUND_SECONDS = 60;
const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
const $ = (selector) => document.querySelector(selector);

const homeScreen = $('#home-screen');
const gameScreen = $('#game-screen');
const categorySelect = $('#category-select');
const resultDialog = $('#result-dialog');
let category = 'fruits';
let currentWord = null;
let guessed = new Set();
let misses = [];
let hintsLeft = 1;
let timeLeft = ROUND_SECONDS;
let timerId = null;
let finished = false;

function pickWord(key) {
  const options = WORDS[key];
  return options[Math.floor(Math.random() * options.length)];
}

function startRound(key = categorySelect.value) {
  category = key;
  currentWord = pickWord(category);
  guessed = new Set();
  misses = [];
  hintsLeft = 1;
  timeLeft = ROUND_SECONDS;
  finished = false;
  homeScreen.hidden = true;
  gameScreen.hidden = false;
  $('#category-title').textContent = CATEGORY_NAMES[category];
  $('#message').textContent = 'Pick a letter to begin.';
  $('#timer').classList.remove('low');
  $('#hint-button').disabled = false;
  $('#hint-count').textContent = '1 left';
  $('#time-left').textContent = timeLeft;
  render();
  clearInterval(timerId);
  timerId = setInterval(() => {
    if (finished) return;
    timeLeft -= 1;
    $('#time-left').textContent = timeLeft;
    $('#timer').classList.toggle('low', timeLeft <= 10);
    if (timeLeft <= 0) finish(false, 'Time is up!');
  }, 1000);
}

function guess(letter) {
  if (finished || guessed.has(letter)) return;
  guessed.add(letter);
  if (!currentWord[0].includes(letter)) {
    misses.push(letter);
    $('#message').textContent = 'That letter is not in the word. Keep going.';
  } else {
    $('#message').textContent = 'Good guess. Keep it going!';
  }

  if ([...currentWord[0]].every((char) => !/[A-Z]/.test(char) || guessed.has(char))) {
    finish(true, 'You found every letter.');
  } else if (misses.length >= MAX_MISSES) {
    finish(false, 'You used all seven chances.');
  }
  render();
}

function useHint() {
  if (finished || hintsLeft < 1) return;
  hintsLeft -= 1;
  timeLeft = Math.max(0, timeLeft - 5);
  $('#time-left').textContent = timeLeft;
  $('#timer').classList.toggle('low', timeLeft <= 10);
  $('#hint-count').textContent = 'Used';
  $('#hint-button').disabled = true;
  if (timeLeft === 0) {
    finish(false, 'The hint penalty used your last few seconds.');
    return;
  }
  $('#message').textContent = `Hint: ${currentWord[1]} (5 seconds used)`;
}

function render() {
  const [answer] = currentWord;
  $('#word-length').textContent = `${answer.length} ${answer.length === 1 ? 'letter' : 'letters'}`;
  $('#guesses-count').textContent = `${guessed.size} ${guessed.size === 1 ? 'guess' : 'guesses'}`;
  $('#chances-left').textContent = MAX_MISSES - misses.length;
  $('#missed-letters').textContent = misses.length ? misses.join(' · ') : 'None yet';
  document.querySelectorAll('.figure').forEach((part) => {
    part.classList.toggle('visible', Number(part.dataset.part) < misses.length);
  });
  $('#hangman-desc').textContent = misses.length === 0
    ? 'A gallows with no figure yet.'
    : `A gallows with ${misses.length} of seven drawing details shown.`;
  $('#stage-track').replaceChildren(...Array.from({ length: MAX_MISSES }, (_, i) => {
    const segment = document.createElement('span');
    if (i < misses.length) segment.classList.add('used');
    return segment;
  }));
  $('#stage-track').setAttribute('aria-label', `${MAX_MISSES - misses.length} chances remaining`);
  $('#panel-caption').textContent = misses.length === 0 ? 'A fresh start. Make your first guess.' : `${misses.length} wrong ${misses.length === 1 ? 'guess' : 'guesses'} so far. Stay sharp.`;

  const slots = [...answer].map((char) => {
    const slot = document.createElement('span');
    slot.className = 'word-letter';
    slot.textContent = !/[A-Z]/.test(char) || guessed.has(char) || (finished && misses.length >= MAX_MISSES) ? char : '';
    slot.setAttribute('aria-label', slot.textContent || 'hidden letter');
    return slot;
  });
  $('#word-slots').replaceChildren(...slots);

  const buttons = [...alphabet].map((letter) => {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = `key${misses.includes(letter) ? ' missed' : ''}`;
    button.textContent = letter;
    button.disabled = finished || guessed.has(letter);
    button.setAttribute('aria-label', `Guess ${letter}`);
    button.addEventListener('click', () => guess(letter));
    return button;
  });
  $('#keyboard').replaceChildren(...buttons);
}

function finish(won, reason) {
  if (finished) return;
  finished = true;
  clearInterval(timerId);
  $('#message').textContent = won ? 'You found it!' : reason;
  render();
  $('#result-eyebrow').textContent = won ? 'Nicely guessed' : 'Round complete';
  $('#result-title').textContent = won ? 'You got it!' : 'Good try!';
  $('#result-copy').textContent = `${reason} The word was ${currentWord[0]}.`;
  resultDialog.showModal();
}

function showHome() {
  clearInterval(timerId);
  resultDialog.close();
  $('#exit-dialog').close();
  gameScreen.hidden = true;
  homeScreen.hidden = false;
}

$('#brand-link').addEventListener('click', (event) => {
  event.preventDefault();
  if (gameScreen.hidden) return;
  if (!finished) {
    $('#exit-dialog').showModal();
    return;
  }
  showHome();
});
$('#start-button').addEventListener('click', () => startRound());
$('#home-button').addEventListener('click', showHome);
$('#hint-button').addEventListener('click', useHint);
$('#play-again').addEventListener('click', () => {
  resultDialog.close();
  startRound(category);
});
$('#back-to-categories').addEventListener('click', showHome);
$('#close-dialog').addEventListener('click', () => resultDialog.close());
$('#cancel-exit').addEventListener('click', () => $('#exit-dialog').close());
$('#confirm-exit').addEventListener('click', showHome);
document.addEventListener('keydown', (event) => {
  if ($('#exit-dialog').open) return;
  if (/^[a-z]$/i.test(event.key) && !resultDialog.open) guess(event.key.toUpperCase());
});
