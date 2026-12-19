"""Rule-based language detection for Kyrgyz / Russian / mixed requests.

Baseline for the MVP. Later it can be compared with a trained language-ID
model (e.g. fastText lid.176) as part of RQ2.
"""
import re

# Letters that exist in Kyrgyz Cyrillic but not in Russian.
KY_LETTERS = set("ңөүҢӨҮ")

# Frequent Kyrgyz words and suffixes that are written with ordinary Cyrillic letters.
KY_WORDS = {
    "керек", "кантип", "эмне", "кайда", "кайсы", "барбы", "болобу", "болот", "жана",
    "менен", "балам", "бала", "балага", "уулум", "кызым", "алам", "алса", "алыш",
    "кылыш", "кылам", "жасайм", "жасатам", "каттоо", "катталам", "кагаздар", "канча",
    "менин", "сенин", "биз", "мага", "эми", "дагы", "абдан", "жок", "бар", "кийин",
    "чейин", "жатабыз", "той", "качан", "оюну", "кайсыл", "келет", "кыл", "барыш", "жаш", "болдум", "ачыш", "ачкым",
    "алгым", "чыгам", "кандай", "салам", "керекпи", "кантсе", "эртең",
}
KY_SUFFIX = re.compile(r"\w{3,}(дын|дин|дун|тын|тин|тун|га|ге|дан|ден|тан|тен|ду|ти|ни|ну|лар|лер|дар|дер|тар|тер)$")

# Typical Russian inflectional endings (verbs, adjectives, nouns).
RU_PAST = re.compile(r"\w{4,}(ал|ли)$")
KY_DOUBLE_VOWEL = re.compile(r"(аа|оо|ээ|уу|ыы|өө|үү)")
RU_ENDING = re.compile(r"\w{2,}(ться|тся|ать|ять|ить|еть|ыть|ение|ание|ство|ости|ие|ный|ная|ное|ные|ого|ему|ешь|ете|ется|ются|ует|аю|ую|ой|ий|ая|ые|ала|ила|ела|яла|ась|ись|ось)$")

# Loanwords used in both languages: they give no language signal.
NEUTRAL = {"паспорт", "паспорта", "id", "ид", "айди", "карта", "ип", "онлайн", "загс", "пин", "футбол",
           "доллар", "автобус", "кино", "плов", "телефон", "прописка", "бизнес", "патент", "суйунчу", "түндүк", "түндүктөн", "түндүккө", "загс", "загска", "цон", "цонго"}

RU_WORDS = {
    "как", "что", "где", "куда", "нужно", "нужен", "нужна", "нужны", "надо", "можно",
    "какие", "какой", "какая", "для", "мне", "меня", "у", "и", "в", "на", "с", "по",
    "получить", "оформить", "сделать", "документы", "сколько", "если", "чтобы", "это",
    "хочу", "ребенок", "ребенка", "родился", "родилась", "паспорт", "прописка",
    "заявление", "регистрация", "зарегистрировать", "открыть", "дела", "привет", "когда",
    "стоит", "идти", "обращаться", "поменять", "получения", "есть", "или", "после",
    "брак", "погода", "быстро", "во", "готов", "о", "до", "из", "от", "дальше", "свой",
}


def _tokens(text: str):
    return re.findall(r"[a-zA-Zа-яА-ЯёЁңөүҢӨҮ0-9]+", text.lower())


def detect_language(text: str) -> str:
    """Return 'ky', 'ru', 'mixed' or 'other'."""
    tokens = _tokens(text)
    if not tokens:
        return "other"
    cyr = sum(1 for t in tokens if re.search(r"[а-яёңөү]", t))
    if cyr == 0:
        return "other"

    ky = 0
    ru = 0
    for t in tokens:
        if t in NEUTRAL:
            continue
        if any(ch in KY_LETTERS for ch in t) or t in KY_WORDS or KY_DOUBLE_VOWEL.search(t):
            ky += 1
        elif t in RU_WORDS or any(ch in "щъё" for ch in t) or RU_ENDING.match(t) or RU_PAST.match(t):
            ru += 1
        elif KY_SUFFIX.match(t):
            ky += 1  # Kyrgyz case/plural suffix, often on a Russian stem

    if ky >= 1 and ru >= 1:
        return "mixed"
    if ky >= 1:
        return "ky"
    return "ru"
